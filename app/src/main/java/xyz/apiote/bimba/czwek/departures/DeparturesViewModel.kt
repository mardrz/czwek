// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.departures

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import okio.IOException
import org.openapitools.client.infrastructure.ServerException
import xyz.apiote.bimba.czwek.R
import xyz.apiote.bimba.czwek.api.Error
import xyz.apiote.bimba.czwek.data.exceptions.BimbaException
import xyz.apiote.bimba.czwek.network.mapError
import xyz.apiote.bimba.czwek.repo.OnlineRepository
import xyz.apiote.bimba.czwek.repo.StopEvents
import xyz.apiote.bimba.czwek.repo.TrafficResponseException
import java.net.UnknownHostException
import java.time.LocalTime
import java.time.ZonedDateTime

class DeparturesViewModel : ViewModel() {
	private val _departures = MutableLiveData<StopEvents>()
	val departures: LiveData<StopEvents> = _departures
	private val _error = MutableLiveData<Error>()
	val error: LiveData<Error> = _error
	var requestedItemsNumber = 12
	var allItemsRequested = false
	var openBottomSheet: DepartureBottomSheet? = null
	private lateinit var code: String
	val mutableLinesFilter = MutableLiveData<Map<String, Boolean>>()
	val linesFilter: LiveData<Map<String, Boolean>> = mutableLinesFilter
	val mutablePlatformsFilter = MutableLiveData<Map<String, Boolean>>()
	val platformsFilter: LiveData<Map<String, Boolean>> = mutablePlatformsFilter

	// TODO observe in activity, maybe refreshing and not getting departures is enough
	var startTime: LocalTime = LocalTime.MIN
	var endTime: LocalTime = LocalTime.MAX

	// TODO observe in activity, refreshing is not enough
	var date: ZonedDateTime? = null

	fun getDepartures(context: Context, date: ZonedDateTime?, force: Boolean, exact: Boolean) {
		MainScope().launch {
			try {
				code = (context as Activity).intent?.extras?.getString(DeparturesActivity.CODE_PARAM) ?: throw TrafficResponseException(41)
				val repository = OnlineRepository()
				val stopDepartures =
					repository.getDepartures(
						code,
						date,
						context,
						requestedItemsNumber,
						exact
					)
				stopDepartures.let {
					if (stopDepartures.events.isEmpty()) {
						throw mapError(44, null)
					}
					_departures.value = it
				}
			} catch (e: TrafficResponseException) {
				if (!departures.isInitialized || force) {
					_error.value = e.error
				}
				Log.w("Departures", "$e")
			} catch (e: BimbaException) {
				if (!departures.isInitialized || force) {
					_error.value = e.cause
				}
				Log.w("Departures", "$e")
			} catch (e: ServerException) {
				if (!departures.isInitialized || force) {
					_error.value = Error.fromTransitous(e)
				}
				Log.w("Departures", "Transitous returned ${e.statusCode}, ${e.message}")
			} catch (e: UnknownHostException) {
				if (!departures.isInitialized || force) {
					_error.value = Error(0, R.string.error_offline, R.drawable.error_net)
				}
				Log.w("Departures", "UnknownHostException, ${e.message}")
			} catch (e: IOException) {
				if (!departures.isInitialized || force) {
					_error.value = Error(0, R.string.error_50x, R.drawable.error_server)
				}
				Log.w("Departures", "IOException, ${e.message}")
			}
		}
	}
}
