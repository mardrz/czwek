// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared

import xyz.apiote.bimba.czwek.shared.api.transitous.model.Place

actual suspend fun getStopsOnMap(
	bottom: Double, top: Double, left: Double, right: Double
): List<Place> {
	return listOf()
}