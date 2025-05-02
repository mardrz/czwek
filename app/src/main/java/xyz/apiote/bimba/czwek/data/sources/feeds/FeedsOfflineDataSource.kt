// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.data.sources.feeds

import android.content.Context
import com.github.jershell.kbson.KBson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import xyz.apiote.bimba.czwek.settings.feeds.FeedSettings
import xyz.apiote.bimba.czwek.settings.feeds.FeedsSettings
import xyz.apiote.bimba.czwek.settings.feeds.FeedsSettings.Companion.serializer
import java.io.File

class FeedsOfflineDataSource {
	companion object {
		const val TRANSITOUS_FILE = "transitous"
		const val GEOCODING_FILE = "geocoding"
	}

	private fun readFile(settingsFile: File): Flow<Pair<String, FeedSettings>> = flow {
		if (!settingsFile.exists()) {
			return@flow
		}

		KBson().load(serializer(), settingsFile.readBytes()).settings.forEach {
			emit(Pair(it.key, it.value))
		}
	}

	private fun readFileSingle(settingsFile: File): FeedSettings? {
		if (!settingsFile.exists()) {
			return null
		}

		return try {
			KBson().load(serializer(), settingsFile.readBytes()).settings.map { it.value }.first()
		} catch (_: NoSuchElementException) {
			null
		}
	}

	private fun writeFile(settingsFile: File, settings: FeedsSettings) {
		settingsFile.writeBytes(KBson().dump(serializer(), settings))
	}

	fun getFeeds(serverID: String, context: Context): Flow<Pair<String, FeedSettings>> {
		return readFile(File(context.filesDir, serverID))
	}

	fun getTransitous(context: Context): Flow<Pair<String, FeedSettings>> {
		return readFile(File(context.filesDir, TRANSITOUS_FILE))
	}

	fun getGeocoding(context: Context): Flow<Pair<String, FeedSettings>> {
		return readFile(File(context.filesDir, GEOCODING_FILE))
	}

	fun getGeocodingSingle(context: Context): FeedSettings? {
		return readFileSingle(File(context.filesDir, GEOCODING_FILE))
	}

	fun setFeeds(serverID: String, settings: FeedsSettings, context: Context) {
		writeFile(File(context.filesDir, serverID), settings)
	}

	fun setTransitous(settings: FeedsSettings, context: Context) {
		writeFile(File(context.filesDir, TRANSITOUS_FILE), settings)
	}

	fun setGeocoding(settings: FeedsSettings, context: Context) {
		writeFile(File(context.filesDir, GEOCODING_FILE), settings)
	}
}