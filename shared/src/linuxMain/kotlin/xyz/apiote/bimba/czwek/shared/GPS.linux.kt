// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared

import kotlin.experimental.ExperimentalObjCRefinement
import kotlin.native.HiddenFromObjC

@OptIn(ExperimentalObjCRefinement::class)
@HiddenFromObjC
actual fun requestLocation(
	onLocationChange: (lat: Double, lon: Double, bearing: Float) -> Unit,
	onSensorChange: () -> Unit,
	params: LocationRequestParams
) {
}