// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.units

import xyz.apiote.bimba.czwek.shared.text.LocalisedText
import xyz.apiote.bimba.czwek.shared.text.TextArgument
import kotlin.math.abs
import kotlin.math.max

private const val METRES_IN_MILE = 1609.344
private const val METRES_PER_SECOND_IN_MPH = 0.44704

/** What the device's region uses, for resolving the "system default" setting. */
enum class RegionalMeasurement { METRIC, UNITED_KINGDOM, UNITED_STATES }

/**
 * Expresses SI values in the units chosen by the user.
 *
 * Every function returns a text to localise. The `spoken` variants are meant for speech and
 * accessibility labels. [usesPlainDigits] replaces the special dozenal digits with X and E, for
 * places that cannot use the app's own font.
 */
sealed class UnitSystem {
	abstract fun distance(metres: Double, usesPlainDigits: Boolean): LocalisedText

	abstract fun spokenDistance(metres: Double): LocalisedText

	abstract fun speed(metresPerSecond: Double, usesPlainDigits: Boolean): LocalisedText

	abstract fun spokenSpeed(metresPerSecond: Double): LocalisedText

	/** A time span, or the time until an event when [isRelative]; then negative means the past. */
	abstract fun duration(seconds: Long, isRelative: Boolean, usesPlainDigits: Boolean): LocalisedText

	abstract fun spokenDuration(seconds: Long, isRelative: Boolean): LocalisedText

	companion object {
		/** The system for a stored setting; unknown values follow [region]. */
		fun forSetting(setting: String, region: RegionalMeasurement): UnitSystem = when (setting) {
			"metric" -> Metric
			"imperial" -> Imperial
			"customary" -> UsCustomary
			"tgm10" -> Tgm(10)
			"tgm12" -> Tgm(12)
			else -> when (region) {
				RegionalMeasurement.METRIC -> Metric
				RegionalMeasurement.UNITED_KINGDOM -> Imperial
				RegionalMeasurement.UNITED_STATES -> UsCustomary
			}
		}
	}
}

/** Systems with decimal numbers, and hours and minutes. */
sealed class ConventionalUnits : UnitSystem() {
	override fun duration(seconds: Long, isRelative: Boolean, usesPlainDigits: Boolean): LocalisedText {
		val (hours, minutes) = split(seconds, isRelative)
		val suffix = relation(seconds, isRelative)
		if (isRelative && seconds in 0..<60) return LocalisedText.of("time_in_min_future_less_than_one")
		return if (hours == 0L) {
			LocalisedText.of("time_in_min$suffix", whole(minutes))
		} else {
			LocalisedText.of("time_in_h_min$suffix", whole(hours), whole(minutes))
		}
	}

	override fun spokenDuration(seconds: Long, isRelative: Boolean): LocalisedText {
		val (hours, minutes) = split(seconds, isRelative)
		val suffix = relation(seconds, isRelative)
		if (isRelative && seconds in 0..<60) return LocalisedText.of("time_in_min_future_less_than_one_cd")
		if (hours == 0L) {
			return counted(if (isRelative) "time_in_min${suffix}_cd" else "time_in_minutes", minutes)
		}
		return LocalisedText.of(
			"time_in_h_min${suffix}_cd",
			TextArgument.Nested(counted("time_in_hours", hours)),
			TextArgument.Nested(counted("time_in_minutes", minutes))
		)
	}

	/** Hours and minutes. Anything in the past is at least a minute ago. */
	private fun split(seconds: Long, isRelative: Boolean): Pair<Long, Long> {
		val minutes = (abs(seconds) / 60).let { if (isRelative && seconds < 0) max(1, it) else it }
		return Pair(minutes / 60, minutes % 60)
	}

	private fun relation(seconds: Long, isRelative: Boolean) = when {
		!isRelative -> ""
		seconds < 0 -> "_past"
		else -> "_future"
	}

	protected fun whole(value: Long) = TextArgument.Number(value.toDouble(), 0)

	protected fun fraction(value: Double) = TextArgument.Number(value, 2)

	protected fun counted(key: String, value: Long) =
		LocalisedText.plural(key, value.toInt(), whole(value))

	/** "1 km and 200 m", or only the larger unit when the rest is nothing. */
	protected fun twoUnits(
		largeKey: String, smallKey: String, value: Double, smallInLarge: Int
	): LocalisedText {
		val large = value.toLong()
		val small = ((value - large) * smallInLarge).toLong()
		val largeText = counted(largeKey, large)
		if (small == 0L) return largeText
		return LocalisedText.of(
			"distance_in_two_units_cd",
			TextArgument.Nested(largeText),
			TextArgument.Nested(counted(smallKey, small))
		)
	}
}

/** Kilometres, metres and km/h. */
data object Metric : ConventionalUnits() {
	override fun distance(metres: Double, usesPlainDigits: Boolean) = if (metres < 1000) {
		LocalisedText.of("distance_in_m", whole(metres.toLong()))
	} else {
		LocalisedText.of("distance_in_km", fraction(metres / 1000))
	}

	override fun spokenDistance(metres: Double) = if (metres < 1000) {
		counted("distance_in_m_cd", metres.toLong())
	} else {
		twoUnits("distance_in_km_cd", "distance_in_m_cd", metres / 1000, 1000)
	}

	override fun speed(metresPerSecond: Double, usesPlainDigits: Boolean) =
		LocalisedText.of("speed_in_km_per_h", fraction(metresPerSecond * 3.6))

	override fun spokenSpeed(metresPerSecond: Double) =
		counted("speed_in_km_per_h_cd", (metresPerSecond * 3.6).toLong())
}

/** Miles with a smaller unit, and miles per hour. */
sealed class MileUnits(private val smallUnit: String, private val smallInMile: Int) : ConventionalUnits() {
	override fun distance(metres: Double, usesPlainDigits: Boolean): LocalisedText {
		val miles = metres / METRES_IN_MILE
		return if (miles < 1) {
			LocalisedText.of("distance_in_$smallUnit", whole((miles * smallInMile).toLong()))
		} else {
			LocalisedText.of("distance_in_mi", fraction(miles))
		}
	}

	override fun spokenDistance(metres: Double): LocalisedText {
		val miles = metres / METRES_IN_MILE
		return if (miles < 1) {
			counted("distance_in_${smallUnit}_cd", (miles * smallInMile).toLong())
		} else {
			twoUnits("distance_in_mi_cd", "distance_in_${smallUnit}_cd", miles, smallInMile)
		}
	}

	override fun speed(metresPerSecond: Double, usesPlainDigits: Boolean) =
		LocalisedText.of("speed_in_mi_per_h", fraction(metresPerSecond / METRES_PER_SECOND_IN_MPH))

	override fun spokenSpeed(metresPerSecond: Double) =
		counted("speed_in_mi_per_h_cd", (metresPerSecond / METRES_PER_SECOND_IN_MPH).toLong())
}

/** Miles and yards. */
data object Imperial : MileUnits("yd", 1760)

/** Miles and feet. */
data object UsCustomary : MileUnits("ft", 5280)
