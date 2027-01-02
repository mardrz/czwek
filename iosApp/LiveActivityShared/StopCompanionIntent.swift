// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import AppIntents

/// The Stop button of the Live Activity. The system runs it inside the app, launching it if needed.
struct StopCompanionIntent: LiveActivityIntent {
    static let title: LocalizedStringResource = "stop_journey"
    static let isDiscoverable = false

    func perform() async throws -> some IntentResult {
        await CompanionControl.stop()
        return .result()
    }
}

/// Connects the intent with the app's companion, which the extension cannot see.
@MainActor
enum CompanionControl {
    /// Set by the app at launch. Returns when the Live Activity is gone.
    static var stop: @MainActor () async -> Void = {}
}
