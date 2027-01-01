// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import sharedKit
import SwiftUI

/// All settings of the Android app, with the same keys and defaults.
struct SettingsScreen: View {
    @Environment(AppContainer.self) private var container
    @State private var editedAddress: EditedAddress?
    @State private var isAskingForConsent = false

    var body: some View {
        @Bindable var settings = container.settings
        Form {
            Section {
                Picker(Strings.text("units_title"), selection: $settings.unitSetting) {
                    ForEach(Self.units, id: \.value) { Text($0.title).tag($0.value) }
                }
                .accessibilityIdentifier("units")
            } header: {
                SettingsHeader(iconName: "il_units", titleKey: "units")
            }
            Section {
                Picker(Strings.text("map_mode_light_dark"), selection: $settings.mapAppearance) {
                    Text(Strings.text("map_mode_device")).tag(MapAppearance.device)
                    Text(Strings.text("map_mode_light")).tag(MapAppearance.light)
                    Text(Strings.text("map_mode_dark")).tag(MapAppearance.dark)
                }
                Toggle(Strings.text("use_system_font"), isOn: $settings.usesSystemFont)
                    .accessibilityIdentifier("systemFont")
            } header: {
                SettingsHeader(iconName: "il_appearance", titleKey: "appearance")
            }
            Section {
                AddressRow(titleKey: "transitous_address", address: settings.serverAddress) {
                    editedAddress = .server
                }
                .accessibilityIdentifier("serverAddress")
            } header: {
                SettingsHeader(iconName: "il_transitous", titleKey: "transitous")
            }
            Section {
                Picker(Strings.text("steps_announcements"), selection: $settings.stepAnnouncements) {
                    Text(Strings.text("announce_every_step")).tag(StepAnnouncements.every)
                    Text(Strings.text("announce_major_step")).tag(StepAnnouncements.major)
                    Text(Strings.text("announce_no_step")).tag(StepAnnouncements.none)
                }
                Picker(Strings.text("stops_announcements"), selection: $settings.stopAnnouncements) {
                    Text(Strings.text("announce_every_stop")).tag(StopAnnouncements.every)
                    Text(Strings.text("announce_last_two_stops")).tag(StopAnnouncements.lastTwo)
                    Text(Strings.text("announce_last_one_stop")).tag(StopAnnouncements.lastOne)
                    Text(Strings.text("announce_no_stop")).tag(StopAnnouncements.none)
                }
                Toggle(isOn: sharing) {
                    Text(Strings.text("crowdsource_vehicle_position"))
                    Text(Strings.text("periodically_send_location_to_calculate_realtime_data_for_trips"))
                        .bimbaFont(.footnote)
                }
                .accessibilityIdentifier("sharePosition")
                AddressRow(titleKey: "trips_crowdsourcing_address", address: settings.crowdsourcingAddress) {
                    editedAddress = .crowdsourcing
                }
            } header: {
                SettingsHeader(iconName: "il_companion", titleKey: "companion")
            }
        }
        .pickerStyle(.navigationLink)
        .scrollContentBackground(.hidden)
        .screen(title: Strings.text("title_settings"))
        .sheet(item: $editedAddress) { AddressEditor(edited: $0) }
        .sheet(isPresented: $isAskingForConsent) { SharingConsent() }
    }

    /// Turning it on asks first; the switch moves only after the user agrees.
    private var sharing: Binding<Bool> {
        Binding {
            container.settings.isSharingPosition
        } set: { isOn in
            if isOn { isAskingForConsent = true } else { container.settings.stopSharingPosition() }
        }
    }

    private static var units: [(value: String, title: String)] {
        [
            (UnitSetting.systemDefault.value, Strings.text("units_locale_based")),
            (UnitSetting.metric.value, Strings.text("units_metric")),
            (UnitSetting.imperial.value, Strings.text("units_imperial")),
            (UnitSetting.usCustomary.value, Strings.text("units_customary")),
            (UnitSetting.tgm10.value, Strings.text("units_tgm10")),
            (UnitSetting.tgm12.value, Strings.text("units_tgm12")),
        ]
    }
}

private struct SettingsHeader: View {
    let iconName: String
    let titleKey: String

    var body: some View {
        HStack {
            Icon(iconName, size: 32)
            Text(Strings.text(titleKey))
                .bimbaFont(.headline)
                .foregroundStyle(Palette.onSurface)
        }
        .textCase(nil)
        .accessibilityElement(children: .combine)
        .accessibilityAddTraits(.isHeader)
    }
}

private struct AddressRow: View {
    let titleKey: String
    let address: String
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            VStack(alignment: .leading, spacing: 4) {
                Text(Strings.text(titleKey)).foregroundStyle(Palette.onSurface)
                Text(address).bimbaFont(.footnote).foregroundStyle(Palette.onSurfaceVariant)
            }
        }
    }
}
