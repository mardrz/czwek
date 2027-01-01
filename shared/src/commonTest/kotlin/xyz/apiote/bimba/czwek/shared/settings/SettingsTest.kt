// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.settings

import kotlin.test.Test
import kotlin.test.assertEquals

class SettingsTest {
	@Test
	fun readsStoredValues() {
		assertEquals(UnitSetting.TGM_12, UnitSetting.of("tgm12"))
		assertEquals(MapAppearance.DARK, MapAppearance.of("dark"))
		assertEquals(StepAnnouncements.MAJOR, StepAnnouncements.of("major"))
		assertEquals(StopAnnouncements.LAST_ONE, StopAnnouncements.of("last_one"))
	}

	@Test
	fun fallsBackToTheDefaults() {
		listOf(null, "", "nonsense").forEach {
			assertEquals(SettingsDefaults.UNIT_SYSTEM, UnitSetting.of(it).value)
			assertEquals(SettingsDefaults.MAP_APPEARANCE, MapAppearance.of(it).value)
			assertEquals(SettingsDefaults.ANNOUNCE_STEPS, StepAnnouncements.of(it).value)
			assertEquals(SettingsDefaults.ANNOUNCE_STOPS, StopAnnouncements.of(it).value)
		}
		assertEquals(UnitSetting.SYSTEM_DEFAULT, UnitSetting.of("locale"))
	}
}
