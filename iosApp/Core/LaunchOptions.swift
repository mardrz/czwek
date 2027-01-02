// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import Foundation
import sharedKit

/// Arguments that UI tests start the app with. Release builds ignore them.
///
/// - `-BimbaMockServer http://localhost:1234` replaces every remote address, keeps settings and
///   favourites apart from the real ones, and starts with both empty.
/// - `-BimbaLocation 52.41,16.91` replaces Core Location.
/// - `-BimbaFavourites <text>` is the content of the favourites file, only with a mock server.
/// - `-BimbaAppearance dark` or `light` replaces the appearance of the device, which UI tests cannot
///   change reliably in the Simulator.
/// - `-BimbaOpen departures` opens a screen with sample data, see `SampleRoutes`.
struct LaunchOptions {
    var mockServer: String?
    var location: GeoPoint?
    var screen: String?
    var favourites: String?
    var appearance: String?

    static let current = LaunchOptions(arguments: ProcessInfo.processInfo.arguments)

    /// Whether the app only hosts unit tests and should do nothing by itself.
    static var isHostingTests: Bool {
        ProcessInfo.processInfo.environment["XCTestConfigurationFilePath"] != nil
    }

    init(arguments: [String]) {
        #if DEBUG
        func value(_ name: String) -> String? {
            guard let index = arguments.firstIndex(of: name), index + 1 < arguments.count else { return nil }
            return arguments[index + 1]
        }
        mockServer = value("-BimbaMockServer")
        screen = value("-BimbaOpen")
        favourites = value("-BimbaFavourites")
        appearance = value("-BimbaAppearance")
        let coordinates = value("-BimbaLocation")?.split(separator: ",").compactMap { Double($0) } ?? []
        if coordinates.count == 2 {
            location = GeoPoint(latitude: coordinates[0], longitude: coordinates[1])
        }
        #endif
    }
}
