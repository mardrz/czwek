// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.data.traffic

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import xyz.apiote.bimba.czwek.data.settings.SettingsRepository
import xyz.apiote.bimba.czwek.data.sources.geocoding.GeocodingOfflineDataSource
import xyz.apiote.bimba.czwek.data.sources.geocoding.GeocodingOnlineDataSource

class TrafficRepository {
	fun queryPlaces(query: String, context: Context): Flow<List<PointOfInterest>> {
		val geocodingSettings = SettingsRepository().getGeocodingSingle(context)
		return if (geocodingSettings?.useOnline == true) {
			GeocodingOnlineDataSource().queryPlaces(query)
		} else if (geocodingSettings?.useOffline == true) {
			GeocodingOfflineDataSource().queryPlaces(query, context)
		} else {
			flowOf(emptyList<PointOfInterest>())
		}
	}
}