// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.repo

import android.content.Context
import xyz.apiote.bimba.czwek.api.getTransitousDepartures
import java.time.ZonedDateTime

class OnlineRepository {
	suspend fun getDepartures(
		stop: String,
		date: ZonedDateTime?,
		context: Context,
		limit: Int?,
		exact: Boolean
	): StopEvents {
		return getTransitousDepartures(context, stop, date, limit, exact)
	}

	fun getLine(): Line? {
		return null
	}
}
