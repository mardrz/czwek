// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.search

import xyz.apiote.bimba.czwek.shared.model.GeoPoint
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class QueryParserTest {
	private fun assertPosition(latitude: Double, longitude: Double, text: String) {
		val point = assertIs<SearchQuery.Position>(QueryParser.parse(text), text).point
		assertEquals(latitude, point.latitude, 0.0001, text)
		assertEquals(longitude, point.longitude, 0.0001, text)
	}

	@Test
	fun recognisesDecimalDegrees() {
		listOf("52.395,16.895", "52.395, 16.895", "52.395 16.895", " +52.395 ,  16.895 ")
			.forEach { assertPosition(52.395, 16.895, it) }
		assertPosition(-33.0, -58.5, "-33,-58.5")
	}

	@Test
	fun recognisesDegreesMinutesAndSeconds() {
		assertPosition(52.395, 16.895, """52° 23' 42" N 16° 53' 42" E""")
		assertPosition(-52.395, -16.895, """52°23'42"S, 16°53'42"W""")
		assertPosition(52.395, 16.895, "52°23′42″N 16°53′42.0″E")
	}

	@Test
	fun coordinatesOutOfRangeAreAName() {
		assertEquals(SearchQuery.Name("100, 200"), QueryParser.parse("100, 200"))
		assertEquals(
			SearchQuery.Name("""52° 73' 42" N 16° 53' 42" E"""),
			QueryParser.parse("""52° 73' 42" N 16° 53' 42" E""")
		)
	}

	@Test
	fun recognisesPlusCodes() {
		val code = QueryParser.plusCode(GeoPoint(52.395, 16.895))
		assertPosition(52.395, 16.895, code)
		assertPosition(52.395, 16.895, code.lowercase())
		val short = code.drop(4)
		assertEquals(SearchQuery.ShortPlusCode(short), QueryParser.parse(short))
		assertEquals(SearchQuery.PlusCodeInPlace(short, "Poznań, Polska"), QueryParser.parse("$short Poznań, Polska"))
		assertEquals(SearchQuery.PlusCodeInPlace(short, "Poznań"), QueryParser.parse("$short,  Poznań"))
	}

	@Test
	fun resolvesShortCodesUsingBothCoordinates() {
		val short = QueryParser.plusCode(GeoPoint(52.395, 16.895)).drop(4)
		val point = assertNotNull(QueryParser.resolve(short, GeoPoint(52.41, 16.93)))
		assertEquals(52.395, point.latitude, 0.0001)
		assertEquals(16.895, point.longitude, 0.0001)
		assertNull(QueryParser.resolve("Rynek", point))
	}

	@Test
	fun everythingElseIsAName() {
		listOf("Rynek 12", "os. Lecha", "C++", "+", "12").forEach {
			assertEquals(SearchQuery.Name(it), QueryParser.parse(it))
		}
		assertEquals(SearchQuery.Empty, QueryParser.parse("  "))
	}
}
