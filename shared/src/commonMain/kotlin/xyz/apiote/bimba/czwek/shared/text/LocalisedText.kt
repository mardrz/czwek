// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.text

import xyz.apiote.bimba.czwek.shared.model.ZonedTime

/**
 * A text for the user, to be looked up by [key] and filled with [arguments].
 *
 * Keys are the names of the Android string resources and arguments keep their positions there.
 * [quantity] selects the plural form and is null for texts that have only one.
 */
data class LocalisedText(
	val key: String,
	val arguments: List<TextArgument>,
	val quantity: Int?
) {
	companion object {
		internal fun of(key: String, vararg arguments: TextArgument) =
			LocalisedText(key, arguments.toList(), null)

		internal fun plural(key: String, quantity: Int, argument: TextArgument) =
			LocalisedText(key, listOf(argument), quantity)
	}
}

/** A value to format for the user's locale and unit system before putting it in a text. */
sealed class TextArgument {
	/** Text to use as it is: a name from the timetable or digits that are already formatted. */
	data class Text(val value: String) : TextArgument()

	/** A number to format with at most [maximumFractionDigits], with the locale's separators. */
	data class Number(val value: Double, val maximumFractionDigits: Int) : TextArgument()

	/** A number to spell out as an ordinal, such as "third"; digits are a fine fallback. */
	data class Ordinal(val value: Int) : TextArgument()

	/** A number to spell out with [xyz.apiote.bimba.czwek.shared.units.Dozenal.spell]. */
	data class SpokenDozenal(val value: Int) : TextArgument()

	/** A clock time to show in its own zone. */
	data class Time(val value: ZonedTime) : TextArgument()

	/** A distance to express with the selected unit system. */
	data class Distance(val metres: Double) : TextArgument()

	/** A time span to express with the selected unit system, as "in 5 min" when [isRelative]. */
	data class Duration(val seconds: Long, val isRelative: Boolean) : TextArgument()

	/** Another text, to resolve first. */
	data class Nested(val text: LocalisedText) : TextArgument()
}
