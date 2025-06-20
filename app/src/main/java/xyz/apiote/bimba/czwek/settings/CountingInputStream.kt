package xyz.apiote.bimba.czwek.settings

// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

import java.io.InputStream

class CountingInputStream(val stream: InputStream) : InputStream() {
	var count = 0
		private set

	override fun read(): Int {
		val b = stream.read()
		if (b >= 0) {
			count ++
		}
		return b
	}
}