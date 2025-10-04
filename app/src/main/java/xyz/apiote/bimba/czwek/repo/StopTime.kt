// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.repo

import xyz.apiote.bimba.czwek.api.Time
import xyz.apiote.bimba.czwek.data.traffic.Place
import xyz.apiote.bimba.czwek.units.Mps

data class StopTime(val place: Place, val event: Event) {
	constructor(p: xyz.apiote.bimba.czwek.api.transitous.model.Place) : this(
		Stop(p),
		Event(
			"",
			p.arrival?.let {
				Time.fromOffsetTime(it, p.tz)
			},
			p.scheduledArrival?.let {
				Time.fromOffsetTime(it, p.tz)
			},
			p.departure?.let {
				Time.fromOffsetTime(it, p.tz)
			},
			p.scheduledDeparture?.let {
				Time.fromOffsetTime(it, p.tz)
			},
			0u,
			false,
			Vehicle(
				"",
				Position(0.0, 0.0),
				0u,
				Mps(0),
				LineStub("", LineType.MISC, Colour(0u, 0u, 0u)),
				"",
				CongestionLevel.UNKNOWN,
				OccupancyStatus.UNKNOWN
			),
			Event.boardingFromTransitous(p.pickupType, p.dropoffType),
			emptyList<Alert>(),
			true,
			false, // TODO
			p.track,
			p.scheduledTrack
		)
	)
}