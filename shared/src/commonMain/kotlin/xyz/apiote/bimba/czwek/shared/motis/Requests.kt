// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.motis

import xyz.apiote.bimba.czwek.shared.DepartArrive
import xyz.apiote.bimba.czwek.shared.model.Place
import xyz.apiote.bimba.czwek.shared.model.ZonedTime

/**
 * A search for journeys.
 *
 * @property time when to depart or arrive; null means now
 * @property pageCursor cursor from an earlier [xyz.apiote.bimba.czwek.shared.journey.JourneyPage]
 */
data class JourneyRequest(
	val origin: Place,
	val destination: Place,
	val time: ZonedTime?,
	val departArrive: DepartArrive,
	val isWheelchairNeeded: Boolean,
	val isBicycleTaken: Boolean,
	val pageCursor: String?
) {
	/** The same search for another page. */
	fun withPage(cursor: String): JourneyRequest = copy(pageCursor = cursor)

	companion object {
		/** Departing now, without special needs. */
		fun departingNow(origin: Place, destination: Place): JourneyRequest =
			JourneyRequest(origin, destination, null, DepartArrive.DEPART, false, false, null)
	}
}

/**
 * A request for a departure board.
 *
 * @property time the earliest departure; null means now
 * @property limit how many departures to ask for; the server may return more
 * @property isExactStop leaves out other platforms and nearby stops with a similar name
 * @property pageCursor cursor from an earlier [xyz.apiote.bimba.czwek.shared.model.DepartureBoard]
 */
data class DeparturesRequest(
	val stopId: String,
	val time: ZonedTime?,
	val limit: Int,
	val isExactStop: Boolean,
	val pageCursor: String?
) {
	/** The same board on another page. */
	fun withPage(cursor: String): DeparturesRequest = copy(pageCursor = cursor)

	companion object {
		const val DEFAULT_LIMIT = 12

		/** The next departures from the stop and its surroundings. */
		fun departingNow(stopId: String): DeparturesRequest =
			DeparturesRequest(stopId, null, DEFAULT_LIMIT, false, null)
	}
}
