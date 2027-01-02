// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.search

import xyz.apiote.bimba.czwek.shared.departure
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DepartureFilterTest {
	private val departures = listOf(
		departure("10", 1, "2"), departure("9", 2, "10"), departure("1A", 3, "1"), departure("9", 4)
	)

	@Test
	fun filters() {
		fun minutes(filter: DepartureFilter) = filter.apply(departures).map { it.id }
		assertEquals(4, minutes(DepartureFilter.NONE).size)
		assertEquals(listOf("9@2", "9@4"), minutes(DepartureFilter(listOf("9"), emptyList())))
		assertEquals(listOf("9@2"), minutes(DepartureFilter(listOf("9"), listOf("10"))))
		assertEquals(listOf("10@1", "1A@3"), minutes(DepartureFilter(emptyList(), listOf("1", "2"))))
		val stopId = departures.last().call.place.id
		assertEquals(listOf("9@4"), minutes(DepartureFilter(emptyList(), listOf(stopId))))
		assertTrue(DepartureFilter.NONE.isEmpty)
	}

	@Test
	fun listsChoicesInNaturalOrder() {
		assertEquals(listOf("1A", "9", "10"), DepartureFilter.linesIn(departures).map { it.shortName })
		val stopId = departures.last().call.place.id
		assertEquals(listOf("1", "2", "10", stopId), DepartureFilter.platformsIn(departures))
	}

	@Test
	fun naturalOrderIsConsistent() {
		val sorted = listOf("", "1", "1A", "01B", "2", "9", "10", "10A", "A1", "A2", "A10", "B")
		for (a in sorted.indices) for (b in sorted.indices) {
			assertEquals(a.compareTo(b), NaturalOrder.compare(sorted[a], sorted[b]).coerceIn(-1, 1), "$a $b")
		}
	}
}
