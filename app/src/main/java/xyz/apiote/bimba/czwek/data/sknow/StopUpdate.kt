// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.data.sknow

import java.time.ZonedDateTime

data class InfrastructureDistortion(val value: Boolean, val kind: InfrastructureDistortionID)

data class LongTermWorks(
	val value: Boolean,
	val kind: LongTermWorksID,
	val start: ZonedDateTime?,
	val end: ZonedDateTime?
)

data class SocialDisturbance(val value: Boolean, val kinds: List<SocialDisturbanceID>)

data class StopUpdate(
	val skidderID: String,
	val t: ZonedDateTime,
	val infrastructure: List<InfrastructureDistortion>,
	val works: List<LongTermWorks>,
	val disturbance: SocialDisturbance?
) {
	companion object {
		fun empty(): StopUpdate = StopUpdate("", ZonedDateTime.now(), emptyList(), emptyList(), null)
	}
}