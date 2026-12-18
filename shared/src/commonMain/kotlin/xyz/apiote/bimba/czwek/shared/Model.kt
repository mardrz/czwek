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
	)

	return when (match.type) {
		LocationType.ADDRESS -> {
			p.copy(vertexType = VertexType.NORMAL)
//		description =
//			match.houseNumber
//			match.street
//			match.zip
//			match.country
//			match.areas
		}

		LocationType.PLACE -> {
			// p.copy(description = match.category)
			p.copy(vertexType = VertexType.NORMAL)
		}

		LocationType.STOP -> {
			p.copy(stopId = match.id, modes = match.modes, vertexType = VertexType.TRANSIT)
		}
	}
}

fun matchDescription(match: Match): String {
	return when (match.type) {
		LocationType.ADDRESS -> {
			""
//		description =
//			match.houseNumber
//			match.street
//			match.zip
//			match.country
//			match.areas
		}

		LocationType.PLACE -> {
			""
		}

		LocationType.STOP -> {
			""
		}
	}
}
