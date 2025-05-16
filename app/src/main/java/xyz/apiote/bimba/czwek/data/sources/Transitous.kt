// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.data.sources

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import xyz.apiote.bimba.czwek.api.transitous.api.GeocodeApi
import xyz.apiote.bimba.czwek.api.transitous.api.MapApi
import xyz.apiote.bimba.czwek.api.transitous.model.Match
import xyz.apiote.bimba.czwek.data.traffic.PointOfInterest
import xyz.apiote.bimba.czwek.repo.Position
import xyz.apiote.bimba.czwek.repo.Queryable
import xyz.apiote.bimba.czwek.repo.Stop
import xyz.apiote.bimba.czwek.units.DistanceUnit
import xyz.apiote.bimba.czwek.units.Km
import xyz.apiote.bimba.czwek.units.Metre
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos

// TODO set user-agent

class Transitous {
	companion object {
		val MetresPerDegreeLatitude = Metre(111320.0)
	}

	fun queryPlaces(query: String): Flow<List<PointOfInterest>> = flow {
		emit(GeocodeApi().geocode(query).mapNotNull { match ->
			when (match.type) {
				Match.Type.PLACE -> PointOfInterest(
					match.name,
					match.areas.sortedBy { it.adminLevel }.map { it.name }.distinct().joinToString(),
					Position(
						match.lat.toDouble(),
						match.lon.toDouble()
					)
				)

				Match.Type.ADDRESS -> PointOfInterest(
					match.name,
					"${match.houseNumber} ${match.street}\n${
						match.areas.sortedBy { it.adminLevel }.map { it.name }.distinct().joinToString()
					}",
					Position(
						match.lat.toDouble(),
						match.lon.toDouble()
					)
				)

				Match.Type.STOP -> null
			}
		})
	}

	fun queryStops(query: String): Flow<List<Queryable>> = flow {
		emit(
			GeocodeApi().geocode(query, Locale.getDefault().language)
				.filter { it.type == Match.Type.STOP }
				.map { Stop(it) })
	}

	fun locateStops(
		position: Position,
		radius: DistanceUnit = Metre(500.0)
	): Flow<List<Queryable>> {

		val deltaLatitude = radius.meters() / MetresPerDegreeLatitude.meters()
		val deltaLongitude =
			radius.meters() / (cos(position.positionLatitude * PI / 180) / 360 * 40075000)
		val br = Position(
			position.positionLatitude - deltaLatitude,
			position.positionLongitude + deltaLongitude
		)
		val tl = Position(
			position.positionLatitude + deltaLatitude,
			position.positionLongitude - deltaLongitude
		)
		return locateStops(br, tl, Stop.distanceComparator(position))
	}

	fun locateStops(
		br: Position,
		tl: Position,
		comparator: Comparator<Stop>? = null
	): Flow<List<Queryable>> = flow {
		val dLat = abs(br.positionLatitude - tl.positionLatitude) / 2
		var dLon = abs(br.positionLongitude - tl.positionLongitude) / 2
		val centre = Position(
			abs(br.positionLatitude + tl.positionLatitude) / 2,
			abs(br.positionLongitude + tl.positionLongitude) / 2
		)

		val latitudeLimit =
			Km(10.0).meters() / MetresPerDegreeLatitude.meters() // ~radius in degrees latitude
		val corners = if (dLat > latitudeLimit) {
			dLon = dLon * latitudeLimit / dLat
			val newBr = Position(centre.positionLatitude - latitudeLimit, centre.positionLongitude + dLon)
			val newTL = Position(centre.positionLatitude + latitudeLimit, centre.positionLongitude - dLon)
			Pair(newBr.toString(), newTL.toString())
		} else {
			Pair(br.toString(), tl.toString())
		}

		val stops =
			MapApi().stops(corners.first, corners.second).filter { it.stopId != null }.map { Stop(it) }

		emit(
			if (comparator != null) {
				stops.sortedWith(comparator)
			} else {
				stops
			}
		)
	}
}
