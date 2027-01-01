// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import Foundation
import Observation
import sharedKit

/// The journey that the user is describing. The map and the search can fill in its ends.
@MainActor @Observable
final class JourneyDraft {
    var origin: Place?
    var destination: Place?
    /// When to depart or arrive, as picked in the zone of the device; nil means now.
    var time: Date?
    var departArrive: DepartArrive = .depart
    var isWheelchairNeeded = false
    var isBicycleTaken = false
    /// Whether another screen set a place that the user has not seen here yet. Shown as a badge.
    private(set) var hasUnseenPlace = false

    /// Sets an end from outside the Journey tab.
    func use(_ place: Place, asOrigin: Bool) {
        if asOrigin { origin = place } else { destination = place }
        hasUnseenPlace = true
    }

    func markSeen() {
        hasUnseenPlace = false
    }

    func swapEnds() {
        (origin, destination) = (destination, origin)
    }

    /// The search described so far, nil while an end is missing. A picked time keeps its clock reading
    /// in the zone of the place to which it applies.
    var request: JourneyRequest? {
        guard let origin, let destination else { return nil }
        let zone = departArrive == .arrive ? destination.timeZoneId : origin.timeZoneId
        let picked = time.map {
            ZonedTime(epochMilliseconds: $0.milliseconds, timeZoneId: TimeZone.current.identifier)
                .withSameClockIn(timeZoneId: zone)
        }
        return JourneyRequest(
            origin: origin, destination: destination, time: picked, departArrive: departArrive,
            isWheelchairNeeded: isWheelchairNeeded, isBicycleTaken: isBicycleTaken, pageCursor: nil
        )
    }
}

extension Date {
    /// Milliseconds since 1970, as the shared module expects.
    var milliseconds: Int64 {
        Int64(timeIntervalSince1970 * 1000)
    }
}
