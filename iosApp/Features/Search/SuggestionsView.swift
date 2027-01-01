// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import sharedKit
import SwiftUI

/// What matches a text while the user is typing it.
struct SuggestionsView: View {
    /// Waits for a pause in typing, as on Android, to spare the public server.
    private static let delay = Duration.milliseconds(750)

    @Environment(AppContainer.self) private var container
    let text: String
    let onPick: (Place) -> Void
    @State private var state = Loadable<[Place]>.loading
    @State private var attempt = 0

    var body: some View {
        PlacesView(state: state, retry: { attempt += 1 }, onPick: onPick)
            .task(id: Search(text: text.trimmed, attempt: attempt)) { await load() }
    }

    private func load() async {
        try? await Task.sleep(for: Self.delay)
        guard !Task.isCancelled else { return }
        state = .loading
        let finder = PlaceFinder(container: container)
        if let new = await Loadable.from({ try await finder.places(matching: text.trimmed) }) { state = new }
    }

    private struct Search: Equatable {
        let text: String
        let attempt: Int
    }
}

/// Found places with their distance from the user if it is known, or why there are none.
struct PlacesView: View {
    @Environment(AppContainer.self) private var container
    let state: Loadable<[Place]>
    let retry: () -> Void
    let onPick: (Place) -> Void

    var body: some View {
        switch state {
        case .loading:
            LoadingView()
        case .failed(.locationNeeded):
            LocationFailureView(retry: retry)
        case let .failed(kind):
            ErrorView(kind: kind, retry: retry)
        case let .loaded(places) where places.isEmpty:
            MessageView(iconName: "error_search", text: Strings.text("error_404"))
        case let .loaded(places):
            List(Array(places.enumerated()), id: \.offset) { _, place in
                PlaceButton(row: PlaceRow(place: place, distanceMetres: distance(to: place))) { onPick(place) }
            }
            .placeListStyle()
        }
    }

    private func distance(to place: Place) -> Double? {
        guard container.location.isAllowed else { return nil }
        return container.location.position?.distanceTo(other: place.position)
    }
}

/// Explains why there is no position, and leads to the settings when the user refused it.
struct LocationFailureView: View {
    @Environment(AppContainer.self) private var container
    @Environment(\.openURL) private var openURL
    let retry: () -> Void

    var body: some View {
        if container.location.isRefused {
            MessageView(
                iconName: "error_gps",
                text: Strings.text("no_location_access") + "\n\n" + Strings.text("no_location_message"),
                buttonTitle: Strings.text("open_settings")
            ) { openURL(.appSettings) }
        } else {
            ErrorView(kind: .locationNeeded, retry: retry)
        }
    }
}

extension URL {
    /// The page of this app in the system settings.
    static var appSettings: URL { URL(string: UIApplication.openSettingsURLString)! }
}

extension View {
    func placeListStyle() -> some View {
        listStyle(.plain).scrollContentBackground(.hidden).scrollDismissesKeyboard(.immediately)
    }
}
