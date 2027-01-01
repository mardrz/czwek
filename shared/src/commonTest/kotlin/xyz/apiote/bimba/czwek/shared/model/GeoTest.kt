// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GeoTest {
	private val poznan = GeoPoint(52.4083, 16.9335)

	@Test
	fun measuresDistance() {
		assertEquals(278_500.0, poznan.distanceTo(GeoPoint(52.2298, 21.0118)), 1_000.0)
		assertEquals(0.0, poznan.distanceTo(poznan))
	}

	@Test
	fun measuresDistanceAcrossThe180thMeridian() {
		assertEquals(222.4, GeoPoint(0.0, 179.999).distanceTo(GeoPoint(0.0, -179.999)), 0.1)
	}

	@Test
	fun validatesCoordinates() {
		assertTrue(GeoPoint(-90.0, 180.0).isValid)
		assertFalse(GeoPoint(90.1, 0.0).isValid)
		assertFalse(GeoPoint(Double.NaN, 0.0).isValid)
	}

	@Test
	fun areaContainsTheWholeCircle() {
		val area = GeoArea.around(poznan, 500.0)
		assertEquals(500.0, poznan.distanceTo(GeoPoint(area.north, poznan.longitude)), 2.0)
		assertEquals(500.0, poznan.distanceTo(GeoPoint(poznan.latitude, area.east)), 2.0)
		assertTrue(area.south < poznan.latitude && area.west < poznan.longitude)
	}

	@Test
	fun areaCrossesThe180thMeridian() {
		val area = GeoArea.around(GeoPoint(0.0, 179.999), 500.0)
		assertTrue(area.west > 0 && area.east < 0)
	}

	@Test
	fun limitingKeepsTheCentreInEveryHemisphere() {
		val limited = GeoArea(-34.0, -60.0, -32.0, -56.0).limitedTo(20_000.0)
		assertEquals(-33.0, (limited.south + limited.north) / 2, 1e-9)
		assertEquals(-58.0, (limited.west + limited.east) / 2, 1e-9)
		assertEquals(20_000.0 / 111_320, limited.north - limited.south, 1e-9)
		assertEquals(2 * (limited.north - limited.south), limited.east - limited.west, 1e-9)
	}

	@Test
	fun limitingLeavesSmallAreasAlone() {
		val area = GeoArea.around(poznan, 500.0)
		assertEquals(area, area.limitedTo(20_000.0))
	}
}
