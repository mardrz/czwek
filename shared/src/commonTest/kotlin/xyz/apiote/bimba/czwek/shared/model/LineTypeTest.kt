// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.model

import xyz.apiote.bimba.czwek.shared.api.transitous.model.Mode
import kotlin.test.Test
import kotlin.test.assertEquals

class LineTypeTest {
	@Test
	fun routeTypeWinsOverMode() {
		val expected = mapOf(
			0 to LineType.TRAM, 12 to LineType.MONORAIL, 100 to LineType.TRAIN,
			117 to LineType.TRAIN_ADDITIONAL, 209 to LineType.COACH_ALL, 405 to LineType.URBAN_MONORAIL,
			705 to LineType.BUS_NIGHT, 716 to LineType.BUS_ALL, 906 to LineType.TRAM_ALL,
			1307 to LineType.TELECABIN_ALL, 1507 to LineType.TAXI_ALL, 1702 to LineType.HORSE_CARRIAGE
		)
		expected.forEach { (routeType, type) -> assertEquals(type, LineType.of(Mode.BUS, routeType)) }
	}

	@Test
	fun modeDecidesWithoutAKnownRouteType() {
		assertEquals(LineType.TRAM, LineType.of(Mode.TRAM, null))
		assertEquals(LineType.BUS, LineType.of(Mode.BUS, 9999))
		assertEquals(LineType.TRAIN_SLEEPER, LineType.of(Mode.NIGHT_RAIL, null))
		assertEquals(LineType.MISC, LineType.of(Mode.OTHER, null))
	}
}
