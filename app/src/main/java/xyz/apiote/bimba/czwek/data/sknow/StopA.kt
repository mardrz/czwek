// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.data.sknow

import kotlinx.serialization.Serializable
import net.orandja.obor.annotations.CborTag

// import net.orandja.obor.annotations.CborTag

@CborTag(80001)
@Serializable
data class StopA(
	val Infrastructure: Map<InfrastructureDistortionID, TimedBool>,
	val Works: Map<LongTermWorksID, TimedPeriod>,
	val Disturbance: SocialDisturbance?
) : StopResponse

@CborTag(80000)
@Serializable
data class StopResponseMessage(val ID: String, val Message: String) : StopResponse

interface StopResponse