// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.search

import io.github.aughtone.openlocationcode.OpenLocationCode
import xyz.apiote.bimba.czwek.shared.model.GeoPoint

/** What the user typed into the search field. */
sealed class SearchQuery {
	/** Nothing to search for. */
	data object Empty : SearchQuery()

	/** A point given by coordinates or a full plus code. */
	data class Position(val point: GeoPoint) : SearchQuery()

	/** A short plus code, which means something only near a known position. */
	data class ShortPlusCode(val code: String) : SearchQuery()

	/** A short plus code followed by the name of a town that it refers to. */
	data class PlusCodeInPlace(val code: String, val placeName: String) : SearchQuery()

	/** Anything else. */
	data class Name(val text: String) : SearchQuery()
}

/** Recognises coordinates and plus codes in text. */
object QueryParser {
	private val degrees = Regex("""([+-]?\d+(?:\.\d+)?)(?:\s*,\s*|\s+)([+-]?\d+(?:\.\d+)?)""")
	private const val ANGLE = """(\d+)°\s*(\d+)['′]\s*(\d+(?:\.\d+)?)["″]\s*"""
	private val degreesMinutesSeconds = Regex("""$ANGLE([NS])(?:\s*,\s*|\s+)$ANGLE([EW])""")
	private val spaces = Regex("""\s+""")

	fun parse(text: String): SearchQuery {
		val query = text.trim()
		if (query.isEmpty()) return SearchQuery.Empty
		return parsePlusCode(query) ?: parseDegrees(query) ?: parseDegreesMinutesSeconds(query)
		?: SearchQuery.Name(query)
	}

	/** The full code for [code] nearest to [reference], decoded; null when it is not a valid code. */
	fun resolve(code: String, reference: GeoPoint): GeoPoint? = try {
		centreOf(OpenLocationCode.recover(code, reference.latitude, reference.longitude))
	} catch (_: IllegalArgumentException) {
		null
	}

	/** The plus code of [point]. */
	fun plusCode(point: GeoPoint): String = OpenLocationCode.encode(point.latitude, point.longitude)

	private fun parsePlusCode(query: String): SearchQuery? {
		val words = query.split(spaces, 2)
		val code = words[0].trim(',').uppercase()
		if (!OpenLocationCode.isValidCode(code)) return null
		val rest = words.getOrNull(1)?.trim(',', ' ').orEmpty()
		return when {
			OpenLocationCode.isFullCode(code) -> SearchQuery.Position(centreOf(code))
			!OpenLocationCode.isShortCode(code) -> null
			rest.isEmpty() -> SearchQuery.ShortPlusCode(code)
			else -> SearchQuery.PlusCodeInPlace(code, rest)
		}
	}

	private fun centreOf(code: String): GeoPoint =
		OpenLocationCode.decode(code).let { GeoPoint(it.centerLatitude, it.centerLongitude) }

	private fun parseDegrees(query: String): SearchQuery? {
		val (latitude, longitude) = degrees.matchEntire(query)?.destructured ?: return null
		return position(latitude.toDouble(), longitude.toDouble())
	}

	private fun parseDegreesMinutesSeconds(query: String): SearchQuery? {
		val groups = degreesMinutesSeconds.matchEntire(query)?.groupValues ?: return null
		val latitude = angle(groups.subList(1, 4)) ?: return null
		val longitude = angle(groups.subList(5, 8)) ?: return null
		return position(
			if (groups[4] == "S") -latitude else latitude,
			if (groups[8] == "W") -longitude else longitude
		)
	}

	private fun angle(parts: List<String>): Double? {
		val (degrees, minutes, seconds) = parts.map { it.toDouble() }
		return if (minutes < 60 && seconds < 60) degrees + minutes / 60 + seconds / 3600 else null
	}

	private fun position(latitude: Double, longitude: Double): SearchQuery? =
		GeoPoint(latitude, longitude).takeIf { it.isValid }?.let { SearchQuery.Position(it) }
}
