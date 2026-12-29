// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared

import io.ktor.client.call.body
import xyz.apiote.bimba.czwek.shared.api.transitous.api.RoutingApi
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Itinerary
import xyz.apiote.bimba.czwek.shared.api.transitous.model.PedestrianProfile
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Place
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Plan200Response
import kotlin.time.Instant

data class JourneyParamsState(
	val origin: Place?, val destination: Place?,
	val departArrive: DepartArrive,
	val bicycle: Boolean, val accessible: Boolean
)

suspend fun getJourneys(
	from: Place,
	to: Place,
	time: Instant?,
	departArrive: DepartArrive,
	bicycle: Boolean,
	accessible: Boolean
): List<Itinerary> {
	val client = motisClient(
		"4.0.0", "xyz.apiote.bimba.czwek"
	) // TODO applicationID from application
	// TODO languages
	// TODO cache
	// try {
	return RoutingApi(
		baseUrl = "https://api.transitous.org", // TODO from settings
		httpClient = client
	).plan(
		from.stopId ?: "${from.lat},${from.lon},${from.level}",
		to.stopId ?: "${to.lat},${to.lon},${to.level}",
		time = time,
		arriveBy = departArrive == DepartArrive.ARRIVE,
		requireBikeTransport = bicycle,
		pedestrianProfile = if (accessible) PedestrianProfile.WHEELCHAIR else PedestrianProfile.FOOT,
		detailedLegs = false
	).response.body<Plan200Response>().itineraries

	// TODO catch exceptions
	/*} catch (e: ServerException) {		/*
		emit(
			TransientException(
				e.message,
				Error(e.statusCode, R.string.error_50x, R.drawable.error_server)
			)
		)
		*/
	} catch (e: ClientException) {		/*
		emit(
			xyz.apiote.bimba.czwek.data.exceptions.ClientException(
				e.message,
				Error(e.statusCode, R.string.error, R.drawable.error_app)
			)
		)
		 */
	} catch (e: UnknownHostException) {		/*
		emit(
			TransientException(
				e.message,
				Error(0, R.string.error_offline, R.drawable.error_net)
			)
		)
		 */
	} catch (e: IOException) {		/*
		emit(
			TransientException(
				e.message,
				Error(0, R.string.error_50x, R.drawable.error_server)
			)
		)
		 */
	}*/
}