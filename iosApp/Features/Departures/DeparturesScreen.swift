// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import Network
import sharedKit
import SwiftUI

/// The departure board of a stop, with filters, details and the favourite button.
struct DeparturesScreen: View {
    @Environment(AppContainer.self) private var container
    @Environment(Router.self) private var router
    @Environment(\.scenePhase) private var phase
    let input: DeparturesInput
    @State private var model: DepartureBoardModel?

    var body: some View {
        Group {
            if let model {
                DepartureBoardView(model: model, input: input)
            } else {
                LoadingView()
            }
        }
        .screen(title: model?.stopName ?? input.stop.name)
        .onAppear {
            guard model == nil else { return }
            let container = container
            model = DepartureBoardModel(input: input) {
                try await container.motis.departures(request: $0)
            }
        }
        .task(id: isActive) {
            guard isActive else { return }
            await model?.run()
        }
        .task(id: isActive) {
            guard isActive else { return }
            await refreshWhenOnline()
        }
    }

    /// Whether the user sees this screen. Hidden tabs keep their screens but should not use the network.
    private var isActive: Bool {
        phase == .active && model != nil && router[path: router.tab].last == .departures(input)
    }

    /// Does not wait for the next regular refresh when the connection returns.
    private func refreshWhenOnline() async {
        var wasOnline = true
        for await path in NWPathMonitor() {
            let isOnline = path.status == .satisfied
            if isOnline, !wasOnline { await model?.refresh() }
            wasOnline = isOnline
        }
    }
}

private struct DepartureBoardView: View {
    let model: DepartureBoardModel
    let input: DeparturesInput
    @State private var isFiltering = false

    var body: some View {
        LoadableView(state: model.state, retry: { Task { await model.reload() } }) { all in
            VStack(spacing: 0) {
                RefreshProgress(lastUpdate: model.lastUpdate, interval: DepartureBoardModel.refreshInterval)
                if !model.filter.isEmpty {
                    ActiveFilters(model: model) { isFiltering = true }
                }
                DepartureList(model: model, isBoardEmpty: all.isEmpty)
            }
        }
        .toolbar {
            ToolbarItemGroup(placement: .topBarTrailing) {
                if let stopId = input.stop.stopId {
                    FavouriteButton(
                        stopId: stopId, stopName: model.stopName, isExactStop: input.isExactStop,
                        filter: model.filter
                    )
                }
                Button { isFiltering = true } label: {
                    Icon("filter", label: Strings.text("title_filter"))
                }
                .accessibilityIdentifier("filter")
            }
        }
        .sheet(isPresented: $isFiltering) {
            DepartureFilterSheet(
                filter: model.filter, lines: model.lineChoices, platforms: model.platformChoices
            ) { filter in
                Task { await model.apply(filter) }
            }
        }
    }
}

/// What the board is limited to, with a way to see everything again.
private struct ActiveFilters: View {
    let model: DepartureBoardModel
    let edit: () -> Void

    var body: some View {
        HStack(spacing: 8) {
            Button(action: edit) {
                HStack(spacing: 8) {
                    Icon("filter", size: 20)
                    Text(summary)
                        .bimbaFont(.subheadline)
                        .multilineTextAlignment(.leading)
                        .lineLimit(3)
                        .frame(maxWidth: .infinity, alignment: .leading)
                }
                .contentShape(Rectangle())
            }
            .buttonStyle(.plain)
            .accessibilityElement(children: .ignore)
            .accessibilityAddTraits(.isButton)
            .accessibilityLabel("\(Strings.text("filtered_departures")): \(summary)")
            .accessibilityIdentifier("activeFilters")
            Button(Strings.text("clear_date_selection")) {
                Task { await model.apply(BoardFilter()) }
            }
            .bimbaFont(.subheadline)
            .tint(Palette.onSecondaryContainer)
            .frame(minHeight: 32)
            .accessibilityIdentifier("clearFilters")
        }
        .foregroundStyle(Palette.onSecondaryContainer)
        .padding(.horizontal, 16)
        .padding(.vertical, 6)
        .background(Palette.secondaryContainer)
    }

    private var summary: String {
        let filter = model.filter
        var parts: [String] = []
        if let period = filter.period {
            parts.append(period.day.date().formatted(date: .abbreviated, time: .omitted))
            if period.start != nil || period.end != nil {
                let hours = [period.start ?? .midnight, period.end ?? ClockTime(hour: 23, minute: 59)]
                parts.append(hours.map { $0.date.formatted(date: .omitted, time: .shortened) }.joined(separator: " – "))
            }
        }
        let lines = model.lineChoices.map(\.name).filter(filter.lineNames.contains)
        if !lines.isEmpty { parts.append(Strings.text("vehicle_headsign_no_headsign", lines.joined(separator: ", "))) }
        let platforms = model.platformChoices.filter { filter.platforms.contains($0.key) }
            .map { $0.label.isEmpty ? $0.key : $0.label }
        if !platforms.isEmpty { parts.append(Strings.text("platform", platforms.joined(separator: ", "))) }
        return parts.joined(separator: " · ")
    }
}

private struct DepartureList: View {
    @Environment(Router.self) private var router
    let model: DepartureBoardModel
    let isBoardEmpty: Bool
    /// The departure in the sheet, kept in case it disappears from the board.
    @State private var selected: SelectedDeparture?
    @State private var lineToOpen: LineGraphInput?

    var body: some View {
        let departures = model.departures
        Group {
            if departures.isEmpty, !model.loadsMoreByItself {
                EmptyBoard(model: model, isBoardEmpty: isBoardEmpty)
            } else {
                TimelineView(.periodic(from: .now, by: 5)) { context in
                    list(departures, now: context.date)
                }
            }
        }
        .safeAreaInset(edge: .bottom, spacing: 0) { notice }
        .sheet(item: $selected, onDismiss: openLine) { selected in
            let departure = current(selected)
            DepartureSheet(departure: departure, showLine: lineAction(for: departure))
        }
    }

    private func list(_ departures: [Departure], now: Date) -> some View {
        List {
            ForEach(departures, id: \.id) { departure in
                Button { selected = SelectedDeparture(departure: departure) } label: {
                    DepartureRow(departure: departure, now: now, anchor: anchor)
                }
                .buttonStyle(.plain)
                .accessibilityIdentifier("departure")
                .listRowSeparator(departure.id == departures.first?.id ? .hidden : .automatic, edges: .top)
                .listRowBackground(Palette.surface)
                .listRowInsets(EdgeInsets(top: 4, leading: 16, bottom: 4, trailing: 16))
            }
            BoardFooter(model: model)
                .listRowBackground(Palette.surface)
                .listRowSeparator(.hidden)
        }
        .listStyle(.plain)
        .scrollContentBackground(.hidden)
        .refreshable { await Task { await model.refresh() }.value }
    }

    @ViewBuilder private var notice: some View {
        if let lastUpdate = model.lastUpdate {
            TimelineView(.periodic(from: .now, by: 5)) { context in
                if UpdateNotice.isNeeded(lastUpdate: lastUpdate, error: model.refreshError, now: context.date) {
                    UpdateNotice(lastUpdate: lastUpdate, error: model.refreshError, now: context.date) {
                        Task { await model.refresh() }
                    }
                }
            }
        }
    }

    /// Times on other days than the chosen one are marked with "+ 1 d".
    private var anchor: ZonedTime? {
        model.filter.period?.day.at(.midnight, timeZoneId: model.timeZoneId)
    }

    private func current(_ selected: SelectedDeparture) -> Departure {
        model.state.value?.first { $0.id == selected.id } ?? selected.departure
    }

    private func lineAction(for departure: Departure) -> (() -> Void)? {
        guard departure.line.routeId != nil else { return nil }
        return {
            lineToOpen = LineGraphInput(line: departure.line, stop: departure.call.place)
            selected = nil
        }
    }

    /// Opens the line only after the sheet is gone, as both at once would cancel each other.
    private func openLine() {
        guard let input = lineToOpen else { return }
        lineToOpen = nil
        router.open(.lineGraph(input))
    }
}

private struct SelectedDeparture: Identifiable {
    let departure: Departure

    var id: String { departure.id }
}

/// Loads the next page when it becomes visible, or says why there is none.
private struct BoardFooter: View {
    let model: DepartureBoardModel

    var body: some View {
        Group {
            if model.loadsMoreByItself {
                ProgressView()
                    .accessibilityLabel(Strings.text("loading"))
                    .task(id: model.cursor) { await model.loadMore() }
            } else if model.hasMore {
                VStack(spacing: 8) {
                    if let error = model.pageError {
                        Text(Strings.text(error.messageKey))
                            .bimbaFont(.subheadline)
                            .multilineTextAlignment(.center)
                    }
                    Button(Strings.text(model.pageError == nil ? "later_departures" : "try_again")) {
                        Task { await model.continueLoading() }
                    }
                    .buttonStyle(.bordered)
                    .accessibilityIdentifier("loadMore")
                }
            } else {
                Text(Strings.text("error_44"))
                    .bimbaFont(.subheadline)
                    .foregroundStyle(Palette.onSurfaceVariant)
                    .accessibilityIdentifier("endOfBoard")
            }
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, 12)
    }
}

/// No departures at all, or none that match the filter.
private struct EmptyBoard: View {
    let model: DepartureBoardModel
    let isBoardEmpty: Bool

    var body: some View {
        if isBoardEmpty {
            MessageView(
                iconName: "error_search", text: Strings.text("no_departures"),
                buttonTitle: Strings.text("try_again")
            ) { Task { await model.reload() } }
        } else {
            VStack(spacing: 0) {
                MessageView(
                    iconName: "filter", text: Strings.text("no_matching_departures"),
                    buttonTitle: Strings.text("clear_date_selection")
                ) { Task { await model.apply(BoardFilter()) } }
                if model.hasMore { BoardFooter(model: model) }
            }
        }
    }
}
