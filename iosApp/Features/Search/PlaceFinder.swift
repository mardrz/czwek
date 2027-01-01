// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import Foundation
import sharedKit

/// Searches for places and stops, with the user's position where it helps.
@MainActor
struct PlaceFinder {
    /// How far and how many stops to show around a point, as on Android.
    static let radiusMetres = 500.0
    static let limit: Int32 = 12

    let container: AppContainer

    /// Everything that matches a name, or the single point that coordinates or a plus code describe.
    func places(matching text: String) async throws -> [Place] {
        try await container.motis.search(
            text: text, currentLocation: await reference(for: text), stopsOnly: false
        )
    }

    /// Closest first.
    func stops(around position: GeoPoint) async throws -> [NearbyStop] {
        try await container.motis.stopsNear(
            position: position, radiusMetres: Self.radiusMetres, limit: Self.limit
        )
    }

    /// The stop of a favourite, which is saved without its position. Nil when the server does not know it.
    func place(of favourite: Favourite) async throws -> Place? {
        let board = try await container.motis.departures(request: DeparturesRequest(
            stopId: favourite.stopId, time: nil, limit: 1, isExactStop: favourite.isExactStop, pageCursor: nil
        ))
        return board.stop.map {
            Place(
                kind: .stop, name: favourite.stopName, areas: [], position: $0.position,
                timeZoneId: $0.timeZoneId, stopId: favourite.stopId, parentStopId: $0.parentStopId,
                stopCode: $0.stopCode, level: $0.level, lineTypes: $0.lineTypes
            )
        }
    }

    /// Names are only sorted by distance, which is no reason to ask for permission. A short plus code
    /// means nothing without a position, so there the question makes sense.
    private func reference(for text: String) async -> GeoPoint? {
        if Self.needsPosition(text) { return await container.location.currentPosition() }
        guard container.location.isAllowed else { return nil }
        if let position = container.location.position { return position }
        return await container.location.currentPosition(timeout: 2)
    }

    static func needsPosition(_ text: String) -> Bool {
        QueryParser.shared.parse(text: text) is SearchQuery.ShortPlusCode
    }

    /// Whether `text` describes a point instead of a name.
    static func isPoint(_ text: String) -> Bool {
        let query = QueryParser.shared.parse(text: text)
        return !(query is SearchQuery.Name) && !(query is SearchQuery.Empty)
    }
}

extension String {
    var trimmed: String { trimmingCharacters(in: .whitespacesAndNewlines) }
}
