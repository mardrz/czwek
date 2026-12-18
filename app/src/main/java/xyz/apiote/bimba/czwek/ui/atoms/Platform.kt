// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.ui.atoms

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun Platform(
	track: String,
	scheduledTrack: String?,
	modifier: Modifier = Modifier,
	size: TextUnit = 24.sp
) { // TODO size
	// TODO must be square ?
	val [modifier, color] = if (scheduledTrack != null && scheduledTrack != track) {
		Pair(
			modifier.background(MaterialTheme.colorScheme.tertiaryContainer, RoundedCornerShape(25)), // TODO corner
			MaterialTheme.colorScheme.onTertiaryContainer
		)
	} else {
		Pair(
			modifier,
			Color.Unspecified
		)
	}
	Box(
		modifier = modifier.border(
			2.dp, MaterialTheme.colorScheme.onBackground, RoundedCornerShape(25) // TODO corner
		), contentAlignment = Alignment.Center
	) {
		Text(
			fontSize = size, text = track,
			color = color
		)
	}
}