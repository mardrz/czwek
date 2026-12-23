// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.ui

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.ExpandedDockedSearchBar
import androidx.compose.material3.ExpandedFullScreenSearchBar
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_LARGE_LOWER_BOUND
import kotlinx.coroutines.launch
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Match
import xyz.apiote.bimba.czwek.ui.dashboard.Suggestions
import xyz.apiote.bimba.czwek.ui.dashboard.SuggestionsState

// TODO leadingIcon
@Composable
fun SearchBox(
	placeholder: String,
	onSearch: (s: String) -> Boolean,
	onSuggestionClick: (m: Match) -> Unit,
	suggestions: List<Match>,
	suggestionsState: SuggestionsState,
	modifier: Modifier = Modifier,
	textFieldState: TextFieldState,
	shape: Shape = SearchBarDefaults.inputFieldShape
) {
	val state = rememberSearchBarState()
	val scope = rememberCoroutineScope()

	SearchBar(
		modifier = modifier,
		state = state,
		shape = shape,
		inputField = {
			SearchBarDefaults.InputField(
				searchBarState = state,
				textFieldState = textFieldState,
				onSearch = {
					val collapse = onSearch(it)
					if (collapse) {
						scope.launch { state.animateToCollapsed() }
					}
				},
				placeholder = { Text(placeholder) },
			)
		},
	)
	val adaptiveInfo = currentWindowAdaptiveInfoV2()
	with(adaptiveInfo) {
		if (windowSizeClass.isWidthAtLeastBreakpoint(WIDTH_DP_LARGE_LOWER_BOUND)) {
			ExpandedDockedSearchBar(
				state = state,
				inputField = {
					SearchBarDefaults.InputField(
						searchBarState = state,
						textFieldState = textFieldState,
						onSearch = {
							val collapse = onSearch(it)
							if (collapse) {
								scope.launch { state.animateToCollapsed() }
							}
						},
						placeholder = { Text(placeholder) })
				},
			) {
				Suggestions(suggestionsState, suggestions) { suggestion ->
					onSuggestionClick(suggestion)
					scope.launch { state.animateToCollapsed() }
				}
			}
		} else {
			ExpandedFullScreenSearchBar(
				state = state,
				inputField = {
					SearchBarDefaults.InputField(
						searchBarState = state,
						textFieldState = textFieldState,
						onSearch = {
							val collapse = onSearch(it)
							if (collapse) {
								scope.launch { state.animateToCollapsed() }
							}
						},
						placeholder = { Text(placeholder) })
				},
			) {
				Suggestions(suggestionsState, suggestions) { suggestion ->
					onSuggestionClick(suggestion)
					scope.launch { state.animateToCollapsed() }
				}
			}
		}
	}
}
