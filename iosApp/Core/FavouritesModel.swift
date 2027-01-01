// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import Foundation
import Observation
import sharedKit

/// The saved stops, shared by every screen that shows or changes them.
@MainActor @Observable
final class FavouritesModel {
    private(set) var favourites: [Favourite] = []
    /// Whether the file could not be read. Nothing can be saved until `discardDamagedData()`.
    private(set) var isDamaged = false
    @ObservationIgnored private let store: FavouritesStore

    init(storage: TextStorage) {
        store = FavouritesStore(storage: storage)
        refresh()
    }

    func favourite(stopId: String) -> Favourite? {
        favourites.first { $0.stopId == stopId }
    }

    /// Adds a stop or replaces the one with the same ID. Like all changes, returns whether it was saved.
    @discardableResult
    func save(_ favourite: Favourite) -> Bool {
        change { store.save(favourite: favourite) }
    }

    @discardableResult
    func remove(stopId: String) -> Bool {
        change { store.remove(stopId: stopId) }
    }

    /// Puts a removed stop back in its place, for Undo.
    @discardableResult
    func restore(_ favourite: Favourite, at index: Int) -> Bool {
        change { store.restore(favourite: favourite, index: Int32(index)) }
    }

    /// Takes the arguments of SwiftUI's `onMove`, where the destination is counted before the move.
    @discardableResult
    func move(from source: Int, toOffset destination: Int) -> Bool {
        let index = destination > source ? destination - 1 : destination
        return change { store.move(fromIndex: Int32(source), toIndex: Int32(index)) }
    }

    @discardableResult
    func discardDamagedData() -> Bool {
        change { store.discardDamagedData() }
    }

    private func change(_ action: () -> Bool) -> Bool {
        defer { refresh() }
        return action()
    }

    private func refresh() {
        favourites = store.favourites
        isDamaged = store.isDamaged
    }
}

/// Keeps a text in a file that is replaced as a whole, so that a crash cannot leave half of it.
final class FileTextStorage: NSObject, TextStorage {
    private let url: URL

    init(url: URL) {
        self.url = url
    }

    /// An existing file that cannot be read gives an empty text, which the store treats as damaged.
    /// With nil it would start anew and overwrite the favourites.
    func read() -> String? {
        guard FileManager.default.fileExists(atPath: url.path) else { return nil }
        return (try? String(contentsOf: url, encoding: .utf8)) ?? ""
    }

    func write(text: String) -> Bool {
        do {
            try FileManager.default.createDirectory(
                at: url.deletingLastPathComponent(), withIntermediateDirectories: true
            )
            try text.write(to: url, atomically: true, encoding: .utf8)
            return true
        } catch {
            return false
        }
    }
}
