// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.ui.dashboard

import android.content.Context
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.TimePickerState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.toLocalDateTime
import org.maplibre.spatialk.geojson.Position
import xyz.apiote.bimba.czwek.R
import xyz.apiote.bimba.czwek.shared.DepartArrive
import xyz.apiote.bimba.czwek.shared.JourneyParamsState
import xyz.apiote.bimba.czwek.shared.ZonedDateTime
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Itinerary
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Place
import xyz.apiote.bimba.czwek.shared.getJourneys
import kotlin.time.Clock
import kotlin.time.Instant

class DashboardViewModel : ViewModel() {
	companion object {
		const val HERE_ID = "xyz.apiote.bimba.HERE"
	}

	val mutableJourneyParams: MutableStateFlow<JourneyParamsState> = MutableStateFlow(
		JourneyParamsState(
			Place("", stopId = HERE_ID, lat = 0.0, lon = 0.0),
			null,
			DepartArrive.DEPART,
			bicycle = false,
			accessible = false
		)
	)
	val journeyParams = mutableJourneyParams.asStateFlow()

	val mutableJourneyPlaceAcknowledged: MutableStateFlow<Boolean> = MutableStateFlow(true)
	val journeyPlaceAcknowledged = mutableJourneyPlaceAcknowledged.asStateFlow()

	var originText: TextFieldState? = null
	var destinationText: TextFieldState? = null

	val mutableTimePickerState: MutableStateFlow<TimePickerState?> = MutableStateFlow(null)
	val timePickerState = mutableTimePickerState.asStateFlow()

	val mutableDatePickerState: MutableStateFlow<DatePickerState?> = MutableStateFlow(null)
	val datePickerState = mutableDatePickerState.asStateFlow()

	val mutableJourneys: MutableStateFlow<List<Itinerary>?> = MutableStateFlow(null)
	val journeys = mutableJourneys.asStateFlow()

	fun useAsOrigin(place: Place, context: Context) {
		val name = if (place.stopId == HERE_ID) {
			context.getString(R.string.here)
		} else {
			place.name
		}
		originText?.edit {
			replace(0, length, name)
		}
		mutableJourneyParams.value = journeyParams.value.copy(origin = place)
		mutableJourneyPlaceAcknowledged.value = false

		viewModelScope.launch {
			// TODO here position
			tryToGetJourney(Position(0.0, 0.0))
		}
	}

	fun useAsDestination(place: Place, context: Context) {
		val name = if (place.stopId == HERE_ID) {
			context.getString(R.string.here)
		} else {
			place.name
		}
		destinationText?.edit {
			replace(0, length, name)
		}
		mutableJourneyParams.value = journeyParams.value.copy(destination = place)
		mutableJourneyPlaceAcknowledged.value = false

		viewModelScope.launch {
			// TODO here position
			tryToGetJourney(Position(0.0, 0.0))
		}
	}

	suspend fun tryToGetJourney(here: Position) {
		// TODO loading
		if (journeyParams.value.origin == null || journeyParams.value.destination == null) {
			return
		}

		if (journeyParams.value.origin!!.stopId == HERE_ID) {
			val from = journeyParams.value.origin!!.copy(lat = here.latitude, lon = here.longitude)
			mutableJourneyParams.value = journeyParams.value.copy(origin = from)
		}
		if (journeyParams.value.destination!!.stopId == HERE_ID) {
			val to = journeyParams.value.destination!!.copy(lat = here.latitude, lon = here.longitude)
			mutableJourneyParams.value = journeyParams.value.copy(destination = to)
		}

		val t = getSearchDateTime(journeyParams.value.origin!!, journeyParams.value.destination!!)

		mutableJourneys.value = getJourneys(
			journeyParams.value.origin!!,
			journeyParams.value.destination!!,
			t.instant(),
			journeyParams.value.departArrive,
			journeyParams.value.bicycle,
			journeyParams.value.accessible
		)
		// TODO loading stop
	}

	// TODO can be moved to shared
	// FIXME timezone is off by some 8h?
	fun getSearchDateTime(from: Place, to: Place): ZonedDateTime {
		val tz = TimeZoneContext.System.get(
			if (journeyParams.value.departArrive == DepartArrive.DEPART) {
				from.tz ?: "UTC" // TODO unknown TZ
			} else {
				to.tz ?: "UTC" // TODO unknown TZ
			}
		)

		var t: LocalDateTime = Clock.System.now().toLocalDateTime(tz)
		datePickerState.value?.selectedDateMillis?.let {
			val x = Instant.fromEpochMilliseconds(it).toLocalDateTime(TimeZone.UTC)
			t = LocalDateTime(x.year, x.month, x.day, t.hour, t.minute, 0)
		}
		timePickerState.value?.let {
			t = LocalDateTime(t.day, t.month, t.day, it.hour, it.minute, 0)
		}
		return ZonedDateTime(t, tz.id)
	}
}