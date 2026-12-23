// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.ui.dashboard

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color.TRANSPARENT
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.FloatingToolbarExitDirection
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.WideNavigationRail
import androidx.compose.material3.WideNavigationRailItem
import androidx.compose.material3.WideNavigationRailValue
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberWideNavigationRailState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_LARGE_LOWER_BOUND
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_MEDIUM_LOWER_BOUND
import xyz.apiote.bimba.czwek.AboutActivity
import xyz.apiote.bimba.czwek.R
import xyz.apiote.bimba.czwek.createLocationPermissionRequest
import xyz.apiote.bimba.czwek.search.Query
import xyz.apiote.bimba.czwek.search.ui.results.ResultsActivity
import xyz.apiote.bimba.czwek.settings.SettingsActivity
import xyz.apiote.bimba.czwek.showLocationPermissionDialog
import xyz.apiote.bimba.czwek.ui.theme.BimbaTheme

// TODO right/left inset for camera

private lateinit var locationPermissionRequest: ActivityResultLauncher<Array<String>>
private var locationPermissionDialogShown = false

private var onLocation: (() -> Unit)? = null

class NewDashboardActivity : ComponentActivity() {
	companion object {
		val PERMISSIONS_TO_REQUEST = arrayOf(
			Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION
		)
	}

	@SuppressLint("MissingPermission")
	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)

		locationPermissionRequest = createLocationPermissionRequest(this) { permissions ->
			when {
				PERMISSIONS_TO_REQUEST.all { permissions[it] == true } -> {
					onLocation?.invoke()
				}

				else -> {
					if (locationPermissionDialogShown) {
						return@createLocationPermissionRequest
					}
					showLocationPermissionDialog(this, R.string.no_location_message)
					locationPermissionDialogShown = true
				}
			}
		}

		enableEdgeToEdge(
			statusBarStyle = SystemBarStyle.auto(TRANSPARENT, TRANSPARENT)
		)
		WindowCompat.setDecorFitsSystemWindows(window, false)
		setContent {
			BimbaTheme {
				Dashboard()
			}
		}
	}
}

enum class Screens(
	val label: String,
	val icon: Int,
	val iconFilled: Int,
) {
	MAP("Map", R.drawable.map_outline, R.drawable.map_black), SEARCH(
		"Search", R.drawable.search, R.drawable.search
	), // TODO search filled
	JOURNEY("Journey", R.drawable.journey_outline, R.drawable.journey_black),
}

enum class TopActivities(
	val icon: Int,
	val label: Int,
	val route: Class<*>,
) {
	SETTINGS(
		R.drawable.settings, R.string.title_settings, SettingsActivity::class.java
	),
	ABOUT(R.drawable.info, R.string.title_about, AboutActivity::class.java)
	// TODO
}

@PreviewScreenSizes
@Composable
fun Dashboard(modifier: Modifier = Modifier) {
	val viewModel: DashboardViewModel = viewModel()
	val context = LocalActivity.current

	val startDestination = Screens.JOURNEY // TODO SEARCH
	var selectedDestination by rememberSaveable { mutableStateOf(startDestination) }

	val journeyPlaceAcked by viewModel.journeyPlaceAcknowledged.collectAsState()

	val adaptiveInfo = currentWindowAdaptiveInfoV2()

	val exitAlwaysScrollBehavior = FloatingToolbarDefaults.exitAlwaysScrollBehavior(
		exitDirection = FloatingToolbarExitDirection.Bottom
	)
	Scaffold(modifier = modifier.nestedScroll(exitAlwaysScrollBehavior)) { innerPadding ->
		Box {
			// TODO maybe Vertical for PhoneLandscape?
			HorizontalFloatingToolbar(
				modifier = Modifier
					.align(Alignment.BottomCenter)
					.offset(y = -FloatingToolbarDefaults.ScreenOffset)
					.padding(bottom = innerPadding.calculateBottomPadding())
					.zIndex(1f),
				expanded = true,
				floatingActionButton = {
					FloatingActionButton(
						modifier = modifier, onClick = {
							context?.let { context ->
								onLocation = {
									context.startActivity(
										ResultsActivity.getIntent(
											context, Query(Query.Mode.LOCATION)
										)
									)
									onLocation = null
								}
								when (PackageManager.PERMISSION_GRANTED) {
									ContextCompat.checkSelfPermission(
										context, Manifest.permission.ACCESS_COARSE_LOCATION
									) -> {
										onLocation?.invoke()
									}

									else -> {
										locationPermissionRequest.launch(NewDashboardActivity.PERMISSIONS_TO_REQUEST)
									}
								}
							}
						}) {
						Icon(
							painter = rememberVectorPainter(ImageVector.vectorResource(R.drawable.gps)),
							contentDescription = ""
						)
					}
				},
				content = {
					Screens.entries.forEachIndexed { index, destination ->
						val mod = if (selectedDestination.ordinal == index) {
							Modifier.background(MaterialTheme.colorScheme.secondaryContainer, CircleShape)
						} else {
							Modifier
						}
						IconButton(
							modifier = mod.width(64.dp), onClick = {
								selectedDestination = destination
								if (selectedDestination == Screens.JOURNEY) {
									viewModel.mutableJourneyPlaceAcknowledged.value = true
								}
							}) {
							if (selectedDestination.ordinal == index) {
								Icon(
									painter = rememberVectorPainter(ImageVector.vectorResource(destination.iconFilled)),
									contentDescription = destination.label,
								)
							} else {
								if (destination == Screens.JOURNEY && !journeyPlaceAcked) {
									BadgedBox(badge = {
										Badge(containerColor = MaterialTheme.colorScheme.outline)
									}) {
										Icon(
											painter = rememberVectorPainter(ImageVector.vectorResource(destination.icon)),
											contentDescription = destination.label,
										)
									}
								} else {
									Icon(
										painter = rememberVectorPainter(ImageVector.vectorResource(destination.icon)),
										contentDescription = destination.label,
									)
								}
							}
						}
					}
				},
				scrollBehavior = exitAlwaysScrollBehavior,
			)

			with(adaptiveInfo) {
				if (windowSizeClass.isWidthAtLeastBreakpoint(WIDTH_DP_LARGE_LOWER_BOUND)) {
					Row {
						RailWide(selectedDestination, viewModel, modifier.padding(innerPadding))
					}
				} else if (windowSizeClass.isWidthAtLeastBreakpoint(WIDTH_DP_MEDIUM_LOWER_BOUND)) {
					Row {
						RailNarrow(selectedDestination, viewModel, modifier.padding(innerPadding))
					}
				} else {
					Drawer(selectedDestination, viewModel, modifier)
				}
			}
		}
	}
}

@Composable
fun Content(
	selectedDestination: Screens,
	viewModel: DashboardViewModel,
	drawerState: DrawerState?,
	modifier: Modifier = Modifier
) {
	when (selectedDestination) {
		Screens.SEARCH -> SearchScreen(drawerState,modifier)
		Screens.MAP -> Map(viewModel, drawerState, modifier)
		Screens.JOURNEY -> Journey(viewModel, drawerState, modifier)
	}
}

@Composable
fun RailNarrow(
	selectedDestination: Screens, viewModel: DashboardViewModel, modifier: Modifier = Modifier
) {
	val context = LocalActivity.current

	Row(modifier = modifier.fillMaxWidth()) {
		NavigationRail(
			header = {}) {
			Spacer(Modifier.weight(1f))
			TopActivities.entries.forEach { destination ->
				NavigationRailItem(selected = false, onClick = {
					val intent = Intent(context, destination.route)
					context?.startActivity(intent)
				}, icon = {
					Icon(
						ImageVector.vectorResource(destination.icon),
						contentDescription = stringResource(destination.label)
					)
				}, label = { Text(stringResource(destination.label)) })
			}
			Spacer(Modifier.weight(1f))
		}

		Content(
			selectedDestination,
			viewModel,
			null,
			Modifier
				.padding(end = 16.dp)
				.clip(RoundedCornerShape(16.dp))
		)
	}
}

@Composable
fun RailWide(
	selectedDestination: Screens, viewModel: DashboardViewModel, modifier: Modifier = Modifier
) {
	val state = rememberWideNavigationRailState(WideNavigationRailValue.Expanded)
	val context = LocalActivity.current

	Row(modifier.fillMaxWidth()) {
		WideNavigationRail(
			state = state,
			header = {},
		) {
			Spacer(Modifier.weight(1f))
			TopActivities.entries.forEach { destination ->
				WideNavigationRailItem(railExpanded = true, selected = false, onClick = {
					val intent = Intent(context, destination.route)
					context?.startActivity(intent)
				}, icon = {
					Icon(
						ImageVector.vectorResource(destination.icon),
						contentDescription = stringResource(destination.label)
					)
				}, label = { Text(stringResource(destination.label)) })
			}
			Spacer(Modifier.weight(1f))
		}

		Content(
			selectedDestination,
			viewModel,
			null,
			Modifier
				.padding(end = 16.dp)
				.clip(RoundedCornerShape(16.dp))
		)
	}
}

@Composable
fun Drawer(
	selectedDestination: Screens, viewModel: DashboardViewModel, modifier: Modifier = Modifier
) {
	val drawerState = rememberDrawerState(DrawerValue.Closed)
	val context = LocalActivity.current

	ModalNavigationDrawer(
		drawerState = drawerState, drawerContent = {
			ModalDrawerSheet(drawerState) {
				Column {
					Spacer(Modifier.weight(1f))
					TopActivities.entries.forEach { destination ->
						NavigationDrawerItem(selected = false, onClick = {
							val intent = Intent(context, destination.route)
							context?.startActivity(intent)
						}, icon = {
							Icon(
								ImageVector.vectorResource(destination.icon),
								contentDescription = stringResource(destination.label)
							)
						}, label = { Text(stringResource(destination.label)) })
					}
					Spacer(Modifier.weight(1f))
				}
			}
		}) {
		Content(selectedDestination, viewModel, drawerState, modifier)
	}
}