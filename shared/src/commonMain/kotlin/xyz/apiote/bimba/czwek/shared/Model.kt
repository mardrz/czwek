// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared

import io.github.aughtone.openlocationcode.OpenLocationCode
import io.ktor.client.engine.HttpClientEngine
import kotlinx.coroutines.CancellationException
import xyz.apiote.bimba.czwek.shared.api.transitous.model.LocationType
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Match
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Place
import xyz.apiote.bimba.czwek.shared.api.transitous.model.VertexType
import xyz.apiote.bimba.czwek.shared.motis.BimbaException
import xyz.apiote.bimba.czwek.shared.motis.ErrorKind
import xyz.apiote.bimba.czwek.shared.motis.MotisConfiguration
import xyz.apiote.bimba.czwek.shared.motis.distinguishingNames
import kotlin.experimental.ExperimentalObjCRefinement
import kotlin.native.HiddenFromObjC

@OptIn(ExperimentalObjCRefinement::class)
@HiddenFromObjC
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

@OptIn(ExperimentalObjCRefinement::class)
@HiddenFromObjC
fun Match.description(): String? {
	return when (type) {
		LocationType.ADDRESS, LocationType.STOP -> areas.distinguishingNames().joinToString(", ")

		LocationType.PLACE -> "" // TODO match.category
	}
}

/**
 * A place for a point on the map, named with its plus code, which is short when the anchor is close.
 * Without an address nearby, for example at sea, there is no description.
 */
@OptIn(ExperimentalObjCRefinement::class)
@HiddenFromObjC
@Throws(BimbaException::class, CancellationException::class)
suspend fun Place.Companion.fromPosition(
	lat: Double,
	lon: Double,
	anchorLat: Double? = null,
	anchorLon: Double? = null,
	configuration: MotisConfiguration? = null,
	engine: HttpClientEngine? = null
): Place {
	val near = try {
		getReverseGeocodeResults(lat, lon, configuration = configuration, engine = engine)
	} catch (e: BimbaException) {
		if (e.kind == ErrorKind.NOT_FOUND) null else throw e
	}
	val fullCode = OpenLocationCode.encode(lat, lon)
	val areas = near?.areas.orEmpty().distinguishingNames()
	val shortCode = if (anchorLat != null && anchorLon != null && areas.isNotEmpty()) {
		try {
			OpenLocationCode.shorten(fullCode, anchorLat, anchorLon)
		} catch (_: IllegalArgumentException) {
			null
		}
	} else {
		null
	}
	return Place(
		name = shortCode?.let { "$it ${areas.joinToString(", ")}" } ?: fullCode,
		lat = lat,
		lon = lon,
		tz = near?.tz,
		description = near?.description()
	)
}
