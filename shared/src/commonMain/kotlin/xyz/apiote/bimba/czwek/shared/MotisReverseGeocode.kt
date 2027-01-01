// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared

import io.ktor.client.engine.HttpClientEngine
import kotlinx.coroutines.CancellationException
import xyz.apiote.bimba.czwek.shared.api.transitous.model.LocationType
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Match
import xyz.apiote.bimba.czwek.shared.model.GeoPoint
import xyz.apiote.bimba.czwek.shared.motis.BimbaException
import xyz.apiote.bimba.czwek.shared.motis.ErrorKind
import xyz.apiote.bimba.czwek.shared.motis.MotisConfiguration
import kotlin.experimental.ExperimentalObjCRefinement
import kotlin.native.HiddenFromObjC

/** The closest match. Fails with [ErrorKind.NOT_FOUND] when there is none, for example at sea. */
@OptIn(ExperimentalObjCRefinement::class)
@HiddenFromObjC
@Throws(BimbaException::class, CancellationException::class)
suspend fun getReverseGeocodeResults(
	lat: Double,
	lon: Double,
	addressesOnly: Boolean = true,
	configuration: MotisConfiguration? = null,
	engine: HttpClientEngine? = null
): Match = withMotisClient(configuration ?: MotisConfiguration.legacy, engine) {
	reverseGeocode(
		GeoPoint(lat, lon), if (addressesOnly) listOf(LocationType.ADDRESS) else LocationType.entries
	).firstOrNull() ?: throw BimbaException(ErrorKind.NOT_FOUND, 0, "nothing at $lat,$lon", null)
}
