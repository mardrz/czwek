// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import sharedKit
import SwiftUI

/// The Journey tab: where from, where to, when and how, with the best journey below.
///
/// The form edits `AppContainer.journeyDraft`, which the map and the search can change too.
struct JourneyScreen: View {
    @Environment(AppContainer.self) private var container
    @Environment(Router.self) private var router
    @State private var search: JourneySearch?
    @State private var reloads = 0
    /// What `search` has answered, so that coming back does not search again.
    @State private var finished: Search?

    private static let maximumAge: TimeInterval = 60
    /// Saves requests while several options change in a row.
    private static let pause = Duration.milliseconds(300)

    var body: some View {
        ScrollView {
            VStack(spacing: 16) {
                JourneyEnds(draft: container.journeyDraft)
                JourneyOptions(draft: container.journeyDraft)
                Divider()
                if let request = container.journeyDraft.request, let search {
                    BestJourney(request: request, search: search) { reloads += 1 }
                } else {
                    JourneyHint()
                }
            }
            .padding(16)
            .frame(maxWidth: 640)
            .frame(maxWidth: .infinity)
        }
        .scrollDismissesKeyboard(.immediately)
        .refreshable {
            if let request = container.journeyDraft.request { await search?.load(request, keepsOld: true) }
        }
        .screen(title: Strings.text("title_journey"), isRoot: true)
        .task(id: wanted) {
            guard finished != wanted else { return }
            let search = self.search ?? JourneySearch(container: container)
            self.search = search
            guard let request = wanted.request else { return }
            try? await Task.sleep(for: Self.pause)
            guard !Task.isCancelled else { return }
            await search.load(request)
            if !Task.isCancelled { finished = wanted }
        }
        .task { await startHere() }
        .onChange(of: isVisible) { _, isVisible in
            if isVisible, isOutdated { reloads += 1 }
        }
    }

    private struct Search: Equatable {
        let request: JourneyRequest?
        let reloads: Int
    }

    private var wanted: Search {
        Search(request: container.journeyDraft.request, reloads: reloads)
    }

    private var isVisible: Bool {
        router.tab == .journey && router.isAtRoot
    }

    /// Whether the journeys were found for "now" and that was a while ago.
    private var isOutdated: Bool {
        guard container.journeyDraft.time == nil, let loadedAt = search?.loadedAt else { return false }
        return loadedAt.timeIntervalSinceNow < -Self.maximumAge
    }

    /// Like on Android the journey starts here, unless that would bring up a question about location.
    private func startHere() async {
        let draft = container.journeyDraft
        guard draft.origin == nil, container.location.isAllowed,
              let position = await container.location.currentPosition(timeout: 15), draft.origin == nil,
              draft.destination?.kind != .currentLocation
        else { return }
        draft.origin = .currentLocation(position: position)
    }
}

extension Place {
    static func currentLocation(position: GeoPoint) -> Place {
        Place.companion.currentLocation(position: position, timeZoneId: TimeZone.current.identifier)
    }
}

/// Shown until both ends are known.
private struct JourneyHint: View {
    var body: some View {
        VStack(spacing: 12) {
            Icon("il_companion", size: 96)
            Text(Strings.text("choose_journey_ends"))
                .bimbaFont(.body)
                .multilineTextAlignment(.center)
                .foregroundStyle(Palette.onSurfaceVariant)
        }
        .padding(.top, 24)
    }
}

/// The first journey found, or why there is none.
private struct BestJourney: View {
    @Environment(Router.self) private var router
    let request: JourneyRequest
    let search: JourneySearch
    let retry: () -> Void

    var body: some View {
        switch search.state {
        case .loading:
            LoadingView().padding(.top, 32)
        case let .failed(kind):
            JourneyProblem(iconName: kind.iconName, text: Strings.text(kind.messageKey), retry: retry)
        case .loaded:
            if let journey = search.best {
                card(journey)
            } else {
                JourneyProblem(iconName: "error_journeys", text: Strings.text("no_journeys_found"), retry: retry)
            }
        }
    }

    private func card(_ journey: Journey) -> some View {
        VStack(spacing: 12) {
            Button { router.open(.journeys(request)) } label: {
                VStack(alignment: .leading, spacing: 12) {
                    Text(Strings.text("optimalJourney")).bimbaFont(.headline)
                    JourneySummary(journey: journey, anchor: request.anchor)
                }
                .padding(16)
                .frame(maxWidth: .infinity, alignment: .leading)
                .background(Palette.surfaceContainerHigh, in: RoundedRectangle(cornerRadius: 16))
                .contentShape(RoundedRectangle(cornerRadius: 16))
            }
            .buttonStyle(.plain)
            .foregroundStyle(Palette.onSurface)
            .accessibilityIdentifier("bestJourney")
            Button { router.open(.journeys(request)) } label: {
                Text(Strings.text("show_all_journeys"))
                    .foregroundStyle(Palette.onPrimary)
                    .frame(maxWidth: .infinity)
            }
            .buttonStyle(.borderedProminent)
            .controlSize(.large)
            .accessibilityIdentifier("allJourneys")
        }
    }
}

/// An error that leaves room for the form above it.
private struct JourneyProblem: View {
    let iconName: String
    let text: String
    let retry: () -> Void

    var body: some View {
        VStack(spacing: 12) {
            Icon(iconName, size: 64).foregroundStyle(Palette.primary)
            Text(text)
                .bimbaFont(.body)
                .multilineTextAlignment(.center)
                .foregroundStyle(Palette.onSurface)
            Button(Strings.text("try_again"), action: retry)
                .buttonStyle(.borderedProminent)
                .foregroundStyle(Palette.onPrimary)
        }
        .padding(.top, 16)
    }
}

extension JourneyRequest {
    /// The day against which later days are marked.
    var anchor: ZonedTime {
        time ?? ZonedTime(epochMilliseconds: Date.now.milliseconds, timeZoneId: origin.timeZoneId)
    }
}
