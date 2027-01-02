// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.journey

import kotlinx.serialization.Serializable
import xyz.apiote.bimba.czwek.shared.model.GeoPoint
import xyz.apiote.bimba.czwek.shared.model.LineInfo
import xyz.apiote.bimba.czwek.shared.model.Place
import xyz.apiote.bimba.czwek.shared.model.ServiceAlert
import xyz.apiote.bimba.czwek.shared.model.StopCall
import xyz.apiote.bimba.czwek.shared.model.ZonedTime
import kotlin.math.abs

/** How a leg is travelled. */
enum class LegKind { WALK, BICYCLE, CAR, TRANSIT }

/** A journey found by the planner. It always has at least one leg. */
@Serializable
data class Journey(
	val id: String,
	val start: ZonedTime,
	val end: ZonedTime,
	val durationSeconds: Long,
	val transfers: Int,
	val legs: List<Leg>
) {
	val transitLegs: List<Leg>
		get() = legs.filter { it.isTransit }

	/** The leg in progress, or the next one between two legs. After the end, the last one. */
	fun legIndexAt(nowMilliseconds: Long): Int =
		legs.indexOfFirst { nowMilliseconds < it.end.epochMilliseconds }
			.let { if (it == -1) legs.lastIndex else it }

	/** A copy with the leg at [index] replaced; the same journey when there is no such leg. */
	fun withLeg(index: Int, leg: Leg): Journey {
		if (index !in legs.indices) return this
		val legs = legs.toMutableList().apply { set(index, leg) }
		return copy(
			legs = legs,
			start = if (index == 0) leg.start else start,
			end = if (index == legs.lastIndex) leg.end else end
		)
	}

	/**
	 * A copy that starts at [origin] and ends at [destination]. MOTIS calls ends that are not stops
	 * "START" and "END", and does not know their time zone.
	 */
	internal fun between(origin: Place, destination: Place): Journey {
		val first = legs.first()
		val started = if (first.origin.place.stopId != null) this else withLeg(0, first.startingAt(origin))
		val last = started.legs.last()
		if (last.destination.place.stopId != null) return started
		return started.withLeg(legs.lastIndex, last.endingAt(destination))
	}
}

/** One part of a journey, without a change of vehicle. A full trip is also represented as a leg. */
@Serializable
data class Leg(
	val kind: LegKind,
	val tripId: String?,
	val line: LineInfo?,
	val headsign: String?,
	val agencyName: String?,
	val origin: StopCall,
	val intermediateStops: List<StopCall>,
	val destination: StopCall,
	val start: ZonedTime,
	val scheduledStart: ZonedTime,
	val end: ZonedTime,
	val scheduledEnd: ZonedTime,
	val durationSeconds: Long,
	val distanceMetres: Double?,
	val shape: List<GeoPoint>,
	val steps: List<WalkStep>,
	val alerts: List<ServiceAlert>,
	val isRealtime: Boolean,
	val isAdditionalService: Boolean,
	val isCancelled: Boolean
) {
	val isTransit: Boolean
		get() = kind == LegKind.TRANSIT

	/** All calls in order, from the origin to the destination. Stop indices refer to this list. */
	val stops: List<StopCall>
		get() = listOf(origin) + intermediateStops + destination

	val lastStopIndex: Int
		get() = intermediateStops.size + 1

	fun isLastStop(index: Int): Boolean = index == lastStopIndex

	fun isPenultimateStop(index: Int): Boolean = index == lastStopIndex - 1

	/** The call at [index], or null when there is none. */
	fun stopAt(index: Int): StopCall? = stops.getOrNull(index)

	/**
	 * Index of the stop to present as current, or null once the leg is over. It moves on to the next
	 * stop when more than half of the running time has passed, and stays while the vehicle waits.
	 */
	fun currentStopIndexAt(nowMilliseconds: Long): Int? {
		val next = stops.indexOfFirst { call ->
			call.arrivalOrDeparture?.let { nowMilliseconds < it.epochMilliseconds } == true
		}
		if (next <= 0) return next.takeIf { it == 0 }
		val departed = stops[next - 1].departureOrArrival?.epochMilliseconds ?: return next
		val arrives = stops[next].arrivalOrDeparture?.epochMilliseconds ?: return next
		return if ((nowMilliseconds - departed) * 2 > arrives - departed) next else next - 1
	}

	internal fun startingAt(place: Place): Leg = copy(
		origin = origin.copy(place = place), start = start.inZone(place.timeZoneId),
		scheduledStart = scheduledStart.inZone(place.timeZoneId)
	)

	internal fun endingAt(place: Place): Leg = copy(
		destination = destination.copy(place = place), end = end.inZone(place.timeZoneId),
		scheduledEnd = scheduledEnd.inZone(place.timeZoneId)
	)

	/** Snaps a position to this leg's shape. */
	fun snap(position: GeoPoint): SnappedPosition = Path(shape).snap(position)

	/** Where the vehicle should be according to the times, or null when there is no shape. */
	fun vehiclePositionAt(nowMilliseconds: Long): GeoPoint? {
		if (shape.isEmpty()) return null
		val path = Path(shape)
		if (nowMilliseconds <= start.epochMilliseconds) return path.pointAt(0.0)
		if (nowMilliseconds >= end.epochMilliseconds) return path.pointAt(path.lengthMetres)
		var previousTime = start.epochMilliseconds
		var previousAlong = 0.0
		(intermediateStops + destination).forEachIndexed { i, call ->
			val along = if (i == intermediateStops.size) {
				path.lengthMetres
			} else {
				path.project(call.place.position, previousAlong)?.alongMetres ?: previousAlong
			}
			val arrival = call.arrivalOrDeparture?.epochMilliseconds ?: return@forEachIndexed
			if (nowMilliseconds < arrival) {
				val share = (nowMilliseconds - previousTime).coerceAtLeast(0).toDouble() /
						(arrival - previousTime).coerceAtLeast(1)
				return path.pointAt(previousAlong + (along - previousAlong) * share)
			}
			previousTime = call.departureOrArrival?.epochMilliseconds ?: arrival
			previousAlong = along
		}
		return path.pointAt(path.lengthMetres)
	}

	/**
	 * Cuts this full trip to the part that [section] covers, for refreshing a journey's leg.
	 * Platforms may have changed. Null when the trip no longer calls at one of the two stops.
	 */
	fun trimmedTo(section: Leg): Leg? {
		val stops = stops
		val from = stops.nearestCall(0, section.origin, section.scheduledStart) ?: return null
		val to = stops.nearestCall(from + 1, section.destination, section.scheduledEnd) ?: return null
		val start = stops[from].departureOrArrival ?: return null
		val end = stops[to].arrivalOrDeparture ?: return null
		return copy(
			origin = stops[from],
			intermediateStops = stops.subList(from + 1, to),
			destination = stops[to],
			start = start,
			scheduledStart = stops[from].scheduledDeparture ?: section.scheduledStart,
			end = end,
			scheduledEnd = stops[to].scheduledArrival ?: section.scheduledEnd,
			durationSeconds = start.secondsUntil(end),
			distanceMetres = section.distanceMetres,
			shape = shapeBetween(stops[from].place, stops[to].place).ifEmpty { section.shape },
			line = line ?: section.line,
			headsign = headsign ?: section.headsign
		)
	}

	private fun shapeBetween(from: Place, to: Place): List<GeoPoint> {
		val path = Path(shape)
		val start = path.project(from.position) ?: return emptyList()
		val end = path.project(to.position, start.alongMetres) ?: return emptyList()
		return path.section(start.alongMetres, end.alongMetres)
	}

	/** A trip can call at a stop twice, so the scheduled time decides between equal stops. */
	private fun List<StopCall>.nearestCall(first: Int, wanted: StopCall, scheduled: ZonedTime): Int? {
		val candidates = (first..lastIndex)
		val exact = candidates.filter { this[it].place.stopId == wanted.place.stopId }
		return exact.ifEmpty { candidates.filter { this[it].place.isSameStationAs(wanted.place) } }
			.minByOrNull { i ->
				val time = this[i].run { scheduledDeparture ?: scheduledArrival ?: departureOrArrival }
				time?.let { abs(it.epochMilliseconds - scheduled.epochMilliseconds) } ?: Long.MAX_VALUE
			}
	}
}

/** Result of planning. [directJourneys] use no public transport, usually a single walk. */
data class JourneyPage(
	val journeys: List<Journey>,
	val directJourneys: List<Journey>,
	val previousPageCursor: String?,
	val nextPageCursor: String?
)
