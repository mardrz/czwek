// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.motis

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.builtins.ListSerializer
import xyz.apiote.bimba.czwek.shared.DepartArrive
import xyz.apiote.bimba.czwek.shared.api.transitous.api.GeocodeApi
import xyz.apiote.bimba.czwek.shared.api.transitous.api.MapApi
import xyz.apiote.bimba.czwek.shared.api.transitous.api.RoutingApi
import xyz.apiote.bimba.czwek.shared.api.transitous.api.TimetableApi
import xyz.apiote.bimba.czwek.shared.api.transitous.infrastructure.HttpResponse
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Itinerary
import xyz.apiote.bimba.czwek.shared.api.transitous.model.LocationType
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Match
import xyz.apiote.bimba.czwek.shared.api.transitous.model.PedestrianProfile
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Place
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Plan200Response
import xyz.apiote.bimba.czwek.shared.api.transitous.model.RouteDetails200Response
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Routes200Response
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Stoptimes200Response
import xyz.apiote.bimba.czwek.shared.model.GeoArea
import xyz.apiote.bimba.czwek.shared.model.GeoPoint
import kotlin.time.Instant

/** Calls MOTIS and returns its generated models. Every failure is a [BimbaException]. */
internal class MotisClient(
	private val configuration: MotisConfiguration,
	engine: HttpClientEngine?
) : AutoCloseable {
	val http: HttpClient = createHttpClient(configuration.userAgent, engine)
	private val baseUrl = configuration.baseUrl.trim().trimEnd('/')
	private val languages = configuration.languages.ifEmpty { null }

	override fun close() = http.close()

	suspend fun plan(
		from: String,
		to: String,
		time: Instant?,
		departArrive: DepartArrive,
		bicycle: Boolean,
		accessible: Boolean,
		detailedLegs: Boolean,
		pageCursor: String?
	): Plan200Response = fetch(Plan200Response.serializer()) {
		RoutingApi(baseUrl, http).plan(
			from, to,
			viaMinimumStay = null,
			time = time,
			arriveBy = departArrive == DepartArrive.ARRIVE,
			requireBikeTransport = bicycle,
			pedestrianProfile = if (accessible) PedestrianProfile.WHEELCHAIR else PedestrianProfile.FOOT,
			detailedLegs = detailedLegs,
			pageCursor = pageCursor,
			language = languages
		)
	}

	suspend fun trip(tripId: String): Itinerary = fetch(Itinerary.serializer()) {
		TimetableApi(baseUrl, http).trip(tripId, language = languages)
	}

	/** With [exact], only events at this very stop, without its parent and namesakes. */
	suspend fun stopTimes(
		stopId: String, time: Instant?, limit: Int, exact: Boolean, pageCursor: String?
	): Stoptimes200Response = fetch(Stoptimes200Response.serializer()) {
		TimetableApi(baseUrl, http).stoptimes(
			stopId = stopId,
			time = time,
			n = limit,
			radius = if (exact) 0 else null,
			exactRadius = exact,
			pageCursor = pageCursor,
			language = languages
		)
	}

	suspend fun geocode(text: String, types: List<LocationType>, near: GeoPoint?): List<Match> =
		fetch(ListSerializer(Match.serializer())) {
			GeocodeApi(baseUrl, http).geocode(
				text, language = languages, type = types, place = near?.toParameter()
			)
		}

	suspend fun reverseGeocode(position: GeoPoint, types: List<LocationType>): List<Match> =
		fetch(ListSerializer(Match.serializer())) {
			GeocodeApi(baseUrl, http).reverseGeocode(position.toParameter(), type = types)
		}

	suspend fun stops(area: GeoArea): List<Place> = fetch(ListSerializer(Place.serializer())) {
		MapApi(baseUrl, http).stops(area.lowerRight(), area.upperLeft(), language = languages)
	}

	suspend fun routes(area: GeoArea, zoom: Double): Routes200Response =
		fetch(Routes200Response.serializer()) {
			MapApi(baseUrl, http).routes(zoom, area.lowerRight(), area.upperLeft(), language = languages)
		}

	suspend fun routeDetails(routeIndex: Int): RouteDetails200Response =
		fetch(RouteDetails200Response.serializer()) {
			MapApi(baseUrl, http).routeDetails(routeIndex, language = languages)
		}

	private fun GeoArea.lowerRight() = GeoPoint(south, east).toParameter()

	private fun GeoArea.upperLeft() = GeoPoint(north, west).toParameter()

	private suspend fun <T> fetch(
		deserializer: DeserializationStrategy<T>, request: suspend () -> HttpResponse<*>
	): T = mappingErrors {
		withContext(Dispatchers.Default) {
			MotisJson.decode(deserializer, request().response.successfulText())
		}
	}
}
