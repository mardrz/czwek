// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.model

import xyz.apiote.bimba.czwek.shared.api.transitous.model.Mode

/**
 * The kind of vehicle serving a line, following the extended GTFS route types.
 * [iconName] is the base name of the matching drawable in the Android app.
 */
enum class LineType(val iconName: String) {
	WALK("walk_black"),

	METRO_UNDERGROUND("underground_black"), TRAIN("train_black"), CABLE_TRAM("cable_tram_black"),
	CABLE_RAIL("aerial_rail_black"), MONORAIL("monorail_black"),

	TRAIN_RAPID("train_rapid_black"), TRAIN_DISTANCE("train_distance_black"),
	TRAIN_INTERREGIO("train_black"), TRAIN_CAR_TRANSPORT("train_black"),
	TRAIN_SLEEPER("train_night_black"), TRAIN_REGIO("train_black"), TRAIN_TOURIST("train_black"),
	TRAIN_SHUTTLE("train_black"), TRAIN_SUBURBAN("train_light_black"),
	TRAIN_REPLACEMENT("train_black"), TRAIN_SPECIAL("train_black"),
	TRAIN_LORRY_TRANSPORT("train_black"), TRAIN_ALL("train_black"),
	TRAIN_CROSS_COUNTRY("train_black"), TRAIN_VEHICLE_TRANSPORT("train_black"),
	TRAIN_RACK("train_black"), TRAIN_ADDITIONAL("train_black"),

	COACH("coach_black"), COACH_CROSS_COUNTRY("coach_black"), COACH_INTERREGIO("coach_black"),
	COACH_SHUTTLE("coach_black"), COACH_REGIO("coach_black"), COACH_SPECIAL("coach_black"),
	COACH_SIGHTSEEING("coach_black"), COACH_TOURIST("coach_black"), COACH_COMMUTER("coach_black"),
	COACH_ALL("coach_black"),

	URBAN("urban_black"), URBAN_METRO("metro_black"), URBAN_UNDERGROUND("underground_black"),
	URBAN_RAIL("urban_black"), URBAN_ALL("vehicle_black"), URBAN_MONORAIL("monorail_black"),

	BUS("bus_black"), BUS_REGIO("bus_black"), BUS_RAPID("bus_black"), BUS_STOPPING("bus_black"),
	BUS_LOCAL("bus_black"), BUS_NIGHT("bus_night_black"), BUS_POST("bus_black"),
	BUS_SPECIAL_NEEDS("bus_black"), BUS_MOBILITY("bus_black"), BUS_MOBILITY_REGISTERED("bus_black"),
	BUS_SIGHTSEEING("bus_black"), BUS_SHUTTLE("bus_black"), BUS_SCHOOL("bus_school_black"),
	BUS_SCHOOL_PUBLIC_SERVICE("bus_black"), BUS_RAIL_REPLACEMENT("bus_black"),
	BUS_DEMAND("bus_black"), BUS_ALL("bus_black"),

	TROLLEYBUS("trolleybus_black"),

	TRAM("tram_black"), TRAM_CITY("tram_black"), TRAM_LOCAL("tram_black"), TRAM_REGIO("tram_black"),
	TRAM_SIGHTSEEING("tram_black"), TRAM_SHUTTLE("tram_black"), TRAM_ALL("tram_black"),

	WATER("water_vehicle_black"),

	AIR("plane_black"),

	FERRY("ferry_black"),

	AERIAL_LIFT("aerial_lift_black"), TELECABIN("vehicle_black"), CABLE_CAR("vehicle_black"),
	ELEVATOR("vehicle_black"), CHAIR_LIFT("chairlift_black"), DRAG_LIFT("vehicle_black"),
	TELECABIN_SMALL("vehicle_black"), TELECABIN_ALL("vehicle_black"),

	FUNICULAR("funicular_black"),

	TAXI("taxi_black"), TAXI_COMMUNAL("vehicle_black"), TAXI_WATER("vehicle_black"),
	TAXI_RAIL("vehicle_black"), TAXI_BIKE("vehicle_black"), TAXI_LICENSED("vehicle_black"),
	TAXI_PRIVATE_HIRE("vehicle_black"), TAXI_ALL("vehicle_black"),

	MISC("vehicle_black"),

	HORSE_CARRIAGE("vehicle_black");

	companion object {
		private val byRouteType = mapOf(
			0 to TRAM, 1 to METRO_UNDERGROUND, 2 to TRAIN, 3 to BUS, 4 to FERRY, 5 to CABLE_TRAM,
			6 to CABLE_RAIL, 7 to FUNICULAR, 11 to TROLLEYBUS, 12 to MONORAIL,
			800 to TROLLEYBUS, 1000 to WATER, 1100 to AIR, 1200 to FERRY, 1400 to FUNICULAR,
			1700 to MISC, 1702 to HORSE_CARRIAGE
		) + numbered(
			100, TRAIN, TRAIN_RAPID, TRAIN_DISTANCE, TRAIN_INTERREGIO, TRAIN_CAR_TRANSPORT,
			TRAIN_SLEEPER, TRAIN_REGIO, TRAIN_TOURIST, TRAIN_SHUTTLE, TRAIN_SUBURBAN, TRAIN_REPLACEMENT,
			TRAIN_SPECIAL, TRAIN_LORRY_TRANSPORT, TRAIN_ALL, TRAIN_CROSS_COUNTRY, TRAIN_VEHICLE_TRANSPORT,
			TRAIN_RACK, TRAIN_ADDITIONAL
		) + numbered(
			200, COACH, COACH_CROSS_COUNTRY, COACH_INTERREGIO, COACH_SHUTTLE, COACH_REGIO, COACH_SPECIAL,
			COACH_SIGHTSEEING, COACH_TOURIST, COACH_COMMUTER, COACH_ALL
		) + numbered(
			400, URBAN, URBAN_METRO, URBAN_UNDERGROUND, URBAN_RAIL, URBAN_ALL, URBAN_MONORAIL
		) + numbered(
			700, BUS, BUS_REGIO, BUS_RAPID, BUS_STOPPING, BUS_LOCAL, BUS_NIGHT, BUS_POST,
			BUS_SPECIAL_NEEDS, BUS_MOBILITY, BUS_MOBILITY_REGISTERED, BUS_SIGHTSEEING, BUS_SHUTTLE,
			BUS_SCHOOL, BUS_SCHOOL_PUBLIC_SERVICE, BUS_RAIL_REPLACEMENT, BUS_DEMAND, BUS_ALL
		) + numbered(
			900, TRAM, TRAM_CITY, TRAM_LOCAL, TRAM_REGIO, TRAM_SIGHTSEEING, TRAM_SHUTTLE, TRAM_ALL
		) + numbered(
			1300, AERIAL_LIFT, TELECABIN, CABLE_CAR, ELEVATOR, CHAIR_LIFT, DRAG_LIFT, TELECABIN_SMALL,
			TELECABIN_ALL
		) + numbered(
			1500, TAXI, TAXI_COMMUNAL, TAXI_WATER, TAXI_RAIL, TAXI_BIKE, TAXI_LICENSED,
			TAXI_PRIVATE_HIRE, TAXI_ALL
		)

		private fun numbered(first: Int, vararg types: LineType) =
			types.withIndex().associate { (i, type) -> first + i to type }

		/** The GTFS route type is more precise, so [mode] only decides when that is missing or unknown. */
		internal fun of(mode: Mode, routeType: Int?): LineType = byRouteType[routeType] ?: when (mode) {
			Mode.WALK -> WALK
			Mode.AIRPLANE -> AIR
			Mode.TRAM -> TRAM
			Mode.SUBWAY -> URBAN_UNDERGROUND
			Mode.FERRY -> FERRY
			Mode.METRO, Mode.SUBURBAN -> URBAN_METRO
			Mode.BUS -> BUS
			Mode.COACH -> COACH
			Mode.RAIL, Mode.REGIONAL_FAST_RAIL -> TRAIN
			Mode.HIGHSPEED_RAIL -> TRAIN_RAPID
			Mode.LONG_DISTANCE -> TRAIN_DISTANCE
			Mode.NIGHT_RAIL -> TRAIN_SLEEPER
			Mode.REGIONAL_RAIL -> TRAIN_REGIO
			Mode.CABLE_CAR -> CABLE_RAIL
			Mode.FUNICULAR -> FUNICULAR
			Mode.AREAL_LIFT, Mode.AERIAL_LIFT -> AERIAL_LIFT
			else -> MISC
		}
	}
}
