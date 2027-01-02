// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import Foundation
import Observation
import sharedKit

/// Journeys for one request, with the pages before and after it.
@MainActor @Observable
final class JourneySearch {
    enum Page {
        case before, after
    }

    private(set) var state: Loadable<[Journey]> = .loading
    /// Journeys without public transport, usually a walk.
    private(set) var directJourneys: [Journey] = []
    /// The pages being downloaded above and below the list.
    private(set) var loadingPages: Set<Page> = []
    /// Why the last page could not be downloaded.
    private(set) var pageError: ErrorKind?
    private(set) var loadedAt: Date?
    @ObservationIgnored private let container: AppContainer
    @ObservationIgnored private var request: JourneyRequest?
    private var cursors: [Page: String] = [:]

    init(container: AppContainer) {
        self.container = container
    }

    func hasPage(_ page: Page) -> Bool {
        cursors[page] != nil
    }

    /// The journey to recommend: the first one found, or a walk when there is no public transport.
    var best: Journey? {
        state.value.flatMap { $0.first ?? directJourneys.first }
    }

    /// Finds journeys anew. While `keepsOld`, the earlier ones stay visible until the answer comes.
    func load(_ wanted: JourneyRequest, keepsOld: Bool = false) async {
        if !keepsOld || state.value == nil { state = .loading }
        pageError = nil
        guard let request = await located(wanted) else {
            if !Task.isCancelled { state = .failed(.locationNeeded) }
            return
        }
        guard let result = await Loadable.from({
            try await container.motis.planJourneys(request: request)
        }) else { return }
        self.request = request
        switch result {
        case .loading:
            break
        case let .failed(kind):
            state = .failed(kind)
        case let .loaded(page):
            directJourneys = page.directJourneys
            cursors = [:]
            setCursor(of: page, for: .before)
            setCursor(of: page, for: .after)
            state = .loaded(page.journeys)
            loadedAt = .now
        }
    }

    /// Adds a page above or below the list.
    func loadPage(_ side: Page) async {
        guard let request, let cursor = cursors[side], let old = state.value, !loadingPages.contains(side) else {
            return
        }
        loadingPages.insert(side)
        defer { loadingPages.remove(side) }
        pageError = nil
        let result = await Loadable.from {
            try await container.motis.planJourneys(request: request.withPage(cursor: cursor))
        }
        guard self.request == request, cursors[side] == cursor else { return }
        switch result {
        case let .loaded(page):
            setCursor(of: page, for: side)
            let known = Set((state.value ?? old).map(\.id))
            let new = page.journeys.filter { !known.contains($0.id) }
            state = .loaded(side == .before ? new + (state.value ?? old) : (state.value ?? old) + new)
        case let .failed(kind):
            pageError = kind
        case .loading, nil:
            break
        }
    }

    /// Journeys by arrival start with the latest, so there earlier ones follow below.
    private func setCursor(of page: JourneyPage, for side: Page) {
        let isEarlier = (side == .before) == (request?.departArrive != .arrive)
        cursors[side] = isEarlier ? page.previousPageCursor : page.nextPageCursor
    }

    /// The request with the present position in place of "here", or nil when it is not known.
    private func located(_ request: JourneyRequest) async -> JourneyRequest? {
        guard [request.origin.kind, request.destination.kind].contains(.currentLocation) else { return request }
        guard let position = await container.location.currentPosition(timeout: 15) else { return nil }
        let here = Place.companion.currentLocation(position: position, timeZoneId: TimeZone.current.identifier)
        return JourneyRequest(
            origin: request.origin.kind == .currentLocation ? here : request.origin,
            destination: request.destination.kind == .currentLocation ? here : request.destination,
            time: request.time, departArrive: request.departArrive,
            isWheelchairNeeded: request.isWheelchairNeeded, isBicycleTaken: request.isBicycleTaken,
            pageCursor: request.pageCursor
        )
    }
}
