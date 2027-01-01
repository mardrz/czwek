// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import Foundation
import sharedKit

/// Angles in degrees, clockwise.
enum Direction {
    /// The direction in which to leave `origin` towards `destination`, from 0 for north.
    static func bearing(from origin: GeoPoint, to destination: GeoPoint) -> Double {
        let (from, to) = (origin.latitude * .pi / 180, destination.latitude * .pi / 180)
        let difference = (destination.longitude - origin.longitude) * .pi / 180
        let y = sin(difference) * cos(to)
        let x = cos(from) * sin(to) - sin(from) * cos(to) * cos(difference)
        return normalised(atan2(y, x) * 180 / .pi)
    }

    /// How far to turn an arrow that points up, on a device held towards `heading`.
    static func turn(towards bearing: Double, heading: Double) -> Double {
        normalised(bearing - heading)
    }

    /// The hour that a clock hand turned by `angle` shows, from 1 to 12.
    static func hour(of angle: Double) -> Int {
        let hour = Int((normalised(angle) / 30).rounded()) % 12
        return hour == 0 ? 12 : hour
    }

    private static func normalised(_ angle: Double) -> Double {
        let rest = angle.truncatingRemainder(dividingBy: 360)
        return rest < 0 ? rest + 360 : rest
    }
}
