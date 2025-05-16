// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.settings.feeds

import android.content.Context
import android.util.Log
import com.github.jershell.kbson.KBson
import kotlinx.serialization.Serializable
import xyz.apiote.bimba.czwek.data.sources.Server
import java.net.URLEncoder

@Serializable
@OptIn(ExperimentalStdlibApi::class)
data class FeedsSettings(
	val settings: Map<String, FeedSettings>,
	val transitous: FeedSettings?,
	val geocoding: FeedSettings?
) {
	fun activeFeedsCount() = settings.count { it.value.enabled && it.value.useOnline }
	fun activeFeeds() = settings.filter { it.value.enabled && it.value.useOnline }.keys
	fun getBimbaSelection() = activeFeeds().joinToString(",")

	// TODO migrate to settings
	fun transitousEnabled() = activeFeeds().contains("transitous")
	fun bimbaEnabled() = activeFeeds().any { it != "transitous" && it != "geocoding" }

	fun with(id: String, settings: FeedSettings): FeedsSettings {
		return when (id) {
			"transitous" -> FeedsSettings(this.settings, settings, geocoding)
			"geocoding" -> FeedsSettings(this.settings, transitous, settings)
			else -> FeedsSettings(this.settings.plus(Pair(id, settings)), transitous, geocoding)
		}
	}

	fun setEnabled(id: String, enabled: Boolean): FeedsSettings {
		val enabledEmptySettings =
			FeedSettings(enabled = enabled, useOnline = false, useOffline = false, autoUpdate = false)
		val settings = when (id) {
			"transitous" -> transitous?.copy(enabled = enabled) ?: enabledEmptySettings
			"geocoding" -> geocoding?.copy(enabled = enabled) ?: enabledEmptySettings
			else -> this.settings[id]?.copy(enabled = enabled) ?: enabledEmptySettings
		}
		return with(id, settings)

	}

	companion object {
		val EMPTY: FeedsSettings = FeedsSettings(emptyMap(), null, null)
		private const val PREFERENCES_NAME = "feeds_settings"

		@Deprecated("load with Server")
		fun load(
			context: Context, apiPath: String = Server.get(context).getSelectedServer().url
		): FeedsSettings {
			val doc = context.getSharedPreferences(
				PREFERENCES_NAME, Context.MODE_PRIVATE
			).getString(URLEncoder.encode(apiPath, "utf-8"), null)
			return doc?.let { KBson().load(serializer(), doc.hexToByteArray()) } ?: FeedsSettings(
				emptyMap(), null, null
			)
		}
	}
}

@Serializable
data class FeedSettings(
	val enabled: Boolean, val useOnline: Boolean, val useOffline: Boolean, val autoUpdate: Boolean
)

// TODO migrate to settings
fun migrateFeedsSettings(context: Context, server: Server = Server.get(context)) {
	if (server.traffic == null) {
		Log.w("migrateFeedsSetting", "server.traffic is null, not migrating")
		return
	}
	/*
	val preferences = context.getSharedPreferences("shp", MODE_PRIVATE)
	var apiPath = preferences.getString(Server.API_PATH_KEY, null)
	if (apiPath != null) {
		val shp = context.getSharedPreferences(
			URLEncoder.encode(apiPath, "utf-8"), MODE_PRIVATE
		)
		if (!shp.all.isEmpty()) {
			val feedsSettings = FeedsSettings(mutableMapOf())
			shp.all.forEach { (feedID, enabled) ->
				if (enabled as Boolean) {
					feedsSettings.settings[feedID] =
						FeedSettings(enabled = true, useOnline = true, useOffline = false, autoUpdate = false)
				}
			}
			shp.edit {
				clear()
			}
			val ix = server.traffic!!.servers.indexOfFirst { it.url == apiPath }
			server.traffic!!.servers[ix].feeds = feedsSettings
			server.save(context)
			return
		}
		val feedsSettings = FeedsSettings.load(context, apiPath)
		if (feedsSettings.settings.isNotEmpty()) {
			val ix = server.traffic!!.servers.indexOfFirst { it.url == apiPath }
			server.traffic!!.servers[ix].feeds = feedsSettings
			server.save(context)
		}
	}*/
}

// TODO migrate offline geocoding

// TODO migrate cached FeedInfos (if none, download and cache)