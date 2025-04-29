// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.settings.feeds

import android.content.Context
import android.content.Context.MODE_PRIVATE
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import com.github.jershell.kbson.KBson
import kotlinx.serialization.Serializable
import xyz.apiote.bimba.czwek.api.Server
import java.net.URLEncoder

@Serializable
@OptIn(ExperimentalStdlibApi::class)
data class FeedsSettings(val settings: MutableMap<String, FeedSettings>) {
	fun activeFeedsCount() = settings.count { it.value.enabled && it.value.useOnline }
	fun activeFeeds() = settings.filter { it.value.enabled && it.value.useOnline }.keys
	fun getIDs() = activeFeeds().filter { it != "transitous" }.joinToString(",")
	fun transitousEnabled() = activeFeeds().contains("transitous")
	fun bimbaEnabled() = activeFeeds().any { it != "transitous" }

	@Deprecated("use save on Server")
	fun save(context: Context, server: Server) {
		val doc = KBson().dump(serializer(), this).toHexString()
		val feedsPreferences =
			context.getSharedPreferences(PREFERENCES_NAME, AppCompatActivity.MODE_PRIVATE)
		feedsPreferences.edit {
			val key = URLEncoder.encode(server.getSelectedServer().url, "utf-8")
			putString(key, doc)
		}
	}

	companion object {
		const val PREFERENCES_NAME = "feeds_settings"

		@Deprecated("load with Server")
		fun load(
			context: Context, apiPath: String = Server.get(context).getSelectedServer().url
		): FeedsSettings {
			val doc = context.getSharedPreferences(
				PREFERENCES_NAME, Context.MODE_PRIVATE
			).getString(URLEncoder.encode(apiPath, "utf-8"), null)
			return doc?.let { KBson().load(serializer(), doc.hexToByteArray()) } ?: FeedsSettings(
				mutableMapOf()
			)
		}
	}
}

@Serializable
data class FeedSettings(
	val enabled: Boolean, val useOnline: Boolean
)

fun migrateFeedsSettings(context: Context, server: Server = Server.get(context)) {
	if (server.traffic == null) {
		Log.w("migrateFeedsSetting", "server.traffic is null, not migrating")
		return
	}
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
					feedsSettings.settings[feedID] = FeedSettings(enabled = true, useOnline = true)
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
	}
}
