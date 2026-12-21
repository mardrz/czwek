// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.ui.dashboard

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Place

class DashboardViewModel : ViewModel() {
	val mutableOrigin: MutableStateFlow<Place?> = MutableStateFlow(null)
	val origin = mutableOrigin.asStateFlow()
	val mutableDestination: MutableStateFlow<Place?> = MutableStateFlow(null)
	val destination = mutableDestination.asStateFlow()

	val mutableJourneyPlaceAcknowledged: MutableStateFlow<Boolean> = MutableStateFlow(true)
	val journeyPlaceAcknowledged = mutableJourneyPlaceAcknowledged.asStateFlow()
}