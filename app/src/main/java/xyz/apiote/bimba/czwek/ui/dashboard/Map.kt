// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.ui.dashboard

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.unit.dp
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
import org.maplibre.compose.expression.dsl.const
import org.maplibre.compose.interaction.ClickResult
import org.maplibre.compose.interaction.MapInteractions
import org.maplibre.compose.layer.CircleLayer
import org.maplibre.compose.location.LocationAccuracy
import org.maplibre.compose.location.LocationPermission
import org.maplibre.compose.location.LocationPuckLayer
import org.maplibre.compose.location.LocationRequest
import org.maplibre.compose.location.LocationTrackingEffect
import org.maplibre.compose.location.rememberDefaultHeadingProvider
import org.maplibre.compose.location.rememberDefaultLocationProvider
import org.maplibre.compose.location.rememberLocationState
import org.maplibre.compose.location.updateCamera
import org.maplibre.compose.map.MapEvent
import org.maplibre.compose.map.MapState
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.material3.Material3
import org.maplibre.compose.overlay.MapOverlay
import org.maplibre.compose.overlay.include
import org.maplibre.compose.source.GeoJsonData
import org.maplibre.compose.source.GeoJsonSource
import org.maplibre.compose.style.BaseStyle
import org.maplibre.spatialk.geojson.Feature
import org.maplibre.spatialk.geojson.FeatureCollection
import org.maplibre.spatialk.geojson.Point
import org.maplibre.spatialk.geojson.Position
import xyz.apiote.bimba.czwek.R
import xyz.apiote.bimba.czwek.departures.DeparturesActivity
import xyz.apiote.bimba.czwek.shared.DepartArrive
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Place
import xyz.apiote.bimba.czwek.shared.fromPosition
import xyz.apiote.bimba.czwek.shared.getStopsOnMap
import xyz.apiote.bimba.czwek.shared.toPlace
import xyz.apiote.bimba.czwek.ui.atoms.Platform
import xyz.apiote.bimba.czwek.ui.atoms.SelectedPlacePill
import xyz.apiote.bimba.czwek.ui.getLineIconDescriptionID
import xyz.apiote.bimba.czwek.ui.getLineIconID
import kotlin.time.Duration.Companion.seconds

class MapViewModel : DashboardScreenViewModel() {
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

	fun selectPlace(place: Place) {
		mutableSelectedPlace.value = place
	}

	fun getStops() {
		viewModelScope.launch(Dispatchers.IO) {
			mapState?.let { mapState ->
				mapState.events.filterIsInstance<MapEvent.Idle>().collect {
					mapState.viewport?.visibleBounds()?.let { bounds ->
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
	val context = LocalContext.current
	val scope = rememberCoroutineScope()
	var locationTrackingEnabled by rememberSaveable { mutableStateOf(false) }

	Scaffold(modifier = modifier) { contentPadding ->
		val locationState = rememberLocationState(
			provider = rememberDefaultLocationProvider(),
			request = LocationRequest {
				accuracy = LocationAccuracy.Balanced
				minimumInterval = 5.seconds
			},
			headingProvider = rememberDefaultHeadingProvider(),
		)
		LocationTrackingEffect(
			locationState = locationState, enabled = locationTrackingEnabled
		) { change ->
			println(change)
			if (change.previousLocation == null) {
				viewModel.mapState?.animateCamera(
					CameraUpdate(
						center = change.currentLocation.position, zoom = 15.0
					)
				)
			} else {
				viewModel.mapState?.let { mapState ->
					change.updateCamera(mapState)
				}
			}
		}

		viewModel.mapState = rememberMapState(
			baseStyle = BaseStyle.Uri("https://tiles.openfreemap.org/styles/bright"), // TODO dark map
			initialCameraPosition = CameraPosition(
				center = Position(
					latitude = 52.39511, longitude = 16.89506
				), zoom = 15.0
			),
		) {
			val stops by viewModel.stops.collectAsState()
			val colorScheme = MaterialTheme.colorScheme

			LocationPuckLayer(id = "user", locationState = locationState)


			CircleLayer(
				id = "stops", source = stops,
			) {
				interactions {
					onClick { event ->
						val clickedFeature = event.hits[0].feature
						clickedFeature.properties?.let { properties ->
							val place = Json.decodeFromJsonElement<Place>(properties)
							viewModel.selectPlace(place)
							animateToPlace(place, scope, viewModel.mapState)
						}
						ClickResult.Consume
					}
				}
				color = const(colorScheme.background)
				strokeColor = const(colorScheme.onBackground)
				radius = const(9.dp)
				strokeWidth = const(4.dp)
			}
		}

		MaplibreMap(
			state = viewModel.mapState!!, interactions = MapInteractions {
				onGestureStart {
					locationTrackingEnabled = false
				}
				onUnhandledClick { clickEvent ->
					clickEvent.position?.let { position ->
						scope.launch {
							val place = Place.fromPosition(position.latitude, position.longitude)
							viewModel.selectPlace(place)
							animateToPlace(place, scope, viewModel.mapState)
						}
					}
					ClickResult.Pass
				}
			}) {
			include(MapOverlay.Default)
			include(MapOverlay.Material3)
		}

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
								context.startActivity(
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

					@SuppressLint("LocalContextGetResourceValueCall") Button(
						modifier = Modifier.align(Alignment.CenterHorizontally),
						onClick = {
							dashboardViewModel.mutableJourneyParams.value =
								dashboardViewModel.journeyParams.value.copy(
									origin = Place(
										context.getString(R.string.here),
										stopId = DashboardViewModel.HERE_ID,
										lat = 0.0,
										lon = 0.0
									), destination = selectedPlace, departArrive = DepartArrive.DEPART
								)
							dashboardViewModel.mutableDatePickerState.value = null
							dashboardViewModel.mutableTimePickerState.value = null
							// TODO change screen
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
								dashboardViewModel.useAsOrigin(selectedPlace!!, context)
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
								dashboardViewModel.useAsDestination(selectedPlace!!, context)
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

		Column(
			modifier
				.fillMaxWidth()
				.padding(contentPadding)
				.offset(y = contentPadding.calculateTopPadding())
				.semantics { isTraversalGroup = true }) {
			SearchBar(
				modifier = Modifier
					.align(Alignment.CenterHorizontally)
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
							.align(Alignment.CenterHorizontally)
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
							.align(Alignment.CenterHorizontally)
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

			FilledIconButton(
				modifier = Modifier
					.padding(horizontal = 32.dp, vertical = 16.dp)
					.size(IconButtonDefaults.largeIconSize)
					.align(Alignment.End), onClick = {
					if (locationState.permission !is LocationPermission.Granted) {
						locationState.requestPermission()
					}
					locationTrackingEnabled = true
					locationState.retry()
					// TODO does it do something?
				}) {
				Icon(
					ImageVector.vectorResource(R.drawable.gps),
					contentDescription = stringResource(R.string.show_user_location),
					modifier = Modifier.padding(8.dp)
				)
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