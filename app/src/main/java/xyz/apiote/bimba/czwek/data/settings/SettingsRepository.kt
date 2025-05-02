// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.data.settings

import android.content.Context
import kotlinx.coroutines.flow.Flow
import xyz.apiote.bimba.czwek.data.sources.feeds.FeedsOfflineDataSource
import xyz.apiote.bimba.czwek.settings.feeds.FeedSettings

class SettingsRepository {
	private val offlineDataSource = FeedsOfflineDataSource()

	fun getServerFeeds(serverID: String, context: Context): Flow<Pair<String, FeedSettings>> {
		return offlineDataSource.getFeeds(serverID, context)
	}

	fun getTransitous(context: Context): Flow<Pair<String, FeedSettings>> {
		return offlineDataSource.getTransitous(context)
	}

	fun getGeocoding(context: Context): Flow<Pair<String, FeedSettings>> {
		return offlineDataSource.getGeocoding(context)
	}

	fun getGeocodingSingle(context: Context): FeedSettings? {
		return offlineDataSource.getGeocodingSingle(context)
	}
}