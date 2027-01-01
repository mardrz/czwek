// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.companion

import xyz.apiote.bimba.czwek.shared.journey.Leg
import xyz.apiote.bimba.czwek.shared.model.LineInfo
import xyz.apiote.bimba.czwek.shared.model.ZonedTime
import xyz.apiote.bimba.czwek.shared.text.LocalisedText
import xyz.apiote.bimba.czwek.shared.text.TextArgument

/** One leg on the progress bar; [line] is null for walking. */
data class ProgressSegment(val durationSeconds: Long, val line: LineInfo?)

/**
 * What a Live Activity or a notification shows.
 *
 * @property text null when there is nothing to add to [title]
 * @property progress share of the journey's time that has passed, from 0 to 1
 * @property countdownTo departure while waiting, arrival during a leg
 */
data class CompanionPresentation(
	val phase: CompanionPhase,
	val title: LocalisedText,
	val text: LocalisedText?,
	val line: LineInfo?,
	val progress: Double,
	val segments: List<ProgressSegment>,
	val countdownTo: ZonedTime?
)

/** A notification to show at [time] even if the app is not running then. */
data class CompanionReminder(
	val id: String, val time: ZonedTime, val title: LocalisedText, val text: LocalisedText
)

/** Turns a [CompanionState] into content for the system's surfaces. */
object CompanionPresenter {
	private const val BOARDING_NOTICE_MILLISECONDS = 120_000L
	private const val ALIGHTING_NOTICE_MILLISECONDS = 60_000L

	/** Null once the journey is finished. */
	fun present(state: CompanionState, nowMilliseconds: Long): CompanionPresentation? {
		val leg = state.currentLeg ?: return null
		val phase = state.phaseAt(nowMilliseconds)
		val (title, text) = when (phase) {
			CompanionPhase.FINISHED -> return null
			CompanionPhase.WAITING -> waiting(leg, nowMilliseconds)
			CompanionPhase.RIDING -> riding(leg, state.stepIndex)
			CompanionPhase.WALKING -> walking(state, leg)
		}
		val start = state.journey.start.epochMilliseconds
		val duration = (state.journey.end.epochMilliseconds - start).coerceAtLeast(1)
		return CompanionPresentation(
			phase, title, text, leg.line,
			((nowMilliseconds - start).toDouble() / duration).coerceIn(0.0, 1.0),
			state.journey.legs.map { ProgressSegment(it.durationSeconds, it.line) },
			if (phase == CompanionPhase.WAITING) leg.start else leg.end
		)
	}

	/** Notifications for boarding and alighting during the rest of the journey. */
	fun reminders(state: CompanionState, nowMilliseconds: Long): List<CompanionReminder> {
		if (state.isFinished) return emptyList()
		return state.journey.legs.withIndex()
			.filter { (i, leg) -> i >= state.legIndex && leg.isTransit && !leg.isCancelled }
			.flatMap { (i, leg) -> reminders(i, leg) }
			.filter { it.time.epochMilliseconds > nowMilliseconds }
	}

	private fun reminders(index: Int, leg: Leg): List<CompanionReminder> {
		val penultimate = leg.intermediateStops.lastOrNull()
		return listOfNotNull(
			CompanionReminder(
				"leg-$index-board", leg.start.earlier(BOARDING_NOTICE_MILLISECONDS),
				boardTowards(leg), boardAt(leg)
			),
			penultimate?.arrivalOrDeparture?.let {
				CompanionReminder(
					"leg-$index-penultimate", it, LocalisedText.of("alight_at_next_stop"),
					LocalisedText.of("approaching_penultimate_stop", TextArgument.Text(penultimate.place.name))
				)
			},
			CompanionReminder(
				"leg-$index-alight", leg.end.earlier(ALIGHTING_NOTICE_MILLISECONDS),
				LocalisedText.of("alight_at_this_stop"),
				LocalisedText.of("approaching_final_stop", TextArgument.Text(leg.destination.place.name))
			)
		)
	}

	private fun ZonedTime.earlier(milliseconds: Long) =
		copy(epochMilliseconds = epochMilliseconds - milliseconds)

	private fun waiting(leg: Leg, now: Long): Pair<LocalisedText, LocalisedText?> = Pair(
		boardTowards(leg),
		LocalisedText.of(
			"arriving_in", TextArgument.Duration((leg.start.epochMilliseconds - now) / 1000, false)
		)
	)

	private fun riding(leg: Leg, stopIndex: Int): Pair<LocalisedText, LocalisedText?> {
		val stop = TextArgument.Text(leg.stopAt(stopIndex)?.place?.name.orEmpty())
		return when {
			leg.isLastStop(stopIndex) -> Pair(
				LocalisedText.of("alight_at_this_stop"), LocalisedText.of("approaching_final_stop", stop)
			)

			leg.isPenultimateStop(stopIndex) -> Pair(
				LocalisedText.of("alight_at_next_stop"), LocalisedText.of("approaching_penultimate_stop", stop)
			)

			else -> Pair(
				LocalisedText.of("alight_at_stop", TextArgument.Text(leg.destination.place.name)),
				LocalisedText.of(
					"approaching_stop_then_stops", stop,
					TextArgument.Number((leg.lastStopIndex - stopIndex).toDouble(), 0)
				)
			)
		}
	}

	private fun walking(state: CompanionState, leg: Leg): Pair<LocalisedText, LocalisedText?> = Pair(
		state.nextLeg?.takeIf { it.isTransit }?.let(::boardAt)
			?: LocalisedText.of("arrive_at_your_destination_at", TextArgument.Time(leg.end)),
		state.currentStep?.instruction(state.nextStep)
	)

	private fun boardTowards(leg: Leg) = LocalisedText.of(
		"board_towards", TextArgument.Text(leg.line?.name.orEmpty()), TextArgument.Text(leg.headsign.orEmpty())
	)

	private fun boardAt(leg: Leg): LocalisedText {
		val line = TextArgument.Text(leg.line?.name.orEmpty())
		val headsign = TextArgument.Text(leg.headsign.orEmpty())
		val stop = TextArgument.Text(leg.origin.place.name)
		val time = TextArgument.Time(leg.start)
		return leg.origin.platform?.let {
			LocalisedText.of("board_towards_at_stop_at", line, headsign, stop, TextArgument.Text(it), time)
		} ?: LocalisedText.of("board_towards_at_stop_at_no_platform", line, headsign, stop, time)
	}
}
