// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.repo

import xyz.apiote.bimba.czwek.units.TimeUnit
import java.time.ZonedDateTime

class Journey(val startTime: ZonedDateTime, val endTime: ZonedDateTime, val legs: List<Leg>) {
}

interface Leg {
	fun origin(): Stop
	fun destination(): Stop
	fun duration(): TimeUnit
	// TODO shape
}

class TransitLeg(): Leg {
	override fun origin(): Stop {
		TODO("Not yet implemented")
	}

	override fun destination(): Stop {
		TODO("Not yet implemented")
	}

	override fun duration(): TimeUnit {
		TODO("Not yet implemented")
	}

}

class StopsLeg(): Leg {
	override fun origin(): Stop {
		TODO("Not yet implemented")
	}

	override fun destination(): Stop {
		TODO("Not yet implemented")
	}

	override fun duration(): TimeUnit {
		TODO("Not yet implemented")
	}

}