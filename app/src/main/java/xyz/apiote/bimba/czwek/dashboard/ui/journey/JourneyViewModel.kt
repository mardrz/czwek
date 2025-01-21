// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.dashboard.ui.journey

import android.content.Context
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import xyz.apiote.bimba.czwek.repo.ChangeOption
import xyz.apiote.bimba.czwek.repo.Place
import xyz.apiote.bimba.czwek.repo.Position
import xyz.apiote.bimba.czwek.repo.Stop

class JourneyViewModel : ViewModel() {

	private val _text = MutableLiveData<String>().apply {
		value = "This is voyage Fragment"
	}
	val text: LiveData<String> = _text

	fun getJourney(context: Context) {
		viewModelScope.launch {
			Log.i("Journeys", "getting journeys")
			val journeys = xyz.apiote.bimba.czwek.api.getJourney(
				Place(Stop("", "", "", "", "", Position(0.0, 0.0), emptyList<ChangeOption>(), ""), 52.402815, 16.911795),
				Place(Stop("", "", "", "", "", Position(0.0, 0.0), emptyList<ChangeOption>(), ""), 52.445433, 17.079231),
				context
			)
			Log.i("Journeys", "got ${journeys.size} journeys")

			journeys.forEach {
				Log.i("Journeys", "$it")
			}
		}

	}
}
