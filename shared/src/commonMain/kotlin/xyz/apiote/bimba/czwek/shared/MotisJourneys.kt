// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared

import io.ktor.client.engine.HttpClientEngine
import kotlinx.coroutines.CancellationException
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Itinerary
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Place
import xyz.apiote.bimba.czwek.shared.motis.BimbaException
import xyz.apiote.bimba.czwek.shared.motis.MotisConfiguration
import kotlin.experimental.ExperimentalObjCRefinement
import kotlin.native.HiddenFromObjC
import kotlin.time.Instant

@OptIn(ExperimentalObjCRefinement::class)
@HiddenFromObjC
data class JourneyParamsState(
	val origin: Place?, val destination: Place?,
	val departArrive: DepartArrive,
	val bicycle: Boolean, val accessible: Boolean
)

@OptIn(ExperimentalObjCRefinement::class)
@HiddenFromObjC
@Throws(BimbaException::class, CancellationException::class)
suspend fun getJourneys(
	from: Place,
	to: Place,
	time: Instant?,
	departArrive: DepartArrive,
	bicycle: Boolean,
	accessible: Boolean,
	configuration: MotisConfiguration? = null,
	engine: HttpClientEngine? = null
): List<Itinerary> = withMotisClient(configuration ?: MotisConfiguration.legacy, engine) {
	plan(
		from.journeyParameter(), to.journeyParameter(), time, departArrive, bicycle, accessible,
		detailedLegs = false, pageCursor = null
	).itineraries
}

private fun Place.journeyParameter() =
	stopId ?: listOfNotNull(lat, lon, level).joinToString(",")
