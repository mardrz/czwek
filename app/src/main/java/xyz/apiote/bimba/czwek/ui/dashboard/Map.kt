// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.ui.dashboard

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerState
import androidx.compose.material3.ExpandedDockedSearchBar
import androidx.compose.material3.ExpandedFullScreenSearchBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_LARGE_LOWER_BOUND
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromJsonElement
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.CameraUpdate
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.interaction.ClickResult
import org.maplibre.compose.interaction.MapInteractions
import org.maplibre.compose.layers.CircleLayer
import org.maplibre.compose.map.MapEvent
import org.maplibre.compose.map.MapState
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.GeoJsonSource
import org.maplibre.compose.style.BaseStyle
import org.maplibre.spatialk.geojson.Feature
import org.maplibre.spatialk.geojson.FeatureCollection
import org.maplibre.spatialk.geojson.Point
import org.maplibre.spatialk.geojson.Position
import xyz.apiote.bimba.czwek.DelayedAction
import xyz.apiote.bimba.czwek.R
import xyz.apiote.bimba.czwek.departures.DeparturesActivity
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Match
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Place
import xyz.apiote.bimba.czwek.shared.fromPosition
import xyz.apiote.bimba.czwek.shared.getGeocodeResults
import xyz.apiote.bimba.czwek.shared.getStopsOnMap
import xyz.apiote.bimba.czwek.shared.toPlace
import xyz.apiote.bimba.czwek.ui.atoms.Platform
import xyz.apiote.bimba.czwek.ui.atoms.SelectedPlacePill
import xyz.apiote.bimba.czwek.ui.getLineIconDescriptionID
import xyz.apiote.bimba.czwek.ui.getLineIconID

class MapViewModel : ViewModel() {
	val delayedQuery = DelayedAction()
	val mutableStops = MutableStateFlow(
		GeoJsonSource(
			id = "xyz.apiote.bimba.czwek.stops", data = GeoJsonData.Features(
				FeatureCollection<Point, Place>()
			)
		)
	)
	val stops = mutableStops.asStateFlow()

	private val mutableSelectedPlace: MutableStateFlow<Place?> = MutableStateFlow(null)
	val selectedPlace = mutableSelectedPlace.asStateFlow()
	var mapState: MapState? = null
		set(value) {
			field = value
			getStops()
		}

	val mutableSuggestions = MutableStateFlow<List<Match>>(emptyList())
	val suggestions = mutableSuggestions.asStateFlow()

	val mutableSuggestionsState = MutableStateFlow(SuggestionsState.INITIAL)
	val suggestionsState = mutableSuggestionsState.asStateFlow()

	fun selectPlace(place: Place) {
		mutableSelectedPlace.value = place
	}

	fun getStops() {
		viewModelScope.launch(Dispatchers.IO) {
			mapState?.let { mapState ->
				mapState.events.filterIsInstance<MapEvent.Idle>().collect {
					mapState.viewport?.visibleBounds?.let { bounds ->
						mutableStops.value = GeoJsonSource(
							id = "xyz.apiote.bimba.czwek.stops", data = GeoJsonData.Features(
								FeatureCollection(
									getStopsOnMap(
										bounds.south, bounds.north, bounds.west, bounds.east
									).map { stop ->
										Feature(
											Point(longitude = stop.lon, latitude = stop.lat), stop
										)
									})
							)
						)
					}
				}
			}
		}
	}

	fun querySuggestions(query: String) {
		delayedQuery.delay {
			viewModelScope.launch(Dispatchers.IO) {
				mutableSuggestionsState.value = SuggestionsState.LOADING
				mutableSuggestions.value = getGeocodeResults(query)
				mutableSuggestionsState.value = SuggestionsState.FINISHED
			}
		}
	}

	fun unselectStop() {
		mutableSelectedPlace.value = null
	}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Map(
	dashboardViewModel: DashboardViewModel,
	withDrawer: DrawerState?,
	modifier: Modifier = Modifier,
	viewModel: MapViewModel = viewModel()
) {
	val context = LocalActivity.current
	val scope = rememberCoroutineScope()

	Scaffold(modifier = modifier) { contentPadding ->
		viewModel.mapState = rememberMapState(
			baseStyle = BaseStyle.Uri("https://tiles.openfreemap.org/styles/bright"), // TODO dark map
			initialCameraPosition = CameraPosition(
				center = Position(
					latitude = 52.39511, longitude = 16.89506
				), zoom = 15.0
			),
		) {
			val stops by viewModel.stops.collectAsState()

			CircleLayer(
				id = "stops",
				color = const(MaterialTheme.colorScheme.background),
				strokeColor = const(MaterialTheme.colorScheme.onBackground),
				radius = const(9.dp),
				strokeWidth = const(4.dp),
				source = stops,
				onClick = { features ->
					val clickedFeature = features[0]
					clickedFeature.properties?.let { properties ->
						val place = Json.decodeFromJsonElement<Place>(properties)
						viewModel.selectPlace(place)
						animateToPlace(place, scope, viewModel.mapState)
					}
					ClickResult.Consume
				})
		}

		MaplibreMap(
			state = viewModel.mapState!!, interactions = MapInteractions {
				callbacks {
					click {
						onUnhandled { clickEvent ->
							clickEvent.position?.let { position ->
								scope.launch {
									val place = Place.fromPosition(position.latitude, position.longitude)
									viewModel.selectPlace(place)
									animateToPlace(place, scope, viewModel.mapState)
								}
							}
							ClickResult.Pass
						}
					}
				}
			})

		val sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden)
		val selectedPlace by viewModel.selectedPlace.collectAsState()

		if (selectedPlace != null) {
			SelectedPlacePill(
				viewModel.mapState!!,
				Position(latitude = selectedPlace!!.lat, longitude = selectedPlace!!.lon),
				selectedPlace!!
			)

			ModalBottomSheet(
				onDismissRequest = {
					viewModel.unselectStop()
				}, sheetState = sheetState
			) {
				Column(
					modifier = Modifier
						.padding(start = 24.dp, end = 24.dp)
						.fillMaxWidth(),
				) {
					Row(modifier = Modifier.fillMaxWidth()) {
						if (selectedPlace!!.track != null) {
							Platform(
								selectedPlace!!.track!!,
								selectedPlace!!.scheduledTrack,
								modifier = Modifier.padding(end = 8.dp)
							)
						}
						Text(selectedPlace!!.name, style = MaterialTheme.typography.headlineSmall)
						// TODO favourite button
					}

					if (!selectedPlace!!.description.isNullOrBlank()) {
						Text(selectedPlace!!.description!!, style = MaterialTheme.typography.bodySmall)
					}

					Row(modifier = Modifier.fillMaxWidth()) {
						selectedPlace!!.modes?.forEach {
							Icon(
								painter = rememberVectorPainter(
									ImageVector.vectorResource(
										getLineIconID(
											it, null
										)
									)
								),
								contentDescription = stringResource(getLineIconDescriptionID(it, null)),
							)
						}
					}

					// TODO later first 2 stop-times with button "more"

					Spacer(modifier = Modifier.size(8.dp))
					if (selectedPlace!!.stopId != null) {
						Button(
							modifier = Modifier.align(Alignment.CenterHorizontally),
							onClick = {
								context?.startActivity(
									DeparturesActivity.getIntent(
										context,
										selectedPlace!!.stopId!!,
										selectedPlace!!.name,
										"transitous",
										selectedPlace!!.tz,
										true
									)
								)
							},
							contentPadding = ButtonDefaults.contentPaddingFor(
								ButtonDefaults.MinHeight, hasStartIcon = true
							),
						) {
							Icon(
								painter = rememberVectorPainter(ImageVector.vectorResource(R.drawable.departure)),
								contentDescription = null,
								modifier = Modifier.size(ButtonDefaults.iconSizeFor(ButtonDefaults.MinHeight)),
							)
							Spacer(Modifier.size(ButtonDefaults.iconSpacingFor(ButtonDefaults.MinHeight)))
							Text(stringResource(R.string.show_departures))
						}
					}

					Button(
						modifier = Modifier.align(Alignment.CenterHorizontally),
						onClick = {
							dashboardViewModel.mutableOrigin.value = Place("HERE", lat = 0.0, lon = 0.0)
							dashboardViewModel.mutableDestination.value = selectedPlace!!
							// TODO button go there now
						},
						contentPadding = ButtonDefaults.contentPaddingFor(
							ButtonDefaults.MinHeight, hasStartIcon = true
						),
					) {
						Icon(
							painter = rememberVectorPainter(ImageVector.vectorResource(R.drawable.journey_black)),
							contentDescription = null,
							modifier = Modifier.size(ButtonDefaults.iconSizeFor(ButtonDefaults.MinHeight)),
						)
						Spacer(Modifier.size(ButtonDefaults.iconSpacingFor(ButtonDefaults.MinHeight)))
						Text(stringResource(R.string.go))
					}

					Row(modifier = Modifier.fillMaxWidth()) {
						OutlinedButton(
							onClick = {
								dashboardViewModel.mutableOrigin.value = selectedPlace!!
								dashboardViewModel.mutableJourneyPlaceAcknowledged.value = false
								viewModel.unselectStop()
							},
							contentPadding = ButtonDefaults.contentPaddingFor(
								ButtonDefaults.MinHeight, hasStartIcon = true
							),
						) {
							Icon(
								painter = rememberVectorPainter(ImageVector.vectorResource(R.drawable.origin)),
								contentDescription = null,
								modifier = Modifier.size(ButtonDefaults.iconSizeFor(ButtonDefaults.MinHeight)),
							)
							Spacer(Modifier.size(ButtonDefaults.iconSpacingFor(ButtonDefaults.MinHeight)))
							Text(stringResource(R.string.use_as_origin))
						}

						Spacer(Modifier.weight(1f))
						OutlinedButton(
							onClick = {
								dashboardViewModel.mutableDestination.value = selectedPlace!!
								dashboardViewModel.mutableJourneyPlaceAcknowledged.value = false
								viewModel.unselectStop()
							},
							contentPadding = ButtonDefaults.contentPaddingFor(
								ButtonDefaults.MinHeight, hasStartIcon = true
							),
						) {
							Icon(
								painter = rememberVectorPainter(ImageVector.vectorResource(R.drawable.destination)),
								contentDescription = null,
								modifier = Modifier.size(ButtonDefaults.iconSizeFor(ButtonDefaults.MinHeight)),
							)
							Spacer(Modifier.size(ButtonDefaults.iconSpacingFor(ButtonDefaults.MinHeight)))
							Text(stringResource(R.string.use_as_destination))
						}
					}
				}
			}
		}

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
						placeholder = { Text("Search") }, // TODO string
						leadingIcon = {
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
						})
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
							viewModel.selectPlace(place)
							scope.launch { state.animateToCollapsed() }
							animateToPlace(place, scope, viewModel.mapState)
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
							viewModel.selectPlace(place)
							scope.launch { state.animateToCollapsed() }
							animateToPlace(place, scope, viewModel.mapState)
						}
					}
				}
			}
		}
	}
}

fun animateToPlace(place: Place, scope: CoroutineScope, mapState: MapState?) {
	scope.launch {
		mapState?.animateCamera(
			CameraUpdate(
				Position(
					latitude = place.lat, longitude = place.lon
				), zoom = 17.0
			)/*, CameraAnimation.Ease(CameraAnimation.Ease.Standard) {
				duration = 3.seconds
			}*/
		)
	}
}