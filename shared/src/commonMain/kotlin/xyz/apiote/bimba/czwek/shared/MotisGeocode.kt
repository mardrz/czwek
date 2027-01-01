// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared

import io.ktor.client.engine.HttpClientEngine
import kotlinx.coroutines.CancellationException
import xyz.apiote.bimba.czwek.shared.api.transitous.model.LocationType
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Match
import xyz.apiote.bimba.czwek.shared.motis.BimbaException
import xyz.apiote.bimba.czwek.shared.motis.MotisConfiguration
import kotlin.experimental.ExperimentalObjCRefinement
import kotlin.native.HiddenFromObjC

@OptIn(ExperimentalObjCRefinement::class)
@HiddenFromObjC
@Throws(BimbaException::class, CancellationException::class)
suspend fun getGeocodeResults(
	query: String,
	stopsOnly: Boolean = false,
	configuration: MotisConfiguration? = null,
	engine: HttpClientEngine? = null
): List<Match> = withMotisClient(configuration ?: MotisConfiguration.legacy, engine) {
	geocode(query, if (stopsOnly) listOf(LocationType.STOP) else LocationType.entries, null)
}
