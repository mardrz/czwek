// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.data.sknow

// import net.orandja.obor.annotations.CborTag

data class StopResponseA(
	val SkidderID: String,
	val ErrorMessage: String,
	val Infrastructure: Map<InfrastructureDistortionID, TimedBool>,
	val Works: Map<LongTermWorksID, TimedPeriod>,
	val Disturbance: SocialDisturbance?
)
