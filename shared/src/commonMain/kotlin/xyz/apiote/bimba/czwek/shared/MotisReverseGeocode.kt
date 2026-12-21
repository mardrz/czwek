// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared

import xyz.apiote.bimba.czwek.shared.api.transitous.api.GeocodeApi
import xyz.apiote.bimba.czwek.shared.api.transitous.model.LocationType
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Match

suspend fun getReverseGeocodeResults(lat: Double, lon: Double, addressesOnly: Boolean = true): Match {
	val locationTypeFilter = if (addressesOnly) {
		listOf(LocationType.ADDRESS)
	} else {
		listOf(LocationType.STOP, LocationType.ADDRESS, LocationType.PLACE)
	}
	val client = motisClient(
		"4.0.0", "xyz.apiote.bimba.czwek"
	) // TODO applicationID from application
	// TODO languages
	// TODO cache
	// try {
	return GeocodeApi(
		baseUrl = "https://api.transitous.org", // TODO from settings
		httpClient = client
	).reverseGeocode(
		place = "${lat},${lon}",
		type = locationTypeFilter
	).body()[0]
	// TODO catch exceptions
	// TODO catch outOfBounds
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