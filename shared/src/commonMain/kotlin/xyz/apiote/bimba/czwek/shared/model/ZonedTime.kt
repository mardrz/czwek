// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.model

import kotlinx.datetime.IllegalTimeZoneException
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.TransitionHandler
import kotlinx.datetime.daysUntil
import kotlinx.datetime.number
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.Serializable
import kotlin.time.Instant

/** The zone called [id], or UTC when the device does not know it. */
internal fun timeZoneOrUtc(id: String): TimeZone = try {
	TimeZoneContext.System.get(id)
} catch (_: IllegalTimeZoneException) {
	TimeZone.UTC
}

/** Reads a clock in the zone called [timeZoneId]; times skipped by a clock change move past it. */
private fun LocalDateTime.instantIn(timeZoneId: String): Instant =
	toInstant(timeZoneOrUtc(timeZoneId), TransitionHandler.FIND_EARLIEST_VALID_TIME)

/** A moment together with the time zone in which it should be shown. */
@Serializable
data class ZonedTime(val epochMilliseconds: Long, val timeZoneId: String) {
	/** Seconds since 1970, as `Date(timeIntervalSince1970:)` expects. */
	val epochSeconds: Double
		get() = epochMilliseconds / 1000.0

	internal val instant: Instant
		get() = Instant.fromEpochMilliseconds(epochMilliseconds)

	internal val local: LocalDateTime
		get() = instant.toLocalDateTime(timeZoneOrUtc(timeZoneId))

	val year: Int get() = local.year
	val month: Int get() = local.month.number
	val dayOfMonth: Int get() = local.day
	val hour: Int get() = local.hour
	val minute: Int get() = local.minute
	val second: Int get() = local.second

	/** Whole seconds until [other], negative when it is earlier. */
	fun secondsUntil(other: ZonedTime): Long =
		(other.epochMilliseconds - epochMilliseconds) / 1000

	/** Calendar days from [other] to this, both read in this time's zone. Feeds the "+N d" mark. */
	fun daysSince(other: ZonedTime): Int =
		other.inZone(timeZoneId).local.date.daysUntil(local.date)

	fun isSameDayAs(other: ZonedTime): Boolean = daysSince(other) == 0

	/** The same moment shown in another zone. */
	fun inZone(timeZoneId: String): ZonedTime = copy(timeZoneId = timeZoneId)

	/**
	 * The same clock reading in another zone. Use it on the value of a date picker, which works in the
	 * device's zone, before searching at a stop in a different one.
	 */
	fun withSameClockIn(timeZoneId: String): ZonedTime =
		ZonedTime(local.instantIn(timeZoneId).toEpochMilliseconds(), timeZoneId)

	companion object {
		internal fun of(instant: Instant, timeZoneId: String) =
			ZonedTime(instant.toEpochMilliseconds(), timeZoneId)

		/** A local date and time, or null when the numbers are not a valid date. */
		fun fromLocal(
			year: Int, month: Int, dayOfMonth: Int, hour: Int, minute: Int, timeZoneId: String
		): ZonedTime? = try {
			of(LocalDateTime(year, month, dayOfMonth, hour, minute).instantIn(timeZoneId), timeZoneId)
		} catch (_: IllegalArgumentException) {
			null
		}
	}
}
