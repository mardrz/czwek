// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.journey

import xyz.apiote.bimba.czwek.shared.model.GeoPoint
import xyz.apiote.bimba.czwek.shared.point
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PathTest {
	private val path = Path(listOf(point(0.0), point(1.0), point(1.0, 1.0)))

	@Test
	fun snapsBetweenPoints() {
		val snapped = path.snap(point(0.5, 0.2))
		assertEquals(0.5e-3, assertNotNull(snapped.position).longitude, 1e-9)
		assertEquals(0.0, snapped.position.latitude, 1e-9)
		assertFalse(snapped.isAtEnd)
	}

	@Test
	fun doesNotSnapFromFarAway() {
		assertEquals(SnappedPosition(null, false), path.snap(point(0.5, -0.5)))
	}

	@Test
	fun theEndMustBeClose() {
		assertEquals(SnappedPosition(null, false), path.snap(point(1.0, 5.0)))
		assertFalse(path.snap(point(1.0, 0.8)).isAtEnd)
		assertTrue(path.snap(point(1.0, 0.95)).isAtEnd)
		assertTrue(path.snap(point(1.0, 1.1)).isAtEnd)
	}

	@Test
	fun shortPathEndsInItsSecondHalf() {
		val short = Path(listOf(point(0.0), point(0.02)))
		assertFalse(short.snap(point(0.0)).isAtEnd)
		assertTrue(short.snap(point(0.02)).isAtEnd)
	}

	@Test
	fun handlesDegenerateShapes() {
		assertEquals(SnappedPosition(null, false), Path(emptyList()).snap(point(0.0)))
		assertNull(Path(emptyList()).project(point(0.0)))
		assertTrue(Path(listOf(point(0.0))).snap(point(0.1)).isAtEnd)
		assertTrue(Path(listOf(point(0.0), point(0.0))).snap(point(0.1)).isAtEnd)
	}

	@Test
	fun cutsASection() {
		val section: List<GeoPoint> = path.section(path.lengthMetres / 4, path.lengthMetres * 3 / 4)
		assertEquals(3, section.size)
		assertEquals(0.5e-3, section.first().longitude, 1e-9)
		assertEquals(0.5e-3, section.last().latitude, 1e-9)
	}
}
