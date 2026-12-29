// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.ui.atoms

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Mode
import xyz.apiote.bimba.czwek.ui.getLineIconDescriptionID
import xyz.apiote.bimba.czwek.ui.getLineIconID

@Composable
fun LineChip(
	displayName: String?, routeType: Int?, mode: Mode, routeColor: String?, routeTextColor: String?
) {
	val colours = RouteColours(routeColor, routeTextColor)
	Row(
		modifier = Modifier
			.background(colours.colour, shape = RoundedCornerShape(8.dp))
			.border(1.dp, colours.textColour, shape = RoundedCornerShape(8.dp))
	) {
		Icon(
			modifier = Modifier
				.padding(4.dp)
				.align(Alignment.CenterVertically),
			tint = colours.textColour,
			imageVector = ImageVector.vectorResource(
				getLineIconID(
					mode, routeType
				)
			),
			contentDescription = stringResource(getLineIconDescriptionID(mode, routeType)),
		)
		if (!displayName.isNullOrBlank()) {
			Text(
				displayName,
				style = MaterialTheme.typography.bodyMedium,
				color = colours.textColour,
				modifier = Modifier
					.align(Alignment.CenterVertically)
					.padding(end = 8.dp)
			)
		}
	}
}

@Preview
@Composable
fun PreviewLineChip() {
	LineChip("Circle", 1, Mode.METRO, "ffcd00", "10069f")
}
