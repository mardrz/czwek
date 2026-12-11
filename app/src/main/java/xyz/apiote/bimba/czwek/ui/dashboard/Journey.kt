// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.ui.dashboard

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import xyz.apiote.bimba.czwek.ui.theme.BimbaTheme

@Composable
fun Journey(name: String, modifier: Modifier = Modifier) {
	Scaffold(modifier = modifier) { contentPadding ->
		Text(
			text = "Journey $name!", modifier = Modifier.padding(contentPadding)
		)
	}
}

@Preview(showBackground = true)
@Composable
fun JourneyPreview() {
	BimbaTheme {
		Journey("Journey")
	}
}

