// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import CoreLocation
import Observation
import UIKit

/// The direction in which the top of the screen points.
@MainActor @Observable
final class Compass: NSObject {
    /// Degrees clockwise from north, nil on devices without a compass and until it is calibrated.
    private(set) var heading: Double?
    @ObservationIgnored private let manager = CLLocationManager()

    func start() {
        #if DEBUG
        if UserDefaults.standard.object(forKey: "BimbaHeading") != nil {
            heading = UserDefaults.standard.double(forKey: "BimbaHeading")
            return
        }
        #endif
        guard CLLocationManager.headingAvailable() else { return }
        manager.delegate = self
        manager.headingFilter = 5
        manager.headingOrientation = Self.orientation
        manager.startUpdatingHeading()
    }

    func stop() {
        manager.stopUpdatingHeading()
    }

    private func update(_ value: Double?) {
        heading = value
        let orientation = Self.orientation
        if manager.headingOrientation != orientation { manager.headingOrientation = orientation }
    }

    /// Interface and device count landscape in opposite directions.
    private static var orientation: CLDeviceOrientation {
        let scene = UIApplication.shared.connectedScenes.lazy.compactMap { $0 as? UIWindowScene }.first
        switch scene?.interfaceOrientation {
        case .landscapeLeft: return .landscapeRight
        case .landscapeRight: return .landscapeLeft
        case .portraitUpsideDown: return .portraitUpsideDown
        default: return .portrait
        }
    }
}

extension Compass: CLLocationManagerDelegate {
    nonisolated func locationManager(_ manager: CLLocationManager, didUpdateHeading newHeading: CLHeading) {
        let north = newHeading.trueHeading >= 0 ? newHeading.trueHeading : newHeading.magneticHeading
        let value = newHeading.headingAccuracy >= 0 ? north : nil
        Task { @MainActor in update(value) }
    }
}
