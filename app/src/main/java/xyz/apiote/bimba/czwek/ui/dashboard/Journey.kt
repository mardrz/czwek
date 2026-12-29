// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.TimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.format
import kotlinx.datetime.toLocalDateTime
import org.maplibre.spatialk.geojson.Position
import xyz.apiote.bimba.czwek.R
import xyz.apiote.bimba.czwek.shared.DepartArrive
import xyz.apiote.bimba.czwek.shared.toPlace
import xyz.apiote.bimba.czwek.ui.SearchBox
import kotlin.time.Clock
import kotlin.time.Instant

// TODO (UX) selected date + 'Now' is ugly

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

		val journeyParams by dashboardViewModel.journeyParams.collectAsState()

		dashboardViewModel.originText =
			rememberTextFieldState(stringResource(R.string.here), onTextChanged = {
				dashboardViewModel.mutableJourneyParams.value = journeyParams.copy(origin = null)
				viewModel.querySuggestions(it.toString())
			})
		dashboardViewModel.destinationText = rememberTextFieldState(onTextChanged = {
			dashboardViewModel.mutableJourneyParams.value = journeyParams.copy(destination = null)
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

				// TODO reset to 'here'
				// TODO leadingIcon
				SearchBox(
					"Search",
					{
						if (suggestions.isEmpty()) {
							dashboardViewModel.mutableJourneyParams.value = journeyParams.copy(origin = null)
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
						journeyParams.let {
							dashboardViewModel.mutableJourneyParams.value =
								it.copy(origin = it.destination, destination = it.origin)
						}
						val newDestinationText = dashboardViewModel.originText?.text ?: ""
						val newOriginText = dashboardViewModel.destinationText?.text ?: ""
						dashboardViewModel.originText?.edit {
							replace(0, length, newOriginText)
						}
						dashboardViewModel.destinationText?.edit {
							replace(0, length, newDestinationText)
						}
						scope.launch {
							// TODO HERE position
							dashboardViewModel.tryToGetJourney(Position(0.0, 0.0))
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
							dashboardViewModel.mutableJourneyParams.value = journeyParams.copy(destination = null)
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

			FlowRow(
				modifier = Modifier
					.fillMaxWidth()
					.padding(8.dp, 4.dp),
				horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.Start),
			) {
				Box {
					var expanded by remember { mutableStateOf(false) }

					FilterChip(
						trailingIcon = {
							Icon(painterResource(R.drawable.dropdown), contentDescription = "expand button")
						}, onClick = {
							expanded = !expanded
						}, label = {
							if (journeyParams.departArrive == DepartArrive.DEPART) {
								Text(stringResource(R.string.depart_after))
							} else {
								Text(stringResource(R.string.arrive_by))
							}
						}, selected = true
					)
					DropdownMenuPopup(expanded = expanded, onDismissRequest = { expanded = false }) {
						DropdownMenuGroup(
							shapes = MenuDefaults.groupShape(0, 1)
						) {
							DropdownMenuItem(text = { Text(stringResource(R.string.depart_after)) }, onClick = {
								dashboardViewModel.mutableJourneyParams.value =
									journeyParams.copy(departArrive = DepartArrive.DEPART)
								expanded = false
								scope.launch {
									// TODO HERE position
									dashboardViewModel.tryToGetJourney(Position(0.0, 0.0))
								}
							})
							DropdownMenuItem(text = { Text(stringResource(R.string.arrive_by)) }, onClick = {
								dashboardViewModel.mutableJourneyParams.value =
									journeyParams.copy(departArrive = DepartArrive.ARRIVE)
								expanded = false
								scope.launch {
									// TODO HERE position
									dashboardViewModel.tryToGetJourney(Position(0.0, 0.0))
								}
							})
						}
					}
				}

				var isDatePickerOpen by remember { mutableStateOf(false) }
				val datePickerState = dashboardViewModel.datePickerState.collectAsState()

				FilterChip(
					trailingIcon = {
						Icon(painterResource(R.drawable.dropdown), contentDescription = "expand button")
					}, onClick = { isDatePickerOpen = true }, label = {
						Text(datePickerState.value?.selectedDateMillis?.let {
							// TODO pretty format
							Instant.fromEpochMilliseconds(it)
								.toLocalDateTime(TimeZoneContext.System.currentTimeZone()).date.format(
									LocalDate.Formats.ISO
								)
						} ?: stringResource(R.string.today))
					}, selected = true
				)

				if (isDatePickerOpen) {
					DateDialog(datePickerState.value, {
						dashboardViewModel.mutableDatePickerState.value = it
						isDatePickerOpen = false
					}, {
						dashboardViewModel.mutableDatePickerState.value = null
						isDatePickerOpen = false
					}, { isDatePickerOpen = false })
				}

				var isTimePickerOpen by remember { mutableStateOf(false) }
				val timePickerState = dashboardViewModel.timePickerState.collectAsState()

				FilterChip(
					trailingIcon = {
						Icon(painterResource(R.drawable.dropdown), contentDescription = "expand button")
					}, onClick = { isTimePickerOpen = true }, label = {
						Text(timePickerState.value?.let {
							"${it.hour}:${it.minute}"
						} ?: stringResource(R.string.now))
					}, selected = true
				)

				if (isTimePickerOpen) {
					TimeDialog(timePickerState.value, {
						dashboardViewModel.mutableTimePickerState.value = it
						isTimePickerOpen = false
					}, {
						dashboardViewModel.mutableTimePickerState.value = null
						isTimePickerOpen = false
					}, { isTimePickerOpen = false })
				}

				FilterChip(
					leadingIcon = {
						Icon(
							painterResource(R.drawable.wheelchair), contentDescription = null
						)
					}, onClick = {
						dashboardViewModel.mutableJourneyParams.value =
							journeyParams.copy(accessible = !journeyParams.accessible)
						scope.launch {
							// TODO HERE position
							dashboardViewModel.tryToGetJourney(Position(0.0, 0.0))
						}
					}, label = {
						Text(stringResource(R.string.wheelchair_accessible))
					}, selected = journeyParams.accessible
				)

				FilterChip(
					leadingIcon = {
						Icon(
							painterResource(R.drawable.bike), contentDescription = null
						)
					}, onClick = {
						dashboardViewModel.mutableJourneyParams.value =
							journeyParams.copy(bicycle = !journeyParams.bicycle)
						scope.launch {
							// TODO HERE position
							dashboardViewModel.tryToGetJourney(Position(0.0, 0.0))
						}
					}, label = {
						Text(stringResource(R.string.bicycles_allowed_content_description))
					}, selected = journeyParams.bicycle
				)

				// TODO other params

				HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp, horizontal = 16.dp))

				val journeys by dashboardViewModel.journeys.collectAsState()

				if (journeys != null) {
					if (journeys!!.isEmpty()) {
						// TODO empty state
					} else {
						JourneyCard(
							journeys!![0],
							stringResource(R.string.optimalJourney),
							dashboardViewModel.getSearchDateTime(
								journeyParams.origin!!,
								journeyParams.destination!!
							)
						) {
							// TODO on click
						}
					}
				}
				// TODO results / history
			}
		}
	}
}

@Composable
fun DateDialog(
	datePickerState: DatePickerState?,
	onConfirm: (datePickerState: DatePickerState) -> Unit,
	onClear: () -> Unit,
	onDismiss: () -> Unit
) {
	val state = datePickerState ?: DatePickerState(
		locale = LocalLocale.current.platformLocale
	)

	DatePickerDialog(onDismissRequest = onDismiss, confirmButton = {
		// TODO primary button
		TextButton(onClick = {
			onConfirm(state)
		}) {
			Text(stringResource(R.string.ok))
		}
	}, dismissButton = {
		// TODO error button
		TextButton(onClick = onClear) {
			Text(stringResource(R.string.clear_date_selection))
		}
	}) {
		DatePicker(state = state)
	}
}

@Composable
fun TimeDialog(
	timePickerState: TimePickerState?,
	onConfirm: (timePickerState: TimePickerState) -> Unit,
	onClear: () -> Unit,
	onDismiss: () -> Unit
) {
	val state = timePickerState ?: TimePickerState(
		Clock.System.now().toLocalDateTime(TimeZoneContext.System.currentTimeZone()).hour,
		Clock.System.now().toLocalDateTime(TimeZoneContext.System.currentTimeZone()).minute,
		true
	)

	TimePickerDialog(onDismissRequest = onDismiss, confirmButton = {
		// TODO primary button
		TextButton(onClick = {
			onConfirm(state)
		}) {
			Text(stringResource(R.string.ok))
		}
	}, dismissButton = {
		// TODO error button
		TextButton(onClick = onClear) {
			Text(stringResource(R.string.clear_date_selection))
		}
	}, title = {
		Text(
			text = stringResource(R.string.title_select_time_journey),
			modifier = Modifier
				.fillMaxWidth()
				.padding(bottom = 16.dp)
				.wrapContentSize(Alignment.Center),
			style = MaterialTheme.typography.headlineSmall,
			textAlign = TextAlign.Center,
		)
	}) {
		TimePicker(
			modifier = Modifier.align(Alignment.CenterHorizontally), state = state
		)
	}
}