// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import sharedKit
import SwiftUI

/// Journeys found for a request, with the route of the opened one on a map.
struct JourneysScreen: View {
    @Environment(AppContainer.self) private var container
    @Environment(\.horizontalSizeClass) private var width
    @Environment(\.dynamicTypeSize) private var textSize
    let request: JourneyRequest
    @State private var search: JourneySearch?
    @State private var openedId: String?
    @State private var reloads = 0
    /// The value of `reloads` that `search` has answered, so that coming back does not search again.
    @State private var finished: Int?

    var body: some View {
        Group {
            if let search {
                LoadableView(state: search.state, retry: { reloads += 1 }) { journeys in
                    if journeys.isEmpty, search.directJourneys.isEmpty {
                        MessageView(
                            iconName: "error_journeys", text: Strings.text("no_journeys_found"),
                            buttonTitle: Strings.text("try_again")
                        ) { reloads += 1 }
                    } else {
                        content(journeys, search: search)
                    }
                }
            } else {
                LoadingView()
            }
        }
        .screen(title: Strings.text("title_journey"))
        .task(id: reloads) {
            guard finished != reloads else { return }
            let search = self.search ?? JourneySearch(container: container)
            self.search = search
            await search.load(request)
            guard !Task.isCancelled else { return }
            finished = reloads
            openedId = search.best?.id
        }
    }

    @ViewBuilder
    private func content(_ journeys: [Journey], search: JourneySearch) -> some View {
        let opened = (journeys + search.directJourneys).first { $0.id == openedId }
        let list = JourneyList(
            request: request, journeys: journeys, search: search, openedId: $openedId
        )
        let map = JourneyMap(
            journey: opened, origin: request.origin.position, destination: request.destination.position
        )
        .accessibilityHidden(true)
        if width == .regular {
            HStack(spacing: 0) {
                list.frame(width: 420)
                map.ignoresSafeArea(edges: [.bottom, .trailing])
            }
        } else {
            VStack(spacing: 0) {
                map.containerRelativeFrame(.vertical) { height, _ in
                    height * (textSize.isAccessibilitySize ? 0.2 : 0.35)
                }
                list
            }
        }
    }
}

/// The cards are not in a lazy stack: with cards this different in height it can estimate its length
/// over and over without an end while the user scrolls, and a page has only a few journeys.
private struct JourneyList: View {
    @Environment(AppContainer.self) private var container
    let request: JourneyRequest
    let journeys: [Journey]
    let search: JourneySearch
    @Binding var openedId: String?

    var body: some View {
        ScrollView {
            VStack(spacing: 12) {
                header
                if let error = search.pageError {
                    JourneyWarning(text: Strings.text(error.messageKey))
                }
                pageButton(.before)
                ForEach(journeys, id: \.id, content: card)
                pageButton(.after)
                ForEach(search.directJourneys, id: \.id, content: card)
            }
            .padding(16)
        }
        .refreshable { await search.load(request, keepsOld: true) }
    }

    private var header: some View {
        Text("\(container.texts.name(of: request.origin)) » \(container.texts.name(of: request.destination))")
            .bimbaFont(.headline)
            .foregroundStyle(Palette.onSurface)
            .frame(maxWidth: .infinity, alignment: .leading)
            .accessibilityAddTraits(.isHeader)
    }

    private func card(_ journey: Journey) -> some View {
        JourneyCard(journey: journey, anchor: request.anchor, isOpen: journey.id == openedId) {
            withAnimation { openedId = openedId == journey.id ? nil : journey.id }
        }
    }

    @ViewBuilder
    private func pageButton(_ side: JourneySearch.Page) -> some View {
        if search.hasPage(side) {
            let isEarlier = (side == .before) == (request.departArrive != .arrive)
            Button {
                Task { await search.loadPage(side) }
            } label: {
                HStack {
                    if search.loadingPages.contains(side) { ProgressView() }
                    Text(isEarlier ? Strings.text("earlier_journeys") : Strings.text("later_journeys"))
                }
                .frame(maxWidth: .infinity)
            }
            .buttonStyle(.bordered)
            .disabled(search.loadingPages.contains(side))
            .accessibilityIdentifier(isEarlier ? "earlier" : "later")
        }
    }
}

/// A problem that does not stop the user from going on.
struct JourneyWarning: View {
    let text: String

    var body: some View {
        HStack(spacing: 8) {
            Icon("warning", size: 20)
            Text(text).bimbaFont(.subheadline).frame(maxWidth: .infinity, alignment: .leading)
        }
        .padding(12)
        .foregroundStyle(Palette.onErrorContainer)
        .background(Palette.errorContainer, in: RoundedRectangle(cornerRadius: 12))
        .accessibilityElement(children: .combine)
        .accessibilityIdentifier("warning")
    }
}
