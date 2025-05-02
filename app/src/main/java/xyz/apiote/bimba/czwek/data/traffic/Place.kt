// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.data.traffic

import android.content.Context
import xyz.apiote.bimba.czwek.repo.Stop

interface Place {
	fun getName(): String
	fun getDescription(context: Context, decoration: Stop.LineDecoration): String
	fun getLatitude(): Double
	fun getLongitude(): Double
	fun getJourneyID(): String
}