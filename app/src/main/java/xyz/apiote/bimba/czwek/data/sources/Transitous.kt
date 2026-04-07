// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.data.sources

import android.content.Context
import androidx.preference.PreferenceManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.openapitools.client.infrastructure.ClientException
import org.openapitools.client.infrastructure.ServerException
import xyz.apiote.bimba.czwek.R
import xyz.apiote.bimba.czwek.api.Error
import xyz.apiote.bimba.czwek.api.transitous.api.GeocodeApi
import xyz.apiote.bimba.czwek.api.transitous.api.MapApi
import xyz.apiote.bimba.czwek.api.transitous.api.TimetableApi
import xyz.apiote.bimba.czwek.api.transitous.model.LocationType
import xyz.apiote.bimba.czwek.data.LegFlowItem
import xyz.apiote.bimba.czwek.data.ResultFlowItem
import xyz.apiote.bimba.czwek.data.exceptions.TransientException
import xyz.apiote.bimba.czwek.data.traffic.PointOfInterest
import xyz.apiote.bimba.czwek.network.getSslWithNewLetsEncryptRoot
import xyz.apiote.bimba.czwek.repo.Leg
import xyz.apiote.bimba.czwek.repo.Position
import xyz.apiote.bimba.czwek.repo.Stop
import xyz.apiote.bimba.czwek.units.DistanceUnit
import xyz.apiote.bimba.czwek.units.Km
import xyz.apiote.bimba.czwek.units.Metre
import java.io.File
import java.io.IOException
import java.net.UnknownHostException
import java.time.Duration
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.net.ssl.X509TrustManager
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos


class Transitous {
	private var lastUploadedPosition: Long = 0

	companion object {
		val MetresPerDegreeLatitude = Metre(111320.0)
		const val ADDRESS_KEY = "transitous_address"
		const val DEFAULT_ADDRESS = "https://api.transitous.org"
		const val CROWDSOURCING_KEY = "crowdsourcing_address"
		const val DEFAULT_CROWDSOURCING_ADDRESS = "https://crowdsourcing.transitous.org/api/v1/submit"

		fun client(context: Context): OkHttpClient {
			val ssl = getSslWithNewLetsEncryptRoot(context)
			return OkHttpClient.Builder()
				.sslSocketFactory(ssl.first, ssl.second as X509TrustManager)
				.addNetworkInterceptor { chain ->
					chain.proceed(
						chain
							.request()
							.newBuilder()
							.header(
								"User-Agent",
								//"${context.getString(R.string.applicationId)}/${context.getString(R.string.versionName)} (https://bimba.app)"
								"xyz.apiote.bimba.czwek/3.99.0 (https://bimba.app)"
							)
							.build()
					)
				}
				.callTimeout(Duration.ofSeconds(60))
				.readTimeout(Duration.ofSeconds(60))
				.writeTimeout(Duration.ofSeconds(60))
				.connectTimeout(Duration.ofSeconds(60)).build()
		}
	}

	fun sendPositionUpdate(context: Context, position: Position, tripID: String, logFile: File?) {
		val now = ZonedDateTime.now().toEpochSecond()
		if (now - lastUploadedPosition < 15) {
			logFile?.appendText(
				"${
					ZonedDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss.SSS Z"))
				}; Transitous; Too early to send position: ${now - lastUploadedPosition} < 15\n"
			)
			return
		}
		val json =
			"""{
				"position": {
					"lat": ${position.positionLatitude},
					"lon": ${position.positionLongitude}
				},
				"motis_trip_id": "$tripID",
				"timestamp":  ${ZonedDateTime.now().toEpochSecond()}
			}"""

		val url = PreferenceManager.getDefaultSharedPreferences(context).getString(
			CROWDSOURCING_KEY, DEFAULT_CROWDSOURCING_ADDRESS
		) ?: DEFAULT_CROWDSOURCING_ADDRESS

		val body = json.toRequestBody("application/json".toMediaTypeOrNull())

		logFile?.appendText(
			"${
				ZonedDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss.SSS Z"))
			}; Transitous; Sending update: ${json}\n"
		)

		val request = Request.Builder()
			.url(url)
			.post(body)
			.build()

		val call = client(context).newCall(request)
		try {
			val response = call.execute()
			if (response.code !in 200..<300) {
				logFile?.appendText(
					"${
						ZonedDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss.SSS Z"))
					}; Transitous; Could not send position: ${response.code} ${response.message}\n"
				)
			} else {
				logFile?.appendText(
					"${
						ZonedDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss.SSS Z"))
					}; Transitous; Sent position: ${response.code} ${response.message}\n"
				)
			}
			lastUploadedPosition = now
		} catch (e: Exception) {
			logFile?.appendText(
				"${
					ZonedDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss.SSS Z"))
				}; Transitous; Exception while sending position: ${e.message}\n"
			)
		}
	}

	fun getTrip(context: Context, tripID: String): Flow<LegFlowItem> = flow {
		try {
			emit(
				Leg.fromTransitous(
					TimetableApi(
						basePath = PreferenceManager.getDefaultSharedPreferences(context).getString(
							ADDRESS_KEY, DEFAULT_ADDRESS
						) ?: DEFAULT_ADDRESS,
						client = client(context)
					).trip(tripID).legs[0],
					true
				)
			)
		} catch (e: ServerException) {
			emit(
				TransientException(
					e.message,
					Error(e.statusCode, R.string.error_50x, R.drawable.error_server)
				)
			)
		} catch (e: ClientException) {
			emit(
				xyz.apiote.bimba.czwek.data.exceptions.ClientException(
					e.message,
					Error(e.statusCode, R.string.error, R.drawable.error_app)
				)
			)
		} catch (e: UnknownHostException) {
			emit(
				TransientException(
					e.message,
					Error(0, R.string.error_offline, R.drawable.error_net)
				)
			)
		} catch (e: IOException) {
			emit(
				TransientException(
					e.message,
					Error(0, R.string.error_50x, R.drawable.error_server)
				)
			)
		}
	}

	fun queryPlaces(context: Context, query: String): Flow<ResultFlowItem> = flow {
		try {
			GeocodeApi(
				basePath = PreferenceManager.getDefaultSharedPreferences(context).getString(
					ADDRESS_KEY, DEFAULT_ADDRESS
				) ?: DEFAULT_ADDRESS,
				client = client(context)
			).geocode(query).mapNotNull { match ->
				when (match.type) {
					LocationType.PLACE -> PointOfInterest(
						match.name,
						match.areas.sortedBy { it.adminLevel }.map { it.name }.distinct().joinToString(),
						Position(
							match.lat.toDouble(),
							match.lon.toDouble()
						),
						match.tz?.let { ZoneId.of(it) } ?: ZoneId.systemDefault(),
					)

					// TODO to constructor(Match)
					LocationType.ADDRESS -> PointOfInterest(
						match.name,
						if (match.houseNumber == null && match.street == null) {
							match.areas.sortedBy { it.adminLevel }.map { it.name }.distinct().joinToString()
						} else {
							"${match.houseNumber ?: ""} ${match.street ?: ""}\n${
								match.areas.sortedBy { it.adminLevel }.map { it.name }.distinct().joinToString()
							}"
						},
						Position(
							match.lat.toDouble(),
							match.lon.toDouble()
						),
						match.tz?.let { ZoneId.of(it) } ?: ZoneId.systemDefault(),
					)

					LocationType.STOP -> null
				}
			}.forEach { emit(it) }
		} catch (e: ServerException) {
			emit(
				TransientException(
					e.message,
					Error(e.statusCode, R.string.error_50x, R.drawable.error_server)
				)
			)
		} catch (e: ClientException) {
			emit(
				xyz.apiote.bimba.czwek.data.exceptions.ClientException(
					e.message,
					Error(e.statusCode, R.string.error, R.drawable.error_app)
				)
			)
		} catch (e: UnknownHostException) {
			emit(
				TransientException(
					e.message,
					Error(0, R.string.error_offline, R.drawable.error_net)
				)
			)
		} catch (e: IOException) {
			emit(
				TransientException(
					e.message,
					Error(0, R.string.error_50x, R.drawable.error_server)
				)
			)
		}

	}

	fun queryStops(
		context: Context,
		query: String,
		ignoreNotFound: Boolean = false
	): Flow<ResultFlowItem> = flow {
		try {
			GeocodeApi(
				basePath = PreferenceManager.getDefaultSharedPreferences(context).getString(
					ADDRESS_KEY, DEFAULT_ADDRESS
				) ?: DEFAULT_ADDRESS,
				client = client(context)
			).geocode(query, Locale.getDefault().language)
				.filter { it.type == LocationType.STOP }
				.map { Stop(it) }
				.forEach { emit(it) }
		} catch (e: ServerException) {
			if (!(e.statusCode == 404 && ignoreNotFound)) {
				emit(
					TransientException(
						e.message,
						Error(e.statusCode, R.string.error_50x, R.drawable.error_server)
					)
				)
			}
		} catch (e: ClientException) {
			emit(
				xyz.apiote.bimba.czwek.data.exceptions.ClientException(
					e.message,
					Error(e.statusCode, R.string.error, R.drawable.error_app)
				)
			)
		} catch (e: UnknownHostException) {
			emit(
				TransientException(
					e.message,
					Error(0, R.string.error_offline, R.drawable.error_net)
				)
			)
		} catch (e: IOException) {
			emit(
				TransientException(
					e.message,
					Error(0, R.string.error_50x, R.drawable.error_server)
				)
			)
		}
	}

	fun locateQueryables(
		context: Context,
		position: Position,
		radius: DistanceUnit = Metre(500.0)
	): Flow<ResultFlowItem> {
		val deltaLatitude = radius.meters() / MetresPerDegreeLatitude.meters()
		val deltaLongitude =
			radius.meters() / (cos(position.positionLatitude * PI / 180) / 360 * 40075000)
		val br = Position(
			position.positionLatitude - deltaLatitude,
			position.positionLongitude + deltaLongitude
		)
		val tl = Position(
			position.positionLatitude + deltaLatitude,
			position.positionLongitude - deltaLongitude
		)
		return locateQueryables(context, br, tl, Stop.distanceComparator(position))
	}

	fun locateQueryables(
		context: Context,
		br: Position,
		tl: Position,
		comparator: Comparator<Stop>? = null
	): Flow<ResultFlowItem> = flow {
		try {
			val stops = locateStops(context, br, tl)
			if (comparator != null) {
				stops.sortedWith(comparator)
			} else {
				stops
			}.forEach {
				emit(it)
			}
		} catch (e: ServerException) {
			emit(
				TransientException(
					e.message,
					Error(e.statusCode, R.string.error_50x, R.drawable.error_server)
				)
			)
		} catch (e: ClientException) {
			emit(
				xyz.apiote.bimba.czwek.data.exceptions.ClientException(
					e.message,
					Error(e.statusCode, R.string.error, R.drawable.error_app)
				)
			)
		} catch (e: UnknownHostException) {
			emit(
				TransientException(
					e.message,
					Error(0, R.string.error_offline, R.drawable.error_net)
				)
			)
		} catch (e: IOException) {
			emit(
				TransientException(
					e.message,
					Error(0, R.string.error_50x, R.drawable.error_server)
				)
			)
		}
	}

	fun locateLocatables(
		context: Context,
		br: Position,
		tl: Position
	): Flow<ResultFlowItem> = flow {
		try {
			val stops = locateStops(context, br, tl)
			stops.forEach { emit(it) }
		} catch (e: ServerException) {
			emit(
				TransientException(
					e.message,
					Error(e.statusCode, R.string.error_50x, R.drawable.error_server)
				)
			)
		} catch (e: ClientException) {
			emit(
				xyz.apiote.bimba.czwek.data.exceptions.ClientException(
					e.message,
					Error(e.statusCode, R.string.error, R.drawable.error_app)
				)
			)
		} catch (e: UnknownHostException) {
			emit(
				TransientException(
					e.message,
					Error(0, R.string.error_offline, R.drawable.error_net)
				)
			)
		} catch (e: IOException) {
			emit(
				TransientException(
					e.message,
					Error(0, R.string.error_50x, R.drawable.error_server)
				)
			)
		}
	}

	private fun locateStops(
		context: Context,
		br: Position,
		tl: Position
	): List<Stop> {
		val dLat = abs(br.positionLatitude - tl.positionLatitude) / 2
		var dLon = abs(br.positionLongitude - tl.positionLongitude) / 2
		val centre = Position(
			abs(br.positionLatitude + tl.positionLatitude) / 2,
			abs(br.positionLongitude + tl.positionLongitude) / 2
		)

		val latitudeLimit =
			Km(10.0).meters() / MetresPerDegreeLatitude.meters() // ~radius in degrees latitude
		val corners = if (dLat > latitudeLimit) {
			dLon = dLon * latitudeLimit / dLat
			val newBr = Position(centre.positionLatitude - latitudeLimit, centre.positionLongitude + dLon)
			val newTL = Position(centre.positionLatitude + latitudeLimit, centre.positionLongitude - dLon)
			Pair(newBr.toString(), newTL.toString())
		} else {
			Pair(br.toString(), tl.toString())
		}

		return MapApi(
			basePath = PreferenceManager.getDefaultSharedPreferences(context).getString(
				ADDRESS_KEY, DEFAULT_ADDRESS
			) ?: DEFAULT_ADDRESS,
			client = client(context)
		).stops(corners.first, corners.second)
			.filter { it.stopId != null }.map { Stop(it) }
	}
}
