// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import Foundation
import sharedKit

/// The state of content that comes from the network.
enum Loadable<Value> {
    case loading
    case loaded(Value)
    case failed(ErrorKind)

    var value: Value? {
        if case let .loaded(value) = self { value } else { nil }
    }

    /// Runs `operation` and turns its result into a state, or nil when it was cancelled.
    static func from(_ operation: () async throws -> Value) async -> Loadable? {
        do {
            let value = try await operation()
            return Task.isCancelled ? nil : .loaded(value)
        } catch {
            return Task.isCancelled || error is CancellationError ? nil : .failed(ErrorKind.of(error))
        }
    }
}

extension ErrorKind {
    /// The kind of an error thrown by a function of the shared module.
    static func of(_ error: Error) -> ErrorKind {
        BimbaErrors.shared.from(error: error as NSError)?.kind ?? .unknown
    }
}
