// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import Foundation

/// A file with the journey in progress. It holds a position, so it stays out of backups and is
/// deleted with the end of the journey.
@MainActor
final class CompanionStorage: CompanionStoring {
    private var url: URL

    /// - Parameter server: the mock server of a test, which gets a file of its own
    init(server: String?) {
        if let server {
            let name = server.filter { $0.isLetter || $0.isNumber }
            url = URL.temporaryDirectory.appending(path: "companion-\(name).json")
        } else {
            url = URL.applicationSupportDirectory.appending(path: "companion.json")
        }
    }

    func load() -> String? {
        try? String(contentsOf: url, encoding: .utf8)
    }

    /// A failure only means that the journey cannot be resumed after the app is closed.
    func save(_ text: String) {
        try? FileManager.default.createDirectory(
            at: url.deletingLastPathComponent(), withIntermediateDirectories: true
        )
        guard (try? text.write(to: url, atomically: true, encoding: .utf8)) != nil else { return }
        var values = URLResourceValues()
        values.isExcludedFromBackup = true
        try? url.setResourceValues(values)
    }

    func remove() {
        try? FileManager.default.removeItem(at: url)
    }
}
