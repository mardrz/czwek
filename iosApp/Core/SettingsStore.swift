// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import Foundation
import Observation
import sharedKit

/// The user's settings, stored under the same keys as on Android.
@MainActor @Observable
final class SettingsStore {
    /// Changes with every setting, which makes views that read any of them update.
    private var revision = 0
    @ObservationIgnored private let defaults: UserDefaults

    init(defaults: UserDefaults) {
        self.defaults = defaults
    }

    var unitSetting: String {
        get { read(SettingsKeys.shared.UNIT_SYSTEM, SettingsDefaults.shared.UNIT_SYSTEM) }
        set { write(SettingsKeys.shared.UNIT_SYSTEM, newValue) }
    }

    var mapAppearance: MapAppearance {
        get {
            MapAppearance.companion.of(
                value: read(SettingsKeys.shared.MAP_APPEARANCE, SettingsDefaults.shared.MAP_APPEARANCE)
            )
        }
        set { write(SettingsKeys.shared.MAP_APPEARANCE, newValue.value) }
    }

    var usesSystemFont: Bool {
        get { read(SettingsKeys.shared.USE_SYSTEM_FONT, SettingsDefaults.shared.USE_SYSTEM_FONT) }
        set { write(SettingsKeys.shared.USE_SYSTEM_FONT, newValue) }
    }

    var serverAddress: String {
        get { read(SettingsKeys.shared.SERVER_ADDRESS, SettingsDefaults.shared.SERVER_ADDRESS) }
        set { write(SettingsKeys.shared.SERVER_ADDRESS, newValue) }
    }

    var stepAnnouncements: StepAnnouncements {
        get {
            StepAnnouncements.companion.of(
                value: read(SettingsKeys.shared.ANNOUNCE_STEPS, SettingsDefaults.shared.ANNOUNCE_STEPS)
            )
        }
        set { write(SettingsKeys.shared.ANNOUNCE_STEPS, newValue.value) }
    }

    var stopAnnouncements: StopAnnouncements {
        get {
            StopAnnouncements.companion.of(
                value: read(SettingsKeys.shared.ANNOUNCE_STOPS, SettingsDefaults.shared.ANNOUNCE_STOPS)
            )
        }
        set { write(SettingsKeys.shared.ANNOUNCE_STOPS, newValue.value) }
    }

    /// Whether the user agreed to send the vehicle's position to `crowdsourcingAddress`.
    /// Only `agreeToSharePosition()` turns it on, after an explanation.
    var isSharingPosition: Bool {
        read(SettingsKeys.shared.SHARE_POSITION, SettingsDefaults.shared.SHARE_POSITION)
    }

    /// Where shared positions go. Changing it withdraws the consent, which was given for another recipient.
    var crowdsourcingAddress: String {
        get { read(SettingsKeys.shared.CROWDSOURCING_ADDRESS, SettingsDefaults.shared.CROWDSOURCING_ADDRESS) }
        set {
            guard newValue != crowdsourcingAddress else { return }
            stopSharingPosition()
            write(SettingsKeys.shared.CROWDSOURCING_ADDRESS, newValue)
        }
    }

    /// Where the map was left.
    var mapCamera: MapCamera {
        get {
            MapCamera(
                centre: GeoPoint(
                    latitude: read(
                        SettingsKeys.shared.MAP_CENTRE_LATITUDE, SettingsDefaults.shared.MAP_CENTRE_LATITUDE
                    ),
                    longitude: read(
                        SettingsKeys.shared.MAP_CENTRE_LONGITUDE, SettingsDefaults.shared.MAP_CENTRE_LONGITUDE
                    )
                ),
                zoom: read(SettingsKeys.shared.MAP_ZOOM, SettingsDefaults.shared.MAP_ZOOM)
            )
        }
        set {
            defaults.set(newValue.centre.latitude, forKey: SettingsKeys.shared.MAP_CENTRE_LATITUDE)
            defaults.set(newValue.centre.longitude, forKey: SettingsKeys.shared.MAP_CENTRE_LONGITUDE)
            defaults.set(newValue.zoom, forKey: SettingsKeys.shared.MAP_ZOOM)
        }
    }

    func agreeToSharePosition() {
        write(SettingsKeys.shared.SHARE_POSITION, true)
    }

    func stopSharingPosition() {
        write(SettingsKeys.shared.SHARE_POSITION, false)
    }

    /// The units to use, where the default follows the region of the device.
    var units: UnitSystem {
        UnitSystem.companion.forSetting(setting: unitSetting, region: Self.region(of: .current))
    }

    static func region(of locale: Locale) -> RegionalMeasurement {
        switch locale.measurementSystem {
        case .us: .unitedStates
        case .uk: .unitedKingdom
        default: .metric
        }
    }

    /// `text` without spaces and a trailing slash if it is a complete web address, otherwise nil.
    nonisolated static func validAddress(_ text: String) -> String? {
        var address = text.trimmingCharacters(in: .whitespacesAndNewlines)
        while address.hasSuffix("/") { address.removeLast() }
        guard let parts = URLComponents(string: address), ["http", "https"].contains(parts.scheme?.lowercased()),
              let host = parts.host, !host.isEmpty
        else { return nil }
        return address
    }

    private func read<Value>(_ key: String, _ initial: Value) -> Value {
        _ = revision
        return defaults.object(forKey: key) as? Value ?? initial
    }

    private func write(_ key: String, _ value: Any) {
        defaults.set(value, forKey: key)
        revision += 1
    }
}

/// What a map shows.
struct MapCamera: Equatable {
    var centre: GeoPoint
    var zoom: Double
}
