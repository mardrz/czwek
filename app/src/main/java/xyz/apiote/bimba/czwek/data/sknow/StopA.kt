// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.data.sknow

import net.orandja.obor.annotations.CborTag

// import net.orandja.obor.annotations.CborTag

@CborTag(80001)
data class StopA(
	val skidderID: String,
	val infrastructure: Map<InfrastructureDistortionID, TimedBool>,
	val works: Map<LongTermWorksID, TimedPeriod>,
	val disturbance: SocialDisturbance?
) : StopResponse

@CborTag(80000)
data class StopResponseMessage(val error: String, val skidderID: String) : StopResponse

interface StopResponse