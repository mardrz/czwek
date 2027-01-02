// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import Foundation
import Observation
import sharedKit

/// The content of a departure board: pages of departures that are loaded again every 30 seconds.
@MainActor @Observable
final class DepartureBoardModel {
    typealias Fetch = (DeparturesRequest) async throws -> DepartureBoard

    static let refreshInterval: TimeInterval = 30
    /// How many pages a refresh loads again. Departures further down keep their last known times.
    static let refreshedPages = 3
    /// How many pages without any matching departure are loaded before the user has to ask for more.
    static let fruitlessPageLimit = 5

    /// Everything loaded so far, without the filter.
    private(set) var state: Loadable<[Departure]> = .loading
    /// Why the latest refresh failed while older departures are still shown.
    private(set) var refreshError: ErrorKind?
    /// Why the next page could not be loaded.
    private(set) var pageError: ErrorKind?
    private(set) var lastUpdate: Date?
    private(set) var isRefreshing = false
    /// The position of the next page; nil when there are no more departures.
    private(set) var cursor: String?
    private(set) var stopName: String
    /// The zone in which the user picks dates and times.
    private(set) var timeZoneId: String
    private(set) var filter: BoardFilter

    @ObservationIgnored private let stopId: String?
    @ObservationIgnored private let isExactStop: Bool
    @ObservationIgnored private let fetch: Fetch
    @ObservationIgnored private var pageCount = 0
    /// Changes when the board starts anew, which makes late answers to older requests worthless.
    @ObservationIgnored private var generation = 0
    /// Changes when a refresh is given up, so that it neither blocks the next one nor changes the board.
    @ObservationIgnored private var refreshNumber = 0
    private var fruitlessPages = 0

    init(input: DeparturesInput, fetch: @escaping Fetch) {
        stopId = input.stop.stopId
        stopName = input.stop.name
        timeZoneId = input.stop.timeZoneId
        isExactStop = input.isExactStop
        filter = BoardFilter(lineNames: Set(input.lineNames), platforms: Set(input.platforms))
        self.fetch = fetch
    }

    /// Departures that match the filter.
    var departures: [Departure] {
        (state.value ?? []).filter { filter.matches($0, timeZoneId: timeZoneId) }
    }

    var hasMore: Bool {
        cursor != nil
    }

    /// Whether the next page should load by itself as soon as the end of the list is visible.
    var loadsMoreByItself: Bool {
        hasMore && pageError == nil && fruitlessPages < Self.fruitlessPageLimit
    }

    /// Lines to choose from. Chosen ones stay in the list when they have no departures at the moment.
    var lineChoices: [LineChoice] {
        let lines = DepartureFilter.companion.linesIn(departures: state.value ?? [])
        let missing = filter.lineNames.subtracting(lines.map(\.shortName)).sorted()
        return lines.map { LineChoice(name: $0.shortName, line: $0) }
            + missing.map { LineChoice(name: $0, line: nil) }
    }

    var platformChoices: [PlatformChoice] {
        let all = state.value ?? []
        let keys = DepartureFilter.companion.platformsIn(departures: all)
        let missing = filter.platforms.subtracting(keys).sorted()
        return keys.map { key in PlatformChoice(key: key, departures: all.filter { $0.platformKey == key }) }
            + missing.map { PlatformChoice(key: $0, departures: []) }
    }

    /// Refreshes until the task is cancelled, which the screen does when it is not visible.
    func run() async {
        giveUpRefresh()
        while !Task.isCancelled {
            await refresh()
            try? await Task.sleep(for: .seconds(Self.refreshInterval))
        }
    }

    /// Changing the day or the hours loads a new board; lines and platforms only hide departures.
    func apply(_ new: BoardFilter) async {
        let needsNewBoard = new.period != filter.period
        filter = new
        fruitlessPages = 0
        if needsNewBoard { await reload() }
    }

    /// Forgets all departures and starts with the first page.
    func reload() async {
        generation += 1
        state = .loading
        cursor = nil
        pageCount = 0
        fruitlessPages = 0
        pageError = nil
        refreshError = nil
        giveUpRefresh()
        await refresh()
    }

    /// A cancelled refresh can still be waiting for its answer, which will not be shown.
    private func giveUpRefresh() {
        refreshNumber += 1
        isRefreshing = false
    }

    func refresh() async {
        guard let stopId else {
            state = .failed(.notFound)
            return
        }
        guard !isRefreshing else { return }
        isRefreshing = true
        let current = refreshNumber
        defer { if current == refreshNumber { isRefreshing = false } }
        let request = DeparturesRequest(
            stopId: stopId, time: filter.period?.startTime(timeZoneId: timeZoneId),
            limit: DeparturesRequest.companion.DEFAULT_LIMIT, isExactStop: isExactStop, pageCursor: nil
        )
        let pages = min(max(pageCount, 1), Self.refreshedPages)
        let result = await Loadable.from { try await self.load(pages, startingWith: request) }
        guard current == refreshNumber, let result else { return }
        switch result {
        case let .loaded(loaded): show(loaded)
        case let .failed(kind):
            if state.value == nil { state = .failed(kind) } else { refreshError = kind }
        case .loading: break
        }
    }

    /// Loads the page after the last one.
    func loadMore() async {
        guard let stopId, let start = cursor, let old = state.value else { return }
        let current = generation
        pageError = nil
        let request = DeparturesRequest(
            stopId: stopId, time: nil, limit: DeparturesRequest.companion.DEFAULT_LIMIT,
            isExactStop: isExactStop, pageCursor: start
        )
        let result = await Loadable.from { try await self.fetch(request) }
        guard current == generation, start == cursor, let result else { return }
        switch result {
        case let .loaded(board):
            let known = Set((state.value ?? old).map(\.id))
            let added = Self.unique(board.departures).filter { !known.contains($0.id) }
            let hasMatch = added.contains { filter.matches($0, timeZoneId: timeZoneId) }
            fruitlessPages = hasMatch ? 0 : fruitlessPages + 1
            state = .loaded((state.value ?? old) + added)
            pageCount += 1
            let next = nextCursor(after: board)
            cursor = next == start ? nil : next
        case let .failed(kind): pageError = kind
        case .loading: break
        }
    }

    /// Loads more after it stopped by itself, because of an error or a filter that matches nothing.
    func continueLoading() async {
        fruitlessPages = 0
        await loadMore()
    }

    private struct Pages {
        var departures: [Departure] = []
        var cursor: String?
        var count = 0
        var stop: Place?
    }

    private func load(_ count: Int, startingWith first: DeparturesRequest) async throws -> Pages {
        var pages = Pages()
        var request = first
        while true {
            let board = try await fetch(request)
            pages.departures += board.departures
            pages.cursor = nextCursor(after: board)
            pages.count += 1
            pages.stop = pages.stop ?? board.stop
            guard pages.count < count, let next = pages.cursor else { break }
            request = request.withPage(cursor: next)
        }
        pages.departures = Self.unique(pages.departures)
        return pages
    }

    /// Replaces the departures with new ones, but keeps those after the last new one.
    private func show(_ new: Pages) {
        if let stop = new.stop {
            if !stop.name.isEmpty { stopName = stop.name }
            timeZoneId = stop.timeZoneId
        }
        let ids = Set(new.departures.map(\.id))
        let end = new.departures.map(\.scheduledTime.epochMilliseconds).max()
        let later = (state.value ?? []).filter { old in
            guard let end, new.cursor != nil else { return false }
            return !ids.contains(old.id) && old.scheduledTime.epochMilliseconds > end
        }
        state = .loaded(new.departures + later)
        if later.isEmpty {
            cursor = new.cursor
            pageCount = new.count
        }
        refreshError = nil
        lastUpdate = .now
    }

    /// Nil when the timetable or the chosen period ends with this page.
    private func nextCursor(after board: DepartureBoard) -> String? {
        guard let last = board.departures.last else { return nil }
        if let period = filter.period, period.isOver(at: last.scheduledTime, timeZoneId: timeZoneId) { return nil }
        return board.nextPageCursor
    }

    private static func unique(_ departures: [Departure]) -> [Departure] {
        var ids: Set<String> = []
        return departures.filter { ids.insert($0.id).inserted }
    }
}

/// A line in the filter.
struct LineChoice: Identifiable {
    let name: String
    /// Nil when the line is only known from the filter.
    let line: LineInfo?

    var id: String { name }
}

/// A platform in the filter, described by what leaves from it.
struct PlatformChoice: Identifiable {
    let key: String
    /// The number, or the code of the stop when platforms have none.
    let label: String
    /// Such as "9 » Dębiec; 16 » Franowo, Os. Lecha".
    let services: String

    var id: String { key }

    init(key: String, departures: [Departure]) {
        self.key = key
        label = departures.first.map { $0.call.platform ?? $0.call.place.stopCode ?? "" } ?? ""
        services = DepartureFilter.companion.linesIn(departures: departures).map { line in
            var headsigns: [String] = []
            for departure in departures where departure.line.shortName == line.shortName
                && !departure.headsign.isEmpty && !headsigns.contains(departure.headsign) {
                headsigns.append(departure.headsign)
            }
            guard !headsigns.isEmpty else { return Strings.text("vehicle_headsign_no_headsign", line.shortName) }
            return Strings.text("vehicle_headsign", line.shortName, headsigns.joined(separator: ", "))
        }.joined(separator: "; ")
    }
}
