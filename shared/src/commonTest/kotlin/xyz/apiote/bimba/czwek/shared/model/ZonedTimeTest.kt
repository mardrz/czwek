// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ZonedTimeTest {
	private fun local(day: Int, hour: Int, minute: Int, zone: String = "Europe/Warsaw") =
		assertNotNull(ZonedTime.fromLocal(2027, 1, day, hour, minute, zone))

	@Test
	fun convertsLocalTime() {
		val time = local(4, 9, 5)
		assertEquals(1_799_049_900_000, time.epochMilliseconds)
		assertEquals(1_799_049_900.0, time.epochSeconds)
		assertEquals(
			listOf(2027, 1, 4, 9, 5, 0),
			listOf(time.year, time.month, time.dayOfMonth, time.hour, time.minute, time.second)
		)
	}

	@Test
	fun rejectsImpossibleDates() {
		assertNull(ZonedTime.fromLocal(2027, 2, 29, 9, 0, "Europe/Warsaw"))
		assertNull(ZonedTime.fromLocal(2027, 2, 1, 24, 0, "Europe/Warsaw"))
	}

	@Test
	fun countsLocalDaysInsteadOfUtcDays() {
		assertEquals(1, local(5, 0, 10).daysSince(local(4, 23, 50)))
		assertEquals(0, local(4, 1, 30).daysSince(local(4, 0, 30)))
		assertEquals(-1, local(4, 23, 50).daysSince(local(5, 0, 10)))
	}

	@Test
	fun sameDayNeedsTheSameYear() {
		val other = assertNotNull(ZonedTime.fromLocal(2026, 1, 4, 12, 0, "Europe/Warsaw"))
		assertFalse(local(4, 12, 0).isSameDayAs(other))
		assertTrue(local(4, 12, 0).isSameDayAs(local(4, 23, 0)))
	}

	@Test
	fun keepsTheClockInAnotherZone() {
		val picked = local(4, 9, 0, "America/New_York")
		assertEquals(local(4, 9, 0), picked.withSameClockIn("Europe/Warsaw"))
		assertEquals(15, picked.inZone("Europe/Warsaw").hour)
	}

	@Test
	fun survivesAnUnknownZone() {
		assertEquals(8, ZonedTime(1_799_049_600_000, "Mars/Olympus").hour)
	}

	@Test
	fun acceptsHoursSkippedByAClockChange() {
		assertNotNull(ZonedTime.fromLocal(2027, 3, 28, 2, 30, "Europe/Warsaw"))
	}
}
