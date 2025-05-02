// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.data.sources.geocoding

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import xyz.apiote.bimba.czwek.api.transitous.api.GeocodeApi
import xyz.apiote.bimba.czwek.api.transitous.model.Match
import xyz.apiote.bimba.czwek.data.traffic.Place
import xyz.apiote.bimba.czwek.data.traffic.PointOfInterest
import xyz.apiote.bimba.czwek.repo.Position
import xyz.apiote.bimba.czwek.repo.Stop

class GeocodingOnlineDataSource {
	fun queryPlaces(query: String): Flow<List<PointOfInterest>> = flow {
		emit(GeocodeApi().geocode(query).mapNotNull {
			when (it.type) {
				Match.Type.PLACE -> PointOfInterest(
					it.name,
					it.areas.sortedBy { it.adminLevel }.map { it.name }.distinct().joinToString(),
					Position(
						it.lat.toDouble(),
						it.lon.toDouble()
					)
				)

				Match.Type.ADDRESS -> PointOfInterest(
					it.name,
					"${it.houseNumber} ${it.street}\n${
						it.areas.sortedBy { it.adminLevel }.map { it.name }.distinct().joinToString()
					}",
					Position(
						it.lat.toDouble(),
						it.lon.toDouble()
					)
				)

				Match.Type.STOP -> null
			}
		})
	}
}