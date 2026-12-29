// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.ui.atoms

import androidx.compose.ui.graphics.Color
import kotlin.math.pow

fun Color.Companion.fromString(value: String): Color {
	val c = value.replace("0x", "").replace("#", "")
	val [r, g, b] = arrayOf(c.substring(0, 2), c.substring(2, 4), c.substring(4, 6)).map {
		it.toInt(16)
	}
	return Color(red = r, green = g, blue = b)
}

class RouteColours {
	val colour: Color
	val textColour: Color

	constructor(colour: String?, textColour: String?) {
		this.colour = Color.fromString(colour ?: "ffffff")
		this.textColour =
			textColour?.let { Color.fromString(it) } ?: calculateContrastingColour(this.colour)
	}

	fun luminance(c: Color): Double {
		val x = listOf(c.red, c.green, c.blue).map {
			if (it / 255 <= 0.03928) {
				return@map it / 12.92
			} else {
				return@map (((it / 255) + 0.055) * 1.055).pow(2.4)
			}
		}
		return x[0] * 0.2126 + x[1] * 0.7152 + x[2] * 0.0722
	}

	fun calculateContrastingColour(c: Color): Color {
		val lum = luminance(c) + 0.05
		val lumW = 1.05
		val lumB = 0.05

		val contrastW = lumW / lum
		val contrastB = lum / lumB

		return if (contrastW > contrastB) {
			Color.White
		} else {
			Color.Black
		}
	}
}