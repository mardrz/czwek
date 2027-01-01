// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.motis

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject
import xyz.apiote.bimba.czwek.shared.DepartArrive
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Itinerary
import xyz.apiote.bimba.czwek.shared.api.transitous.model.LocationType
import xyz.apiote.bimba.czwek.shared.api.transitous.model.RouteDetails200Response
import xyz.apiote.bimba.czwek.shared.api.transitous.model.RouteInfo
import xyz.apiote.bimba.czwek.shared.journey.JourneyPage
import xyz.apiote.bimba.czwek.shared.journey.Leg
import xyz.apiote.bimba.czwek.shared.line.LinePattern
import xyz.apiote.bimba.czwek.shared.line.TransitLine
import xyz.apiote.bimba.czwek.shared.model.DepartureBoard
import xyz.apiote.bimba.czwek.shared.model.GeoArea
import xyz.apiote.bimba.czwek.shared.model.GeoPoint
import xyz.apiote.bimba.czwek.shared.model.LineInfo
import xyz.apiote.bimba.czwek.shared.model.LineType
import xyz.apiote.bimba.czwek.shared.model.NearbyStop
import xyz.apiote.bimba.czwek.shared.model.Place
import xyz.apiote.bimba.czwek.shared.model.PlaceKind
import xyz.apiote.bimba.czwek.shared.model.RgbColour
import xyz.apiote.bimba.czwek.shared.search.QueryParser
import xyz.apiote.bimba.czwek.shared.search.SearchQuery

private const val MAXIMUM_MAP_HEIGHT_METRES = 20_000.0
private const val LINE_SEARCH_RADIUS_METRES = 10.0
private const val LINE_SEARCH_ZOOM = 20.0
private const val MAXIMUM_LINE_PATTERNS = 24
private const val PARALLEL_REQUESTS = 4

/**
 * Timetable data from a MOTIS server. Create one per configuration and [close] it when replacing it.
 *
 * Functions may be called from any thread. They throw only [BimbaException] and, when cancelled,
 * [CancellationException].
 */
class MotisRepository internal constructor(
	private val configuration: MotisConfiguration, engine: HttpClientEngine?
) {
	constructor(configuration: MotisConfiguration) : this(configuration, null)

	private val client = MotisClient(configuration, engine)
	private val mapper = MotisMapper(configuration.timeZoneId)

	/** Releases connections. The repository cannot be used afterwards. */
	fun close() = client.close()

	/** Finds journeys. Those with a wanted arrival time start with the one arriving the latest. */
	@Throws(BimbaException::class, CancellationException::class)
	suspend fun planJourneys(request: JourneyRequest): JourneyPage {
		val response = client.plan(
			request.origin.journeyParameter, request.destination.journeyParameter,
			request.time?.instant, request.departArrive, request.isBicycleTaken,
			request.isWheelchairNeeded, detailedLegs = true, request.pageCursor
		)
		return mappingErrors {
			fun journeys(itineraries: List<Itinerary>) = itineraries.mapNotNull(mapper::journey)
				.map { it.between(request.origin, request.destination) }
			val journeys = journeys(response.itineraries)
			JourneyPage(
				if (request.departArrive == DepartArrive.ARRIVE) {
					journeys.sortedByDescending { it.end.epochMilliseconds }
				} else {
					journeys
				},
				journeys(response.direct),
				response.previousPageCursor.ifEmpty { null },
				response.nextPageCursor.ifEmpty { null }
			)
		}
	}

	/** The whole run of a vehicle, with all its stops. See [Leg.trimmedTo]. */
	@Throws(BimbaException::class, CancellationException::class)
	suspend fun trip(tripId: String): Leg {
		val leg = client.trip(tripId).legs.firstOrNull()
			?: throw BimbaException(ErrorKind.NOT_FOUND, 0, "trip $tripId has no legs", null)
		return mappingErrors { mapper.leg(leg) }
	}

	@Throws(BimbaException::class, CancellationException::class)
	suspend fun departures(request: DeparturesRequest): DepartureBoard {
		val response = client.stopTimes(
			request.stopId, request.time?.instant, request.limit, request.isExactStop, request.pageCursor
		)
		return mappingErrors {
			DepartureBoard(
				mapper.place(response.place),
				response.stopTimes.mapNotNull(mapper::departure),
				response.previousPageCursor.ifEmpty { null },
				response.nextPageCursor.ifEmpty { null }
			)
		}
	}

	/** Places called [text], best first, preferring those close to [near]. */
	@Throws(BimbaException::class, CancellationException::class)
	suspend fun findPlaces(text: String, near: GeoPoint?, stopsOnly: Boolean): List<Place> {
		val types = if (stopsOnly) listOf(LocationType.STOP) else LocationType.entries
		val matches = client.geocode(text, types, near)
		return mappingErrors { matches.map(mapper::place) }
	}

	/**
	 * Interprets whatever the user typed: a name, coordinates or a plus code.
	 * Fails with [ErrorKind.LOCATION_NEEDED] when a short plus code is given without
	 * [currentLocation], and with [ErrorKind.PLACE_NOT_RECOGNISED] when its town is unknown.
	 */
	@Throws(BimbaException::class, CancellationException::class)
	suspend fun search(text: String, currentLocation: GeoPoint?, stopsOnly: Boolean): List<Place> =
		when (val query = QueryParser.parse(text)) {
			is SearchQuery.Empty -> emptyList()
			is SearchQuery.Name -> findPlaces(query.text, currentLocation, stopsOnly)
			is SearchQuery.Position -> listOf(placeAt(query.point))
			is SearchQuery.ShortPlusCode -> placesAtPlusCode(
				query.code, currentLocation ?: throw BimbaException(
					ErrorKind.LOCATION_NEEDED, 0, "no location for the short plus code", null
				)
			)

			is SearchQuery.PlusCodeInPlace -> placesAtPlusCode(
				query.code, findPlaces(query.placeName, null, false).firstOrNull()?.position
					?: throw BimbaException(
						ErrorKind.PLACE_NOT_RECOGNISED, 0, "reference place of the plus code not found", null
					)
			)
		}

	private suspend fun placesAtPlusCode(code: String, reference: GeoPoint): List<Place> =
		listOfNotNull(QueryParser.resolve(code, reference)?.let { placeAt(it) })

	/** The closest address, or null when there is none, for example at sea. */
	@Throws(BimbaException::class, CancellationException::class)
	suspend fun addressAt(position: GeoPoint): Place? {
		val matches = client.reverseGeocode(position, listOf(LocationType.ADDRESS))
		return mappingErrors { matches.firstOrNull()?.let(mapper::place) }
	}

	/**
	 * A place for a point picked on the map, named with its plus code. The surrounding areas and the
	 * time zone come from the closest address; without it, or without a connection, they are missing.
	 */
	@Throws(CancellationException::class)
	suspend fun placeAt(position: GeoPoint): Place {
		val address = try {
			addressAt(position)
		} catch (_: BimbaException) {
			null
		}
		return Place.coordinate(
			QueryParser.plusCode(position), position, address?.timeZoneId ?: configuration.timeZoneId
		).copy(areas = address?.areas.orEmpty())
	}

	/** Stops in the visible part of the map; very large areas are cut to their centre. */
	@Throws(BimbaException::class, CancellationException::class)
	suspend fun stopsIn(area: GeoArea): List<Place> {
		val stops = client.stops(area.limitedTo(MAXIMUM_MAP_HEIGHT_METRES))
		return mappingErrors { stops.map(mapper::place).filter { it.kind == PlaceKind.STOP } }
	}

	/** At most [limit] stops within [radiusMetres], closest first. */
	@Throws(BimbaException::class, CancellationException::class)
	suspend fun stopsNear(position: GeoPoint, radiusMetres: Double, limit: Int): List<NearbyStop> =
		stopsIn(GeoArea.around(position, radiusMetres))
			.map { NearbyStop(it, position.distanceTo(it.position)) }
			.filter { it.distanceMetres <= radiusMetres }
			.sortedBy { it.distanceMetres }
			.take(limit.coerceAtLeast(0))

	/**
	 * All variants of the line [routeId] that serve [stop], for drawing its graph.
	 *
	 * This uses experimental MOTIS endpoints and downloads 1-3 MB, as the server cannot be asked for
	 * a single line. Keep the result while the user looks at the line, but do not store it.
	 */
	@Throws(BimbaException::class, CancellationException::class)
	suspend fun line(routeId: String, stop: Place): TransitLine {
		val area = GeoArea.around(stop.position, LINE_SEARCH_RADIUS_METRES)
		val routes = client.routes(area, LINE_SEARCH_ZOOM).routes
		val id = routes.flatMap { it.transitRoutes }.map { it.id }
			.filter { routeId == it || routeId.endsWith("_$it") }
			.maxByOrNull { it.length }
			?: throw lineNotFound(routeId)
		val feedPrefix = routeId.removeSuffix(id)
		val details = routes
			.filter { route -> route.transitRoutes.any { it.id == id } }
			.sortedByDescending { it.numStops }
			.take(MAXIMUM_LINE_PATTERNS)
			.chunked(PARALLEL_REQUESTS)
			.flatMap { chunk -> detailsOf(chunk) }
			.filter { response -> response.stops.any { it.stopId?.startsWith(feedPrefix) == true } }
		if (details.isEmpty()) throw lineNotFound(routeId)
		return mappingErrors {
			TransitLine.of(
				lineInfo(routeId, id, details.first().routes.first()),
				details.map { response ->
					LinePattern(
						response.stops.map(mapper::place),
						response.polylines.map { mapper.points(it.polyline) }
					)
				}
			) ?: throw lineNotFound(routeId)
		}
	}

	private suspend fun detailsOf(routes: List<RouteInfo>): List<RouteDetails200Response> =
		coroutineScope {
			routes.map { route -> async { detailsOf(route) } }.awaitAll().filterNotNull()
		}

	/** Null when the server has reloaded its data and no longer knows the index. */
	private suspend fun detailsOf(route: RouteInfo): RouteDetails200Response? = try {
		client.routeDetails(route.routeIdx).takeIf { it.routes.isNotEmpty() }
	} catch (e: BimbaException) {
		if (e.kind == ErrorKind.BAD_REQUEST || e.kind == ErrorKind.NOT_FOUND) null else throw e
	}

	private fun lineInfo(routeId: String, id: String, route: RouteInfo): LineInfo {
		val info = route.transitRoutes.firstOrNull { it.id == id }
		val name = info?.shortName?.ifBlank { info.longName }.orEmpty()
		return LineInfo(
			routeId, name, name, LineType.of(route.mode, null),
			RgbColour.fromHex(info?.color) ?: RgbColour.WHITE
		)
	}

	private fun lineNotFound(routeId: String) =
		BimbaException(ErrorKind.NOT_FOUND, 0, "line $routeId not found near the stop", null)

	/**
	 * Shares the vehicle's position with the crowdsourcing server at [address]. Call it only for
	 * [xyz.apiote.bimba.czwek.shared.companion.CompanionEffect.UploadPosition], which appears only
	 * with the user's consent.
	 */
	@Throws(BimbaException::class, CancellationException::class)
	suspend fun uploadPosition(
		address: String, tripId: String, position: GeoPoint, nowMilliseconds: Long
	) {
		mappingErrors {
			client.http.post(address) {
				contentType(ContentType.Application.Json)
				setBody(buildJsonObject {
					putJsonObject("position") {
						put("lat", position.latitude)
						put("lon", position.longitude)
					}
					put("motis_trip_id", tripId)
					put("timestamp", nowMilliseconds / 1000)
				}.toString())
			}.successfulText()
		}
	}
}
