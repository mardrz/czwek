// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import xyz.apiote.bimba.czwek.DelayedAction
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Match
import xyz.apiote.bimba.czwek.shared.getGeocodeResults

open class DashboardScreenViewModel: ViewModel() {
	val delayedQuery = DelayedAction()

	val mutableSuggestions = MutableStateFlow<List<Match>>(emptyList())
	val suggestions = mutableSuggestions.asStateFlow()

	val mutableSuggestionsState = MutableStateFlow(SuggestionsState.INITIAL)
	val suggestionsState = mutableSuggestionsState.asStateFlow()

	fun querySuggestions(query: String) {
		delayedQuery.delay {
			viewModelScope.launch(Dispatchers.IO) {
				mutableSuggestionsState.value = SuggestionsState.LOADING
				mutableSuggestions.value = getGeocodeResults(query)
				mutableSuggestionsState.value = SuggestionsState.FINISHED
			}
		}
	}
}