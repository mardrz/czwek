// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared

import xyz.apiote.bimba.czwek.shared.journey.Journey
import xyz.apiote.bimba.czwek.shared.journey.Leg
import xyz.apiote.bimba.czwek.shared.journey.LegKind
import xyz.apiote.bimba.czwek.shared.journey.StepDirection
import xyz.apiote.bimba.czwek.shared.journey.WalkStep
import xyz.apiote.bimba.czwek.shared.model.Boarding
import xyz.apiote.bimba.czwek.shared.model.Departure
import xyz.apiote.bimba.czwek.shared.model.GeoPoint
import xyz.apiote.bimba.czwek.shared.model.LineInfo
import xyz.apiote.bimba.czwek.shared.model.LineType
import xyz.apiote.bimba.czwek.shared.model.Place
import xyz.apiote.bimba.czwek.shared.model.PlaceKind
import xyz.apiote.bimba.czwek.shared.model.RgbColour
import xyz.apiote.bimba.czwek.shared.model.StopCall
import xyz.apiote.bimba.czwek.shared.model.ZonedTime

internal const val WARSAW = "Europe/Warsaw"

/** 2027-01-04 08:00 UTC, which is 9:00 in Warsaw. */
internal const val START = 1_799_049_600_000L

/** About 111 m. */
internal const val THOUSANDTH = 0.001

internal fun minutes(count: Double): Long = START + (count * 60_000).toLong()

internal fun minutes(count: Int): Long = minutes(count.toDouble())

internal fun time(minute: Int) = ZonedTime(minutes(minute), WARSAW)

/** Points on the equator, where degrees are equally long in both directions. */
internal fun point(x: Double, y: Double = 0.0) = GeoPoint(y * THOUSANDTH, x * THOUSANDTH)

internal fun stop(name: String, x: Double = 0.0, id: String = "test_$name") = Place(
	PlaceKind.STOP, name, emptyList(), point(x), WARSAW, id, null, null, null, listOf(LineType.TRAM)
)

internal fun call(
	place: Place, arrival: Int?, departure: Int?, scheduled: Int? = departure ?: arrival,
	platform: String? = null
) = StopCall(
	place, arrival?.let(::time), scheduled?.let(::time), departure?.let(::time), scheduled?.let(::time),
	platform, platform, Boarding.POSSIBLE, isRealtime = true, isCancelled = false, emptyList()
)

internal val testLine = LineInfo("test_9", "9", "9", LineType.TRAM, RgbColour(0, 0x66, 0xcc))

internal fun ride(vararg calls: StopCall, shape: List<GeoPoint> = calls.map { it.place.position }): Leg {
	val start = calls.first().departureOrArrival!!
	val end = calls.last().arrivalOrDeparture!!
	return Leg(
		LegKind.TRANSIT, "trip", testLine, "Dębiec", "ZTM", calls.first(),
		calls.drop(1).dropLast(1), calls.last(), start, calls.first().scheduledDeparture ?: start, end,
		calls.last().scheduledArrival ?: end, start.secondsUntil(end), null, shape, emptyList(),
		emptyList(), isRealtime = true, isAdditionalService = false, isCancelled = false
	)
}

internal fun step(
	from: Double, to: Double, direction: StepDirection = StepDirection.CONTINUE, street: String = ""
) = WalkStep(direction, (to - from) * 111, street, 0.0, 0.0, listOf(point(from), point(to)))

internal fun walk(from: Int, to: Int, vararg steps: WalkStep): Leg {
	val origin = call(Place.coordinate("A", point(0.0), WARSAW), null, from)
	val destination = call(Place.coordinate("B", point(3.0), WARSAW), to, null)
	return Leg(
		LegKind.WALK, null, null, null, null, origin, emptyList(), destination, time(from), time(from),
		time(to), time(to), (to - from) * 60L, 333.0, steps.flatMap { it.shape }, steps.toList(),
		emptyList(), isRealtime = false, isAdditionalService = false, isCancelled = false
	)
}

internal fun journey(vararg legs: Leg) = Journey(
	"journey", legs.first().start, legs.last().end, legs.first().start.secondsUntil(legs.last().end),
	(legs.count { it.isTransit } - 1).coerceAtLeast(0), legs.toList()
)

internal fun departure(line: String, minute: Int, platform: String? = null) = Departure(
	"$line@$minute", "trip", call(stop("Rynek"), minute, minute, platform = platform),
	testLine.copy(name = line, shortName = line), "Dębiec", "ZTM", stop("Dębiec"),
	isCancelled = false, areBikesAllowed = false, isWheelchairAccessible = true
)
