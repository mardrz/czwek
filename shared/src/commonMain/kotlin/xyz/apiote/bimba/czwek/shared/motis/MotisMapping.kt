// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.motis

import xyz.apiote.bimba.czwek.shared.api.transitous.model.Area
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Direction
import xyz.apiote.bimba.czwek.shared.api.transitous.model.EncodedPolyline
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Itinerary
import xyz.apiote.bimba.czwek.shared.api.transitous.model.LocationType
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Match
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Mode
import xyz.apiote.bimba.czwek.shared.api.transitous.model.PickupDropoffType
import xyz.apiote.bimba.czwek.shared.api.transitous.model.StepInstruction
import xyz.apiote.bimba.czwek.shared.api.transitous.model.StopTime
import xyz.apiote.bimba.czwek.shared.api.transitous.model.TimestampReason
import xyz.apiote.bimba.czwek.shared.api.transitous.model.WheelchairAccessibility
import xyz.apiote.bimba.czwek.shared.journey.Journey
import xyz.apiote.bimba.czwek.shared.journey.Leg
import xyz.apiote.bimba.czwek.shared.journey.LegKind
import xyz.apiote.bimba.czwek.shared.journey.StepDirection
import xyz.apiote.bimba.czwek.shared.journey.WalkStep
import xyz.apiote.bimba.czwek.shared.model.AlertCause
import xyz.apiote.bimba.czwek.shared.model.AlertEffect
import xyz.apiote.bimba.czwek.shared.model.Boarding
import xyz.apiote.bimba.czwek.shared.model.Departure
import xyz.apiote.bimba.czwek.shared.model.GeoPoint
import xyz.apiote.bimba.czwek.shared.model.LineInfo
import xyz.apiote.bimba.czwek.shared.model.LineType
import xyz.apiote.bimba.czwek.shared.model.Place
import xyz.apiote.bimba.czwek.shared.model.PlaceKind
import xyz.apiote.bimba.czwek.shared.model.Polyline
import xyz.apiote.bimba.czwek.shared.model.RgbColour
import xyz.apiote.bimba.czwek.shared.model.ServiceAlert
import xyz.apiote.bimba.czwek.shared.model.StopCall
import xyz.apiote.bimba.czwek.shared.model.ZonedTime
import kotlin.time.Instant
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Alert as MotisAlert
import xyz.apiote.bimba.czwek.shared.api.transitous.model.AlertCause as MotisAlertCause
import xyz.apiote.bimba.czwek.shared.api.transitous.model.AlertEffect as MotisAlertEffect
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Leg as MotisLeg
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Place as MotisPlace

private const val COUNTRY_ADMIN_LEVEL = 2.0

/** Names of the areas that tell places apart, from the smallest one to the country. */
internal fun List<Area>.distinguishingNames(): List<String> =
	filter { it.default == true || it.unique == true || it.adminLevel == COUNTRY_ADMIN_LEVEL }
		.sortedByDescending { it.adminLevel }
		.map { it.name }
		.distinct()

/** Converts responses to domain models. [timeZoneId] is used where the server gives none. */
internal class MotisMapper(private val timeZoneId: String) {
	/** Places of a search. Those that share their name and areas get their street or district, too. */
	fun places(matches: List<Match>): List<Place> {
		val places = matches.map(::place)
		val counts = places.groupingBy { it.name to it.areas }.eachCount()
		return places.zip(matches) { place, match ->
			if (counts.getValue(place.name to place.areas) == 1) place
			else place.copy(details = street(match) ?: district(match))
		}
	}

	private fun street(match: Match): String? =
		listOfNotNull(match.street, match.houseNumber).joinToString(" ")
			.takeIf { it.isNotBlank() && it != match.name }

	private fun district(match: Match): String? =
		match.areas.maxByOrNull { it.adminLevel }?.name
			?.takeIf { it !in match.areas.distinguishingNames() }

	fun place(match: Match): Place {
		val isStop = match.type == LocationType.STOP
		return Place(
			kind = when (match.type) {
				LocationType.STOP -> PlaceKind.STOP
				LocationType.ADDRESS -> PlaceKind.ADDRESS
				LocationType.PLACE -> PlaceKind.POINT_OF_INTEREST
			},
			name = match.name,
			areas = match.areas.distinguishingNames(),
			position = GeoPoint(match.lat, match.lon),
			timeZoneId = match.tz ?: timeZoneId,
			stopId = match.id.takeIf { isStop },
			parentStopId = null,
			stopCode = null,
			level = match.level,
			lineTypes = lineTypes(match.modes)
		)
	}

	fun place(place: MotisPlace): Place = Place(
		kind = if (place.stopId != null) PlaceKind.STOP else PlaceKind.COORDINATE,
		name = place.name,
		areas = emptyList(),
		position = GeoPoint(place.lat, place.lon),
		timeZoneId = place.tz ?: timeZoneId,
		stopId = place.stopId,
		parentStopId = place.parentId,
		stopCode = place.stopCode,
		level = place.level,
		lineTypes = lineTypes(place.modes),
		platform = place.track?.ifBlank { null },
		details = place.description?.ifBlank { null }
	)

	private fun lineTypes(modes: List<Mode>?): List<LineType> =
		modes.orEmpty().map { LineType.of(it, null) }.distinct()

	fun departure(time: StopTime): Departure? {
		if (time.place.departure == null && time.place.arrival == null) return null
		val call = call(time.place, time.realTime)
		return Departure(
			id = "${time.tripId}@${time.place.stopId}@" +
					(call.scheduledDeparture ?: call.scheduledArrival ?: call.departureOrArrival)?.epochMilliseconds,
			tripId = time.tripId,
			call = call,
			line = LineInfo(
				routeId = time.routeId,
				name = time.routeShortName.ifBlank { time.displayName },
				shortName = time.routeShortName.ifBlank { time.displayName },
				type = LineType.of(time.mode, time.routeType),
				colour = RgbColour.fromHex(time.routeColor) ?: RgbColour.WHITE
			),
			headsign = time.headsign,
			agencyName = time.agencyName,
			destination = place(time.tripTo),
			isCancelled = time.cancelled || time.tripCancelled,
			areBikesAllowed = time.bikesAllowed,
			isWheelchairAccessible = time.wheelchairAccessible == WheelchairAccessibility.ACCESSIBLE
		)
	}

	private fun call(place: MotisPlace, isRealtime: Boolean): StopCall {
		val zone = place.tz ?: timeZoneId
		fun Instant?.zoned() = this?.let { ZonedTime.of(it, zone) }
		return StopCall(
			place = place(place),
			arrival = place.arrival.zoned(),
			scheduledArrival = place.scheduledArrival.zoned(),
			departure = place.departure.zoned(),
			scheduledDeparture = place.scheduledDeparture.zoned(),
			platform = place.track,
			scheduledPlatform = place.scheduledTrack,
			boarding = boarding(place.pickupType, place.dropoffType),
			isRealtime = listOfNotNull(place.arrivalTimestampReason, place.departureTimestampReason)
				.takeIf { it.isNotEmpty() }?.any(::isRealtime) ?: isRealtime,
			isCancelled = place.cancelled == true,
			alerts = place.alerts.orEmpty().map(::alert)
		)
	}

	private fun isRealtime(reason: TimestampReason) = when (reason) {
		TimestampReason.NO_RT_DATA, TimestampReason.INCONSISTENT_RT -> false
		TimestampReason.OBSERVED, TimestampReason.PROPAGATED, TimestampReason.PREDICTED -> true
	}

	private fun boarding(pickup: PickupDropoffType?, dropoff: PickupDropoffType?): Boarding {
		if (pickup == null || dropoff == null) return Boarding.UNKNOWN
		return when (Pair(pickup == PickupDropoffType.NORMAL, dropoff == PickupDropoffType.NORMAL)) {
			Pair(true, true) -> Boarding.POSSIBLE
			Pair(true, false) -> Boarding.BOARDING_ONLY
			Pair(false, true) -> Boarding.ALIGHTING_ONLY
			else -> Boarding.NOT_POSSIBLE
		}
	}

	fun journey(itinerary: Itinerary): Journey? {
		val legs = itinerary.legs.map(::leg)
		if (legs.isEmpty()) return null
		return Journey(
			id = itinerary.id,
			start = ZonedTime.of(itinerary.startTime, legs.first().start.timeZoneId),
			end = ZonedTime.of(itinerary.endTime, legs.last().end.timeZoneId),
			durationSeconds = itinerary.duration.toLong(),
			transfers = itinerary.transfers,
			legs = legs
		)
	}

	fun leg(leg: MotisLeg): Leg {
		val kind = kind(leg)
		val fromZone = leg.from.tz ?: timeZoneId
		val toZone = leg.to.tz ?: timeZoneId
		val name = leg.displayName ?: leg.routeShortName
		return Leg(
			kind = kind,
			tripId = leg.tripId,
			line = if (kind == LegKind.TRANSIT) {
				LineInfo(
					routeId = leg.routeId,
					name = name.orEmpty(),
					shortName = leg.routeShortName ?: name.orEmpty(),
					type = LineType.of(leg.mode, leg.routeType),
					colour = RgbColour.fromHex(leg.routeColor) ?: RgbColour.WHITE
				)
			} else {
				null
			},
			headsign = leg.headsign,
			agencyName = leg.agencyName,
			origin = call(leg.from, leg.realTime),
			intermediateStops = leg.intermediateStops.orEmpty().map { call(it, leg.realTime) },
			destination = call(leg.to, leg.realTime),
			start = ZonedTime.of(leg.startTime, fromZone),
			scheduledStart = ZonedTime.of(leg.scheduledStartTime, fromZone),
			end = ZonedTime.of(leg.endTime, toZone),
			scheduledEnd = ZonedTime.of(leg.scheduledEndTime, toZone),
			durationSeconds = leg.duration.toLong(),
			distanceMetres = leg.distance,
			shape = points(leg.legGeometry),
			steps = leg.steps.orEmpty().map(::step),
			alerts = leg.alerts.orEmpty().map(::alert),
			isRealtime = leg.realTime,
			isAdditionalService = kind == LegKind.TRANSIT && !leg.scheduled,
			isCancelled = leg.cancelled == true
		)
	}

	private fun kind(leg: MotisLeg): LegKind = when (leg.mode) {
		Mode.WALK -> LegKind.WALK
		Mode.BIKE, Mode.RENTAL -> LegKind.BICYCLE
		Mode.CAR, Mode.HGV, Mode.CAR_PARKING, Mode.CAR_DROPOFF -> LegKind.CAR
		Mode.ODM, Mode.RIDE_SHARING, Mode.FLEX -> if (leg.tripId == null) LegKind.CAR else LegKind.TRANSIT
		else -> LegKind.TRANSIT
	}

	private fun step(step: StepInstruction) = WalkStep(
		direction = when (step.relativeDirection) {
			Direction.DEPART -> StepDirection.DEPART
			Direction.HARD_LEFT -> StepDirection.HARD_LEFT
			Direction.LEFT -> StepDirection.LEFT
			Direction.SLIGHTLY_LEFT -> StepDirection.SLIGHTLY_LEFT
			Direction.CONTINUE -> StepDirection.CONTINUE
			Direction.SLIGHTLY_RIGHT -> StepDirection.SLIGHTLY_RIGHT
			Direction.RIGHT -> StepDirection.RIGHT
			Direction.HARD_RIGHT -> StepDirection.HARD_RIGHT
			Direction.CIRCLE_CLOCKWISE -> StepDirection.CIRCLE_CLOCKWISE
			Direction.CIRCLE_COUNTERCLOCKWISE -> StepDirection.CIRCLE_COUNTERCLOCKWISE
			Direction.STAIRS -> StepDirection.STAIRS
			Direction.ELEVATOR -> StepDirection.ELEVATOR
			Direction.UTURN_LEFT -> StepDirection.UTURN_LEFT
			Direction.UTURN_RIGHT -> StepDirection.UTURN_RIGHT
		},
		distanceMetres = step.distance,
		streetName = step.streetName,
		fromLevel = step.fromLevel,
		toLevel = step.toLevel,
		shape = points(step.polyline)
	)

	fun points(polyline: EncodedPolyline): List<GeoPoint> =
		Polyline.decode(polyline.points, polyline.precision)

	private fun alert(alert: MotisAlert) = ServiceAlert(
		header = alert.headerText,
		details = alert.descriptionText,
		url = alert.url?.takeIf { it.isNotBlank() },
		cause = when (alert.cause) {
			MotisAlertCause.UNKNOWN_CAUSE, null -> AlertCause.UNKNOWN
			MotisAlertCause.OTHER_CAUSE -> AlertCause.OTHER
			MotisAlertCause.TECHNICAL_PROBLEM -> AlertCause.TECHNICAL_PROBLEM
			MotisAlertCause.STRIKE -> AlertCause.STRIKE
			MotisAlertCause.DEMONSTRATION -> AlertCause.DEMONSTRATION
			MotisAlertCause.ACCIDENT -> AlertCause.ACCIDENT
			MotisAlertCause.HOLIDAY -> AlertCause.HOLIDAY
			MotisAlertCause.WEATHER -> AlertCause.WEATHER
			MotisAlertCause.MAINTENANCE -> AlertCause.MAINTENANCE
			MotisAlertCause.CONSTRUCTION -> AlertCause.CONSTRUCTION
			MotisAlertCause.POLICE_ACTIVITY -> AlertCause.POLICE_ACTIVITY
			MotisAlertCause.MEDICAL_EMERGENCY -> AlertCause.MEDICAL_EMERGENCY
			MotisAlertCause.SPECIAL_EVENT -> AlertCause.SPECIAL_EVENT
		},
		effect = when (alert.effect) {
			MotisAlertEffect.UNKNOWN_EFFECT, null -> AlertEffect.UNKNOWN
			MotisAlertEffect.OTHER_EFFECT -> AlertEffect.OTHER
			MotisAlertEffect.NO_SERVICE -> AlertEffect.NO_SERVICE
			MotisAlertEffect.REDUCED_SERVICE -> AlertEffect.REDUCED_SERVICE
			MotisAlertEffect.SIGNIFICANT_DELAYS -> AlertEffect.SIGNIFICANT_DELAYS
			MotisAlertEffect.DETOUR -> AlertEffect.DETOUR
			MotisAlertEffect.ADDITIONAL_SERVICE -> AlertEffect.ADDITIONAL_SERVICE
			MotisAlertEffect.MODIFIED_SERVICE -> AlertEffect.MODIFIED_SERVICE
			MotisAlertEffect.STOP_MOVED -> AlertEffect.STOP_MOVED
			MotisAlertEffect.NO_EFFECT -> AlertEffect.NONE
			MotisAlertEffect.ACCESSIBILITY_ISSUE -> AlertEffect.ACCESSIBILITY_ISSUE
		}
	)
}
