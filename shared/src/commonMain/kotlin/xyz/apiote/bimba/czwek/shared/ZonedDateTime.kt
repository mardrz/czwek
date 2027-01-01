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
import kotlin.experimental.ExperimentalObjCRefinement
import kotlin.native.HiddenFromObjC
import kotlin.time.Instant

@OptIn(ExperimentalObjCRefinement::class)
@HiddenFromObjC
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

	/** Calendar days between the two, both read in this time's zone. */
	fun daysSince(other: ZonedDateTime): Long =
		datetime.date.toEpochDays() - ZonedDateTime(other.instant(), tz).datetime.date.toEpochDays()
}
