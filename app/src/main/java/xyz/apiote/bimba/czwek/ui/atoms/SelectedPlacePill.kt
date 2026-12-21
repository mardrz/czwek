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

val HEIGHT = 72.dp
val WIDTH = 32.dp
val PADDING_TOP = 6.dp
val PADDING_HORIZONTAL = PADDING_TOP
val PADDING_BOTTOM = 9.dp
val DOT_SIZE = 18.dp
val HOTSPOT_X_OFFSET = WIDTH / 2
val HOTSPOT_Y_OFFSET = HEIGHT - PADDING_BOTTOM - (DOT_SIZE / 2)
val PLATFORM_SIZE = (WIDTH - PADDING_HORIZONTAL).value.sp / 2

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
			Spacer(modifier = Modifier.size(PADDING_TOP))
			if (place.track != null) {
				Platform(
					place.track!!, place.scheduledTrack, size = PLATFORM_SIZE, modifier = Modifier.align(
						Alignment.CenterHorizontally
					)
				)
			} else {
				Spacer(modifier = Modifier.size(WIDTH, WIDTH))
			}

			Spacer(modifier = Modifier.weight(1f))

			Box(
				modifier
					.background(MaterialTheme.colorScheme.primary, CircleShape)
					.align(Alignment.CenterHorizontally)
			) {
				Spacer(modifier = Modifier.size(DOT_SIZE, DOT_SIZE))
			}
			Spacer(modifier = Modifier.size(PADDING_BOTTOM))
		}
	}
}