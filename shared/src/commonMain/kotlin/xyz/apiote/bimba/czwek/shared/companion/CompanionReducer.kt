// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.companion

import xyz.apiote.bimba.czwek.shared.journey.Leg
import xyz.apiote.bimba.czwek.shared.model.GeoPoint
import xyz.apiote.bimba.czwek.shared.settings.StepAnnouncements
import xyz.apiote.bimba.czwek.shared.settings.StopAnnouncements
import xyz.apiote.bimba.czwek.shared.text.LocalisedText
import xyz.apiote.bimba.czwek.shared.text.TextArgument

/** The logic of the live companion, without side effects or its own clock. */
object CompanionReducer {
	/** What follows from [event] happening at [nowMilliseconds]. A finished state never changes. */
	fun reduce(state: CompanionState, event: CompanionEvent, nowMilliseconds: Long): CompanionUpdate {
		if (state.isFinished) return CompanionUpdate(state, emptyList())
		val transition = Transition(state, nowMilliseconds)
		transition.handle(event)
		return CompanionUpdate(transition.state, transition.effects)
	}
}

private const val REFRESH_INTERVAL_MILLISECONDS = 30_000L
private const val UPLOAD_INTERVAL_MILLISECONDS = 15_000L
private const val UPLOAD_MINIMUM_DISTANCE_METRES = 100.0

/** Collects the changes caused by one event. */
private class Transition(var state: CompanionState, private val now: Long) {
	val effects = mutableListOf<CompanionEffect>()

	fun handle(event: CompanionEvent) {
		when (event) {
			CompanionEvent.Started -> start()
			CompanionEvent.Resumed -> {
				effects.add(CompanionEffect.StartLocationUpdates)
				effects.add(CompanionEffect.RescheduleReminders)
				advanceByTime()
				refreshIfDue()
			}

			CompanionEvent.Tick -> {
				advanceByTime()
				refreshIfDue()
			}

			is CompanionEvent.LocationChanged -> {
				advanceByTime()
				moveTo(event.position)
				refreshIfDue()
			}

			is CompanionEvent.TripRefreshed -> refresh(event.legIndex, event.trip)
			is CompanionEvent.SettingsChanged -> state = state.copy(
				settings = event.settings,
				isSharingPosition = state.isSharingPosition && event.settings.sharesPosition
			)

			CompanionEvent.PreviousRequested ->
				state = state.copy(stepIndex = (state.stepIndex - 1).coerceAtLeast(0))

			CompanionEvent.NextRequested -> moveToNextStepOrStop()
			CompanionEvent.SkipLegRequested -> moveToNextLeg()
			CompanionEvent.StopRequested -> finish()
		}
	}

	private fun start() {
		val legIndex = state.journey.legIndexAt(now).coerceAtLeast(0)
		val leg = state.journey.legs.getOrNull(legIndex) ?: return finish()
		state = state.copy(
			legIndex = legIndex,
			stepIndex = if (leg.isTransit) leg.currentStopIndexAt(now) ?: 0 else 0
		)
		effects.add(CompanionEffect.StartLocationUpdates)
		effects.add(CompanionEffect.RescheduleReminders)
		announceLeg(leg)
		refreshIfDue()
	}

	/** Public transport progresses by the timetable, as GPS is unreliable in vehicles. */
	private fun advanceByTime() {
		val leg = state.currentLeg?.takeIf { it.isTransit } ?: return
		when (val stop = leg.currentStopIndexAt(now)) {
			null -> moveToNextLeg()
			state.stepIndex ->
				if (stop == 0 && hasDeparted(leg) && !state.isStartAnnounced) announceStart(leg)

			else -> {
				state = state.copy(stepIndex = stop)
				announceStop(leg)
			}
		}
	}

	private fun moveTo(position: GeoPoint) {
		if (state.isFinished) return
		val leg = state.currentLeg ?: return
		if (leg.isTransit) sharePosition(leg, position) else walkTo(leg, position)
	}

	/**
	 * Follows the steps up to [position]. Steps without length, such as lifts, stay current until the
	 * next update, so that their instructions are not lost. After a gap in positions, the walk goes on
	 * from the closest of the later steps.
	 */
	private fun walkTo(leg: Leg, position: GeoPoint) {
		if (leg.steps.isEmpty()) {
			val snapped = leg.snap(position)
			if (snapped.isAtEnd) moveToNextLeg() else state = state.copy(snappedPosition = snapped.position)
			return
		}
		val firstIndex = state.stepIndex
		while (true) {
			val step = leg.steps.getOrNull(state.stepIndex) ?: return moveToNextLeg()
			val snapped = step.snap(position)
			state = state.copy(snappedPosition = snapped.position)
			if (snapped.position == null && step.shape.isNotEmpty()) {
				state = state.copy(stepIndex = closestLaterStep(leg, position) ?: break)
				continue
			}
			if (!snapped.isAtEnd && step.shape.isNotEmpty()) break
			if (state.stepIndex == leg.steps.lastIndex) return moveToNextLeg()
			state = state.copy(stepIndex = state.stepIndex + 1)
			if (leg.steps[state.stepIndex].shape.distinct().size < 2) break
		}
		if (state.stepIndex != firstIndex) announceStep()
	}

	private fun closestLaterStep(leg: Leg, position: GeoPoint): Int? =
		(state.stepIndex + 1..leg.steps.lastIndex)
			.mapNotNull { i -> leg.steps[i].snap(position).position?.let { i to it.distanceTo(position) } }
			.minByOrNull { it.second }?.first

	/** A shape without more points than stops is too coarse to tell whether the user is on board. */
	private fun sharePosition(leg: Leg, position: GeoPoint) {
		val isShapeCoarse = leg.shape.size <= leg.intermediateStops.size + 2
		val isOnBoard = state.settings.sharesPosition && hasDeparted(leg) &&
				position.distanceTo(leg.origin.place.position) > UPLOAD_MINIMUM_DISTANCE_METRES &&
				(isShapeCoarse || leg.snap(position).position != null)
		state = state.copy(isSharingPosition = isOnBoard && leg.tripId != null)
		if (!state.isSharingPosition) return
		if (isDue(state.lastUploadMilliseconds, UPLOAD_INTERVAL_MILLISECONDS)) {
			state = state.copy(lastUploadMilliseconds = now)
			leg.tripId?.let { effects.add(CompanionEffect.UploadPosition(it, position)) }
		}
	}

	/** While walking, the trip to catch next matters. */
	private fun refreshIfDue() {
		if (state.isFinished || !isDue(state.lastRefreshMilliseconds, REFRESH_INTERVAL_MILLISECONDS)) return
		val index = if (state.currentLeg?.isTransit == true) state.legIndex else state.legIndex + 1
		val leg = state.journey.legs.getOrNull(index)?.takeIf { it.isTransit } ?: return
		val tripId = leg.tripId ?: return
		state = state.copy(lastRefreshMilliseconds = now)
		effects.add(CompanionEffect.RefreshTrip(index, tripId))
	}

	private fun isDue(last: Long?, interval: Long) = last == null || now < last || now - last >= interval

	private fun refresh(legIndex: Int, trip: Leg) {
		val leg = state.journey.legs.getOrNull(legIndex)
			?.takeIf { it.isTransit && it.tripId == trip.tripId }
			?.let { trip.trimmedTo(it) } ?: return
		state = state.copy(journey = state.journey.withLeg(legIndex, leg))
		effects.add(CompanionEffect.RescheduleReminders)
		if (legIndex == state.legIndex) {
			state = state.copy(stepIndex = state.stepIndex.coerceAtMost(leg.lastStopIndex))
			advanceByTime()
		}
	}

	private fun moveToNextStepOrStop() {
		val leg = state.currentLeg ?: return finish()
		val last = if (leg.isTransit) leg.lastStopIndex else leg.steps.lastIndex
		if (state.stepIndex >= last) return moveToNextLeg()
		state = state.copy(stepIndex = state.stepIndex + 1)
		if (leg.isTransit) announceStop(leg) else announceStep()
	}

	private fun moveToNextLeg() {
		val leg = state.nextLeg ?: return finish()
		state = state.copy(
			legIndex = state.legIndex + 1, stepIndex = 0, isStartAnnounced = false, snappedPosition = null,
			isSharingPosition = false
		)
		effects.add(CompanionEffect.RescheduleReminders)
		announceLeg(leg)
	}

	private fun finish() {
		state = state.copy(isFinished = true, snappedPosition = null, isSharingPosition = false)
		effects.add(CompanionEffect.StopLocationUpdates)
		effects.add(CompanionEffect.Finish)
	}

	private fun hasDeparted(leg: Leg) = now >= leg.start.epochMilliseconds

	private fun announceLeg(leg: Leg) {
		if (leg.isTransit && !hasDeparted(leg)) announceWait(leg) else announceStart(leg)
	}

	private fun announceWait(leg: Leg) {
		if (state.settings.stepAnnouncements == StepAnnouncements.NONE) return
		announce(
			AnnouncementImportance.NORMAL,
			LocalisedText.of(
				"companion_wait", lineName(leg), headsign(leg),
				TextArgument.Duration((leg.start.epochMilliseconds - now) / 1000, true)
			)
		)
	}

	private fun announceStart(leg: Leg) {
		state = state.copy(isStartAnnounced = true)
		val texts = if (leg.isTransit) rideStart(leg) else walkStart()
		announce(AnnouncementImportance.NORMAL, *texts.toTypedArray())
	}

	private fun rideStart(leg: Leg): List<LocalisedText> {
		if (state.settings.stopAnnouncements == StopAnnouncements.NONE) return emptyList()
		return listOfNotNull(
			LocalisedText.of(
				"companion_transit_start", lineName(leg), TextArgument.Text(leg.origin.place.name),
				headsign(leg), TextArgument.Ordinal(leg.lastStopIndex),
				TextArgument.Text(leg.destination.place.name)
			),
			LocalisedText.of("leg_is_not_rt").takeIf { !leg.isRealtime }
		)
	}

	private fun walkStart(): List<LocalisedText> {
		if (state.settings.stepAnnouncements == StepAnnouncements.NONE) return emptyList()
		return listOfNotNull(
			state.nextLeg?.takeIf { it.isTransit }?.let { next ->
				val stop = TextArgument.Text(next.origin.place.name)
				val platform = next.origin.platform
				if (platform == null) {
					LocalisedText.of("companion_next_leg_no_platform", stop, lineName(next), headsign(next))
				} else {
					LocalisedText.of(
						"companion_next_leg_platform", stop, TextArgument.Text(platform), lineName(next),
						headsign(next)
					)
				}
			},
			instruction().takeIf { state.settings.stepAnnouncements == StepAnnouncements.EVERY }
		)
	}

	private fun announceStep() {
		if (state.settings.stepAnnouncements != StepAnnouncements.EVERY) return
		instruction()?.let { announce(AnnouncementImportance.NORMAL, it) }
	}

	private fun instruction(): LocalisedText? = state.currentStep?.instruction(state.nextStep)

	private fun announceStop(leg: Leg) {
		val isLast = leg.isLastStop(state.stepIndex)
		val isPenultimate = leg.isPenultimateStop(state.stepIndex)
		val isWanted = when (state.settings.stopAnnouncements) {
			StopAnnouncements.EVERY -> true
			StopAnnouncements.LAST_TWO -> isPenultimate || isLast
			StopAnnouncements.LAST_ONE -> isLast
			StopAnnouncements.NONE -> false
		}
		val stop = leg.stopAt(state.stepIndex)
		if (!isWanted || stop == null) return
		val approaching = LocalisedText.of("approaching_stop", TextArgument.Text(stop.place.name))
		when {
			isLast -> announce(
				AnnouncementImportance.URGENT, approaching, LocalisedText.of("alight_at_this_stop")
			)

			isPenultimate -> announce(
				AnnouncementImportance.IMPORTANT, approaching,
				LocalisedText.of("this_will_be_penultimate_stop")
			)

			else -> announce(AnnouncementImportance.NORMAL, approaching)
		}
	}

	private fun announce(importance: AnnouncementImportance, vararg texts: LocalisedText) {
		if (texts.isNotEmpty()) effects.add(CompanionEffect.Announce(texts.toList(), importance))
	}

	private fun lineName(leg: Leg) = TextArgument.Text(leg.line?.name.orEmpty())

	private fun headsign(leg: Leg) = TextArgument.Text(leg.headsign.orEmpty())
}
