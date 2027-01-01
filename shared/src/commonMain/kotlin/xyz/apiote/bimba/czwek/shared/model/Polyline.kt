// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.model

import kotlin.math.pow

/** Reads the encoded polyline format used for route shapes. */
object Polyline {
	private const val MAXIMUM_SHIFT = 60

	/**
	 * Decodes [encoded], whose numbers are degrees multiplied by 10 to the power of [precision].
	 * Malformed input yields the points read before the error.
	 */
	fun decode(encoded: String, precision: Int): List<GeoPoint> {
		val scale = 10.0.pow(precision)
		val reader = Reader(encoded)
		val points = mutableListOf<GeoPoint>()
		var latitude = 0L
		var longitude = 0L
		while (true) {
			latitude += reader.next() ?: break
			longitude += reader.next() ?: break
			points.add(GeoPoint(latitude / scale, longitude / scale))
		}
		return points
	}

	private class Reader(private val text: String) {
		private var index = 0

		/** The next signed number, or null at the end of input or on an invalid character. */
		fun next(): Long? {
			var value = 0L
			var shift = 0
			while (index < text.length && shift <= MAXIMUM_SHIFT) {
				val chunk = text[index++].code - 63
				if (chunk !in 0..0x3f) return null
				value = value or ((chunk and 0x1f).toLong() shl shift)
				shift += 5
				if (chunk < 0x20) {
					return if (value and 1L == 1L) (value ushr 1).inv() else value ushr 1
				}
			}
			return null
		}
	}
}
