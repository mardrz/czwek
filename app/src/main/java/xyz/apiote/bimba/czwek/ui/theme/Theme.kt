// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import xyz.apiote.bimba.czwek.R

private val DarkColorScheme = darkColorScheme(
	primary = Color(0xff89d0ed),
	onPrimary = Color(0xff003544),
	primaryContainer = Color(0xff004d62),
	onPrimaryContainer = Color(0xffbaeaff),
	secondary = Color(0xffb3cad5),
	onSecondary = Color(0xff1e333c),
	secondaryContainer = Color(0xff354a53),
	onSecondaryContainer = Color(0xffcfe6f1),
	tertiary = Color(0xffa4d397),
	onTertiary = Color(0xff0f380d),
	tertiaryContainer = Color(0xff275021),
	onTertiaryContainer = Color(0xffbff0b1),
	error = Color(0xffffb4a5),
	onError = Color(0xff561e14),
	errorContainer = Color(0xff733428),
	onErrorContainer = Color(0xffffdad3),
	background = Color(0xff000000),
	onBackground = Color(0xffe0e2e8),
	surface = Color(0xff101418),
	onSurface = Color(0xffe0e2e8),
	surfaceVariant = Color(0xff1c2024),
	onSurfaceVariant = Color(0xffc0c9c1),
	outline = Color(0xff8a938c),
	outlineVariant = Color(0xff404943),
	scrim = Color(0xff000000),
	inverseSurface = Color(0xffe0e2e8),
	inverseOnSurface = Color(0xff2d3135),
	inversePrimary = Color(0xff0c6780),
	surfaceDim = Color(0xff101418),
	surfaceBright = Color(0xff363a3e),
	surfaceContainerLowest = Color(0xff0b0f12),
	surfaceContainerLow = Color(0xff181c20),
	surfaceContainer = Color(0xff1c2024),
	surfaceContainerHigh = Color(0xff272a2e),
	surfaceContainerHighest = Color(0xff313539),
)

private val LightColorScheme = lightColorScheme(
	primary = Color(0xff0c6780),
	onPrimary = Color(0xffffffff),
	primaryContainer = Color(0xffbaeaff),
	onPrimaryContainer = Color(0xff004d62),
	secondary = Color(0xff4c626b),
	onSecondary = Color(0xffffffff),
	secondaryContainer = Color(0xffcfe6f1),
	onSecondaryContainer = Color(0xff354a53),
	tertiary = Color(0xff3e6837),
	onTertiary = Color(0xffffffff),
	tertiaryContainer = Color(0xffbff0b1),
	onTertiaryContainer = Color(0xFF275021),
	error = Color(0xff904b3d),
	onError = Color(0xffffffff),
	errorContainer = Color(0xffffdad3),
	onErrorContainer = Color(0xFF733428),
	background = Color(0xffffffff),
	onBackground = Color(0xff181c20),
	surface = Color(0xfff7f9ff),
	onSurface = Color(0xff181c20),
	surfaceVariant = Color(0xffebeef3),
	onSurfaceVariant = Color(0xFF404943),
	outline = Color(0xFF707973),
	outlineVariant = Color(0xffc0c9c1),
	scrim = Color(0xFF000000),
	inverseSurface = Color(0xff2d3135),
	inverseOnSurface = Color(0xffeef1f6),
	inversePrimary = Color(0xff89d0ed),
	surfaceDim = Color(0xffd7dadf),
	surfaceBright = Color(0xfff7f9ff),
	surfaceContainerLowest = Color(0xffffffff),
	surfaceContainerLow = Color(0xfff1f4f9),
	surfaceContainer = Color(0xffebeef3),
	surfaceContainerHigh = Color(0xffe6e8ee),
	surfaceContainerHighest = Color(0xffe0e2e8),
)

private val Typography = androidx.compose.material3.Typography(
	fontFamily = FontFamily(
		Font(R.font.yellowcircle8, FontWeight.Normal),
	),
)

@Composable
fun BimbaTheme(
	darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit
) {
	val colorScheme = when {
		Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
			val context = LocalContext.current
			if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
		}

		darkTheme -> DarkColorScheme
		else -> LightColorScheme
	}

	MaterialTheme(
		colorScheme = colorScheme, typography = Typography, content = content
	)
}