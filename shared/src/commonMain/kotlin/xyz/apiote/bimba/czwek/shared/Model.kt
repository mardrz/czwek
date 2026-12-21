// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared

import io.github.aughtone.openlocationcode.OpenLocationCode
import xyz.apiote.bimba.czwek.shared.api.transitous.model.LocationType
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Match
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Place
import xyz.apiote.bimba.czwek.shared.api.transitous.model.VertexType


fun Match.toPlace(): Place {
	val p = Place(
		name = name,
		lat = lat,
		lon = lon,
		importance = importance,
		level = level,
		tz = tz,
		description = this.description()
	)

	return when (type) {
		LocationType.ADDRESS -> p.copy(vertexType = VertexType.NORMAL)

		LocationType.PLACE -> p.copy(vertexType = VertexType.NORMAL)

		LocationType.STOP -> p.copy(
			stopId = id, modes = modes, vertexType = VertexType.TRANSIT
		)
	}
}

fun Match.description(): String? {
	return when (type) {
		LocationType.ADDRESS -> areas.filter {
			it.default == true || it.unique == true || it.adminLevel.toInt() == 2
		}.sortedWith { a, b ->
			(b.adminLevel - a.adminLevel).toInt()
		}.joinToString(", ") { it.name }

		LocationType.PLACE -> "" // TODO match.category

		LocationType.STOP -> areas.filter {
			it.default == true || it.unique == true || it.adminLevel.toInt() == 2
		}.sortedWith { a, b ->
			(b.adminLevel - a.adminLevel).toInt()
		}.joinToString(", ") { it.name }
	}
}

suspend fun Place.Companion.fromPosition(
	lat: Double, lon: Double, anchorLat: Double? = null, anchorLon: Double? = null
): Place {
	val near = getReverseGeocodeResults(lat, lon)
	val olc = OpenLocationCode.encode(lat, lon).let { olc ->
		if (anchorLat != null && anchorLon != null) {
			OpenLocationCode.shorten(olc, anchorLat, anchorLon)
		} else {
			olc
		}
	}
	val name = StringBuilder(olc)
	if (OpenLocationCode.isShortCode(olc)) {
		name.append(" ${near.areas.find { it.default == true }}, ${near.areas.find { it.adminLevel.toInt() == 2 }}")
	}
	return Place(
		name = name.toString(), lat = lat, lon = lon, description = near.description()
		// TODO tz
	)
}
