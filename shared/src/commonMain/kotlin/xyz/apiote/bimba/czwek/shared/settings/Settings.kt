// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.settings

import xyz.apiote.bimba.czwek.shared.motis.MotisConfiguration

/** Values of the unit system setting. */
enum class UnitSetting(val value: String) {
	SYSTEM_DEFAULT("default"), METRIC("metric"), IMPERIAL("imperial"), US_CUSTOMARY("customary"),
	TGM_10("tgm10"), TGM_12("tgm12");

	companion object {
		/** Anything unknown, including `locale` offered by Android, is the system default. */
		fun of(value: String?): UnitSetting = entries.firstOrNull { it.value == value } ?: SYSTEM_DEFAULT
	}
}

enum class MapAppearance(val value: String) {
	DEVICE("device"), LIGHT("light"), DARK("dark");

	companion object {
		fun of(value: String?): MapAppearance = entries.firstOrNull { it.value == value } ?: DEVICE
	}
}

/** Which walking instructions the companion reads aloud. */
enum class StepAnnouncements(val value: String) {
	EVERY("every"), MAJOR("major"), NONE("none");

	companion object {
		fun of(value: String?): StepAnnouncements = entries.firstOrNull { it.value == value } ?: EVERY
	}
}

/** Which stops the companion reads aloud. */
enum class StopAnnouncements(val value: String) {
	EVERY("every"), LAST_TWO("last_two"), LAST_ONE("last_one"), NONE("none");

	companion object {
		fun of(value: String?): StopAnnouncements = entries.firstOrNull { it.value == value } ?: LAST_TWO
	}
}

/** Keys under which settings are stored, the same as on Android. */
object SettingsKeys {
	const val UNIT_SYSTEM = "unit_system"
	const val MAP_APPEARANCE = "map_mode_dark_light"
	const val USE_SYSTEM_FONT = "use_system_font"
	const val SERVER_ADDRESS = "transitous_address"
	const val ANNOUNCE_STEPS = "announce_steps"
	const val ANNOUNCE_STOPS = "announce_stops"
	const val SHARE_POSITION = "crowdsource_position"
	const val CROWDSOURCING_ADDRESS = "crowdsourcing_address"
	const val MAP_ZOOM = "mapZoom"
	const val MAP_CENTRE_LATITUDE = "mapCentreLat"
	const val MAP_CENTRE_LONGITUDE = "mapCentreLon"
}

/** Values to use before the user changes anything. */
object SettingsDefaults {
	const val UNIT_SYSTEM = "default"
	const val MAP_APPEARANCE = "device"
	const val USE_SYSTEM_FONT = false
	const val SERVER_ADDRESS = MotisConfiguration.DEFAULT_BASE_URL
	const val ANNOUNCE_STEPS = "every"
	const val ANNOUNCE_STOPS = "last_two"
	const val SHARE_POSITION = false
	const val CROWDSOURCING_ADDRESS = MotisConfiguration.DEFAULT_CROWDSOURCING_ADDRESS
	const val MAP_ZOOM = 17.0
	const val MAP_CENTRE_LATITUDE = 52.39511
	const val MAP_CENTRE_LONGITUDE = 16.89506
}
