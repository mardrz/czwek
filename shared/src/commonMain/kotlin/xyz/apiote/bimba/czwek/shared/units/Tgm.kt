// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.units

import xyz.apiote.bimba.czwek.shared.text.LocalisedText
import xyz.apiote.bimba.czwek.shared.text.TextArgument
import kotlin.math.abs
import kotlin.math.pow

private const val METRES_IN_GRAFUT = .295682912
private const val METRES_PER_SECOND_IN_VLOS = 1.703133986928105
private const val TRINA = "³"

/** A quedratim, 12⁴ tims, is exactly an hour. */
private const val TIMS_IN_QUEDRATIM = 20736

/** A trinatim, 12³ tims, is five minutes. */
private const val TIMS_IN_TRINATIM = 1728

/**
 * Tim, Grafut, Maz: a dozenal system of units, with numbers in [base] 10 or 12.
 * As on Android, written times use dozenal digits in both bases.
 */
data class Tgm(val base: Int) : UnitSystem() {
	private val trina = base.toDouble().pow(3)

	override fun distance(metres: Double, usesPlainDigits: Boolean): LocalisedText {
		val grafuts = metres / METRES_IN_GRAFUT
		val (value, prefix) = if (grafuts > trina) Pair(grafuts / trina, TRINA) else Pair(grafuts, "")
		return LocalisedText.of(
			"distance_in_gf", written(value, 2, usesPlainDigits), TextArgument.Text(prefix)
		)
	}

	override fun spokenDistance(metres: Double): LocalisedText {
		val grafuts = metres / METRES_IN_GRAFUT
		return if (base == 12 && grafuts > trina) {
			spoken("distance_in_3gf_12_cd", (grafuts / trina).toLong())
		} else {
			spoken("distance_in_gf_cd", grafuts.toLong())
		}
	}

	override fun speed(metresPerSecond: Double, usesPlainDigits: Boolean) = LocalisedText.of(
		"speed_in_vl", written(metresPerSecond / METRES_PER_SECOND_IN_VLOS, 3, usesPlainDigits)
	)

	override fun spokenSpeed(metresPerSecond: Double) =
		spoken("speed_in_vl_cd", (metresPerSecond / METRES_PER_SECOND_IN_VLOS).toLong())

	override fun duration(seconds: Long, isRelative: Boolean, usesPlainDigits: Boolean): LocalisedText {
		val tims = abs(tims(seconds))
		val quedratims = tims / TIMS_IN_QUEDRATIM
		val trinatims = tims % TIMS_IN_QUEDRATIM / TIMS_IN_TRINATIM.toDouble()
		val digits = listOfNotNull(
			quedratims.takeIf { it > 0 }?.let { Dozenal.format(it.toDouble(), 0, usesPlainDigits) },
			Dozenal.format(trinatims, 2, usesPlainDigits)
		).joinToString(" ")
		val key = when {
			!isRelative -> "time_in_tm_duration"
			seconds < 0 -> "time_in_tm_past"
			else -> "time_in_tm"
		}
		return LocalisedText.of(key, TextArgument.Text(digits), TextArgument.Text(TRINA))
	}

	override fun spokenDuration(seconds: Long, isRelative: Boolean): LocalisedText {
		val tims = abs(tims(seconds))
		val suffix = when {
			!isRelative -> ""
			seconds < 0 -> "_past"
			else -> "_future"
		}
		return when {
			base != 12 -> spoken("time_in_10tm${suffix}_cd", tims)
			tims >= TIMS_IN_QUEDRATIM -> spoken("time_in_qtm${suffix}_cd", tims / TIMS_IN_QUEDRATIM)
			else -> spoken("time_in_dtm${suffix}_cd", tims / TIMS_IN_TRINATIM)
		}
	}

	private fun tims(seconds: Long): Long = seconds * 144 / 25

	private fun written(value: Double, fractionDigits: Int, usesPlainDigits: Boolean) = if (base == 10) {
		TextArgument.Number(value, fractionDigits)
	} else {
		TextArgument.Text(Dozenal.format(value, fractionDigits, usesPlainDigits))
	}

	private fun spoken(key: String, value: Long): LocalisedText {
		val quantity = value.toInt()
		return LocalisedText.plural(
			key, quantity,
			if (base == 10) TextArgument.Number(value.toDouble(), 0) else TextArgument.SpokenDozenal(quantity)
		)
	}
}

/** Numbers in base 12. */
object Dozenal {
	/**
	 * [value] with digits `↊` and `↋`, or X and E when [usesPlainDigits], cut to
	 * [maximumFractionDigits] after the `·` mark.
	 */
	fun format(value: Double, maximumFractionDigits: Int, usesPlainDigits: Boolean): String {
		val whole = abs(value).toLong()
		var rest = abs(value) - whole
		val fraction = StringBuilder()
		while (rest > 0 && fraction.length < maximumFractionDigits) {
			rest *= 12
			fraction.append(rest.toInt().toString(12))
			rest -= rest.toInt()
		}
		val digits = whole.toString(12) + if (fraction.isEmpty()) "" else "·$fraction"
		val (ten, eleven) = if (usesPlainDigits) Pair('X', 'E') else Pair('↊', '↋')
		return (if (value < 0) "-" else "") + digits.replace('a', ten).replace('b', eleven)
	}

	/**
	 * [value] in words, such as "two zen three". [digits] are the twelve names from zero and
	 * [multipliers] the names of powers of twelve, starting with an empty one for units.
	 * Words missing from the lists are left out.
	 */
	fun spell(value: Int, digits: List<String>, multipliers: List<String>): String {
		if (value == 0) return digits.firstOrNull().orEmpty()
		return generateSequence(abs(value)) { it / 12 }.takeWhile { it > 0 }
			.mapIndexedNotNull { power, rest ->
				(rest % 12).takeIf { it != 0 }?.let {
					"${digits.getOrNull(it).orEmpty()} ${multipliers.getOrNull(power).orEmpty()}".trim()
				}
			}.toList().reversed().joinToString(" ")
	}
}
