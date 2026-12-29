// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.ui.atoms

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import kotlinx.datetime.LocalDateTime
import xyz.apiote.bimba.czwek.R
import xyz.apiote.bimba.czwek.shared.ZonedDateTime

@Composable
fun TimePiece(time: ZonedDateTime, scheduleTime: ZonedDateTime, anchor: ZonedDateTime? = null) {
	Column {
		if (time != scheduleTime) {
			Text(
				text = scheduleTime.formatTime(),
				style = MaterialTheme.typography.labelMedium.copy(textDecoration = TextDecoration.LineThrough),
				modifier = Modifier
					.alpha(0.66f)
					.align(Alignment.End)
			)
		}
		Text(
			text = time.formatTime(),
			style = MaterialTheme.typography.bodyLarge,
			modifier = Modifier.align(Alignment.End)
		)

		if (anchor != null) {
			val daysDifference = time.daysSince(anchor)
			if (daysDifference > 0) {
				Text(
					text = stringResource(R.string.plusDays, daysDifference),
					style = MaterialTheme.typography.labelMedium,
					modifier = Modifier.align(Alignment.End)
				)
			}
		}
	}
}

@Preview
@Composable
fun PreviewTimePiece() {
	TimePiece(
		ZonedDateTime(LocalDateTime(2001, 5, 25, 11, 11, 0), "Europe/Warsaw"),
		ZonedDateTime(LocalDateTime(2001, 5, 25, 11, 10, 0), "Europe/Warsaw")
	)
}
