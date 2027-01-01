// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.companion

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import xyz.apiote.bimba.czwek.shared.journey.Journey
import xyz.apiote.bimba.czwek.shared.journey.Leg
import xyz.apiote.bimba.czwek.shared.journey.WalkStep
import xyz.apiote.bimba.czwek.shared.model.GeoPoint
import xyz.apiote.bimba.czwek.shared.model.StopCall
import xyz.apiote.bimba.czwek.shared.settings.StepAnnouncements
import xyz.apiote.bimba.czwek.shared.settings.StopAnnouncements
import xyz.apiote.bimba.czwek.shared.text.LocalisedText

/** What the traveller is doing. */
enum class CompanionPhase { WAITING, RIDING, WALKING, FINISHED }

/** The user's settings that the companion depends on. [sharesPosition] requires explicit consent. */
@Serializable
data class CompanionSettings(
	val stepAnnouncements: StepAnnouncements,
	val stopAnnouncements: StopAnnouncements,
	val sharesPosition: Boolean
)

/**
 * Everything the live companion knows. Only [CompanionReducer] makes new states.
 *
 * @property stepIndex a walking step, or an index in [Leg.stops] on public transport
 * @property snappedPosition the user's position moved onto the walking route, if close to it
 * @property isSharingPosition whether the last position qualified for crowdsourcing
 */
@Serializable
data class CompanionState(
	val journey: Journey,
	val settings: CompanionSettings,
	val legIndex: Int,
	val stepIndex: Int,
	val isFinished: Boolean,
	val snappedPosition: GeoPoint?,
	val isSharingPosition: Boolean,
	internal val isStartAnnounced: Boolean,
	internal val lastUploadMilliseconds: Long?,
	internal val lastRefreshMilliseconds: Long?
) {
	val currentLeg: Leg?
		get() = journey.legs.getOrNull(legIndex)

	val nextLeg: Leg?
		get() = journey.legs.getOrNull(legIndex + 1)

	/** The walking step to follow; null on public transport and on walks without instructions. */
	val currentStep: WalkStep?
		get() = currentLeg?.takeIf { !it.isTransit }?.steps?.getOrNull(stepIndex)

	val nextStep: WalkStep?
		get() = currentLeg?.takeIf { !it.isTransit }?.steps?.getOrNull(stepIndex + 1)

	/** The stop being approached or stood at; null outside public transport. */
	val currentStop: StopCall?
		get() = currentLeg?.takeIf { it.isTransit }?.stopAt(stepIndex)

	fun phaseAt(nowMilliseconds: Long): CompanionPhase {
		val leg = currentLeg
		return when {
			isFinished || leg == null -> CompanionPhase.FINISHED
			!leg.isTransit -> CompanionPhase.WALKING
			nowMilliseconds < leg.start.epochMilliseconds -> CompanionPhase.WAITING
			else -> CompanionPhase.RIDING
		}
	}

	/** This state as text, for resuming after the app was closed. */
	fun toJson(): String = json.encodeToString(this)

	companion object {
		private val json = Json { ignoreUnknownKeys = true }

		/** The state before [CompanionEvent.Started]. */
		fun create(journey: Journey, settings: CompanionSettings): CompanionState = CompanionState(
			journey, settings, legIndex = 0, stepIndex = 0, isFinished = false, snappedPosition = null,
			isSharingPosition = false, isStartAnnounced = false, lastUploadMilliseconds = null,
			lastRefreshMilliseconds = null
		)

		/** Reads what [toJson] wrote; null when it is damaged or comes from an incompatible version. */
		fun fromJson(text: String): CompanionState? = try {
			json.decodeFromString<CompanionState>(text)
		} catch (_: IllegalArgumentException) {
			null
		}
	}
}

/** Something that happened and may change a [CompanionState]. */
sealed class CompanionEvent {
	/** The user has started the companion. */
	data object Started : CompanionEvent()

	/** The app was launched again with a saved state, or returned to the foreground. */
	data object Resumed : CompanionEvent()

	/** Time has passed. Send it about every 15 seconds when possible; gaps do no harm. */
	data object Tick : CompanionEvent()

	data class LocationChanged(val position: GeoPoint) : CompanionEvent()

	/** The full trip asked for by [CompanionEffect.RefreshTrip]. Do not send failures. */
	data class TripRefreshed(val legIndex: Int, val trip: Leg) : CompanionEvent()

	data class SettingsChanged(val settings: CompanionSettings) : CompanionEvent()

	data object PreviousRequested : CompanionEvent()

	data object NextRequested : CompanionEvent()

	data object SkipLegRequested : CompanionEvent()

	data object StopRequested : CompanionEvent()
}

/** How much an announcement should draw attention, for example with a sound before it. */
enum class AnnouncementImportance { NORMAL, IMPORTANT, URGENT }

/** Something to do after [CompanionReducer.reduce]. */
sealed class CompanionEffect {
	data object StartLocationUpdates : CompanionEffect()

	data object StopLocationUpdates : CompanionEffect()

	/** Download the trip and send [CompanionEvent.TripRefreshed] with the same [legIndex]. */
	data class RefreshTrip(val legIndex: Int, val tripId: String) : CompanionEffect()

	/** Upload the position for crowdsourcing. Failures need no retry. */
	data class UploadPosition(val tripId: String, val position: GeoPoint) : CompanionEffect()

	/** Say [texts] one after another, interrupting the previous announcement. */
	data class Announce(
		val texts: List<LocalisedText>,
		val importance: AnnouncementImportance
	) : CompanionEffect()

	/** Replace all scheduled notifications with [CompanionPresenter.reminders]. */
	data object RescheduleReminders : CompanionEffect()

	/** Close the companion and remove its saved state, notifications and Live Activity. */
	data object Finish : CompanionEffect()
}

/** A new state with what should be done about it, in order. */
data class CompanionUpdate(val state: CompanionState, val effects: List<CompanionEffect>)
