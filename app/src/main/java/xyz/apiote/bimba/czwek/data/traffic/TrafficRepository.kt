// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.data.traffic

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import xyz.apiote.bimba.czwek.R
import xyz.apiote.bimba.czwek.api.Error
import xyz.apiote.bimba.czwek.data.ResultFlowItem
import xyz.apiote.bimba.czwek.data.exceptions.BimbaException
import xyz.apiote.bimba.czwek.data.exceptions.UserException
import xyz.apiote.bimba.czwek.data.sources.Transitous
import xyz.apiote.bimba.czwek.network.isNetworkAvailable
import xyz.apiote.bimba.czwek.repo.Position

class TrafficRepository {
	fun queryPlaces(query: String, context: Context): Flow<ResultFlowItem> {
		val onlineDs = Transitous()

		return if (isNetworkAvailable(context)) {
			onlineDs.queryPlaces(context, query)
		} else {
			flowOf(
				UserException(
					"device is offline",
					Error(0, R.string.error_offline, R.drawable.error_net)
				)
			)
		}
	}

	fun queryQueryables(
		query: String,
		context: Context,
		ignoreNotFound: Boolean = false
	): Flow<ResultFlowItem> {
		try {
			checkNetwork(context)
		} catch (e: BimbaException) {
			return flowOf(e)
		}

		val transitousQueryables = Transitous().queryStops(context, query, ignoreNotFound)
		return transitousQueryables
	}

	fun locateQueryables(position: Position, context: Context): Flow<ResultFlowItem> {
		try {
			checkNetwork(context)
		} catch (e: BimbaException) {
			return flowOf(e)
		}

		val transitousQueryables = Transitous().locateQueryables(context, position)
		return transitousQueryables
	}

	fun getLocatablesIn(bl: Position, tr: Position, context: Context): Flow<ResultFlowItem> {
		try {
			checkNetwork(context)
		} catch (e: BimbaException) {
			return flowOf(e)
		}

		val transitousLocatables = Transitous().locateLocatables(
			context,
			Position(bl.positionLatitude, tr.positionLongitude),
			Position(tr.positionLatitude, bl.positionLongitude)
		)
		return transitousLocatables
	}

	private fun checkNetwork(context: Context) {
		if (!isNetworkAvailable(context)) {
			throw UserException(
				"device is offline",
				Error(0, R.string.error_offline, R.drawable.error_net)
			)
		}
	}
}