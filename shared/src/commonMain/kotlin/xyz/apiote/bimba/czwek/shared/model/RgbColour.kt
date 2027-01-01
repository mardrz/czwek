// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.model

import kotlinx.serialization.Serializable
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToInt

/** An opaque sRGB colour with components from 0 to 255. */
@Serializable
data class RgbColour(val red: Int, val green: Int, val blue: Int) {
	/** White or black, whichever contrasts more with this colour according to WCAG. */
	val contrastingText: RgbColour
		get() {
			val luminance = relativeLuminance() + .05
			return if (1.05 / luminance > luminance / .05) WHITE else BLACK
		}

	private fun relativeLuminance(): Double =
		0.2126 * linear(red) + 0.7152 * linear(green) + 0.0722 * linear(blue)

	private fun linear(component: Int): Double {
		val part = component / 255.0
		return if (part <= 0.03928) part / 12.92 else ((part + 0.055) / 1.055).pow(2.4)
	}

	companion object {
		val WHITE = RgbColour(255, 255, 255)
		val BLACK = RgbColour(0, 0, 0)

		/** Reads `RRGGBB` with an optional `#`; null when [hex] is missing or malformed. */
		fun fromHex(hex: String?): RgbColour? {
			val digits = hex?.trim()?.removePrefix("#") ?: return null
			if (digits.length != 6 || digits.any { it.digitToIntOrNull(16) == null }) return null
			val value = digits.toInt(16)
			return RgbColour(value shr 16, value shr 8 and 0xff, value and 0xff)
		}

		/** [hue] is in degrees; [saturation] and [lightness] are from 0 to 1. */
		internal fun fromHsl(hue: Float, saturation: Float, lightness: Float): RgbColour {
			val chroma = (1f - abs(2f * lightness - 1f)) * saturation
			val m = lightness - 0.5f * chroma
			val x = chroma * (1f - abs((hue / 60f % 2f) - 1f))
			val (r, g, b) = when (hue.toInt() / 60) {
				0 -> Triple(chroma, x, 0f)
				1 -> Triple(x, chroma, 0f)
				2 -> Triple(0f, chroma, x)
				3 -> Triple(0f, x, chroma)
				4 -> Triple(x, 0f, chroma)
				else -> Triple(chroma, 0f, x)
			}
			fun component(value: Float) = (255 * (value + m)).roundToInt().coerceIn(0, 255)
			return RgbColour(component(r), component(g), component(b))
		}
	}
}

/** The colour of a stop's marker, derived from its name so that it is the same on every device. */
object StopColours {
	private const val ADLER_MODULUS = 65521

	fun colour(stopName: String, isDark: Boolean): RgbColour =
		RgbColour.fromHsl(hue(stopName), 1f, if (isDark) .75f else .2f)

	/** Uses 32-bit floats on purpose: Android does, and the rounding shifts the hue. */
	internal fun hue(stopName: String): Float = adler32(stopName.encodeToByteArray()).toFloat() % 359f

	internal fun adler32(bytes: ByteArray): Long {
		var a = 1
		var b = 0
		bytes.forEach {
			a = (a + (it.toInt() and 0xff)) % ADLER_MODULUS
			b = (b + a) % ADLER_MODULUS
		}
		return (b.toLong() shl 16) or a.toLong()
	}
}
