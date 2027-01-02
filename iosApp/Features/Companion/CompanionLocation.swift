// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import CoreLocation
import sharedKit

/// The user's position during a journey, also while the screen is off.
///
/// Permission to use location while using the app is enough, because the journey starts in the
/// foreground and `CLBackgroundActivitySession` keeps it going. Updates never pause by themselves:
/// they also keep the app running while the user waits at a stop, which the announcements need.
@MainActor
final class CompanionLocation: NSObject, CompanionLocating {
    var onPosition: ((GeoPoint) -> Void)?
    private let manager = CLLocationManager()
    private var session: CLBackgroundActivitySession?
    /// Older positions come from before the journey and could skip a part of it.
    private static let maximumAge: TimeInterval = 30

    func start() {
        guard session == nil else { return }
        manager.delegate = self
        manager.desiredAccuracy = kCLLocationAccuracyBest
        manager.distanceFilter = 2.5
        manager.activityType = .otherNavigation
        manager.pausesLocationUpdatesAutomatically = false
        manager.allowsBackgroundLocationUpdates = true
        manager.showsBackgroundLocationIndicator = true
        manager.startUpdatingLocation()
        session = CLBackgroundActivitySession()
    }

    func stop() {
        manager.stopUpdatingLocation()
        manager.allowsBackgroundLocationUpdates = false
        manager.delegate = nil
        session?.invalidate()
        session = nil
    }

    private func received(_ location: CLLocation) {
        guard session != nil, location.horizontalAccuracy >= 0,
              location.timestamp.timeIntervalSinceNow > -Self.maximumAge
        else { return }
        onPosition?(GeoPoint(location.coordinate))
    }
}

extension CompanionLocation: CLLocationManagerDelegate {
    nonisolated func locationManager(_ manager: CLLocationManager, didUpdateLocations locations: [CLLocation]) {
        guard let location = locations.last else { return }
        Task { @MainActor in received(location) }
    }

    nonisolated func locationManager(_ manager: CLLocationManager, didFailWithError error: Error) {}
}

/// Stands still at the position given to the app by a test.
@MainActor
final class FixedCompanionLocation: CompanionLocating {
    var onPosition: ((GeoPoint) -> Void)?
    private let position: GeoPoint

    init(position: GeoPoint) {
        self.position = position
    }

    func start() {
        Task { onPosition?(position) }
    }

    func stop() {}
}

extension LocationService {
    /// Asks for permission if the user has not decided yet, and waits for the answer.
    func askForPermission() async -> Bool {
        requestPermission()
        while authorisation == .notDetermined, !Task.isCancelled {
            try? await Task.sleep(for: .milliseconds(200))
        }
        return isAllowed
    }
}
