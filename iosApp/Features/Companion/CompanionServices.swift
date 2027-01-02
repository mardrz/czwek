// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import Foundation
import sharedKit

/// Everything through which the companion acts on the world. Tests replace it with fakes.
@MainActor
struct CompanionServices {
    var location: CompanionLocating
    var speech: CompanionSpeaking
    var reminders: CompanionReminding
    var activity: CompanionActivityShowing
    var storage: CompanionStoring
    /// Downloads a whole trip by its ID.
    var trip: (String) async throws -> Leg
    /// Sends the position on board the trip with the given ID for crowdsourcing.
    var upload: (String, GeoPoint) async throws -> Void
    var now: () -> Date = { Date() }
}

/// Follows the user, also in the background, between `start()` and `stop()`.
@MainActor
protocol CompanionLocating: AnyObject {
    var onPosition: ((GeoPoint) -> Void)? { get set }
    /// Does nothing when already started.
    func start()
    func stop()
}

@MainActor
protocol CompanionSpeaking: AnyObject {
    /// Reads the parts aloud, each in its language, in place of whatever is being said.
    /// `stopLanguage` is that of the stops' names.
    func say(_ parts: [Strings.Segment], stopLanguage: String?)
    func stop()
}

/// A notification that appears at `time`, even if the app is not running then.
struct CompanionNotice: Equatable {
    let id: String
    let time: Date
    let title: String
    let text: String
}

@MainActor
protocol CompanionReminding: AnyObject {
    /// The user tapped a notification.
    var onOpen: (() -> Void)? { get set }
    func requestPermission() async
    /// Schedules these notices in place of all earlier ones.
    func schedule(_ notices: [CompanionNotice])
    func removeAll()
}

@MainActor
protocol CompanionActivityShowing: AnyObject {
    func show(_ content: CompanionAttributes.ContentState)
    /// Removes the Live Activity at once, also one left by an earlier run of the app.
    /// The returned task ends when they are gone.
    @discardableResult
    func end() -> Task<Void, Never>
}

/// Keeps the state of the companion as text while the app is not running.
@MainActor
protocol CompanionStoring: AnyObject {
    func load() -> String?
    func save(_ text: String)
    func remove()
}

extension CompanionServices {
    static func live(container: AppContainer) -> CompanionServices {
        CompanionServices(
            location: container.options.location.map { FixedCompanionLocation(position: $0) } ?? CompanionLocation(),
            speech: CompanionSpeech(),
            reminders: CompanionReminders(),
            activity: CompanionActivity(),
            storage: CompanionStorage(server: container.options.mockServer),
            trip: { [unowned container] in try await container.motis.trip(tripId: $0) },
            upload: { [unowned container] tripId, position in
                try await container.motis.uploadPosition(
                    address: container.crowdsourcingAddress, tripId: tripId, position: position,
                    nowMilliseconds: Date().milliseconds
                )
            }
        )
    }
}
