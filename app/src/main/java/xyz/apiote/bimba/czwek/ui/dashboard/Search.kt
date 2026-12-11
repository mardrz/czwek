// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.ui.dashboard

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.tooling.preview.Preview

@Preview
@Composable
fun SearchScreen(
	modifier: Modifier = Modifier
) {
	val scrollBehavior = SearchBarDefaults.enterAlwaysSearchBarScrollBehavior()
	Scaffold(
		modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
	) { contentPadding ->
		val state = rememberSearchBarState()
		val textFieldState = rememberTextFieldState(/*onTextChanged = {
			// TODO update suggestions
		}*/)

		Box(
			modifier
				.fillMaxSize()
				.padding(contentPadding)
				.offset(y=contentPadding.calculateTopPadding())
				.semantics { isTraversalGroup = true }) {
			// TODO expanded (depending on width)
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
							// TODO go to search results
						},
						placeholder = { Text("Search") })
				},
			)
			// TODO favourites
		}
	}
}
