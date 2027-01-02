// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.motis

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import xyz.apiote.bimba.czwek.shared.DepartArrive
import xyz.apiote.bimba.czwek.shared.Fixtures
import xyz.apiote.bimba.czwek.shared.WARSAW
import xyz.apiote.bimba.czwek.shared.journey.LegKind
import xyz.apiote.bimba.czwek.shared.model.Boarding
import xyz.apiote.bimba.czwek.shared.model.GeoArea
import xyz.apiote.bimba.czwek.shared.model.GeoPoint
import xyz.apiote.bimba.czwek.shared.model.LineType
import xyz.apiote.bimba.czwek.shared.model.Place
import xyz.apiote.bimba.czwek.shared.model.PlaceKind
import xyz.apiote.bimba.czwek.shared.model.RgbColour
import xyz.apiote.bimba.czwek.shared.model.ZonedTime
import xyz.apiote.bimba.czwek.shared.search.QueryParser
import xyz.apiote.bimba.czwek.shared.stop
import xyz.apiote.bimba.czwek.shared.time
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MotisRepositoryTest {
	private val requests = mutableListOf<HttpRequestData>()
	private val centre = GeoPoint(52.4075, 16.918)
	private val here = Place.currentLocation(centre, WARSAW)

	private fun repository(
		configuration: MotisConfiguration = MotisConfiguration(
			"https://motis.test", "app.test", "1.2.3", listOf("pl"), "Europe/London"
		),
		handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData
	) = MotisRepository(configuration, MockEngine {
		requests.add(it)
		handler(it)
	})

	private fun MockRequestHandleScope.json(text: String, status: HttpStatusCode = HttpStatusCode.OK) =
		respond(text, status, headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()))

	private fun answering(text: String) = repository { json(text) }

	private fun parameter(name: String) = requests.last().url.parameters[name]

	private suspend fun failure(block: suspend () -> Unit) = assertFailsWith<BimbaException> { block() }

	@Test
	fun sendsUserAgentAndLanguageToTheConfiguredServer() = runTest {
		repository(MotisConfiguration(" https://motis.test/prefix/ ", "app.test", "1.2.3", listOf("pl", "en"), WARSAW)) {
			json("[]")
		}.findPlaces("Rynek", centre, false)
		val request = requests.single()
		assertEquals("motis.test", request.url.host)
		assertEquals("/prefix/api/v1/geocode", request.url.encodedPath)
		assertEquals(listOf("app.test/1.2.3 (https://bimba.app)"), request.headers.getAll(HttpHeaders.UserAgent))
		assertEquals("pl,en", parameter("language"))
		assertEquals("52.4075,16.918", parameter("place"))
	}

	@Test
	fun plansJourneys() = runTest {
		val page = answering(Fixtures.PLAN).planJourneys(JourneyRequest.departingNow(here, stop("B")))
		assertEquals("/api/v6/plan", requests.single().url.encodedPath)
		assertEquals("52.4075,16.918", parameter("fromPlace"))
		assertEquals("test_B", parameter("toPlace"))
		assertEquals("false", parameter("arriveBy"))
		assertEquals("FOOT", parameter("pedestrianProfile"))
		assertNull(parameter("time"))

		val journey = page.journeys.single()
		assertNotNull(page.nextPageCursor)
		assertEquals(23_400, journey.durationSeconds)
		assertEquals(1, journey.transfers)
		assertEquals(WARSAW, journey.start.timeZoneId)
		assertEquals(
			listOf(LegKind.WALK, LegKind.TRANSIT, LegKind.WALK, LegKind.TRANSIT, LegKind.WALK),
			journey.legs.map { it.kind }
		)
		val walk = journey.legs[0]
		assertNull(walk.line)
		assertEquals(4, walk.steps.size)
		assertEquals(2, walk.steps[0].shape.size)
		assertEquals(centre.latitude, walk.steps[0].shape[0].latitude, 0.001)
		assertFalse(walk.isAdditionalService)
		val train = journey.legs[1]
		assertEquals("PKM2", train.line?.shortName)
		assertEquals(LineType.TRAIN_REGIO, train.line?.type)
		assertEquals(RgbColour(0xea, 0x1a, 0x35), train.line?.colour)
		assertEquals("10 t. 52", train.origin.platform)
		assertEquals(23, train.start.hour)
		assertEquals(3, journey.legs[3].intermediateStops.size)
	}

	@Test
	fun endsOfAJourneyAreThoseAskedFor() = runTest {
		val there = Place.coordinate("there", centre, "Europe/Lisbon")
		val journey = answering(Fixtures.PLAN).planJourneys(JourneyRequest.departingNow(here, there))
			.journeys.single()
		assertEquals(here, journey.legs.first().origin.place)
		assertEquals(there, journey.legs.last().destination.place)
		assertEquals("Europe/Lisbon", journey.end.timeZoneId)
		assertEquals("Europe/Lisbon", journey.legs.last().scheduledEnd.timeZoneId)
		assertEquals(WARSAW, journey.start.timeZoneId)
		assertNotNull(journey.legs.first().destination.place.stopId)
	}

	@Test
	fun sendsAllPlanningOptions() = runTest {
		val arrival = assertNotNull(ZonedTime.fromLocal(2027, 1, 4, 9, 0, WARSAW))
		answering(Fixtures.PLAN).planJourneys(
			JourneyRequest(here, here.copy(level = 1.0), arrival, DepartArrive.ARRIVE, true, true, null)
				.withPage("LATER|1")
		)
		assertEquals("2027-01-04T08:00:00Z", parameter("time"))
		assertEquals("true", parameter("arriveBy"))
		assertEquals("WHEELCHAIR", parameter("pedestrianProfile"))
		assertEquals("true", parameter("requireBikeTransport"))
		assertEquals("LATER|1", parameter("pageCursor"))
		assertEquals("52.4075,16.918,1.0", parameter("toPlace"))
	}

	@Test
	fun trimsARealTripToTheJourney() = runTest {
		val train = answering(Fixtures.PLAN).planJourneys(JourneyRequest.departingNow(here, here))
			.journeys.single().legs[1]
		val trip = answering(Fixtures.TRIP).trip(assertNotNull(train.tripId))
		assertEquals(17, trip.stops.size)
		assertEquals("Zbąszynek", trip.headsign)
		val trimmed = assertNotNull(trip.trimmedTo(train))
		assertEquals(train.stops.map { it.place.stopId }, trimmed.stops.map { it.place.stopId })
		assertEquals(train.start, trimmed.start)
		assertEquals(train.end, trimmed.end)
		assertTrue(trimmed.shape.size in 2..<trip.shape.size)
	}

	@Test
	fun loadsDepartures() = runTest {
		val board = answering(Fixtures.STOP_TIMES).departures(DeparturesRequest.departingNow("stop"))
		assertEquals("stop", parameter("stopId"))
		assertEquals("12", parameter("n"))
		assertNull(parameter("radius"))
		assertEquals("Poznań Główny", board.stop?.name)
		assertNotNull(board.previousPageCursor)
		assertEquals(3, board.departures.map { it.id }.distinct().size)
		val first = board.departures[0]
		assertEquals("PKM1", first.line.shortName)
		assertEquals("pl-Polish-Trains_KW_PKM1", first.line.routeId)
		assertEquals("Gniezno", first.headsign)
		assertEquals("Gniezno", first.destination.name)
		assertEquals(Boarding.BOARDING_ONLY, first.call.boarding)
		assertTrue(first.call.isRealtime)
		assertFalse(first.isTerminusArrival)
		assertFalse(first.call.isPlatformChanged)
		assertEquals(listOf(15, 28), listOf(first.time.hour, first.time.minute))
	}

	@Test
	fun asksForOnePlatformOnly() = runTest {
		answering(Fixtures.STOP_TIMES).departures(DeparturesRequest("stop", time(0), 5, true, "LATER|1"))
		assertEquals("0", parameter("radius"))
		assertEquals("true", parameter("exactRadius"))
		assertEquals("2027-01-04T08:00:00Z", parameter("time"))
		assertEquals("LATER|1", parameter("pageCursor"))
	}

	@Test
	fun findsPlaces() = runTest {
		val (stop, parking) = answering(Fixtures.GEOCODE).findPlaces("most teatralny", null, false)
		assertEquals("STOP,ADDRESS,PLACE".split(",").toSet(), parameter("type")?.split(",")?.toSet())
		assertEquals(PlaceKind.STOP, stop.kind)
		assertEquals("pl-Poznań_5", stop.stopId)
		assertEquals("Poznań, Polska", stop.areaText)
		assertEquals(listOf(LineType.TRAM, LineType.BUS), stop.lineTypes)
		assertEquals(PlaceKind.POINT_OF_INTEREST, parking.kind)
		assertNull(parking.stopId)
	}

	@Test
	fun findsOnlyStops() = runTest {
		answering("[]").findPlaces("x", null, true)
		assertEquals("STOP", parameter("type"))
	}

	@Test
	fun namesAPointWithItsPlusCode() = runTest {
		val place = answering(Fixtures.REVERSE_GEOCODE).placeAt(centre)
		assertEquals("52.4075,16.918", parameter("place"))
		assertEquals(QueryParser.plusCode(centre), place.name)
		assertEquals("Poznań, Polska", place.areaText)
		assertEquals(WARSAW, place.timeZoneId)
		assertEquals(PlaceKind.COORDINATE, place.kind)
	}

	@Test
	fun handlesPointsWithoutAnAddress() = runTest {
		assertNull(answering("[]").addressAt(GeoPoint(0.0, -30.0)))
		assertEquals("Europe/London", answering("[]").placeAt(GeoPoint(0.0, -30.0)).timeZoneId)
		assertEquals(centre, repository { throw IOException("offline") }.placeAt(centre).position)
	}

	@Test
	fun searchUnderstandsEveryKindOfQuery() = runTest {
		val repository = repository {
			json(if ("reverse" in it.url.encodedPath) Fixtures.REVERSE_GEOCODE else Fixtures.GEOCODE)
		}
		val code = QueryParser.plusCode(centre)
		assertEquals(2, repository.search("most", null, false).size)
		assertEquals(emptyList(), repository.search(" ", null, false))
		assertEquals(centre, repository.search("52.4075, 16.918", null, false).single().position)
		assertEquals(code, repository.search(code.drop(4), GeoPoint(52.4, 16.9), false).single().name)
		assertEquals(code, repository.search("${code.drop(4)} Poznań", null, false).single().name)
		assertEquals(ErrorKind.LOCATION_NEEDED, failure { repository.search(code.drop(4), null, false) }.kind)
		assertEquals(
			ErrorKind.PLACE_NOT_RECOGNISED,
			failure { answering("[]").search("${code.drop(4)} Nowhere", null, false) }.kind
		)
	}

	@Test
	fun tellsPlacesWithTheSameNameApart() = runTest {
		fun match(name: String, district: String, more: String = "") =
			"""{"type":"PLACE","tokens":[],"name":"$name","id":"$name$district","lat":52.4,"lon":16.9,"score":1.0,
			"areas":[{"name":"Polska","adminLevel":2.0,"matched":false},
			{"name":"Poznań","adminLevel":8.0,"matched":false,"default":true},
			{"name":"$district","adminLevel":9.0,"matched":false}]$more}"""
		val places = answering(
			"[" + listOf(
				match("Most", "Jeżyce"), match("Most", "Stare Miasto", ""","street":"Fredry","houseNumber":"1""""),
				match("Rondo", "Łazarz")
			).joinToString() + "]"
		).findPlaces("o", null, false)
		assertEquals(listOf("Jeżyce", "Fredry 1", null), places.map { it.details })
		assertEquals(listOf("Poznań, Polska"), places.map { it.areaText }.distinct())
	}

	@Test
	fun loadsStopsInTheVisibleArea() = runTest {
		val stops = answering(Fixtures.MAP_STOPS).stopsIn(GeoArea(52.4, 16.9, 52.41, 16.93))
		assertEquals("52.4,16.93", parameter("min"))
		assertEquals("52.41,16.9", parameter("max"))
		assertEquals(3, stops.size)
		assertEquals("ZAME01", stops[0].stopCode)
	}

	@Test
	fun keepsPlatformAndDescriptionOfStops() = runTest {
		val stops = answering(
			"""[{"name":"U Amo-Str.","stopId":"a","lat":52.5,"lon":13.3,"track":"1","description":"U Gleis 1"},
			{"name":"Zamek","stopId":"b","lat":52.5,"lon":13.3,"track":"","description":" "}]"""
		).stopsIn(GeoArea(52.4, 13.2, 52.6, 13.4))
		assertEquals(listOf("1", null), stops.map { it.platform })
		assertEquals(listOf("U Gleis 1", null), stops.map { it.details })
	}

	@Test
	fun sortsNearbyStopsAndDropsTheCornersOfTheBox() = runTest {
		val repository = answering(Fixtures.MAP_STOPS)
		val stops = repository.stopsNear(centre, 500.0, 2)
		assertEquals(2, stops.size)
		assertTrue(stops[0].distanceMetres <= stops[1].distanceMetres)
		assertTrue(repository.stopsNear(centre, 1.0, 12).isEmpty())
	}

	@Test
	fun buildsTheLineGraph() = runTest {
		val details = mapOf(
			"1614731" to Fixtures.ROUTE_TO_PIATKOWSKA, "1614732" to Fixtures.ROUTE_TO_PIATKOWSKA_SHORT,
			"1614721" to Fixtures.ROUTE_TO_FRANOWO, "1614733" to Fixtures.ROUTE_TO_UNII_LUBELSKIEJ
		)
		val line = repository {
			json(
				if (it.url.encodedPath.endsWith("/routes")) Fixtures.ROUTES
				else details.getValue(it.url.parameters["routeIdx"]!!)
			)
		}.line("pl-Poznań_11", stop("Zamek"))
		assertEquals(5, requests.size)
		assertEquals("11", line.line.shortName)
		assertEquals(LineType.TRAM, line.line.type)
		assertEquals("pl-Poznań_11", line.line.routeId)
		assertEquals(
			setOf("Franowo" to "Piątkowska", "Piątkowska" to "Franowo"),
			line.directions.map { it.originName to it.destinationName }.toSet()
		)
		val toFranowo = line.directions.single { it.destinationName == "Franowo" }.graph
		assertEquals(
			setOf("Franowo", "Unii Lubelskiej"),
			toFranowo.nodes.filter { it.next.isEmpty() }.map { it.place.name }.toSet()
		)
		assertTrue(toFranowo.nodes.any { it.next.size == 2 })
		toFranowo.nodes.forEach { node -> node.next.forEach { assertTrue(toFranowo.nodes[it].layer > node.layer) } }
		assertTrue(line.directions.all { it.shapes.isNotEmpty() })
	}

	@Test
	fun reportsAMissingLine() = runTest {
		assertEquals(ErrorKind.NOT_FOUND, failure { answering(Fixtures.ROUTES).line("pl-Poznań_99", stop("A")) }.kind)
		val stale = repository {
			if (it.url.encodedPath.endsWith("/routes")) json(Fixtures.ROUTES)
			else json("""{"error":"invalid route index"}""", HttpStatusCode.BadRequest)
		}
		assertEquals(ErrorKind.NOT_FOUND, failure { stale.line("pl-Poznań_11", stop("A")) }.kind)
	}

	@Test
	fun lineOfAnotherFeedIsNotUsed() = runTest {
		val repository = repository {
			json(if (it.url.encodedPath.endsWith("/routes")) Fixtures.ROUTES else Fixtures.ROUTE_TO_FRANOWO)
		}
		assertEquals(ErrorKind.NOT_FOUND, failure { repository.line("de-Berlin_11", stop("A")) }.kind)
	}

	@Test
	fun uploadsPositions() = runTest {
		repository { json("", HttpStatusCode.Accepted) }
			.uploadPosition("https://crowd.test/submit", "a\"b", centre, 1_799_049_600_999)
		val request = requests.single()
		assertEquals(HttpMethod.Post, request.method)
		assertEquals("https://crowd.test/submit", request.url.toString())
		assertEquals("application/json", request.body.contentType.toString())
		assertEquals(
			"""{"position":{"lat":52.4075,"lon":16.918},"motis_trip_id":"a\"b","timestamp":1799049600}""",
			request.body.toByteArray().decodeToString()
		)
	}

	@Test
	fun mapsHttpStatuses() = runTest {
		val expected = mapOf(
			400 to ErrorKind.BAD_REQUEST, 401 to ErrorKind.UNAUTHORISED, 403 to ErrorKind.FORBIDDEN,
			404 to ErrorKind.NOT_FOUND, 406 to ErrorKind.NOT_ACCEPTABLE, 422 to ErrorKind.BAD_REQUEST,
			429 to ErrorKind.RATE_LIMITED, 500 to ErrorKind.SERVER, 503 to ErrorKind.SERVER,
			418 to ErrorKind.UNKNOWN
		)
		expected.forEach { (status, kind) ->
			val error = failure {
				repository { json("<html>", HttpStatusCode.fromValue(status)) }.trip("x")
			}
			assertEquals(kind, error.kind)
			assertEquals(status, error.statusCode)
		}
	}

	@Test
	fun mapsOtherFailures() = runTest {
		assertEquals(ErrorKind.SERVER, failure { repository { throw IOException("reset") }.trip("x") }.kind)
		assertEquals(ErrorKind.UNKNOWN, failure { repository { error("bug") }.trip("x") }.kind)
		assertEquals(ErrorKind.INVALID_RESPONSE, failure { answering("<html>").trip("x") }.kind)
		assertEquals(ErrorKind.INVALID_RESPONSE, failure { answering("{}").trip("x") }.kind)
		assertEquals(
			ErrorKind.INVALID_SERVER_ADDRESS, failure {
				repository(MotisConfiguration("https://motis.test:port", "a", "1", emptyList(), WARSAW)) { json("") }
					.trip("x")
			}.kind
		)
	}

	@Test
	fun cancellationIsNotAnError() = runTest {
		assertFailsWith<CancellationException> {
			repository { throw CancellationException("stop") }.trip("x")
		}
	}

	@Test
	fun toleratesANewerServer() = runTest {
		val stops = answering(
			Fixtures.MAP_STOPS.replace("\"TRAM\"", "\"HOVERCRAFT\"").replace("\"TRANSIT\"", "\"PORTAL\"")
				.replace("\"stopCode\"", "\"addition\":{\"a\":[1]},\"stopCode\"")
		).stopsIn(GeoArea(52.4, 16.9, 52.41, 16.93))
		assertEquals(listOf(LineType.MISC), stops[2].lineTypes)
	}
}
