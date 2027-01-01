// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.line

import xyz.apiote.bimba.czwek.shared.call
import xyz.apiote.bimba.czwek.shared.point
import xyz.apiote.bimba.czwek.shared.ride
import xyz.apiote.bimba.czwek.shared.stop
import xyz.apiote.bimba.czwek.shared.testLine
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class TransitLineTest {
	/** Stops named with the letters of [names], on the [side] of the street. */
	private fun pattern(names: String, side: String = "") =
		LinePattern(names.map { stop("$it", id = "$it$side") }, emptyList())

	private fun line(vararg patterns: LinePattern) =
		assertNotNull(TransitLine.of(testLine, patterns.toList()))

	private fun LineGraph.edges() =
		nodes.flatMap { node -> node.next.map { node.place.name + nodes[it].place.name } }.toSet()

	private fun LineGraph.layers() = nodes.associate { it.place.name to it.layer }

	@Test
	fun joinsVariantsIntoABranchingGraph() {
		val graph = line(pattern("ABCDE"), pattern("ABXYDE"), pattern("BC")).directions.single().graph
		assertEquals(setOf("AB", "BC", "CD", "DE", "BX", "XY", "YD"), graph.edges())
		assertEquals(
			mapOf("A" to 0, "B" to 1, "C" to 2, "X" to 2, "Y" to 3, "D" to 4, "E" to 5), graph.layers()
		)
		assertEquals(6, graph.layerCount)
	}

	@Test
	fun separatesDirections() {
		val directions = line(
			pattern("CDE"), pattern("EDCBA", "'"), pattern("ABCDE"), pattern("DCB", "'")
		).directions
		assertEquals(listOf("E" to "A", "A" to "E"), directions.map { it.originName to it.destinationName })
		assertEquals(listOf(5, 5), directions.map { it.graph.nodes.size })
	}

	@Test
	fun handlesCircles() {
		val graph = line(pattern("ABCA")).directions.single().graph
		assertEquals(setOf("AB", "BC", "CA"), graph.edges())
		assertEquals(mapOf("A" to 0, "B" to 1, "C" to 2), graph.layers())
	}

	@Test
	fun ignoresRepeatedAndTrivialVariants() {
		val directions = line(pattern("AB"), pattern("AB"), pattern("C")).directions
		assertEquals(2, directions.single().graph.nodes.size)
		assertNull(TransitLine.of(testLine, listOf(pattern("A"))))
		assertNull(TransitLine.of(testLine, emptyList()))
	}

	@Test
	fun collectsShapes() {
		val shape = listOf(point(0.0), point(1.0))
		val stops = pattern("AB").stops
		val line = line(
			LinePattern(stops, listOf(shape, emptyList())), LinePattern(stops + stop("C"), listOf(shape))
		)
		assertEquals(listOf(shape), line.directions.single().shapes)
	}

	@Test
	fun showsASingleTrip() {
		val trip = ride(call(stop("A"), null, 0), call(stop("B", 1.0), 5, null))
		assertEquals(setOf("AB"), TransitLine.fromTrip(trip)?.directions?.single()?.graph?.edges())
	}
}
