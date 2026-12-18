// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.ui.atoms

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.maplibre.compose.map.MapState
import org.maplibre.spatialk.geojson.Position
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Place

val HEIGHT = 32.dp
val WIDTH = 16.dp
val PADDING = 3.dp
val DOT_SIZE = 10.dp
val HOTSPOT_X_OFFSET = WIDTH / 2
val HOTSPOT_Y_OFFSET = HEIGHT - PADDING - (DOT_SIZE / 2)
val PLATFORM_SIZE = (WIDTH - PADDING).value.sp

@Composable
fun SelectedPlacePill(
	mapState: MapState,
	targetPosition: Position,
	place: Place,
	modifier: Modifier = Modifier,
) {
	val dpTarget = mapState.viewport?.screenLocationFromPosition(targetPosition)

	val target = dpTarget?.let { dpTarget ->
		with(LocalDensity.current) { Offset(dpTarget.x.toPx(), dpTarget.y.toPx()) }
	} ?: return

	Box(modifier = modifier.fillMaxSize()) {
		val dpOffset = with(LocalDensity.current) { DpOffset(target.x.toDp(), target.y.toDp()) }
		Column(
			modifier = modifier
				.absoluteOffset(dpOffset.x - HOTSPOT_X_OFFSET, dpOffset.y - HOTSPOT_Y_OFFSET)
				.size(WIDTH, HEIGHT)
				.background(
					MaterialTheme.colorScheme.background, RoundedCornerShape(50)
				),
		) {
			if (place.track != null) {
				Platform(
					place.track!!, place.scheduledTrack, size = PLATFORM_SIZE, modifier = Modifier.align(
						Alignment.CenterHorizontally
					)
				)
			} else {
				Spacer(modifier = Modifier.size(20.dp, 20.dp))
			}
			Box(
				modifier
					.background(MaterialTheme.colorScheme.primary, CircleShape)
					.align(Alignment.CenterHorizontally)
			) {
				Spacer(modifier = Modifier.size(DOT_SIZE, DOT_SIZE))
			}
			Spacer(modifier = Modifier.size(PADDING))
		}
	}
}