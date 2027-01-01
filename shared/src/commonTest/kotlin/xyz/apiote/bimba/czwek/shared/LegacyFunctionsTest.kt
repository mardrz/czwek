// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.client.request.get
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDateTime
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Match
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Place
import xyz.apiote.bimba.czwek.shared.motis.BimbaException
import xyz.apiote.bimba.czwek.shared.motis.ErrorKind
import xyz.apiote.bimba.czwek.shared.motis.MotisConfiguration
import xyz.apiote.bimba.czwek.shared.search.QueryParser
import xyz.apiote.bimba.czwek.shared.model.GeoPoint
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

/** The functions that the Android dashboard uses. */
class LegacyFunctionsTest {
	private val configuration =
		MotisConfiguration("https://motis.test", "app.test", "1.2.3", emptyList(), WARSAW)
	private val code = QueryParser.plusCode(GeoPoint(52.4075, 16.918))

	private fun answering(text: String) = MockEngine { respond(text) }

	@Test
	fun clientSendsItsUserAgent() = runTest {
		val engine = answering("")
		motisClient("4.0.0", "app.test", engine).get("https://motis.test")
		assertEquals(
			"app.test/4.0.0 (https://bimba.app)", engine.requestHistory.single().headers[HttpHeaders.UserAgent]
		)
	}

	@Test
	fun journeysOmitAMissingLevel() = runTest {
		val engine = answering(Fixtures.PLAN)
		val from = Place(name = "", lat = 52.0, lon = 16.0)
		val itineraries = getJourneys(
			from, from.copy(stopId = "stop"), null, DepartArrive.DEPART, false, false, configuration, engine
		)
		val parameters = engine.requestHistory.single().url.parameters
		assertEquals("52.0,16.0", parameters["fromPlace"])
		assertEquals("stop", parameters["toPlace"])
		assertEquals("false", parameters["detailedLegs"])
		assertEquals(1, itineraries.size)
	}

	@Test
	fun geocodingReturnsGeneratedModels() = runTest {
		val matches: List<Match> = getGeocodeResults("most", false, configuration, answering(Fixtures.GEOCODE))
		assertEquals("Poznań, Polska", matches[0].description())
		assertEquals("pl-Poznań_5", matches[0].toPlace().stopId)
		assertNull(matches[1].toPlace().stopId)
	}

	@Test
	fun stopsUseTheCornersThatMotisExpects() = runTest {
		val engine = answering(Fixtures.MAP_STOPS)
		assertEquals(3, getStopsOnMap(1.0, 2.0, 3.0, 4.0, configuration, engine).size)
		val parameters = engine.requestHistory.single().url.parameters
		assertEquals("1.0,4.0", parameters["min"])
		assertEquals("2.0,3.0", parameters["max"])
	}

	@Test
	fun nothingFoundIsATypedError() = runTest {
		val error = assertFailsWith<BimbaException> {
			getReverseGeocodeResults(0.0, -30.0, true, configuration, answering("[]"))
		}
		assertEquals(ErrorKind.NOT_FOUND, error.kind)
	}

	@Test
	fun positionAtSeaHasOnlyAPlusCode() = runTest {
		val place = Place.fromPosition(
			52.4075, 16.918, configuration = configuration, engine = answering("[]")
		)
		assertEquals(code, place.name)
		assertNull(place.description)
	}

	@Test
	fun positionNamesTheAreasNextToAShortCode() = runTest {
		suspend fun name(anchorLat: Double) = Place.fromPosition(
			52.4075, 16.918, anchorLat, 16.9, configuration, answering(Fixtures.REVERSE_GEOCODE)
		).name
		assertEquals("${code.drop(4)} Poznań, Polska", name(52.3))
		assertEquals(code, name(-10.0))
	}

	@Test
	fun positionPassesOtherErrorsOn() = runTest {
		val engine = MockEngine { respondError(HttpStatusCode.BadGateway) }
		assertFailsWith<BimbaException> {
			Place.fromPosition(52.4075, 16.918, configuration = configuration, engine = engine)
		}
	}

	@Test
	fun countsLocalDays() {
		fun time(day: Int, hour: Int) = ZonedDateTime(LocalDateTime(2027, 1, day, hour, 30), WARSAW)
		assertEquals(0, time(4, 1).daysSince(time(4, 0)))
		assertEquals(1, time(5, 0).daysSince(time(4, 23)))
		assertEquals("00:30", time(5, 0).formatTime())
	}
}
