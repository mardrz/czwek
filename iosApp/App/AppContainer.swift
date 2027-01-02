// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import Foundation
import Observation
import sharedKit

/// Everything that screens share. Views get it with `@Environment(AppContainer.self)`.
@MainActor @Observable
final class AppContainer {
    let settings: SettingsStore
    let favourites: FavouritesModel
    let location: LocationService
    let journeyDraft = JourneyDraft()
    @ObservationIgnored private(set) lazy var companion = CompanionSession(container: self)
    /// The connection to the server chosen in the settings. Read it for each request instead of
    /// keeping it, as it is replaced when the address changes.
    private(set) var motis: MotisRepository
    @ObservationIgnored let options: LaunchOptions

    init(options: LaunchOptions, settings: SettingsStore, favouritesStorage: TextStorage) {
        self.options = options
        self.settings = settings
        favourites = FavouritesModel(storage: favouritesStorage)
        location = LocationService(fixedPosition: options.location)
        motis = Self.makeMotis(address: options.mockServer ?? settings.serverAddress)
    }

    /// The container of the running app. With a mock server it starts without any saved data.
    static func make(options: LaunchOptions) -> AppContainer {
        let name = "favourites.json"
        guard options.mockServer != nil else {
            return AppContainer(
                options: options, settings: SettingsStore(defaults: .standard),
                favouritesStorage: FileTextStorage(url: URL.applicationSupportDirectory.appending(path: name))
            )
        }
        let suite = "mock"
        let defaults = UserDefaults(suiteName: suite) ?? .standard
        defaults.removePersistentDomain(forName: suite)
        let url = URL.temporaryDirectory.appending(path: UUID().uuidString).appending(path: name)
        let storage = FileTextStorage(url: url)
        if let favourites = options.favourites { _ = storage.write(text: favourites) }
        return AppContainer(
            options: options, settings: SettingsStore(defaults: defaults),
            favouritesStorage: storage
        )
    }

    /// Converts texts of the shared module. It follows the unit setting, so do not keep it.
    var texts: TextResolver {
        TextResolver(units: settings.units)
    }

    /// Where shared positions go. During tests that is the mock server.
    var crowdsourcingAddress: String {
        options.mockServer.map { "\($0)/crowdsourcing" } ?? settings.crowdsourcingAddress
    }

    /// Whether maps are dark, following the setting and then the device.
    func isMapDark(isDeviceDark: Bool) -> Bool {
        settings.mapAppearance == .dark || settings.mapAppearance == .device && isDeviceDark
    }

    func mapStyle(isDeviceDark: Bool) -> URL {
        let server = options.mockServer ?? "https://tiles.openfreemap.org"
        return URL(string: "\(server)/styles/\(isMapDark(isDeviceDark: isDeviceDark) ? "dark" : "bright")")!
    }

    /// Saves the address and connects to it. Returns false when it is not a web address.
    /// The old connection stays open until its last requests must have ended.
    func changeServer(to text: String) -> Bool {
        guard let address = SettingsStore.validAddress(text) else { return false }
        guard address != settings.serverAddress else { return true }
        settings.serverAddress = address
        let old = motis
        motis = Self.makeMotis(address: options.mockServer ?? address)
        Task {
            try? await Task.sleep(for: .seconds(60))
            old.close()
        }
        return true
    }

    private static func makeMotis(address: String) -> MotisRepository {
        MotisRepository(configuration: MotisConfiguration(
            baseUrl: address, applicationId: Bundle.main.bundleIdentifier ?? "xyz.apiote.bimba.czwek",
            appVersion: AppVersion.current, languages: [Strings.language],
            timeZoneId: TimeZone.current.identifier
        ))
    }
}

enum AppVersion {
    /// The version shown to users, such as 3.99.
    static var current: String {
        Bundle.main.object(forInfoDictionaryKey: "CFBundleShortVersionString") as? String ?? ""
    }
}
