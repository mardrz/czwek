// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import CoreLocation
import Foundation
import Observation
import sharedKit

/// The user's position, for a single request or while a screen is showing it.
///
/// The companion needs background updates and a session of its own; it should not use this class.
@MainActor @Observable
final class LocationService: NSObject {
    /// The latest known position, nil until something asked for it.
    private(set) var position: GeoPoint?
    private(set) var authorisation: CLAuthorizationStatus
    @ObservationIgnored private let manager = CLLocationManager()
    @ObservationIgnored private let fixedPosition: GeoPoint?
    @ObservationIgnored private var followers = 0

    init(fixedPosition: GeoPoint?) {
        self.fixedPosition = fixedPosition
        position = fixedPosition
        authorisation = fixedPosition == nil ? .notDetermined : .authorizedWhenInUse
        super.init()
        guard fixedPosition == nil else { return }
        authorisation = manager.authorizationStatus
        manager.desiredAccuracy = kCLLocationAccuracyBest
        manager.delegate = self
    }

    var isAllowed: Bool {
        authorisation == .authorizedWhenInUse || authorisation == .authorizedAlways
    }

    /// Whether the user refused, so that only the system settings can change it.
    var isRefused: Bool {
        authorisation == .denied || authorisation == .restricted
    }

    /// Shows the system's question if the user has not answered it yet.
    func requestPermission() {
        if authorisation == .notDetermined { manager.requestWhenInUseAuthorization() }
    }

    /// Waits for a position, asking for permission first if needed.
    /// Returns nil when location is refused or nothing arrives within `timeout` seconds.
    func currentPosition(timeout: TimeInterval = 60) async -> GeoPoint? {
        if let fixedPosition { return fixedPosition }
        requestPermission()
        follow()
        defer { unfollow() }
        let start = Date()
        while Date().timeIntervalSince(start) < timeout, !Task.isCancelled, !isRefused {
            if let location = manager.location, location.timestamp.timeIntervalSinceNow > -30 {
                return GeoPoint(location.coordinate)
            }
            try? await Task.sleep(for: .milliseconds(200))
        }
        return nil
    }

    /// Keeps `position` up to date until the matching `unfollow()`.
    func follow() {
        followers += 1
        if fixedPosition == nil, followers == 1 { manager.startUpdatingLocation() }
    }

    func unfollow() {
        followers = max(0, followers - 1)
        if fixedPosition == nil, followers == 0 { manager.stopUpdatingLocation() }
    }
}

extension LocationService: CLLocationManagerDelegate {
    nonisolated func locationManagerDidChangeAuthorization(_ manager: CLLocationManager) {
        let status = manager.authorizationStatus
        Task { @MainActor in authorisation = status }
    }

    nonisolated func locationManager(_ manager: CLLocationManager, didUpdateLocations locations: [CLLocation]) {
        guard let coordinate = locations.last?.coordinate else { return }
        Task { @MainActor in position = GeoPoint(coordinate) }
    }

    nonisolated func locationManager(_ manager: CLLocationManager, didFailWithError error: Error) {}
}

extension GeoPoint {
    convenience init(_ coordinate: CLLocationCoordinate2D) {
        self.init(latitude: coordinate.latitude, longitude: coordinate.longitude)
    }

    var coordinate: CLLocationCoordinate2D {
        CLLocationCoordinate2D(latitude: latitude, longitude: longitude)
    }
}
