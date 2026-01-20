// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.repo

import android.os.Parcelable
import android.util.Log
import kotlinx.parcelize.Parcelize
import org.osmdroid.util.GeoPoint
import xyz.apiote.bimba.czwek.api.decode
import xyz.apiote.bimba.czwek.data.LegFlowItem
import xyz.apiote.bimba.czwek.data.traffic.Place
import xyz.apiote.bimba.czwek.data.traffic.Step
import xyz.apiote.bimba.czwek.units.DistanceUnit
import xyz.apiote.bimba.czwek.units.Metre
import xyz.apiote.bimba.czwek.units.Mps
import xyz.apiote.bimba.czwek.units.Second
import xyz.apiote.bimba.czwek.units.TimeUnit
import java.time.Duration
import java.time.ZoneId
import java.time.ZonedDateTime

@Parcelize
data class Journey(
	val startTime: ZonedDateTime,
	val endTime: ZonedDateTime,
	val legs: List<Leg>,
	val duration: TimeUnit
) : Parcelable {
	fun selectCurrentLeg(): Int {
		val now = ZonedDateTime.now()

		legs.forEachIndexed { i, leg ->
			if (now.isAfter(leg.start.departureTime) && now.isBefore(leg.end.arrivalTime)) {
				return i
			}
		}

		return 0
	}

	fun updateLeg(leg: Leg, index: Int): Journey {
		return copy(legs = legs.toMutableList().apply {
			this[index] = leg
		})
	}
}

@Parcelize
data class Shape(
	private val points: List<Position>,
	val start: ZonedDateTime? = null,
	val end: ZonedDateTime? = null
) : Parcelable {
	operator fun get(i: Int) = points[i]
	fun isNotEmpty() = points.isNotEmpty()
	fun maxBy(selector: (Position) -> Double) = points.maxBy(selector)
	fun minBy(selector: (Position) -> Double) = points.minBy(selector)
	fun asGeoPoints(): List<GeoPoint> =
		points.map { GeoPoint(it.positionLatitude, it.positionLongitude) }

	// TODO fun snap

	// TODO interpolate between points
	fun interpolate(): Position {
		val now = ZonedDateTime.now()
		if (now.isBefore(start)) {
			return points[0]
		}
		if (now.isAfter(end)) {
			return points.last()
		}
		val shapeDuration = Duration.between(start, end)
		val upTillNow = Duration.between(start, now)
		val ratio = upTillNow.seconds.toFloat() / shapeDuration.seconds.toFloat()
		return points[(points.size * ratio).toInt()]
	}
}

@Parcelize
data class Leg(
	val start: Event,
	val end: Event,
	val origin: Place,
	val destination: Place,
	val agencyName: String?,
	val distance: DistanceUnit?,
	val duration: TimeUnit,
	val intermediateStops: List<StopTime>,
	// TODO make Shape
	val shape: List<Position>,
	val fullShape: Shape?,
	val isScheduled: Boolean,
	val isCanceled: Boolean,
	/* TODO
	val rental: Rental?,*/
	val steps: List<Step>,
) : Parcelable, LegFlowItem {
	companion object {
		fun fromTransitous(
			leg: xyz.apiote.bimba.czwek.api.transitous.model.Leg,
			shapeIsFull: Boolean = false
		): Leg {
			val fromZone = leg.from.tz?.let { ZoneId.of(it) } ?: ZoneId.systemDefault()
			val toZone = leg.to.tz?.let { ZoneId.of(it) } ?: ZoneId.systemDefault()
			val shape = decode(leg.legGeometry.points, leg.legGeometry.precision)
			val fullShape = if (shapeIsFull) {
				Shape(
					shape,
					leg.startTime.atZoneSameInstant(fromZone),
					leg.endTime.atZoneSameInstant(toZone)
				)
			} else {
				null
			}
			return Leg(
				Event(
					leg.tripId ?: "",
					null,
					null,
					leg.startTime.atZoneSameInstant(fromZone),
					leg.scheduledStartTime.atZoneSameInstant(fromZone),
					0u,
					leg.realTime,
					Vehicle(
						leg.tripId ?: "",
						Position(0.0, 0.0),
						0u,
						Mps(0),
						LineStub(
							leg.displayName ?: "",
							LineType.fromTransitous2(leg.mode, leg.routeType),
							Colour.fromHex(leg.routeColor),
							leg.routeShortName
						),
						leg.headsign ?: "",
						CongestionLevel.UNKNOWN,
						OccupancyStatus.UNKNOWN
					),
					boarding = Event.boardingFromTransitous(leg.from.pickupType, leg.from.dropoffType),
					alerts = leg.alerts?.map { alert ->
						Alert(alert)
					} ?: emptyList(),
					exact = true,
					terminusArrival = false,
					platform = leg.from.track,
					platformScheduled = leg.from.scheduledTrack
				),
				Event(
					leg.tripId ?: "",
					leg.endTime.atZoneSameInstant(toZone),
					leg.scheduledEndTime.atZoneSameInstant(toZone),
					null,
					null,
					0u,
					leg.realTime,
					Vehicle(
						leg.tripId ?: "",
						Position(0.0, 0.0),
						0u,
						Mps(0),
						LineStub(
							leg.displayName ?: "",
							LineType.fromTransitous2(leg.mode, leg.routeType),
							Colour.fromHex(leg.routeColor),
							leg.routeShortName
						),
						leg.headsign ?: "",
						CongestionLevel.UNKNOWN,
						OccupancyStatus.UNKNOWN
					),
					boarding = Event.boardingFromTransitous(leg.to.pickupType, leg.to.dropoffType),
					alerts = leg.alerts?.map { alert ->
						Alert(alert)
					} ?: emptyList(),
					exact = true,
					terminusArrival = false,
					platform = leg.to.track,
					platformScheduled = leg.to.scheduledTrack
				),
				Place.fromTransitousPlace(leg.from),
				Place.fromTransitousPlace(leg.to),
				leg.agencyName,
				leg.distance?.toDouble()?.let { distance -> Metre(distance) },
				Second(leg.duration),
				(leg.intermediateStops ?: emptyList()).map { stop -> StopTime(stop) },
				shape, fullShape,
				leg.scheduled,
				leg.cancelled == true,
				/*it.rental,*/
				leg.steps?.map { step ->
					Step(
						Step.Direction.of(step.relativeDirection),
						Metre(step.distance.toDouble()),
						step.fromLevel,
						step.toLevel,
						step.streetName,
						decode(step.polyline.points, step.polyline.precision),
					)
				} ?: emptyList(),
			)
		}
	}

	fun isTransit() = start.vehicle.Line.kind != LineType.WALK

	fun isLast(index: Int) = index == intermediateStops.lastIndex + 2
	fun isPenultimate(index: Int) = index == intermediateStops.lastIndex + 1

	fun getStopAt(stopIndex: Int): StopTime? {
		return when (stopIndex) {
			0 -> StopTime(origin, start)
			intermediateStops.lastIndex + 2 -> StopTime(destination, end)
			in Int.MIN_VALUE until 0 -> null
			in (intermediateStops.lastIndex + 3)..Int.MAX_VALUE -> null
			else -> intermediateStops[stopIndex - 1]
		}
	}

	fun selectCurrentStop(): Int? {
		// TODO use location and shape if present
		if (!isTransit()) {
			// TODO throw must be transit leg
		}


		val now = ZonedDateTime.now()
		val start = StopTime(origin, start)
		val end = StopTime(destination, end)

		var previousStopIndex: Int? = null
		val stops = listOf(start) + intermediateStops + listOf(end)
		stops.forEachIndexed { i, stopTime ->
			if (previousStopIndex == null && now.isBefore(
					stopTime.event.arrivalTime ?: stopTime.event.departureTime
				)
			) {
				previousStopIndex = i - 1
				return@forEachIndexed
			}
		}

		if (previousStopIndex == null) {
			Log.d(
				"Comp/JS/ann. testing",
				"now: $now, start: ${start.event.departureTime}, end: ${end.event.arrivalTime}; previous stop not found"
			)
			return null
		}

		val previousStop = if (previousStopIndex >= 0) {
			stops[previousStopIndex]
		} else {
			null
		}
		val nextStop = if (previousStopIndex + 1 <= stops.lastIndex) {
			stops[previousStopIndex + 1]
		} else {
			null
		}

		// TODO only if new current is further along than old current?
		if (previousStop == null) {
			val next = stops[previousStopIndex + 1].event.arrivalTime
				?: stops[previousStopIndex + 1].event.departureTime
			Log.d(
				"Comp/JS/ann. testing",
				"now: $now, previous: null, next: ${next}; selecting: ${stops[previousStopIndex + 1]}"
			)
			return previousStopIndex + 1
		}
		if (nextStop == null) {
			val previous =
				stops[previousStopIndex].event.arrivalTime ?: stops[previousStopIndex].event.departureTime
			Log.d(
				"Comp/JS/ann. testing",
				"now: $now, previous: ${previous}, next: null; selecting: ${stops[previousStopIndex]}"
			)
			return previousStopIndex
		}
		val stopsDelta =
			Duration.between(previousStop.event.departureTime, nextStop.event.arrivalTime)
		val timeFromPreviousStop = Duration.between(previousStop.event.departureTime, now)
		// TODO what should be the part driven — threshold to move to next step
		val previous = stops[previousStopIndex].event.departureTime
		val next = stops[previousStopIndex + 1].event.arrivalTime
		return if (stopsDelta.dividedBy(timeFromPreviousStop) < 2) {
			Log.d(
				"Comp/JS/ann. testing",
				"now: $now, previous: ${previous}, next: ${next}; stopsDelta [s]: ${stopsDelta.seconds}, fromPrevious: ${timeFromPreviousStop.seconds}; selecting [s]: ${stops[previousStopIndex + 1]}; divided: ${
					stopsDelta.dividedBy(timeFromPreviousStop)
				}; selecting: ${stops[previousStopIndex + 1]}"
			)
			previousStopIndex + 1
		} else {
			Log.d(
				"Comp/JS/ann. testing",
				"now: $now, previous: ${previous}, next: ${next}; stopsDelta [s]: ${stopsDelta.seconds}, fromPrevious: ${timeFromPreviousStop.seconds}; selecting [s]: ${stops[previousStopIndex + 1]}; divided: ${
					stopsDelta.dividedBy(timeFromPreviousStop)
				}; selecting: ${stops[previousStopIndex]}"
			)
			previousStopIndex
		}
	}

	fun between(beginning: String, end: String): Leg {
		if (!isTransit()) {
			// TODO throw must be transit leg
		}
		var newBeginning: StopTime? = null
		var newEnd: StopTime? = null
		val newIntermediateStops = mutableListOf<StopTime>()
		var copy = false

		if (beginning == (this.origin as Stop).id()) {
			newBeginning = StopTime(this.origin, this.start)
			copy = true
		}

		this.intermediateStops.forEach {
			if (beginning == (it.place as Stop).id()) {
				newBeginning =
					it.copy(event = it.event.copy(id = this.start.id, vehicle = this.start.vehicle))
				copy = true
			} else if (end == it.place.id()) {
				newEnd = it
				copy = false
			} else if (copy) {
				newIntermediateStops.add(it)
			}
		}

		if (end == (this.destination as Stop).id()) {
			newEnd = StopTime(this.destination, this.end)
		}

		if (newBeginning == null || newEnd == null) {
			throw IllegalStateException("beginning or end not found")
		}

		val newDuration = Second(
			Duration.between(
				newBeginning.event.departureTime!!,
				newEnd.event.arrivalTime!!
			).seconds.toDouble()
		)
		// TODO shape
		val leg = Leg(
			newBeginning.event, newEnd.event,
			newBeginning.place, newEnd.place,
			this.agencyName, null, newDuration, newIntermediateStops,
			shape, fullShape, isScheduled, isCanceled, emptyList()
		)
		return leg
	}

	// TODO join with Step.snapPosition()
	fun snapPosition(freePosition: Position): Pair<Position?, Boolean> {
		// TODO threshold
		var minDistance = 50f
		var minDistanceIndex = -1
		var minDistanceAbsolute = Float.MAX_VALUE
		var minDistanceAbsoluteIndex = -1
		shape.forEachIndexed { i, shapePoint ->
			val d = shapePoint.distanceTo(freePosition)
			if (d <= minDistance) {
				minDistance = d
				minDistanceIndex = i
				minDistanceAbsolute = d
				minDistanceAbsoluteIndex = i
			}
			if (d < minDistanceAbsolute) {
				minDistanceAbsolute = d
				minDistanceAbsoluteIndex = i
			}
		}

		return if (minDistanceIndex == -1) {
			if (minDistanceAbsoluteIndex == shape.lastIndex) {
				Pair(shape[minDistanceAbsoluteIndex], true)
			} else {
				Pair(null, false)
			}
		} else {
			Pair(shape[minDistanceIndex], minDistanceIndex == shape.lastIndex)
		}
	}

}