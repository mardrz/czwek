// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.ui

import android.content.Context
import android.graphics.drawable.Drawable
import androidx.appcompat.content.res.AppCompatResources
import xyz.apiote.bimba.czwek.R
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Mode

// TODO
fun getLineIconID(mode: Mode, routeType: Int?): Int {
	return when (routeType) {
		null -> when (mode) {
			Mode.WALK -> R.drawable.walk_black
			Mode.BIKE -> R.drawable.bike
			Mode.RENTAL -> R.drawable.vehicle_black
			Mode.CAR -> R.drawable.vehicle_black
			Mode.HGV -> R.drawable.vehicle_black
			Mode.CAR_PARKING -> R.drawable.vehicle_black
			Mode.CAR_DROPOFF -> R.drawable.vehicle_black
			Mode.ODM -> R.drawable.vehicle_black
			Mode.RIDE_SHARING -> R.drawable.vehicle_black
			Mode.FLEX -> R.drawable.vehicle_black
			Mode.DEBUG_BUS_ROUTE -> R.drawable.vehicle_black
			Mode.DEBUG_RAILWAY_ROUTE -> R.drawable.vehicle_black
			Mode.DEBUG_FERRY_ROUTE -> R.drawable.vehicle_black
			Mode.TRANSIT -> R.drawable.vehicle_black
			Mode.TRAM -> R.drawable.vehicle_black
			Mode.SUBWAY -> R.drawable.vehicle_black
			Mode.FERRY -> R.drawable.vehicle_black
			Mode.AIRPLANE -> R.drawable.vehicle_black
			Mode.BUS -> R.drawable.vehicle_black
			Mode.COACH -> R.drawable.vehicle_black
			Mode.RAIL -> R.drawable.vehicle_black
			Mode.HIGHSPEED_RAIL -> R.drawable.vehicle_black
			Mode.LONG_DISTANCE -> R.drawable.vehicle_black
			Mode.NIGHT_RAIL -> R.drawable.vehicle_black
			Mode.REGIONAL_FAST_RAIL -> R.drawable.vehicle_black
			Mode.REGIONAL_RAIL -> R.drawable.vehicle_black
			Mode.SUBURBAN -> R.drawable.vehicle_black
			Mode.FUNICULAR -> R.drawable.vehicle_black
			Mode.AERIAL_LIFT -> R.drawable.vehicle_black
			Mode.OTHER -> R.drawable.vehicle_black
			Mode.AREAL_LIFT -> R.drawable.vehicle_black
			Mode.METRO -> R.drawable.vehicle_black
			Mode.CABLE_CAR -> R.drawable.vehicle_black
		}

		else -> R.drawable.vehicle_black
	}
}

fun getLineIcon(context: Context, mode: Mode, routeType: Int?): Drawable {
	return AppCompatResources.getDrawable(context, getLineIconID(mode, routeType))!!
}

// TODO
fun getLineIconDescriptionID(mode: Mode, routeType: Int?): Int {
	return when (routeType) {
		null -> when (mode) {
			Mode.RIDE_SHARING -> R.string.vehicle_headsign
			Mode.WALK -> R.string.vehicle_headsign
			Mode.BIKE -> R.string.vehicle_headsign
			Mode.RENTAL -> R.string.vehicle_headsign
			Mode.CAR -> R.string.vehicle_headsign
			Mode.HGV -> R.string.vehicle_headsign
			Mode.CAR_PARKING -> R.string.vehicle_headsign
			Mode.CAR_DROPOFF -> R.string.vehicle_headsign
			Mode.ODM -> R.string.vehicle_headsign
			Mode.FLEX -> R.string.vehicle_headsign
			Mode.DEBUG_BUS_ROUTE -> R.string.vehicle_headsign
			Mode.DEBUG_RAILWAY_ROUTE -> R.string.vehicle_headsign
			Mode.DEBUG_FERRY_ROUTE -> R.string.vehicle_headsign
			Mode.TRANSIT -> R.string.vehicle_headsign
			Mode.TRAM -> R.string.vehicle_headsign
			Mode.SUBWAY -> R.string.vehicle_headsign
			Mode.FERRY -> R.string.vehicle_headsign
			Mode.AIRPLANE -> R.string.vehicle_headsign
			Mode.BUS -> R.string.vehicle_headsign
			Mode.COACH -> R.string.vehicle_headsign
			Mode.RAIL -> R.string.vehicle_headsign
			Mode.HIGHSPEED_RAIL -> R.string.vehicle_headsign
			Mode.LONG_DISTANCE -> R.string.vehicle_headsign
			Mode.NIGHT_RAIL -> R.string.vehicle_headsign
			Mode.REGIONAL_FAST_RAIL -> R.string.vehicle_headsign
			Mode.REGIONAL_RAIL -> R.string.vehicle_headsign
			Mode.SUBURBAN -> R.string.vehicle_headsign
			Mode.FUNICULAR -> R.string.vehicle_headsign
			Mode.AERIAL_LIFT -> R.string.vehicle_headsign
			Mode.OTHER -> R.string.vehicle_headsign
			Mode.AREAL_LIFT -> R.string.vehicle_headsign
			Mode.METRO -> R.string.vehicle_headsign
			Mode.CABLE_CAR -> R.string.vehicle_headsign
		}
		else -> R.string.vehicle_headsign
	}
}