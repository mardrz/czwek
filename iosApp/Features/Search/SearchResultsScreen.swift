// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import sharedKit
import SwiftUI

/// Everything that matches `text`: places with that name, or the stops around coordinates or a plus code.
struct SearchResultsScreen: View {
    @Environment(AppContainer.self) private var container
    @Environment(Router.self) private var router
    let text: String
    @State private var state = Loadable<[Place]>.loading
    @State private var attempt = 0

    private var isPoint: Bool { PlaceFinder.isPoint(text) }

    var body: some View {
        Group {
            if isPoint, let place = state.value?.first {
                StopsAroundView(place: place)
            } else {
                PlacesView(state: state, retry: { attempt += 1 }) { router.open(.details(of: $0)) }
            }
        }
        .frame(maxWidth: 720)
        .screen(title: Strings.text(isPoint ? "stops_near_code" : "results_for", text))
        .task(id: Attempt(number: attempt, isRefused: container.location.isRefused)) {
            guard state.value == nil else { return }
            state = .loading
            let finder = PlaceFinder(container: container)
            if let new = await Loadable.from({ try await finder.places(matching: text) }) { state = new }
        }
    }

    /// Permission given in the system settings also leads to another attempt.
    private struct Attempt: Equatable {
        let number: Int
        let isRefused: Bool
    }
}
