// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.repo

import android.os.Parcelable
import android.util.Log
import kotlinx.parcelize.Parcelize
import xyz.apiote.bimba.czwek.api.decode
import xyz.apiote.bimba.czwek.data.LegFlowItem
import xyz.apiote.bimba.czwek.data.traffic.Place
import xyz.apiote.bimba.czwek.data.traffic.Step
import xyz.apiote.bimba.czwek.units.DistanceUnit
import xyz.apiote.bimba.czwek.units.Metre
import xyz.apiote.bimba.czwek.units.Mps
import xyz.apiote.bimba.czwek.units.Second
import xyz.apiote.bimba.czwek.units.TimeUnit
import java.time.ZoneId
import java.time.ZonedDateTime

@Parcelize
data class Journey(
	val startTime: ZonedDateTime,
	val endTime: ZonedDateTime,
	val legs: List<Leg>,
	val duration: TimeUnit
) : Parcelable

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
	val shape: List<Position>,
	val isScheduled: Boolean,
	val isCanceled: Boolean,
	/* TODO
	val rental: Rental?,*/
	val steps: List<Step>,
) : Parcelable, LegFlowItem {
	companion object {
		fun fromTransitous(leg: xyz.apiote.bimba.czwek.api.transitous.model.Leg): Leg {
			val fromZone = leg.from.tz?.let { ZoneId.of(it) } ?: ZoneId.systemDefault()
			val toZone = leg.to.tz?.let { ZoneId.of(it) } ?: ZoneId.systemDefault()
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
				decode(leg.legGeometry.points, leg.legGeometry.precision),
				leg.scheduled,
				leg.cancelled == true,
				/*it.rental,*/
				leg.steps?.map { step ->
					Log.i("Companion", "raw step: $step")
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

	fun between(beginning: String, end: String): Leg {
		if (this.origin !is Stop && this.destination !is Stop) {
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
			java.time.Duration.between(
				newBeginning.event.departureTime!!,
				newEnd.event.arrivalTime!!
			).seconds.toDouble()
		)
		// TODO shape
		val leg = Leg(
			newBeginning.event, newEnd.event,
			newBeginning.place, newEnd.place,
			this.agencyName, null, newDuration, newIntermediateStops,
			shape, isScheduled, isCanceled, emptyList()
		)
		return leg
	}
}