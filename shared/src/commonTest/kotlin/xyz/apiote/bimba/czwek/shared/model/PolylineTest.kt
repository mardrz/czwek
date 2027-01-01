// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PolylineTest {
	@Test
	fun decodesTheExampleFromTheSpecification() {
		assertEquals(
			listOf(GeoPoint(38.5, -120.2), GeoPoint(40.7, -120.95), GeoPoint(43.252, -126.453)),
			Polyline.decode("_p~iF~ps|U_ulLnnqC_mqNvxq`@", 5)
		)
	}

	@Test
	fun decodesSeoulWithPrecision7() {
		val point = Polyline.decode("wbwokUyyk|tjA", 7).single()
		assertEquals(37, point.latitude.toInt())
		assertEquals(126, point.longitude.toInt())
	}

	@Test
	fun decodesBrusselsWithPrecision6() {
		val point = Polyline.decode("qqj_`Bsr_iG", 6).single()
		assertEquals(50, point.latitude.toInt())
		assertEquals(4, point.longitude.toInt())
	}

	@Test
	fun toleratesDamagedInput() {
		assertTrue(Polyline.decode("", 6).isEmpty())
		assertEquals(1, Polyline.decode("_p~iF~ps|U_ulL", 5).size)
		assertEquals(1, Polyline.decode("_p~iF~ps|U_ulLnnq", 5).size)
		assertEquals(1, Polyline.decode("_p~iF~ps|U\n\n", 5).size)
		assertTrue(Polyline.decode("~".repeat(100), 5).isEmpty())
	}
}
