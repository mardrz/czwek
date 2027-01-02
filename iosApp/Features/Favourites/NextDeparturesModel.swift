// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import Foundation
import Observation
import sharedKit

/// The next departure for the card of each favourite.
@MainActor @Observable
final class NextDeparturesModel {
    enum Card {
        case loading
        /// Nothing that matches the favourite leaves soon.
        case empty
        case next(Departure)
        case failed(ErrorKind)
    }

    static let refreshInterval: TimeInterval = 30
    /// How many pages of departures are searched for one that matches the filters of a favourite.
    static let searchedPages = 3
    static let parallelRequests = 4

    private(set) var lastUpdate: Date?
    /// Why the latest refresh failed, completely or for some of the favourites.
    private(set) var refreshError: ErrorKind?
    private var cards: [Favourite: Card] = [:]
    @ObservationIgnored private var failures: [Favourite: ErrorKind] = [:]
    @ObservationIgnored private let fetch: DepartureBoardModel.Fetch

    init(fetch: @escaping DepartureBoardModel.Fetch) {
        self.fetch = fetch
    }

    func card(for favourite: Favourite) -> Card {
        cards[favourite] ?? .loading
    }

    /// Refreshes until the task is cancelled, which the screen does when it is not visible.
    func run(_ favourites: () -> [Favourite]) async {
        while !Task.isCancelled {
            await refresh(favourites())
            try? await Task.sleep(for: .seconds(Self.refreshInterval))
        }
    }

    /// Asks for all favourites, a few at a time.
    func refresh(_ favourites: [Favourite]) async {
        guard !favourites.isEmpty else { return }
        var waiting = favourites[...]
        await withTaskGroup(of: Void.self) { group in
            for favourite in waiting.prefix(Self.parallelRequests) {
                group.addTask { @MainActor in await self.update(favourite) }
            }
            waiting = waiting.dropFirst(Self.parallelRequests)
            while await group.next() != nil {
                guard let favourite = waiting.popFirst() else { continue }
                group.addTask { @MainActor in await self.update(favourite) }
            }
        }
        guard !Task.isCancelled else { return }
        let errors = favourites.compactMap { failures[$0] }
        refreshError = errors.first
        if errors.count < favourites.count { lastUpdate = .now }
    }

    /// A failure leaves the known departure on the card for as long as it has not left.
    private func update(_ favourite: Favourite) async {
        guard let result = await Loadable.from({ try await self.next(for: favourite) }) else { return }
        failures[favourite] = nil
        switch result {
        case let .loaded(departure): cards[favourite] = departure.map(Card.next) ?? Card.empty
        case let .failed(kind):
            failures[favourite] = kind
            if case let .next(old) = card(for: favourite), old.time.epochMilliseconds > Date.now.milliseconds { return }
            cards[favourite] = .failed(kind)
        case .loading: break
        }
    }

    private func next(for favourite: Favourite) async throws -> Departure? {
        var request = DeparturesRequest(
            stopId: favourite.stopId, time: nil, limit: DeparturesRequest.companion.DEFAULT_LIMIT,
            isExactStop: favourite.isExactStop, pageCursor: nil
        )
        for _ in 0..<Self.searchedPages {
            let board = try await fetch(request)
            let now = Date.now.milliseconds
            if let found = favourite.nextDeparture(departures: board.departures, nowMilliseconds: now) { return found }
            guard let cursor = board.nextPageCursor, cursor != request.pageCursor, !board.departures.isEmpty
            else { return nil }
            request = request.withPage(cursor: cursor)
        }
        return nil
    }
}
