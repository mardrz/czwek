// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.repo

import xyz.apiote.bimba.czwek.api.Time
import xyz.apiote.bimba.czwek.data.traffic.Place

data class StopTime(val place: Place, val arrival: Time?, val departure: Time?) {
	constructor(p: xyz.apiote.bimba.czwek.api.transitous.model.Place): this(
		Stop(p),
		p.arrival?.let {
			Time.fromOffsetTime(p.arrival, p.tz)
		},
		p.departure?.let {
			Time.fromOffsetTime(p.departure, p.tz)
		}
	)
}