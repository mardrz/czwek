// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import sharedKit
import SwiftUI

/// The stops of a line, one tab for each direction, as a graph or as a list.
struct LineGraphScreen: View {
    @Environment(AppContainer.self) private var container
    @Environment(Router.self) private var router
    @Environment(\.accessibilityVoiceOverEnabled) private var isVoiceOverOn
    let input: LineGraphInput
    @State private var state: Loadable<TransitLine> = .loading
    @State private var selected = 0
    /// Nil until the user chooses; then VoiceOver gets the list and everybody else the graph.
    @State private var prefersList: Bool?

    var body: some View {
        Group {
            switch state {
            case .loading:
                LoadingView(text: Strings.text("loading_line"))
            case .failed(.notFound):
                MessageView(iconName: "error_search", text: Strings.text("line_not_found"))
            case let .failed(kind):
                ErrorView(kind: kind) { Task { await reload() } }
            case let .loaded(line):
                content(line)
            }
        }
        .screen(title: input.line.shortName)
        .toolbar {
            if state.value != nil {
                ToolbarItem(placement: .topBarTrailing) { modeButton }
            }
        }
        .task {
            if state.value == nil { await load() }
        }
    }

    private var showsList: Bool {
        prefersList ?? isVoiceOverOn
    }

    private var modeButton: some View {
        Button { prefersList = !showsList } label: {
            Image(systemName: showsList ? "point.3.connected.trianglepath.dotted" : "list.bullet")
        }
        .accessibilityLabel(Strings.text(showsList ? "show_as_graph" : "show_as_list"))
        .accessibilityIdentifier("graphMode")
    }

    private func content(_ line: TransitLine) -> some View {
        let direction = line.directions[min(selected, line.directions.count - 1)]
        let graph = DirectionGraph(direction.graph, stop: input.stop)
        return VStack(spacing: 0) {
            LineChip(line: line.line).padding(.top, 12)
            DirectionTabs(directions: line.directions, selected: $selected)
            if showsList {
                LineStopList(graph: graph, line: line.line, open: open)
            } else {
                LineGraphCanvas(graph: graph, line: line.line, open: open)
                    .id(selected)
                    .ignoresSafeArea(edges: .bottom)
            }
        }
    }

    private func open(_ stop: Place) {
        router.open(.departures(DeparturesInput(stop: stop, lineNames: [input.line.shortName])))
    }

    private func reload() async {
        state = .loading
        await load()
    }

    private func load() async {
        guard let routeId = input.line.routeId else {
            state = .failed(.notFound)
            return
        }
        let result = await Loadable.from { try await container.motis.line(routeId: routeId, stop: input.stop) }
        if let result { state = result }
    }
}

/// The stops of one direction with their places in the drawing.
struct DirectionGraph {
    let stops: [Place]
    let next: [[Int]]
    let layout: GraphLayout
    /// The stop from which the user came, if this direction has it.
    let current: Int?

    init(_ graph: LineGraph, stop: Place) {
        stops = graph.nodes.map(\.place)
        next = graph.nodes.map { $0.next.map(\.intValue) }
        layout = GraphLayout(next: next, rows: graph.nodes.map { Int($0.layer) })
        current = stops.firstIndex { $0.id == stop.id } ?? stops.firstIndex { $0.name == stop.name }
    }
}

private struct DirectionTabs: View {
    let directions: [LineDirection]
    @Binding var selected: Int

    var body: some View {
        Group {
            if directions.count > 2 {
                ScrollView(.horizontal) {
                    HStack(spacing: 0) { tabs }.padding(.horizontal, 8)
                }
                .scrollIndicators(.hidden)
            } else {
                HStack(alignment: .bottom, spacing: 0) { tabs }
            }
        }
        .fixedSize(horizontal: false, vertical: true)
        .overlay(alignment: .bottom) { Palette.outlineVariant.frame(height: 1) }
    }

    private var tabs: some View {
        ForEach(Array(directions.enumerated()), id: \.offset) { index, direction in
            DirectionTab(direction: direction, isSelected: index == selected) { selected = index }
                .accessibilityIdentifier("direction.\(index)")
        }
    }
}

private struct DirectionTab: View {
    let direction: LineDirection
    let isSelected: Bool
    let select: () -> Void

    var body: some View {
        Button(action: select) {
            VStack(spacing: 2) {
                Text(direction.originName).bimbaFont(.caption)
                Text(Strings.text("line_headsign", direction.destinationName)).bimbaFont(.subheadline)
            }
            .multilineTextAlignment(.center)
            .foregroundStyle(isSelected ? Palette.primary : Palette.onSurfaceVariant)
            .padding(.horizontal, 12)
            .padding(.vertical, 10)
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .overlay(alignment: .bottom) {
                if isSelected { Capsule().fill(Palette.primary).frame(height: 3) }
            }
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityLabel(
            Strings.text("vehicle_headsign_content_description", direction.originName, direction.destinationName)
        )
        .accessibilityAddTraits(isSelected ? .isSelected : [])
    }
}
