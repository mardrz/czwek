// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared

import io.ktor.client.engine.HttpClientEngine
import kotlinx.coroutines.CancellationException
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Place
import xyz.apiote.bimba.czwek.shared.model.GeoArea
import xyz.apiote.bimba.czwek.shared.motis.BimbaException
import xyz.apiote.bimba.czwek.shared.motis.MotisConfiguration
import kotlin.experimental.ExperimentalObjCRefinement
import kotlin.native.HiddenFromObjC

@OptIn(ExperimentalObjCRefinement::class)
@HiddenFromObjC
@Throws(BimbaException::class, CancellationException::class)
suspend fun getStopsOnMap(
	bottom: Double,
	top: Double,
	left: Double,
	right: Double,
	configuration: MotisConfiguration? = null,
	engine: HttpClientEngine? = null
): List<Place> = withMotisClient(configuration ?: MotisConfiguration.legacy, engine) {
	stops(GeoArea(south = bottom, west = left, north = top, east = right))
}
