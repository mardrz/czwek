// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.data.traffic

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.merge
import xyz.apiote.bimba.czwek.R
import xyz.apiote.bimba.czwek.api.Error
import xyz.apiote.bimba.czwek.data.settings.SettingsRepository
import xyz.apiote.bimba.czwek.data.sources.GeocodingOfflineDataSource
import xyz.apiote.bimba.czwek.data.sources.Server
import xyz.apiote.bimba.czwek.data.sources.Transitous
import xyz.apiote.bimba.czwek.network.isNetworkAvailable
import xyz.apiote.bimba.czwek.repo.Locatable
import xyz.apiote.bimba.czwek.repo.Position
import xyz.apiote.bimba.czwek.repo.Queryable
import xyz.apiote.bimba.czwek.repo.TrafficResponseException

class TrafficRepository {
	fun queryPlaces(query: String, context: Context): Flow<List<PointOfInterest>> {
		val geocodingSettings = SettingsRepository().getGeocoding(context)
		val offlineDS = GeocodingOfflineDataSource()
		val onlineDs = Transitous()

		return if (isNetworkAvailable(context)) {
			if (geocodingSettings?.useOnline == true) {
				onlineDs.queryPlaces(query)
			} else if (geocodingSettings?.useOffline == true) {
				offlineDS.queryPlaces(query, context)
			} else {
				flowOf(emptyList())
			}
		} else {
			if (geocodingSettings?.useOffline == true) {
				offlineDS.queryPlaces(query, context)
			} else if (geocodingSettings?.useOnline == true) {
				checkNetwork(context)
				flowOf(emptyList())
			} else {
				flowOf(emptyList())
			}
		}
	}

	fun queryQueryables(query: String, context: Context): Flow<List<Queryable>> {
		checkNetwork(context)

		val bimbaQueryables = Server.get(context).queryQueryables(query, context)
		val transitousQueryables = Transitous().queryStops(query)
		return listOf(bimbaQueryables, transitousQueryables).merge()

		// TODO offline
	}

	fun locateQueryables(position: Position, context: Context): Flow<List<Queryable>> {
		checkNetwork(context)

		val bimbaQueryables = Server.get(context).locateQueryables(position, context)
		val transitousQueryables = Transitous().locateStops(position)
		return listOf(bimbaQueryables, transitousQueryables).merge()

		// TODO offline
	}

	fun getLocatablesIn(bl: Position, tr: Position, context: Context): Flow<List<Locatable>> {
		TODO()
		/*
		val transitousQueryables = if (Server.get(context).getSelectedServer().feeds.transitousEnabled()) {
			locateTransitousQueryables(
				Position(bl.positionLatitude, tr.positionLongitude),
				Position(tr.positionLatitude, bl.positionLongitude),
				context
			).mapNotNull {
				when (it) {
					is Stop -> it
					else -> null
				}
			}
		} else {
			null
		}
		val bimbaQueryables = if (Server.get(context).getSelectedServer().feeds.bimbaEnabled()) {
			val result = xyz.apiote.bimba.czwek.api.getLocatablesIn(
				context,
				Server.get(context),
				PositionV1(bl.positionLatitude, bl.positionLongitude),
				PositionV1(tr.positionLatitude, tr.positionLongitude)
			)
			if (result.error != null) {
				if (result.stream != null) {
					val response = withContext(Dispatchers.IO) { ErrorResponse.unmarshal(result.stream) }
					throw TrafficResponseException(result.error.statusCode, response.message, result.error)
				} else {
					throw TrafficResponseException(result.error.statusCode, "", result.error)
				}
			} else {
				when (val response =
					withContext(Dispatchers.IO) { LocatablesResponse.unmarshal(result.stream!!) }) {
					is LocatablesResponseDev -> response.locatables.map {
						when (it) {
							is StopV3 -> Stop(it)
							is VehicleV3 -> Vehicle(it)
							else -> throw UnknownResourceException("locatables", it::class)
						}
					}

					is LocatablesResponseV3 -> response.locatables.map {
						when (it) {
							is StopV2 -> Stop(it)
							is VehicleV3 -> Vehicle(it)
							else -> throw UnknownResourceException("locatables", it::class)
						}
					}

					is LocatablesResponseV2 -> response.locatables.map {
						when (it) {
							is StopV2 -> Stop(it)
							is VehicleV2 -> Vehicle(it)
							else -> throw UnknownResourceException("locatables", it::class)
						}
					}

					is LocatablesResponseV1 -> response.locatables.map {
						when (it) {
							is StopV1 -> Stop(it)
							is VehicleV1 -> Vehicle(it)
							else -> throw UnknownResourceException("locatables", it::class)
						}
					}

					else -> null
				}
			}
		} else {
			null
		}
		return if (transitousQueryables == null && bimbaQueryables == null) {
			null
		} else {
			(bimbaQueryables ?: listOf()) + (transitousQueryables ?: listOf())
		}
		 */
	}

	private fun checkNetwork(context: Context) {
		if (!isNetworkAvailable(context)) {
			throw TrafficResponseException(0, "", Error(0, R.string.error_offline, R.drawable.error_net))
		}
	}
}