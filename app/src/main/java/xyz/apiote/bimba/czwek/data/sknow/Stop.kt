// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.data.sknow

import java.time.ZonedDateTime

data class TimedBool(val t: ZonedDateTime)

data class TimedPeriod(val t: ZonedDateTime, val start: ZonedDateTime?, val end: ZonedDateTime?)

data class Stop(
	val skidderID: String,
	val infrastructure: Map<InfrastructureDistortionID, TimedBool>,
	val works: Map<LongTermWorksID, TimedPeriod>,
	val disturbance: SocialDisturbance?
) :
	StopResponse {
	constructor(a: StopA) : this(
		a.skidderID,
		a.infrastructure,
		a.works,
		a.disturbance
	)
}
