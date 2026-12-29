// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import xyz.apiote.bimba.czwek.shared.ZonedDateTime
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Itinerary
import xyz.apiote.bimba.czwek.ui.atoms.LineChip
import xyz.apiote.bimba.czwek.ui.atoms.TimePiece

@Composable
fun JourneyCard(
	journey: Itinerary,
	label: String,
	anchorTime: ZonedDateTime,
	onClick: (journey: Itinerary) -> Unit
) {
	ElevatedCard(
		modifier = Modifier.fillMaxWidth()
	) {
		Column(
			modifier = Modifier.padding(16.dp)
		) {
			Row(modifier = Modifier.fillMaxWidth()) {
				Text(text = label, style = MaterialTheme.typography.headlineSmall)
				Spacer(modifier = Modifier.weight(1f))
				Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
					// TODO timezones
					TimePiece(
						ZonedDateTime(journey.startTime, journey.legs.first().from.tz ?: "UTC"), ZonedDateTime(
							journey.legs.first().scheduledStartTime, journey.legs.first().from.tz ?: "UTC"
						), anchorTime
					)
					Text("–")
					// TODO timezones
					TimePiece(
						ZonedDateTime(journey.endTime, journey.legs.last().to.tz ?: "UTC"),
						ZonedDateTime(journey.legs.last().scheduledEndTime, journey.legs.last().to.tz ?: "UTC"),
						anchorTime
					)
				}
			}

			// TODO format duration, units
			Text(text = "${journey.duration / 60} min", style = MaterialTheme.typography.bodyMedium)

			FlowRow(
				horizontalArrangement = Arrangement.spacedBy(16.dp),
				modifier = Modifier.padding(top = 16.dp)
			) {
				journey.legs.forEach { leg ->
					println("${leg.displayName}")
					LineChip(leg.displayName, leg.routeType, leg.mode, leg.routeColor, leg.routeTextColor)
				}
			}
		}
	}
}

