// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.settings.feeds

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.launch
import xyz.apiote.bimba.czwek.data.settings.SettingsRepository
import xyz.apiote.bimba.czwek.data.sources.Server
import xyz.apiote.bimba.czwek.repo.FeedInfo
import xyz.apiote.bimba.czwek.repo.join
import xyz.apiote.bimba.czwek.repo.joinFeeds

class FeedsViewModel : ViewModel() {
	private val _settings = MutableLiveData<FeedsSettings>()
	val settings: LiveData<FeedsSettings> = _settings

	private val _feeds = MutableLiveData<Map<String, FeedInfo>>()
	val feeds: LiveData<Map<String, FeedInfo>> = _feeds

	private var errors: List<Throwable> = emptyList()
	var finishedGettingFeeds = false
		private set

	lateinit var server: Server

	fun getServer(context: Context) {
		server = Server.get(context)
		viewModelScope.launch(Dispatchers.IO) {
			server.getTraffic(context, true)
			migrateFeedsSettings(context)
			loadSettings(context)
			loadFeeds(context)
		}
	}

	private fun loadSettings(context: Context) {
		_settings.value = SettingsRepository().getAllFeeds(server.getSelectedServer().id(), context)
	}

	fun setSettings(feedID: String, feedSettings: FeedSettings) {
		val feedsSettings = _settings.value ?: FeedsSettings(mutableMapOf(), null, null)
		_settings.value = feedsSettings.with(feedID, feedSettings)
	}

	fun setEnabled(feedID: String, enabled: Boolean) {
		val feedsSettings = _settings.value ?: FeedsSettings(mutableMapOf(), null, null)
		_settings.value = feedsSettings.setEnabled(feedID, enabled)
	}

	private suspend fun loadFeeds(context: Context) {
		finishedGettingFeeds = false
		_feeds.value = emptyMap()
		val repo = SettingsRepository()

		repo.getFeedInfos(context)
			.catch {
				errors = errors.plus(it)
			}
			.onCompletion { finishedGettingFeeds = true }
			.collect { feedInfos ->
				joinFeeds(_feeds.value, feedInfos.associateBy { it.id }).let {
					_feeds.value = it

					repo.saveFeedInfos(it, context)
				}
			}
	}

}
