// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.units

import xyz.apiote.bimba.czwek.shared.text.LocalisedText
import xyz.apiote.bimba.czwek.shared.text.TextArgument
import kotlin.test.Test
import kotlin.test.assertEquals

/** Writes a text as `key(arguments)`, with the plural quantity after `#`. */
private fun LocalisedText.show(): String = key + (quantity?.let { "#$it" } ?: "") +
		arguments.joinToString(",", "(", ")") {
			when (it) {
				is TextArgument.Text -> it.value
				is TextArgument.Number -> (kotlin.math.round(it.value * 1000) / 1000).let { value ->
					if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()
				}

				is TextArgument.SpokenDozenal -> "z${it.value}"
				is TextArgument.Nested -> it.text.show()
				else -> it.toString()
			}
		}

class UnitSystemTest {
	private fun UnitSystem.distance(metres: Double) = distance(metres, false).show()
	private fun UnitSystem.relative(seconds: Long) = duration(seconds, true, false).show()

	@Test
	fun metricDistance() {
		assertEquals("distance_in_m(999)", Metric.distance(999.9))
		assertEquals("distance_in_km(1)", Metric.distance(1000.0))
		assertEquals("distance_in_km(2.345)", Metric.distance(2345.0))
	}

	@Test
	fun imperialDistance() {
		assertEquals("distance_in_yd(109)", Imperial.distance(100.0))
		assertEquals("distance_in_mi(2)", Imperial.distance(3218.688))
	}

	@Test
	fun customaryDistance() {
		assertEquals("distance_in_ft(328)", UsCustomary.distance(100.0))
		assertEquals("distance_in_mi(1)", UsCustomary.distance(1609.344))
	}

	@Test
	fun spokenDistance() {
		assertEquals("distance_in_m_cd#1(1)", Metric.spokenDistance(1.0).show())
		assertEquals(
			"distance_in_two_units_cd(distance_in_km_cd#1(1),distance_in_m_cd#500(500))",
			Metric.spokenDistance(1500.0).show()
		)
		assertEquals("distance_in_km_cd#2(2)", Metric.spokenDistance(2000.0).show())
		assertEquals("distance_in_yd_cd#109(109)", Imperial.spokenDistance(100.0).show())
		assertEquals("distance_in_ft_cd#328(328)", UsCustomary.spokenDistance(100.0).show())
	}

	@Test
	fun speed() {
		assertEquals("speed_in_km_per_h(36)", Metric.speed(10.0, false).show())
		assertEquals("speed_in_mi_per_h(22.369)", Imperial.speed(10.0, false).show())
		assertEquals("speed_in_km_per_h_cd#36(36)", Metric.spokenSpeed(10.0).show())
	}

	@Test
	fun relativeTime() {
		assertEquals("time_in_min_future_less_than_one()", Metric.relative(0))
		assertEquals("time_in_min_future_less_than_one()", Metric.relative(59))
		assertEquals("time_in_min_future(1)", Metric.relative(60))
		assertEquals("time_in_h_min_future(1,1)", Metric.relative(3660))
		assertEquals("time_in_min_past(5)", Metric.relative(-300))
		assertEquals("time_in_h_min_past(2,0)", Metric.relative(-7200))
	}

	@Test
	fun aLateDepartureIsNeverInTheFuture() {
		assertEquals("time_in_min_past(1)", Metric.relative(-1))
		assertEquals("time_in_min_past(1)", Metric.relative(-59))
		assertEquals("time_in_min_past_cd#1(1)", Metric.spokenDuration(-30, true).show())
	}

	@Test
	fun duration() {
		assertEquals("time_in_min(0)", Metric.duration(30, false, false).show())
		assertEquals("time_in_h_min(1,30)", Metric.duration(5400, false, false).show())
		assertEquals("time_in_minutes#5(5)", Metric.spokenDuration(300, false).show())
		assertEquals(
			"time_in_h_min_future_cd(time_in_hours#1(1),time_in_minutes#30(30))",
			Metric.spokenDuration(5400, true).show()
		)
	}

	@Test
	fun tgmDistance() {
		assertEquals("distance_in_gf(338.2,)", Tgm(10).distance(100.0))
		assertEquals("distance_in_gf(1.691,³)", Tgm(10).distance(500.0))
		assertEquals("distance_in_gf(242·24,)", Tgm(12).distance(100.0))
		assertEquals("distance_in_gf(1·↋5,³)", Tgm(12).distance(1000.0))
		assertEquals("distance_in_gf(1·E5,³)", Tgm(12).distance(1000.0, true).show())
	}

	@Test
	fun tgmTime() {
		assertEquals("time_in_tm(1 6,³)", Tgm(12).relative(5400))
		assertEquals("time_in_tm(2,³)", Tgm(12).relative(600))
		assertEquals("time_in_tm_past(2,³)", Tgm(12).relative(-600))
		assertEquals("time_in_tm_duration(0·3,³)", Tgm(12).duration(75, false, false).show())
	}

	@Test
	fun spokenTgmTime() {
		assertEquals("time_in_dtm_future_cd#2(z2)", Tgm(12).spokenDuration(600, true).show())
		assertEquals("time_in_dtm_past_cd#2(z2)", Tgm(12).spokenDuration(-600, true).show())
		assertEquals("time_in_qtm_past_cd#1(z1)", Tgm(12).spokenDuration(-3600, true).show())
		assertEquals("time_in_10tm_cd#3456(3456)", Tgm(10).spokenDuration(600, false).show())
	}

	@Test
	fun tgmSpeed() {
		assertEquals("speed_in_vl(5.872)", Tgm(10).speed(10.0, false).show())
		assertEquals("speed_in_vl(5·↊56)", Tgm(12).speed(10.0, false).show())
		assertEquals("speed_in_vl_cd#5(z5)", Tgm(12).spokenSpeed(10.0).show())
	}

	@Test
	fun selectsTheSystem() {
		val region = RegionalMeasurement.UNITED_KINGDOM
		assertEquals(Metric, UnitSystem.forSetting("metric", region))
		assertEquals(UsCustomary, UnitSystem.forSetting("customary", region))
		assertEquals(Tgm(12), UnitSystem.forSetting("tgm12", region))
		assertEquals(Imperial, UnitSystem.forSetting("default", region))
		assertEquals(Imperial, UnitSystem.forSetting("locale", region))
		assertEquals(UsCustomary, UnitSystem.forSetting("default", RegionalMeasurement.UNITED_STATES))
		assertEquals(Metric, UnitSystem.forSetting("default", RegionalMeasurement.METRIC))
	}
}

class DozenalTest {
	private val digits = listOf(
		"zero", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten", "elv"
	)
	private val multipliers = listOf("", "zen", "duna", "trin", "quedra")

	@Test
	fun spells() {
		val expected = mapOf(
			0 to "zero", 1 to "one", 12 to "one zen", 144 to "one duna", 27 to "two zen three",
			328 to "two duna three zen four", 292 to "two duna four", 1728 + 11 to "one trin elv"
		)
		expected.forEach { (value, words) -> assertEquals(words, Dozenal.spell(value, digits, multipliers)) }
	}

	@Test
	fun spellsWithMissingWords() {
		assertEquals("", Dozenal.spell(0, emptyList(), emptyList()))
		assertEquals("one", Dozenal.spell(12, digits, emptyList()))
	}

	@Test
	fun formats() {
		assertEquals("↊", Dozenal.format(10.0, 2, false))
		assertEquals("E", Dozenal.format(11.0, 2, true))
		assertEquals("-1·6", Dozenal.format(-1.5, 2, false))
	}
}
