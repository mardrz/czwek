// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.data.sources.geocoding

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import xyz.apiote.bimba.czwek.data.traffic.PointOfInterest
import xyz.apiote.bimba.czwek.repo.Position
import xyz.apiote.bimba.czwek.search.findPlace

class GeocodingOfflineDataSource {
	fun queryPlaces(query: String, context: Context): Flow<List<PointOfInterest>> = flow {
		val location = findPlace(context, query)
		if (location == null) {
			emit(emptyList())
		} else {
			emit(
				listOf<PointOfInterest>(
					PointOfInterest(
						query, "", Position(location)
					)
				)
			)
		}
	}
}