// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared

abstract class LocationRequestParams

expect fun requestLocation(
	onLocationChange: (lat: Double, lon: Double, bearing: Float) -> Unit,
	onSensorChange: () -> Unit,
	params: LocationRequestParams
)
