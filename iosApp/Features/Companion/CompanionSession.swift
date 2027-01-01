// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import Observation
import sharedKit

/// The live companion: guides the user through one journey, also in the background.
///
/// Placeholder for work package 5, which adds the reducer loop, location updates, speech, reminders
/// and the Live Activity. Screens start and stop it only through these functions.
@MainActor @Observable
final class CompanionSession {
    /// The journey in progress, nil when the companion is not running.
    private(set) var journey: Journey?
    @ObservationIgnored private unowned let container: AppContainer

    init(container: AppContainer) {
        self.container = container
    }

    func start(_ journey: Journey) {
        self.journey = journey
    }

    func stop() {
        journey = nil
    }

    /// Called at launch and whenever the app becomes active, to continue an interrupted journey.
    func resume() {}
}
