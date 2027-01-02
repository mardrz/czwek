// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.model

import kotlinx.serialization.Serializable

/** What a [Place] stands for. */
enum class PlaceKind { STOP, ADDRESS, POINT_OF_INTEREST, COORDINATE, CURRENT_LOCATION }

/**
 * Anywhere a journey can start or end.
 *
 * [name] is empty for [PlaceKind.CURRENT_LOCATION], which the UI should call "here" in its language.
 * [areas] goes from the smallest administrative area to the country. [platform] is
 * known for some stops only. [details] tells places with the same name apart: a description by the
 * operator, or the street or district of a found place.
 */
@Serializable
data class Place(
	val kind: PlaceKind,
	val name: String,
	val areas: List<String>,
	val position: GeoPoint,
	val timeZoneId: String,
	val stopId: String?,
	val parentStopId: String?,
	val stopCode: String?,
	val level: Double?,
	val lineTypes: List<LineType>,
	val platform: String? = null,
	val details: String? = null
) {
	/** For Swift, which does not see default arguments. */
	constructor(
		kind: PlaceKind, name: String, areas: List<String>, position: GeoPoint, timeZoneId: String,
		stopId: String?, parentStopId: String?, stopCode: String?, level: Double?,
		lineTypes: List<LineType>
	) : this(
		kind, name, areas, position, timeZoneId, stopId, parentStopId, stopCode, level, lineTypes,
		platform = null, details = null
	)

	/** [areas] ready to show under the name. */
	val areaText: String
		get() = areas.joinToString(", ")

	/** Stable identity for lists: the stop ID, or the coordinates when it is not a stop. */
	val id: String
		get() = stopId ?: position.toParameter()

	/** What MOTIS takes as an end of a journey. */
	internal val journeyParameter: String
		get() = stopId ?: (position.toParameter() + (level?.let { ",$it" } ?: ""))

	/** Whether both are the same stop, allowing for a change of platform. */
	internal fun isSameStationAs(other: Place): Boolean =
		(stopId != null && stopId == other.stopId) ||
				(parentStopId != null && parentStopId == other.parentStopId) ||
				(name.isNotEmpty() && name == other.name && position.distanceTo(other.position) < 1000)

	companion object {
		/** The user's position; [timeZoneId] is the device's zone. */
		fun currentLocation(position: GeoPoint, timeZoneId: String): Place =
			unnamed(PlaceKind.CURRENT_LOCATION, "", position, timeZoneId)

		/** A bare point on the map called [name], which can be a plus code. */
		fun coordinate(name: String, position: GeoPoint, timeZoneId: String): Place =
			unnamed(PlaceKind.COORDINATE, name, position, timeZoneId)

		private fun unnamed(kind: PlaceKind, name: String, position: GeoPoint, timeZoneId: String) =
			Place(kind, name, emptyList(), position, timeZoneId, null, null, null, null, emptyList())
	}
}

/** A stop with its distance from the user. */
data class NearbyStop(val place: Place, val distanceMetres: Double)

/** A line as shown on a chip. [name] can carry a trip number, [shortName] never does. */
@Serializable
data class LineInfo(
	val routeId: String?,
	val name: String,
	val shortName: String,
	val type: LineType,
	val colour: RgbColour
) {
	val textColour: RgbColour
		get() = colour.contrastingText
}

enum class AlertCause {
	UNKNOWN, OTHER, TECHNICAL_PROBLEM, STRIKE, DEMONSTRATION, ACCIDENT, HOLIDAY, WEATHER, MAINTENANCE,
	CONSTRUCTION, POLICE_ACTIVITY, MEDICAL_EMERGENCY, SPECIAL_EVENT
}

enum class AlertEffect {
	UNKNOWN, OTHER, NO_SERVICE, REDUCED_SERVICE, SIGNIFICANT_DELAYS, DETOUR, ADDITIONAL_SERVICE,
	MODIFIED_SERVICE, STOP_MOVED, NONE, ACCESSIBILITY_ISSUE
}

/** A notice published by the operator, in the operator's language. */
@Serializable
data class ServiceAlert(
	val header: String,
	val details: String,
	val url: String?,
	val cause: AlertCause,
	val effect: AlertEffect
)

/** Whether passengers may get on or off. [textKey] is null when there is nothing to say. */
enum class Boarding(val textKey: String?) {
	UNKNOWN(null),
	NOT_POSSIBLE("no_boarding"),
	BOARDING_ONLY("on_boarding"),
	ALIGHTING_ONLY("off_boarding"),
	POSSIBLE("boarding")
}

/** A vehicle calling at a stop, or simply being at a place at the ends of a walk. */
@Serializable
data class StopCall(
	val place: Place,
	val arrival: ZonedTime?,
	val scheduledArrival: ZonedTime?,
	val departure: ZonedTime?,
	val scheduledDeparture: ZonedTime?,
	val platform: String?,
	val scheduledPlatform: String?,
	val boarding: Boarding,
	val isRealtime: Boolean,
	val isCancelled: Boolean,
	val alerts: List<ServiceAlert>
) {
	internal val arrivalOrDeparture: ZonedTime?
		get() = arrival ?: departure

	internal val departureOrArrival: ZonedTime?
		get() = departure ?: arrival

	val isPlatformChanged: Boolean
		get() = platform != null && scheduledPlatform != null && platform != scheduledPlatform
}

/** One row of a departure board. */
data class Departure(
	val id: String,
	val tripId: String,
	val call: StopCall,
	val line: LineInfo,
	val headsign: String,
	val agencyName: String,
	val destination: Place,
	val isCancelled: Boolean,
	val areBikesAllowed: Boolean,
	val isWheelchairAccessible: Boolean
) {
	/** Departure, or arrival for a vehicle that ends its trip here. */
	val time: ZonedTime
		get() = call.departureOrArrival ?: ZonedTime(0, call.place.timeZoneId)

	val scheduledTime: ZonedTime
		get() = call.scheduledDeparture ?: call.scheduledArrival ?: time

	/**
	 * What platform filters compare: the number of the platform, or the ID of the stop when the
	 * timetable has no numbers, as each side of a street is a stop of its own.
	 */
	val platformKey: String
		get() = call.platform ?: call.place.id

	/** Whether the trip ends here, so nobody can board. */
	val isTerminusArrival: Boolean
		get() = call.departure == null
}

/** Departures from [stop], with cursors for fetching the neighbouring pages. */
data class DepartureBoard(
	val stop: Place?,
	val departures: List<Departure>,
	val previousPageCursor: String?,
	val nextPageCursor: String?
)
