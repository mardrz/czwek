// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.ui.dashboard

import android.content.Context
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.TimePickerState
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import xyz.apiote.bimba.czwek.R
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Place


enum class DepartArrive {
	DEPART, ARRIVE
}

class DashboardViewModel : ViewModel() {
	// TODO initially, HERE
	val mutableOrigin: MutableStateFlow<Place?> =
		MutableStateFlow(Place("", stopId = "xyz.apiote.bimba.HERE", lat = 0.0, lon = 0.0))
	val origin = mutableOrigin.asStateFlow()
	val mutableDestination: MutableStateFlow<Place?> = MutableStateFlow(null)
	val destination = mutableDestination.asStateFlow()

	val mutableJourneyPlaceAcknowledged: MutableStateFlow<Boolean> = MutableStateFlow(true)
	val journeyPlaceAcknowledged = mutableJourneyPlaceAcknowledged.asStateFlow()

	var originText: TextFieldState? = null
	var destinationText: TextFieldState? = null

	val mutableDepartArrive = MutableStateFlow(DepartArrive.DEPART)
	val departArrive = mutableDepartArrive.asStateFlow()

	val mutableTimePickerState: MutableStateFlow<TimePickerState?> = MutableStateFlow(null)
	val timePickerState = mutableTimePickerState.asStateFlow()

	val mutableDatePickerState: MutableStateFlow<DatePickerState?> = MutableStateFlow(null)
	val datePickerState = mutableDatePickerState.asStateFlow()

	val mutableAccessible: MutableStateFlow<Boolean> = MutableStateFlow(false)
	val accessible = mutableAccessible.asStateFlow()

	val mutableBicycle: MutableStateFlow<Boolean> = MutableStateFlow(false)
	val bicycle = mutableBicycle.asStateFlow()

	fun useAsOrigin(place: Place, context: Context) {
		val name = if (place.stopId == "xyz.apiote.bimba.HERE") {
			context.getString(R.string.here)
		} else {
			place.name
		}
		originText?.edit {
			replace(0, length, name)
		}
		mutableOrigin.value = place
		mutableJourneyPlaceAcknowledged.value = false
	}

	fun useAsDestination(place: Place, context: Context) {
		val name = if (place.stopId == "xyz.apiote.bimba.HERE") {
			context.getString(R.string.here)
		} else {
			place.name
		}
		destinationText?.edit {
			replace(0, length, name)
			mutableDestination.value = place
			mutableJourneyPlaceAcknowledged.value = false
		}
	}
}