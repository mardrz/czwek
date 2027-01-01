// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull

class ColourTest {
	@Test
	fun readsHex() {
		assertEquals(RgbColour(0x3c, 0xdb, 0xc0), RgbColour.fromHex("3cdbc0"))
		assertEquals(RgbColour(0x3c, 0xdb, 0xc0), RgbColour.fromHex("#3CDBC0"))
	}

	@Test
	fun rejectsMalformedHex() {
		listOf(null, "", "#", "fff", "12345g", "+12345", "1234567").forEach { assertNull(RgbColour.fromHex(it), it) }
	}

	@Test
	fun choosesReadableText() {
		assertEquals(RgbColour.BLACK, RgbColour.WHITE.contrastingText)
		assertEquals(RgbColour.WHITE, RgbColour.BLACK.contrastingText)
		assertEquals(RgbColour.WHITE, RgbColour(0, 0x26, 0x64).contrastingText)
		assertEquals(RgbColour.BLACK, RgbColour(0x3c, 0xdb, 0xc0).contrastingText)
	}

	@Test
	fun computesAdler32() {
		assertEquals(0x11E60398, StopColours.adler32("Wikipedia".encodeToByteArray()))
		assertEquals(1, StopColours.adler32(ByteArray(0)))
	}

	@Test
	fun hueUsesFloatArithmeticLikeAndroid() {
		assertEquals(0x11E60398.toFloat() % 359f, StopColours.hue("Wikipedia"))
		assertNotEquals((0x11E60398L % 359).toFloat(), StopColours.hue("Wikipedia"))
	}

	@Test
	fun convertsHsl() {
		assertEquals(RgbColour(102, 0, 0), RgbColour.fromHsl(0f, 1f, .2f))
		assertEquals(RgbColour(128, 255, 128), RgbColour.fromHsl(120f, 1f, .75f))
		assertEquals(RgbColour(128, 128, 255), RgbColour.fromHsl(240f, 1f, .75f))
	}

	@Test
	fun stopColourDependsOnTheTheme() {
		assertNotEquals(StopColours.colour("Rynek", true), StopColours.colour("Rynek", false))
	}
}
