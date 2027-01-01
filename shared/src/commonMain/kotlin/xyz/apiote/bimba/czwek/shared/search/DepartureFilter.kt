// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.search

import xyz.apiote.bimba.czwek.shared.model.Departure
import xyz.apiote.bimba.czwek.shared.model.LineInfo

/**
 * Limits a departure board to chosen lines and platforms. An empty list does not limit anything.
 * [platforms] are values of [Departure.platformKey].
 */
data class DepartureFilter(val lineNames: List<String>, val platforms: List<String>) {
	val isEmpty: Boolean
		get() = lineNames.isEmpty() && platforms.isEmpty()

	fun matches(departure: Departure): Boolean =
		(lineNames.isEmpty() || departure.line.shortName in lineNames) &&
				(platforms.isEmpty() || departure.platformKey in platforms)

	fun apply(departures: List<Departure>): List<Departure> = departures.filter(::matches)

	companion object {
		val NONE = DepartureFilter(emptyList(), emptyList())

		/** Lines to choose from, in natural order. */
		fun linesIn(departures: List<Departure>): List<LineInfo> =
			departures.map { it.line }.distinctBy { it.shortName }
				.sortedWith { a, b -> NaturalOrder.compare(a.shortName, b.shortName) }

		/** Platforms to choose from, in natural order. */
		fun platformsIn(departures: List<Departure>): List<String> =
			departures.map { it.platformKey }.distinct().sortedWith(NaturalOrder)
	}
}

/** Compares runs of digits by value, so that 9 < 10 < 10A < A1. */
internal object NaturalOrder : Comparator<String> {
	private val parts = Regex("""\d+|\D+""")

	override fun compare(a: String, b: String): Int {
		val left = parts.findAll(a).map { it.value }.toList()
		val right = parts.findAll(b).map { it.value }.toList()
		return left.zip(right).firstNotNullOfOrNull { (x, y) -> compareParts(x, y).takeIf { it != 0 } }
			?: compareValuesBy(left, right) { it.size }.takeIf { it != 0 }
			?: a.compareTo(b)
	}

	private fun compareParts(a: String, b: String): Int {
		val areNumbers = Pair(a[0].isDigit(), b[0].isDigit())
		return when (areNumbers) {
			Pair(true, true) -> {
				val x = a.trimStart('0')
				val y = b.trimStart('0')
				compareValuesBy(x, y, { it.length }, { it })
			}

			Pair(true, false) -> -1
			Pair(false, true) -> 1
			else -> a.compareTo(b)
		}
	}
}
