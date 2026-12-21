// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.ui.dashboard

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.ExpandedDockedSearchBar
import androidx.compose.material3.ExpandedFullScreenSearchBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_LARGE_LOWER_BOUND
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import xyz.apiote.bimba.czwek.DelayedAction
import xyz.apiote.bimba.czwek.departures.DeparturesActivity
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Match
import xyz.apiote.bimba.czwek.shared.getGeocodeResults
import xyz.apiote.bimba.czwek.shared.toPlace

class SearchViewModel : ViewModel() {
	val delayedQuery = DelayedAction()
	val mutableSuggestions = MutableStateFlow<List<Match>>(emptyList())
	val suggestions = mutableSuggestions.asStateFlow()

	val mutableSuggestionsState = MutableStateFlow(SuggestionsState.INITIAL)
	val suggestionsState = mutableSuggestionsState.asStateFlow()

	fun querySuggestions(query: String) {
		delayedQuery.delay {
			viewModelScope.launch(Dispatchers.IO) {
				mutableSuggestionsState.value = SuggestionsState.LOADING
				mutableSuggestions.value = getGeocodeResults(query, true)
				mutableSuggestionsState.value = SuggestionsState.FINISHED
			}
		}
	}
}

@Composable
fun SearchScreen(
	modifier: Modifier = Modifier, viewModel: SearchViewModel = viewModel()
) {
	val scrollBehavior = SearchBarDefaults.enterAlwaysSearchBarScrollBehavior()
	val scope = rememberCoroutineScope()
	val context = LocalContext.current

	Scaffold(
		modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
	) { contentPadding ->
		val state = rememberSearchBarState()
		val textFieldState = rememberTextFieldState(onTextChanged = {
			viewModel.querySuggestions(it.toString())
		})
		val suggestions by viewModel.suggestions.collectAsState()
		val suggestionsState by viewModel.suggestionsState.collectAsState()

		Box(
			modifier
				.fillMaxSize()
				.padding(contentPadding)
				.offset(y = contentPadding.calculateTopPadding())
				.semantics { isTraversalGroup = true }) {
			SearchBar(
				modifier = Modifier
					.align(Alignment.TopCenter)
					.semantics { traversalIndex = 0f },
				state = state,
				inputField = {
					SearchBarDefaults.InputField(
						searchBarState = state,
						textFieldState = textFieldState,
						onSearch = {
							viewModel.querySuggestions(it) // TODO or select first suggestion
						},
						placeholder = { Text("Search") }) // TODO string
				},
			)
			val adaptiveInfo = currentWindowAdaptiveInfoV2()
			with(adaptiveInfo) {
				if (windowSizeClass.isWidthAtLeastBreakpoint(WIDTH_DP_LARGE_LOWER_BOUND)) {
					ExpandedDockedSearchBar(
						modifier = Modifier
							.align(Alignment.TopCenter)
							.semantics { traversalIndex = 0f },
						state = state,
						inputField = {
							SearchBarDefaults.InputField(
								searchBarState = state,
								textFieldState = textFieldState,
								onSearch = {
									viewModel.querySuggestions(it) // TODO or select first suggestion
								},
								placeholder = { Text("Search") }) // TODO string
						},
					) {
						Suggestions(suggestionsState, suggestions) { suggestion ->
							val place = suggestion.toPlace()
							scope.launch { state.animateToCollapsed() }
							context.startActivity(
								DeparturesActivity.getIntent(
									context, place.stopId!!, place.name, "transitous", place.tz
								)
							)
						}
					}
				} else {
					ExpandedFullScreenSearchBar(
						modifier = Modifier
							.align(Alignment.TopCenter)
							.semantics { traversalIndex = 0f },
						state = state,
						inputField = {
							SearchBarDefaults.InputField(
								searchBarState = state,
								textFieldState = textFieldState,
								onSearch = {
									viewModel.querySuggestions(it) // TODO or select first suggestion
								},
								placeholder = { Text("Search") }) // TODO string
						},
					) {
						Suggestions(suggestionsState, suggestions) { suggestion ->
							val place = suggestion.toPlace()
							scope.launch { state.animateToCollapsed() }
							context.startActivity(
								DeparturesActivity.getIntent(
									context, place.stopId!!, place.name, "transitous", place.tz
								)
							)
						}
					}
				}
			}

			// TODO favourites
		}
	}
}
