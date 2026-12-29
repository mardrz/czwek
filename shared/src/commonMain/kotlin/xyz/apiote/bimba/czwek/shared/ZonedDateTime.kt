// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.TransitionHandler
import kotlinx.datetime.format
import kotlinx.datetime.format.char
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

data class ZonedDateTime(val datetime: LocalDateTime, val tz: String) {
	constructor(i: Instant, tz: String) : this(i.toLocalDateTime(TimeZoneContext.System.get(tz)), tz)

	fun instant() =
		datetime.toInstant(TimeZoneContext.System.get(tz), TransitionHandler.FIND_EARLIEST_VALID_TIME)

	// TODO locale format
	fun formatTime(): String {
		val format = LocalDateTime.Format {
			hour(); char(':'); minute()
		}
		return datetime.format(format)
	}

	fun daysSince(other: ZonedDateTime): Long {
		val thisInstant = instant()
		val otherInstant = other.instant()
		val thisDays = thisInstant.epochSeconds / (60 * 60 * 24)
		val otherDays = otherInstant.epochSeconds / (60 * 60 * 24)
		return thisDays - otherDays
	}
}