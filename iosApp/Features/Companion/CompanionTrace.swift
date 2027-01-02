// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import Foundation

/// Tells the mock server of a UI test which requests of the user reached the companion, as `/trace/…`.
/// So a test can tell a lost tap from one without effect. Release builds do nothing.
@MainActor
enum CompanionTrace {
    static func note(_ event: String, server: String?) {
        #if DEBUG
        guard let server, let url = URL(string: server)?.appending(path: "trace/\(event)") else { return }
        URLSession.shared.dataTask(with: url).resume()
        #endif
    }
}
