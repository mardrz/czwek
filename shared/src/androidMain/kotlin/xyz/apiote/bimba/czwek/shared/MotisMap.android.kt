// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared

import xyz.apiote.bimba.czwek.shared.api.transitous.api.MapApi
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Place

actual suspend fun getStopsOnMap(
	bottom: Double, top: Double, left: Double, right: Double
): List<Place> {
	val client = motisClient(
		"4.0.0", "xyz.apiote.bimba.czwek"
	) // TODO applicationID from application
	// TODO languages
	// TODO cache
	// try {
	return MapApi(
		baseUrl = "https://api.transitous.org", // TODO from settings
		httpClient = client
	).stops(
		min = "${bottom},${right}",
		max = "${top},${left}",
	).body()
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