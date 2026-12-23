// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.ui.dashboard

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.DrawerState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import xyz.apiote.bimba.czwek.R
import xyz.apiote.bimba.czwek.shared.toPlace
import xyz.apiote.bimba.czwek.ui.SearchBox

class JourneyViewModel : DashboardScreenViewModel()

@Composable
fun Journey(
	dashboardViewModel: DashboardViewModel,
	withDrawer: DrawerState?,
	modifier: Modifier = Modifier,
	viewModel: JourneyViewModel = viewModel()
) {
	Scaffold(modifier = modifier) { contentPadding ->
		val scope = rememberCoroutineScope()
		val context = LocalContext.current

		val suggestions by viewModel.suggestions.collectAsState()
		val suggestionsState by viewModel.suggestionsState.collectAsState()

		dashboardViewModel.originText =
			rememberTextFieldState(stringResource(R.string.here), onTextChanged = {
				dashboardViewModel.mutableOrigin.value = null
				viewModel.querySuggestions(it.toString())
			})
		dashboardViewModel.destinationText = rememberTextFieldState(onTextChanged = {
			dashboardViewModel.mutableDestination.value = null
			viewModel.querySuggestions(it.toString())
		})

		Column(
			modifier = Modifier
				.fillMaxWidth()
				.padding(contentPadding)
				.offset(y = contentPadding.calculateTopPadding())
		) {
			Row(modifier = Modifier.fillMaxWidth()) {
				if (withDrawer != null) {
					IconButton(
						onClick = {
							scope.launch {
								withDrawer.open()
							}
						}) {
						Icon(
							painter = rememberVectorPainter(ImageVector.vectorResource(R.drawable.menu)),
							contentDescription = stringResource(R.string.menu),
						)
					}
				}

				// TODO leadingIcon
				SearchBox(
					"Search",
					{
						if (suggestions.isEmpty()) {
							dashboardViewModel.mutableOrigin.value = null
							viewModel.querySuggestions(it)
							return@SearchBox false
						} else {
							val place = suggestions[0].toPlace()
							dashboardViewModel.useAsOrigin(place, context)
							return@SearchBox true
						}
					},
					{ suggestion ->
						val place = suggestion.toPlace()
						dashboardViewModel.useAsOrigin(place, context)
					},
					suggestions,
					suggestionsState,
					Modifier.weight(1f),
					dashboardViewModel.originText!!,
					RoundedCornerShape(25, 25, 12, 12)
				)

				OutlinedIconButton(
					modifier = modifier.padding(horizontal = 4.dp),
					shape = IconButtonDefaults.mediumSquareShape,
					onClick = {
						val newDestination = dashboardViewModel.origin.value
						val newOrigin = dashboardViewModel.destination.value
						dashboardViewModel.mutableOrigin.value = newOrigin
						dashboardViewModel.mutableDestination.value = newDestination
						val newDestinationText = dashboardViewModel.originText?.text ?: ""
						val newOriginText = dashboardViewModel.destinationText?.text ?: ""
						dashboardViewModel.originText?.edit {
							replace(0, length, newOriginText)
						}
						dashboardViewModel.destinationText?.edit {
							replace(0, length, newDestinationText)
						}
						// TODO swap
					}) {
					Icon(
						painter = rememberVectorPainter(ImageVector.vectorResource(R.drawable.swap)),
						contentDescription = stringResource(R.string.swap_origin_destination),
					)
				}
			}

			Row(
				modifier = Modifier
					.fillMaxWidth()
					.padding(8.dp, 4.dp)
			) {
				// TODO leadingIcon
				SearchBox(
					"Search",
					{
						if (suggestions.isEmpty()) {
							dashboardViewModel.mutableDestination.value = null
							viewModel.querySuggestions(it)
							return@SearchBox false
						} else {
							val place = suggestions[0].toPlace()
							dashboardViewModel.useAsDestination(place, context)
							return@SearchBox true
						}
					},
					{ suggestion ->
						val place = suggestion.toPlace()
						dashboardViewModel.useAsDestination(place, context)
					},
					suggestions,
					suggestionsState,
					Modifier.fillMaxWidth(),
					dashboardViewModel.destinationText!!,
					RoundedCornerShape(12, 12, 25, 25)
				)
			}

			// TODO params
			// TODO results / history
		}
	}
}
