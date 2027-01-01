// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.model

import kotlinx.serialization.Serializable
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

private const val EARTH_RADIUS_METRES = 6_371_008.8
private const val METRES_PER_DEGREE_LATITUDE = 111_320.0

private fun Double.toRadians() = this * PI / 180

/** A WGS 84 coordinate in degrees. */
@Serializable
data class GeoPoint(val latitude: Double, val longitude: Double) {
	/** Whether both coordinates are finite and within range. */
	val isValid: Boolean
		get() = latitude in -90.0..90.0 && longitude in -180.0..180.0

	/** Great-circle distance in metres. */
	fun distanceTo(other: GeoPoint): Double {
		val dLatitude = (other.latitude - latitude).toRadians()
		val dLongitude = (other.longitude - longitude).toRadians()
		val a = sin(dLatitude / 2).pow(2) +
				cos(latitude.toRadians()) * cos(other.latitude.toRadians()) * sin(dLongitude / 2).pow(2)
		return 2 * EARTH_RADIUS_METRES * asin(min(1.0, sqrt(a)))
	}

	/** The form MOTIS expects in query parameters. */
	internal fun toParameter() = "$latitude,$longitude"
}

/** A box on the map; [west] is greater than [east] when it crosses the 180th meridian. */
data class GeoArea(val south: Double, val west: Double, val north: Double, val east: Double) {
	/** A copy at most [maximumHeightMetres] high with the same centre and proportions. */
	fun limitedTo(maximumHeightMetres: Double): GeoArea {
		val height = north - south
		val limit = maximumHeightMetres / METRES_PER_DEGREE_LATITUDE
		if (height <= limit) return this
		val ratio = limit / height
		val middle = (north + south) / 2
		val width = if (west <= east) east - west else east - west + 360
		val centre = west + width / 2
		return GeoArea(
			middle - limit / 2,
			normaliseLongitude(centre - width * ratio / 2),
			middle + limit / 2,
			normaliseLongitude(centre + width * ratio / 2)
		)
	}

	companion object {
		/** The smallest box containing the circle of [radiusMetres] around [centre]. */
		fun around(centre: GeoPoint, radiusMetres: Double): GeoArea {
			val dLatitude = radiusMetres / METRES_PER_DEGREE_LATITUDE
			val shrink = cos(centre.latitude.toRadians()).coerceAtLeast(0.01)
			val dLongitude = (dLatitude / shrink).coerceAtMost(180.0)
			return GeoArea(
				(centre.latitude - dLatitude).coerceAtLeast(-90.0),
				normaliseLongitude(centre.longitude - dLongitude),
				(centre.latitude + dLatitude).coerceAtMost(90.0),
				normaliseLongitude(centre.longitude + dLongitude)
			)
		}

		private fun normaliseLongitude(longitude: Double) = when {
			longitude > 180 -> longitude - 360
			longitude < -180 -> longitude + 360
			else -> longitude
		}
	}
}
