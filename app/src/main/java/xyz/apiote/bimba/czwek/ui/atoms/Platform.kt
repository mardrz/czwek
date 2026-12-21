// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.ui.atoms

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.max
import kotlin.math.min

@Composable
fun Platform(
	track: String, scheduledTrack: String?, modifier: Modifier = Modifier, size: TextUnit = 16.sp
) {
	val [modifier, color] = if (scheduledTrack != null && scheduledTrack != track) {
		Pair(
			modifier.background(
				MaterialTheme.colorScheme.tertiaryContainer
			), MaterialTheme.colorScheme.onTertiaryContainer
		)
	} else {
		Pair(
			modifier, Color.Unspecified
		)
	}
	Box(
		modifier = modifier
			.border(
				1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(25) // TODO corner
			), contentAlignment = Alignment.Center
	) {
		Text(
			textAlign = TextAlign.Center,
			modifier = Modifier
				.squareSize()
				.padding((size.value/8).dp), fontSize = size, text = track, color = color
		)
	}
}

// https://stackoverflow.com/a/77231688
@Stable
fun Modifier.squareSize(
	position: Float = 0.5f,
): Modifier = layout { measurable, constraints ->
	val constraintsSize = min(constraints.maxWidth, constraints.maxHeight)
	val squareConstraints = constraints.copy(
		maxWidth = constraintsSize,
		maxHeight = constraintsSize,
	)

	val placeable = measurable.measure(squareConstraints)
	val size = max(placeable.width, placeable.height)

	layout(width = size, height = size) {
		val x = ((size - placeable.width) * position).toInt()
		val y = ((size - placeable.height) * position).toInt()
		placeable.placeRelative(x, y)
	}
}