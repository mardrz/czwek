// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.line

import xyz.apiote.bimba.czwek.shared.journey.Leg
import xyz.apiote.bimba.czwek.shared.model.GeoPoint
import xyz.apiote.bimba.czwek.shared.model.LineInfo
import xyz.apiote.bimba.czwek.shared.model.Place

/** One sequence of stops that vehicles of a line follow. */
internal class LinePattern(val stops: List<Place>, val shape: List<List<GeoPoint>>)

private class DirectionGroup(
	val patterns: MutableList<LinePattern>, val hops: MutableSet<Pair<String, String>>
) {
	/** Positive when most of the common [hops] run the same way as in this group. */
	fun affinity(hops: Set<Pair<String, String>>): Int =
		hops.count { it in this.hops } - hops.count { Pair(it.second, it.first) in this.hops }
}

/** A line with one graph per direction, the longest first. */
data class TransitLine(val line: LineInfo, val directions: List<LineDirection>) {
	companion object {
		/** A line known only from one trip. Needs no extra request but shows a single variant. */
		fun fromTrip(trip: Leg): TransitLine? =
			trip.line?.let { of(it, listOf(LinePattern(trip.stops.map { stop -> stop.place }, listOf(trip.shape)))) }

		/** Merges [patterns] into graphs; null when none has at least two stops. */
		internal fun of(line: LineInfo, patterns: List<LinePattern>): TransitLine? {
			val directions = groupByDirection(
				patterns.filter { it.stops.size > 1 }
					.distinctBy { pattern -> pattern.stops.map { it.id } }
					.sortedByDescending { it.stops.size }
			).map { group ->
				LineDirection(
					originName = group.first().stops.first().name,
					destinationName = group.first().stops.last().name,
					graph = LineGraph.of(group.map { it.stops }),
					shapes = group.flatMap { it.shape }.filter { it.isNotEmpty() }.distinct()
				)
			}
			return if (directions.isEmpty()) null else TransitLine(line, directions)
		}

		/**
		 * MOTIS does not tell the direction, so patterns belong together when they run between the same
		 * stops in the same order more often than in the opposite one. Names are compared, because the
		 * two sides of a street are different stops.
		 */
		private fun groupByDirection(patterns: List<LinePattern>): List<List<LinePattern>> {
			val groups = mutableListOf<DirectionGroup>()
			patterns.forEach { pattern ->
				val hops = pattern.stops.map { it.name }.zipWithNext().filter { it.first != it.second }.toSet()
				val best = groups.maxByOrNull { it.affinity(hops) }
				if (best != null && best.affinity(hops) > 0) {
					best.patterns.add(pattern)
					best.hops.addAll(hops)
				} else {
					groups.add(DirectionGroup(mutableListOf(pattern), hops.toMutableSet()))
				}
			}
			return groups.map { it.patterns }
		}
	}
}

/**
 * One direction of a line. The names are the ends of its longest variant.
 * [shapes] are pieces of the route for drawing on a map, in no particular order.
 */
data class LineDirection(
	val originName: String,
	val destinationName: String,
	val graph: LineGraph,
	val shapes: List<List<GeoPoint>>
)

/**
 * A stop in a [LineGraph].
 *
 * @property next indices of the following stops in [LineGraph.nodes]
 * @property layer row in a layered drawing; every stop is below all stops that lead to it, except
 * where the line runs in a circle
 */
data class LineGraphNode(val place: Place, val next: List<Int>, val layer: Int)

/** Stops of a line joined where vehicles go from one to another. */
data class LineGraph(val nodes: List<LineGraphNode>) {
	val layerCount: Int
		get() = (nodes.maxOfOrNull { it.layer } ?: -1) + 1

	internal companion object {
		fun of(patterns: List<List<Place>>): LineGraph {
			val places = patterns.flatten().distinctBy { it.id }
			val indices = places.withIndex().associate { (i, place) -> place.id to i }
			val next = List(places.size) { linkedSetOf<Int>() }
			patterns.forEach { stops ->
				stops.map { indices.getValue(it.id) }.zipWithNext()
					.forEach { (a, b) -> if (a != b) next[a].add(b) }
			}
			val layers = layers(next)
			return LineGraph(places.mapIndexed { i, place ->
				LineGraphNode(place, next[i].toList(), layers[i])
			})
		}

		/** Longest distance from a first stop, ignoring the edges that close circles. */
		private fun layers(next: List<Set<Int>>): List<Int> {
			val forward = withoutCircles(next)
			val layers = MutableList(next.size) { 0 }
			forward.order.forEach { node ->
				forward.edges[node].forEach { layers[it] = maxOf(layers[it], layers[node] + 1) }
			}
			return layers
		}

		private class Acyclic(val order: List<Int>, val edges: List<List<Int>>)

		/** Depth-first search; an edge to a node that is still open closes a circle. */
		private fun withoutCircles(next: List<Set<Int>>): Acyclic {
			val isOpen = BooleanArray(next.size)
			val isSeen = BooleanArray(next.size)
			val edges = List(next.size) { mutableListOf<Int>() }
			val finished = mutableListOf<Int>()

			fun visit(node: Int) {
				isSeen[node] = true
				isOpen[node] = true
				next[node].forEach {
					if (!isOpen[it]) edges[node].add(it)
					if (!isSeen[it]) visit(it)
				}
				isOpen[node] = false
				finished.add(node)
			}

			val targets = next.flatten().toSet()
			val (inner, first) = next.indices.partition { it in targets }
			(first + inner).forEach { if (!isSeen[it]) visit(it) }
			return Acyclic(finished.reversed(), edges)
		}
	}
}
