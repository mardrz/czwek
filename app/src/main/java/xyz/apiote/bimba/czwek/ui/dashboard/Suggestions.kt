// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.ui.dashboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.Preview
import xyz.apiote.bimba.czwek.R
import xyz.apiote.bimba.czwek.shared.api.transitous.model.LocationType
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Match
import xyz.apiote.bimba.czwek.shared.description

enum class SuggestionsState {
	INITIAL, LOADING, FINISHED
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun Suggestions(
	suggestionsState: SuggestionsState, suggestions: List<Match>, onClick: (match: Match) -> Unit
) {
	when (suggestionsState) {
		SuggestionsState.LOADING -> {
			Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
				LoadingIndicator()
			}
		}

		SuggestionsState.INITIAL -> {}

		SuggestionsState.FINISHED -> {
			// TODO error
			if (suggestions.isEmpty()) {
				// TODO not found
			} else {
				LazyColumn {
					items(count = suggestions.size) { index ->
						val suggestion = suggestions[index]
						ListItem(
							supportingContent = {
								Text(suggestion.description() ?: "")
							},
							leadingContent = {
								Icon(
									painter = rememberVectorPainter(
										ImageVector.vectorResource(
											when (suggestion.type) {
												LocationType.ADDRESS -> R.drawable.map_black
												LocationType.PLACE -> R.drawable.position
												LocationType.STOP -> R.drawable.stop
											}
										)
									), contentDescription = when (suggestion.type) {
										LocationType.ADDRESS -> stringResource(R.string.address_suggestion)
										LocationType.PLACE -> stringResource(R.string.poi_suggestion)
										LocationType.STOP -> stringResource(R.string.transit_stop_suggestion)
									}
								)
							},
							colors = ListItemDefaults.colors(containerColor = Color.Transparent),
							modifier = Modifier
								.clickable {
									onClick(suggestion)
								}
								.fillMaxWidth()
								.padding(ListItemDefaults.ContentPadding)) {
							Text(suggestion.name)
						}
					}
				}
			}
		}
	}
}

@Preview
@Composable
fun SuggestionsLoadingPreview() {
	Suggestions(SuggestionsState.LOADING, emptyList()) { }
}

@Preview(showBackground = true)
@Composable
fun SuggestionsPreview() {
	Suggestions(
		SuggestionsState.FINISHED, listOf(
			Match(
				type = LocationType.STOP,
				tokens = emptyList(),
				name = "Tower Hill",
				id = "towerhill",
				lat = 0.0,
				lon = 0.0,
				areas = emptyList(),
				score = 1.0
			)
		)
	) { }
}
