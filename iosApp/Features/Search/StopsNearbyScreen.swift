// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import sharedKit
import SwiftUI

/// Stops within 500 m with their distance and direction, following the user.
struct StopsNearbyScreen: View {
    /// How far the user has to walk before the list is loaded again, as on Android.
    private static let refreshDistance = 100.0

    @Environment(AppContainer.self) private var container
    @Environment(Router.self) private var router
    @State private var compass = Compass()
    @State private var state = Loadable<[NearbyStop]>.loading
    /// Where the stops were loaded for.
    @State private var origin: GeoPoint?
    @State private var attempt = 0

    private var isRefused: Bool { container.location.isRefused }

    var body: some View {
        content
            .frame(maxWidth: 720)
            .screen(title: Strings.text("stops_nearby"))
            .task(id: Attempt(number: attempt, isRefused: isRefused)) { await load() }
            .onAppear {
                container.location.follow()
                compass.start()
            }
            .onDisappear {
                container.location.unfollow()
                compass.stop()
            }
            .onChange(of: container.location.position) { _, position in
                guard let position, let origin else { return }
                if position.distanceTo(other: origin) > Self.refreshDistance { attempt += 1 }
            }
    }

    @ViewBuilder private var content: some View {
        if isRefused {
            LocationFailureView(retry: {})
        } else if case .failed(.locationNeeded) = state {
            LocationFailureView(retry: retry)
        } else if let origin {
            LoadableView(state: state, retry: retry) { stops in
                NearbyStopsList(
                    stops: stops, origin: container.location.position ?? origin, heading: compass.heading
                ) {
                    router.open(.departures(DeparturesInput(stop: $0, isExactStop: true)))
                }
                .refreshable { await load() }
            }
        } else {
            LoadingView(text: Strings.text("waiting_position"))
        }
    }

    private func retry() {
        state = .loading
        attempt += 1
    }

    /// Keeps the previous list while loading, and after a failure as long as there is one.
    private func load() async {
        guard !isRefused else { return }
        guard let position = await container.location.currentPosition() else {
            if !Task.isCancelled, state.value == nil { state = .failed(.locationNeeded) }
            return
        }
        if state.value == nil { state = .loading }
        origin = position
        let finder = PlaceFinder(container: container)
        guard let new = await Loadable.from({ try await finder.stops(around: position) }) else { return }
        if new.value != nil || state.value == nil { state = new }
    }

    /// Permission given in the system settings also leads to another attempt.
    private struct Attempt: Equatable {
        let number: Int
        let isRefused: Bool
    }
}
