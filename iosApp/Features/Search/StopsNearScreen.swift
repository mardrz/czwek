// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import sharedKit
import SwiftUI

/// Stops around a place that is not a stop, such as an address.
struct StopsNearScreen: View {
    let place: Place

    var body: some View {
        StopsAroundView(place: place)
            .frame(maxWidth: 720)
            .screen(title: Strings.text("stops_near_code", place.name))
    }
}

/// The place itself, which can become an end of a journey, and the stops within walking distance.
struct StopsAroundView: View {
    @Environment(AppContainer.self) private var container
    @Environment(Router.self) private var router
    let place: Place
    @State private var state = Loadable<[NearbyStop]>.loading
    @State private var attempt = 0

    var body: some View {
        VStack(spacing: 0) {
            VStack(alignment: .leading, spacing: 8) {
                PlaceRow(place: place)
                    .accessibilityElement(children: .ignore)
                    .accessibilityLabel(PlaceRow(place: place).label(texts: container.texts))
                JourneyEndButtons { isOrigin in
                    container.journeyDraft.use(place, asOrigin: isOrigin)
                    router.show(.journey)
                }
            }
            .padding(16)
            .background(Palette.surfaceContainerLow)
            LoadableView(state: state, retry: { attempt += 1 }) { stops in
                NearbyStopsList(stops: stops, origin: place.position, heading: nil) {
                    router.open(.departures(DeparturesInput(stop: $0, isExactStop: true)))
                }
            }
        }
        .task(id: attempt) {
            guard state.value == nil else { return }
            state = .loading
            let finder = PlaceFinder(container: container)
            if let new = await Loadable.from({ try await finder.stops(around: place.position) }) { state = new }
        }
    }
}

/// Makes a place the origin or the destination of the journey.
struct JourneyEndButtons: View {
    let use: (_ asOrigin: Bool) -> Void

    var body: some View {
        ViewThatFits(in: .horizontal) {
            HStack(spacing: 8) { buttons }
            VStack(spacing: 8) { buttons }
        }
    }

    @ViewBuilder private var buttons: some View {
        button("use_as_origin", icon: "origin") { use(true) }
        button("use_as_destination", icon: "destination") { use(false) }
    }

    private func button(_ key: String, icon: String, action: @escaping () -> Void) -> some View {
        Button(action: action) { ActionLabel(title: Strings.text(key), iconName: icon) }
            .buttonStyle(.bordered)
            .accessibilityIdentifier(key)
    }
}

/// The content of a wide button. Long translations wrap.
struct ActionLabel: View {
    let title: String
    let iconName: String

    var body: some View {
        HStack(spacing: 8) {
            Icon(iconName, size: 20)
            Text(title).bimbaFont(.callout).multilineTextAlignment(.leading)
        }
        .frame(maxWidth: .infinity, minHeight: 32)
    }
}

/// Stops with their distance, and the direction when it is known where the device points.
struct NearbyStopsList: View {
    @Environment(AppContainer.self) private var container
    let stops: [NearbyStop]
    /// Where distances and directions start.
    let origin: GeoPoint
    let heading: Double?
    let onPick: (Place) -> Void

    var body: some View {
        if stops.isEmpty {
            MessageView(
                iconName: "error_search",
                text: Strings.text(
                    "no_stops_nearby", container.texts.distance(metres: PlaceFinder.radiusMetres)
                )
            )
        } else {
            List(stops, id: \.place.id) { stop in
                PlaceButton(row: row(stop.place)) { onPick(stop.place) }
            }
            .placeListStyle()
        }
    }

    private func row(_ place: Place) -> PlaceRow {
        PlaceRow(
            place: place, distanceMetres: origin.distanceTo(other: place.position),
            direction: heading.map {
                Direction.turn(towards: Direction.bearing(from: origin, to: place.position), heading: $0)
            }
        )
    }
}
