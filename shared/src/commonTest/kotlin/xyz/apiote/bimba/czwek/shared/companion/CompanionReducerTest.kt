// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.companion

import xyz.apiote.bimba.czwek.shared.call
import xyz.apiote.bimba.czwek.shared.journey
import xyz.apiote.bimba.czwek.shared.journey.Journey
import xyz.apiote.bimba.czwek.shared.journey.StepDirection
import xyz.apiote.bimba.czwek.shared.minutes
import xyz.apiote.bimba.czwek.shared.model.GeoPoint
import xyz.apiote.bimba.czwek.shared.point
import xyz.apiote.bimba.czwek.shared.ride
import xyz.apiote.bimba.czwek.shared.settings.StepAnnouncements
import xyz.apiote.bimba.czwek.shared.settings.StopAnnouncements
import xyz.apiote.bimba.czwek.shared.step
import xyz.apiote.bimba.czwek.shared.stop
import xyz.apiote.bimba.czwek.shared.text.TextArgument
import xyz.apiote.bimba.czwek.shared.time
import xyz.apiote.bimba.czwek.shared.walk
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CompanionReducerTest {
	private val settings = CompanionSettings(StepAnnouncements.EVERY, StopAnnouncements.LAST_TWO, false)

	/** From x = 3 to 33, leaving at minute 10. */
	private val ride = ride(
		call(stop("P", 3.0), null, 10, platform = "2"), call(stop("Q", 13.0), 20, 20),
		call(stop("R", 23.0), 30, 30), call(stop("S", 33.0), 40, null)
	)
	private val walk = walk(
		0, 5, step(0.0, 1.0, street = "Długa"), step(1.0, 2.0, StepDirection.LEFT, "Krótka"), step(2.0, 3.0)
	)
	private val journey = journey(walk, ride, walk(40, 45, step(33.0, 34.0)))

	/** Runs the reducer and remembers what it asked for last. */
	private class Companion(journey: Journey, settings: CompanionSettings) {
		var state = CompanionState.create(journey, settings)
		var effects = emptyList<CompanionEffect>()

		fun send(event: CompanionEvent, minute: Double): Companion = apply {
			val update = CompanionReducer.reduce(state, event, minutes(minute))
			state = update.state
			effects = update.effects
		}

		fun tick(minute: Double) = send(CompanionEvent.Tick, minute)

		fun locate(position: GeoPoint, minute: Double) = send(CompanionEvent.LocationChanged(position), minute)

		val said: List<String>
			get() = effects.filterIsInstance<CompanionEffect.Announce>().flatMap { it.texts }.map { it.key }

		inline fun <reified T : CompanionEffect> find(): T? = effects.filterIsInstance<T>().singleOrNull()
	}

	private fun started(
		minute: Double, journey: Journey = this.journey, settings: CompanionSettings = this.settings
	) = Companion(journey, settings).send(CompanionEvent.Started, minute)

	@Test
	fun startsWithTheWalk() {
		val companion = started(0.0)
		assertEquals(0, companion.state.legIndex)
		assertEquals(CompanionPhase.WALKING, companion.state.phaseAt(minutes(0)))
		assertEquals(listOf("companion_next_leg_platform", "step_continue_onto"), companion.said)
		assertEquals(CompanionEffect.StartLocationUpdates, companion.effects.first())
		assertEquals(CompanionEffect.RefreshTrip(1, "trip"), companion.find())
	}

	@Test
	fun startsInTheMiddleOfARide() {
		val companion = started(21.0)
		assertEquals(1, companion.state.legIndex)
		assertEquals("Q", companion.state.currentStop?.place?.name)
		assertEquals(CompanionPhase.RIDING, companion.state.phaseAt(minutes(21)))
		assertEquals(listOf("companion_transit_start"), companion.said)
	}

	@Test
	fun announcesWaitingThenDeparture() {
		val companion = started(7.0)
		assertEquals(CompanionPhase.WAITING, companion.state.phaseAt(minutes(7)))
		val wait = assertNotNull(companion.find<CompanionEffect.Announce>()).texts.single()
		assertEquals("companion_wait", wait.key)
		assertEquals(TextArgument.Duration(180, true), wait.arguments[2])
		assertTrue(companion.tick(9.0).said.isEmpty())
		assertEquals(listOf("companion_transit_start"), companion.tick(10.1).said)
		assertTrue(companion.tick(10.4).said.isEmpty())
	}

	@Test
	fun warnsWhenThereIsNoRealtimeData() {
		val companion = started(11.0, journey(ride.copy(isRealtime = false)))
		assertEquals(listOf("companion_transit_start", "leg_is_not_rt"), companion.said)
	}

	@Test
	fun followsTheWalkingSteps() {
		val companion = started(0.0)
		companion.locate(point(0.5), 1.0)
		assertEquals(0, companion.state.stepIndex)
		assertNotNull(companion.state.snappedPosition)
		assertTrue(companion.said.isEmpty())
		companion.locate(point(1.0), 1.5)
		assertEquals(1, companion.state.stepIndex)
		assertEquals(listOf("step_left"), companion.said)
		companion.locate(point(1.5, 2.0), 2.0)
		assertEquals(1, companion.state.stepIndex)
		assertNull(companion.state.snappedPosition)
	}

	@Test
	fun catchesUpWithManyShortSteps() {
		val steps = (0..<20).map { step(it * 0.05, (it + 1) * 0.05) }.toTypedArray()
		val companion = started(0.0, journey(walk(0, 5, *steps), ride))
		companion.locate(point(0.0), 1.0)
		assertEquals(0, companion.state.stepIndex)
		companion.locate(point(0.5), 2.0)
		assertTrue(companion.state.stepIndex in 9..10, "${companion.state.stepIndex}")
		assertEquals(1, companion.said.size)
	}

	@Test
	fun recoversAfterAGapInPositions() {
		val companion = started(0.0).locate(point(2.5), 3.0)
		assertEquals(2, companion.state.stepIndex)
		assertEquals(listOf("step_continue"), companion.said)
	}

	@Test
	fun doesNotSkipALift() {
		val lift = step(1.0, 1.0, StepDirection.ELEVATOR)
		val companion = started(0.0, journey(walk(0, 5, step(0.0, 1.0), lift, step(1.0, 2.0)), ride))
		assertEquals(listOf("step_lift"), companion.locate(point(1.0), 1.0).said)
		assertEquals(2, companion.locate(point(1.0), 1.1).state.stepIndex)
	}

	@Test
	fun theEndOfAWalkStartsWaiting() {
		val companion = started(0.0)
		companion.send(CompanionEvent.NextRequested, 1.0).send(CompanionEvent.NextRequested, 2.0)
		companion.locate(point(3.0), 4.0)
		assertEquals(1, companion.state.legIndex)
		assertEquals(0, companion.state.stepIndex)
		assertEquals(listOf("companion_wait"), companion.said)
		assertNull(companion.state.snappedPosition)
	}

	@Test
	fun aWalkWithoutStepsFollowsItsShape() {
		val bare = walk(0, 5).copy(shape = listOf(point(0.0), point(3.0)))
		val companion = started(0.0, journey(bare, ride))
		assertEquals(listOf("companion_next_leg_platform"), companion.said)
		assertNull(companion.state.currentStep)
		assertEquals(0, companion.locate(point(1.0), 1.0).state.legIndex)
		assertEquals(1, companion.locate(point(3.0), 2.0).state.legIndex)
		assertEquals(0, started(0.0, journey(walk(0, 5), ride)).locate(point(1.0), 1.0).state.legIndex)
	}

	@Test
	fun announcesTheLastTwoStops() {
		val companion = started(11.0)
		assertTrue(companion.tick(16.0).said.isEmpty())
		assertEquals(1, companion.state.stepIndex)
		companion.tick(26.0)
		assertEquals(listOf("approaching_stop", "this_will_be_penultimate_stop"), companion.said)
		assertEquals(AnnouncementImportance.IMPORTANT, companion.find<CompanionEffect.Announce>()?.importance)
		companion.tick(36.0)
		assertEquals(listOf("approaching_stop", "alight_at_this_stop"), companion.said)
		assertEquals(AnnouncementImportance.URGENT, companion.find<CompanionEffect.Announce>()?.importance)
	}

	@Test
	fun respectsAnnouncementSettings() {
		fun said(stops: StopAnnouncements, minute: Double) =
			started(11.0, settings = settings.copy(stopAnnouncements = stops)).tick(minute).said
		assertEquals(listOf("approaching_stop"), said(StopAnnouncements.EVERY, 16.0))
		assertTrue(said(StopAnnouncements.LAST_ONE, 26.0).isEmpty())
		assertEquals(2, said(StopAnnouncements.LAST_ONE, 36.0).size)
		assertTrue(said(StopAnnouncements.NONE, 36.0).isEmpty())

		val silent = started(0.0, settings = settings.copy(stepAnnouncements = StepAnnouncements.NONE))
		assertTrue(silent.said.isEmpty())
		assertTrue(silent.send(CompanionEvent.NextRequested, 1.0).said.isEmpty())
		val major = started(0.0, settings = settings.copy(stepAnnouncements = StepAnnouncements.MAJOR))
		assertEquals(listOf("companion_next_leg_platform"), major.said)
	}

	@Test
	fun locationAloneKeepsTheRideCurrent() {
		assertEquals(3, started(11.0).locate(point(30.0), 36.0).state.stepIndex)
	}

	@Test
	fun theEndOfARideStartsTheNextLeg() {
		val companion = started(36.0).tick(40.0)
		assertEquals(2, companion.state.legIndex)
		assertEquals(listOf("step_continue"), companion.said)
	}

	@Test
	fun finishesAtTheDestination() {
		val companion = started(41.0).locate(point(34.0), 44.0)
		assertTrue(companion.state.isFinished)
		assertEquals(CompanionPhase.FINISHED, companion.state.phaseAt(minutes(44)))
		assertEquals(
			listOf(CompanionEffect.StopLocationUpdates, CompanionEffect.Finish), companion.effects
		)
		assertTrue(companion.tick(45.0).effects.isEmpty())
	}

	@Test
	fun finishesAfterTheLastRide() {
		assertTrue(started(11.0, journey(ride)).tick(40.0).state.isFinished)
	}

	@Test
	fun stopsOnRequest() {
		val companion = started(11.0).send(CompanionEvent.StopRequested, 12.0)
		assertTrue(companion.state.isFinished)
		assertTrue(CompanionEffect.StopLocationUpdates in companion.effects)
	}

	@Test
	fun handlesRequestsOfTheUser() {
		val companion = started(0.0)
		assertEquals(0, companion.send(CompanionEvent.PreviousRequested, 1.0).state.stepIndex)
		assertEquals(1, companion.send(CompanionEvent.NextRequested, 1.0).state.stepIndex)
		assertEquals(0, companion.send(CompanionEvent.PreviousRequested, 1.0).state.stepIndex)
		assertEquals(1, companion.send(CompanionEvent.SkipLegRequested, 1.0).state.legIndex)
		assertEquals(2, companion.send(CompanionEvent.SkipLegRequested, 1.0).state.legIndex)
		assertTrue(companion.send(CompanionEvent.NextRequested, 1.0).state.isFinished)
	}

	@Test
	fun refreshesEveryHalfMinute() {
		val companion = started(11.0)
		assertNotNull(companion.find<CompanionEffect.RefreshTrip>())
		assertNull(companion.tick(11.25).find<CompanionEffect.RefreshTrip>())
		assertNotNull(companion.tick(11.5).find<CompanionEffect.RefreshTrip>())
		assertNull(started(41.0).find<CompanionEffect.RefreshTrip>())
	}

	@Test
	fun appliesARefreshedTrip() {
		val delayed = ride(
			call(stop("O", 0.0), null, 9, scheduled = 4),
			call(stop("P", 3.0), 15, 15, scheduled = 10), call(stop("Q", 13.0), 25, 25, scheduled = 20),
			call(stop("R", 23.0), 35, 35, scheduled = 30), call(stop("S", 33.0), 45, 45, scheduled = 40),
			call(stop("T", 43.0), 55, null, scheduled = 50)
		)
		val companion = started(7.0).send(CompanionEvent.TripRefreshed(1, delayed), 7.1)
		val leg = assertNotNull(companion.state.currentLeg)
		assertEquals(time(15), leg.start)
		assertEquals(time(10), leg.scheduledStart)
		assertEquals(listOf("P", "Q", "R", "S"), leg.stops.map { it.place.name })
		assertTrue(CompanionEffect.RescheduleReminders in companion.effects)
		assertEquals(CompanionPhase.WAITING, companion.state.phaseAt(minutes(14)))
	}

	@Test
	fun ignoresUselessRefreshes() {
		val companion = started(7.0)
		val state = companion.state
		val elsewhere = ride(call(stop("X", 99.0), null, 10), call(stop("Y", 199.0), 20, null))
		listOf(
			CompanionEvent.TripRefreshed(1, elsewhere), CompanionEvent.TripRefreshed(9, ride),
			CompanionEvent.TripRefreshed(0, ride), CompanionEvent.TripRefreshed(1, ride.copy(tripId = "other"))
		).forEach {
			companion.send(it, 7.1)
			assertEquals(state, companion.state)
			assertTrue(companion.effects.isEmpty())
		}
	}

	@Test
	fun sharesPositionsOnlyOnBoardAndWithConsent() {
		val consent = settings.copy(sharesPosition = true)
		fun uploads(position: GeoPoint, minute: Double, settings: CompanionSettings = consent): Boolean {
			val fine = ride.copy(shape = (3..33).map { point(it.toDouble()) })
			val companion = started(7.0, journey(walk, fine), settings).locate(position, minute)
			val upload = companion.find<CompanionEffect.UploadPosition>()
			assertEquals(upload != null, companion.state.isSharingPosition)
			return upload != null
		}
		assertTrue(uploads(point(8.0), 12.0))
		assertFalse(uploads(point(8.0), 12.0, settings), "without consent")
		assertFalse(uploads(point(8.0), 9.0), "before departure")
		assertFalse(uploads(point(3.5), 12.0), "at the stop")
		assertFalse(uploads(point(8.0, 2.0), 12.0), "off the route")
	}

	@Test
	fun limitsUploads() {
		val companion = started(11.0, settings = settings.copy(sharesPosition = true))
		assertEquals(CompanionEffect.UploadPosition("trip", point(8.0, 2.0)), companion.locate(point(8.0, 2.0), 12.0).find())
		assertNull(companion.locate(point(8.0), 12.2).find<CompanionEffect.UploadPosition>())
		assertTrue(companion.state.isSharingPosition)
		assertNotNull(companion.locate(point(8.0), 12.25).find<CompanionEffect.UploadPosition>())
		companion.send(CompanionEvent.SettingsChanged(settings), 12.3)
		assertFalse(companion.state.isSharingPosition)
		assertNull(companion.locate(point(8.0), 13.0).find<CompanionEffect.UploadPosition>())
	}

	@Test
	fun resumesFromSavedState() {
		val saved = started(11.0).state.toJson()
		val restored = assertNotNull(CompanionState.fromJson(saved))
		assertEquals(saved, restored.toJson())
		val update = CompanionReducer.reduce(restored, CompanionEvent.Resumed, minutes(26))
		assertEquals(2, update.state.stepIndex)
		assertTrue(CompanionEffect.StartLocationUpdates in update.effects)
		assertNull(CompanionState.fromJson("{}"))
		assertNull(CompanionState.fromJson("nonsense"))
	}

	@Test
	fun survivesAnEmptyJourney() {
		val empty = journey.copy(legs = emptyList())
		assertTrue(started(0.0, empty).state.isFinished)
		assertNull(CompanionPresenter.present(CompanionState.create(empty, settings), minutes(0)))
	}

	@Test
	fun presentsEveryPhase() {
		fun present(minute: Double) =
			assertNotNull(CompanionPresenter.present(started(minute).state, minutes(minute)))

		val walking = present(0.0)
		assertEquals("board_towards_at_stop_at", walking.title.key)
		assertEquals(TextArgument.Time(time(10)), walking.title.arguments[4])
		assertEquals("step_continue_onto", walking.text?.key)
		assertEquals(listOf(null, "9", null), walking.segments.map { it.line?.name })

		val waiting = present(7.0)
		assertEquals("board_towards", waiting.title.key)
		assertEquals(listOf<TextArgument>(TextArgument.Duration(180, false)), waiting.text?.arguments)
		assertEquals(time(10), waiting.countdownTo)

		val riding = present(18.0)
		assertEquals("alight_at_stop", riding.title.key)
		assertEquals(
			listOf(TextArgument.Text("Q"), TextArgument.Number(2.0, 0)), riding.text?.arguments
		)
		assertEquals(0.4, riding.progress, 1e-9)
		assertEquals("alight_at_next_stop", present(28.0).title.key)
		assertEquals("alight_at_this_stop", present(38.0).title.key)
		assertEquals("arrive_at_your_destination_at", present(42.0).title.key)
	}

	@Test
	fun plansReminders() {
		val state = started(0.0).state
		val reminders = CompanionPresenter.reminders(state, minutes(0))
		assertEquals(
			listOf("leg-1-board" to time(8), "leg-1-penultimate" to time(30), "leg-1-alight" to time(39)),
			reminders.map { it.id to it.time }
		)
		assertEquals(2, CompanionPresenter.reminders(state, minutes(9)).size)
		assertTrue(CompanionPresenter.reminders(state.copy(isFinished = true), minutes(0)).isEmpty())
	}
}
