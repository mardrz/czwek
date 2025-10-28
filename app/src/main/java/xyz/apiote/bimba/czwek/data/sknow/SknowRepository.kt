// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.data.sknow

import android.content.Context
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.channels.SendChannel
import xyz.apiote.bimba.czwek.data.sources.Sknow

class SknowRepository {
	private val dataSource = Sknow.get()

	suspend fun startStop(
		context: Context,
		lat: Double,
		lon: Double,
		updates: ReceiveChannel<StopUpdate>,
		stops: SendChannel<StopResponse>
	) {
		dataSource.startStop(
			context, lat, lon, updates, stops
		)
	}

	fun isStopRunning() = dataSource.running.value

	fun stopStop() {
		dataSource.stopStop()
	}
}