// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.ui.dashboard

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromJsonElement
import org.maplibre.compose.camera.CameraPosition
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
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Place
import xyz.apiote.bimba.czwek.shared.getStopsOnMap
import xyz.apiote.bimba.czwek.ui.theme.BimbaTheme

class MapViewModel : ViewModel() {
	val mutableStops = MutableStateFlow(
		GeoJsonSource(
			id = "xyz.apiote.bimba.czwek.stops", data = GeoJsonData.Features(
				FeatureCollection<Point, Place>()
			)
		)
	)
	val stops = mutableStops.asStateFlow()

	val mutableSelectedPlace: MutableStateFlow<Place?> = MutableStateFlow(null)
	val selectedPlace = mutableSelectedPlace.asStateFlow()
	var mapState: MapState? = null
		set(value) {
			field = value
			getStops()
		}

	// TODO on map ready, too
	fun getStops() {
		viewModelScope.launch(Dispatchers.IO) {
			mapState?.let { mapState ->
				mapState.events.filterIsInstance<MapEvent.CameraMoveEnded>().collect {
					mapState.viewport?.visibleBounds?.let { bounds ->
						mutableStops.value =
							GeoJsonSource(
								id = "xyz.apiote.bimba.czwek.stops", data = GeoJsonData.Features(
									FeatureCollection(
									getStopsOnMap(
										bounds.south, bounds.north, bounds.west, bounds.east
									).map { stop ->
										Feature(
											Point(longitude = stop.lon, latitude = stop.lat),
											stop
										)
									})))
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
fun Map(modifier: Modifier = Modifier, viewModel: MapViewModel = viewModel()) {
	Scaffold(modifier = modifier) { contentPadding ->
		viewModel.mapState = rememberMapState(
			baseStyle = BaseStyle.Uri("https://tiles.openfreemap.org/styles/bright"),
			initialCameraPosition = CameraPosition(
				center = Position(
					latitude = 52.39511, longitude = 16.89506
				), zoom = 15.0
			),
		) {
			val stops by viewModel.stops.collectAsState()

			CircleLayer(
				id = "stops",
				visible = true,
				color = const(MaterialTheme.colorScheme.background),
				strokeColor = const(MaterialTheme.colorScheme.onBackground),
				radius = const(6.dp),  // TODO
				strokeWidth = const(4.5.dp),  // TODO
				source = stops,
				onClick = { features ->
					val clickedFeature = features[0]
					clickedFeature.properties?.let { properties ->
						viewModel.mutableSelectedPlace.value = Json.decodeFromJsonElement<Place>(properties)
					}
					ClickResult.Consume
				})
		}

		MaplibreMap(
			state = viewModel.mapState!!, interactions = MapInteractions {
				callbacks {
					click {
						onUnhandled {
							// TODO on map click
							ClickResult.Pass
						}
					}
				}
			})

		val sheetState = rememberBottomSheetState(
			initialValue = SheetValue.Hidden,
			setOf(SheetValue.Hidden, SheetValue.PartiallyExpanded, SheetValue.Expanded)
		)
		val selectedPlace by viewModel.selectedPlace.collectAsState()

		if (selectedPlace != null) {
			ModalBottomSheet(
				onDismissRequest = {
					viewModel.unselectStop()
				}, sheetState = sheetState
			) {
				Text(selectedPlace!!.name)
				// TODO sheet content
			}
		}

		val state = rememberSearchBarState()
		val textFieldState = rememberTextFieldState(/*onTextChanged = {
			// TODO update suggestions
		}*/
		)

		// TODO is this Box needed?
		Box(
			modifier
				.fillMaxSize()
				.padding(contentPadding)
				.offset(y = contentPadding.calculateTopPadding())
				.semantics { isTraversalGroup = true }) {
			// TODO expanded (depending on screen width)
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
							// TODO update suggestions
						},
						placeholder = { Text("Search") })
				},
			)
		}
	}
}

@Preview(showBackground = true)
@Composable
fun MapPreview() {
	BimbaTheme {
		Map()
	}
}

