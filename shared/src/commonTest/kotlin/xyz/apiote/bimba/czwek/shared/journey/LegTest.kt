// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.journey

import xyz.apiote.bimba.czwek.shared.call
import xyz.apiote.bimba.czwek.shared.journey
import xyz.apiote.bimba.czwek.shared.minutes
import xyz.apiote.bimba.czwek.shared.point
import xyz.apiote.bimba.czwek.shared.ride
import xyz.apiote.bimba.czwek.shared.stop
import xyz.apiote.bimba.czwek.shared.time
import xyz.apiote.bimba.czwek.shared.walk
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LegTest {
	private val trip = ride(
		call(stop("A", 0.0), null, 0),
		call(stop("B", 10.0), 10, 12),
		call(stop("C", 20.0), 20, 20),
		call(stop("D", 30.0), 30, null)
	)

	@Test
	fun knowsItsStops() {
		assertEquals(listOf("A", "B", "C", "D"), trip.stops.map { it.place.name })
		assertTrue(trip.isLastStop(3))
		assertTrue(trip.isPenultimateStop(2))
		assertFalse(trip.isLastStop(2))
		assertNull(trip.stopAt(4))
		assertNull(trip.stopAt(-1))
	}

	@Test
	fun currentStopChangesHalfWay() {
		val expected = mapOf(-5.0 to 0, 0.0 to 0, 5.0 to 0, 5.1 to 1, 15.9 to 1, 16.1 to 2, 29.9 to 3)
		expected.forEach { (minute, stop) ->
			assertEquals(stop, trip.currentStopIndexAt(minutes(minute)), "at $minute")
		}
	}

	@Test
	fun currentStopStaysWhileTheVehicleWaits() {
		assertEquals(1, trip.currentStopIndexAt(minutes(10)))
		assertEquals(1, trip.currentStopIndexAt(minutes(11)))
		assertEquals(1, trip.currentStopIndexAt(minutes(12)))
	}

	@Test
	fun thereIsNoCurrentStopAfterTheEnd() {
		assertNull(trip.currentStopIndexAt(minutes(30)))
	}

	@Test
	fun trimsToTheUsersSection() {
		val section = ride(call(stop("B", 10.0), 10, 12), call(stop("D", 30.0), 30, null))
		val trimmed = assertNotNull(trip.trimmedTo(section))
		assertEquals(listOf("B", "C", "D"), trimmed.stops.map { it.place.name })
		assertEquals(time(12), trimmed.start)
		assertEquals(time(30), trimmed.end)
		assertEquals(18 * 60L, trimmed.durationSeconds)
		assertEquals(3, trimmed.shape.size)
		assertEquals(0.0, trimmed.shape.first().distanceTo(point(10.0)), 0.01)
		assertTrue(trimmed.intermediateStops.all { it.isRealtime })
	}

	@Test
	fun trimmingAcceptsAChangedPlatform() {
		val section = ride(
			call(stop("B", 10.0, id = "test_B_platform_1"), 10, 12), call(stop("D", 30.0), 30, null)
		)
		assertEquals("test_B", trip.trimmedTo(section)?.origin?.place?.stopId)
	}

	@Test
	fun trimmingFailsWithoutTheStop() {
		assertNull(trip.trimmedTo(ride(call(stop("X", 90.0), null, 12), call(stop("D", 30.0), 30, null))))
		assertNull(trip.trimmedTo(ride(call(stop("D", 30.0), null, 30), call(stop("A", 0.0), 40, null))))
	}

	@Test
	fun trimmingFindsTheRightVisitOfARepeatedStop() {
		val circle = ride(
			call(stop("A"), null, 0), call(stop("B", 5.0), 5, 5), call(stop("A"), 10, 10),
			call(stop("C", 9.0), 15, null)
		)
		val section = ride(call(stop("A"), null, 10), call(stop("C", 9.0), 15, null))
		assertEquals(listOf("A", "C"), circle.trimmedTo(section)?.stops?.map { it.place.name })
	}

	@Test
	fun estimatesTheVehiclePosition() {
		fun x(minute: Double) = assertNotNull(trip.vehiclePositionAt(minutes(minute))).longitude * 1000
		assertEquals(0.0, x(-5.0), 1e-6)
		assertEquals(5.0, x(5.0), 1e-6)
		assertEquals(10.0, x(11.0), 1e-6)
		assertEquals(15.0, x(16.0), 1e-6)
		assertEquals(30.0, x(99.0), 1e-6)
		assertNull(trip.copy(shape = emptyList()).vehiclePositionAt(minutes(5)))
	}

	@Test
	fun selectsTheLegInProgress() {
		val journey = journey(walk(0, 5), trip.copy(start = time(10), end = time(20)), walk(20, 25))
		val expected = mapOf(-1 to 0, 4 to 0, 5 to 1, 7 to 1, 15 to 1, 20 to 2, 99 to 2)
		expected.forEach { (minute, leg) -> assertEquals(leg, journey.legIndexAt(minutes(minute)), "at $minute") }
	}

	@Test
	fun replacingALegMovesTheEndOfTheJourney() {
		val journey = journey(walk(0, 5), trip)
		assertEquals(time(40), journey.withLeg(1, trip.copy(end = time(40))).end)
		assertEquals(journey, journey.withLeg(2, trip))
	}
}
