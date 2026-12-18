// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared

import xyz.apiote.bimba.czwek.shared.api.transitous.model.LocationType
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Match
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Place
import xyz.apiote.bimba.czwek.shared.api.transitous.model.VertexType


fun matchToPlace(match: Match): Place {
	val p = Place(
		name = match.name,
		lat = match.lat,
		lon = match.lon,
		importance = match.importance,
		level = match.level,
		tz = match.tz,
		description = matchDescription(match)
	)

	return when (match.type) {
		LocationType.ADDRESS -> p.copy(vertexType = VertexType.NORMAL)

		LocationType.PLACE -> p.copy(vertexType = VertexType.NORMAL)

		LocationType.STOP -> p.copy(
			stopId = match.id, modes = match.modes, vertexType = VertexType.TRANSIT
		)
	}
}

fun matchDescription(match: Match): String? {
	// TODO finds might be same
	return when (match.type) {
		LocationType.ADDRESS -> listOfNotNull(
			match.areas.find { it.default == true }?.name,
			match.areas.find { it.unique == true }?.name,
			match.country
		).joinToString(", ")

		LocationType.PLACE -> "" // TODO match.category

		LocationType.STOP -> listOfNotNull(
			match.areas.find { it.default == true }?.name,
			match.areas.find { it.unique == true }?.name,
			match.country
		).joinToString(", ")
	}
}
