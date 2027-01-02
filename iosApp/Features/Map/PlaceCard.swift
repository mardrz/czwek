// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import sharedKit
import SwiftUI

/// What is known about a place chosen on the map, and what can be done with it.
struct PlaceCard: View {
    @Environment(AppContainer.self) private var container
    @Environment(\.openURL) private var openURL
    let selection: MapModel.Selection
    let onDepartures: () -> Void
    let onGo: () async -> Void
    let onUse: (_ asOrigin: Bool) -> Void
    let onClose: () -> Void
    @State private var isPreparingJourney = false
    @State private var isMapAppMissing = false

    private var place: Place { selection.place }

    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            header
            if !place.subtitle.isEmpty {
                Text(place.subtitle)
                    .bimbaFont(.subheadline)
                    .foregroundStyle(Palette.onSurfaceVariant)
                    .accessibilityIdentifier("placeDetails")
            }
            VehicleIcons(types: place.lineTypes)
            buttons
        }
        .alert(Strings.text("no_map_app"), isPresented: $isMapAppMissing) {
            Button(Strings.text("ok"), role: .cancel) {}
        }
    }

    private var header: some View {
        HStack(alignment: .top, spacing: 8) {
            ViewThatFits(in: .horizontal) {
                HStack(spacing: 8) { title }
                VStack(alignment: .leading, spacing: 4) { title }
            }
            .frame(maxWidth: .infinity, minHeight: 44, alignment: .leading)
            if place.stopId != nil {
                PlaceFavouriteButton(place: place, isExactStop: selection.isExactStop).id(place.id)
            }
            Button(action: onClose) { HeaderIcon(name: "cancel", label: Strings.text("close")) }
                .accessibilityIdentifier("closePlace")
        }
        .foregroundStyle(Palette.onSurface)
    }

    @ViewBuilder private var title: some View {
        if let platform = place.platform { PlatformBadge(platform: platform) }
        Text(container.texts.name(of: place))
            .bimbaFont(.title2)
            .accessibilityAddTraits(.isHeader)
            .accessibilityIdentifier("placeName")
    }

    private var buttons: some View {
        VStack(spacing: 8) {
            if place.stopId != nil {
                Button(action: onDepartures) {
                    ActionLabel(title: Strings.text("show_departures"), iconName: "departure")
                }
                .buttonStyle(.borderedProminent)
                .foregroundStyle(Palette.onPrimary)
                .accessibilityIdentifier("showDepartures")
            }
            ViewThatFits(in: .horizontal) {
                HStack(spacing: 8) { goAndOpen }
                VStack(spacing: 8) { goAndOpen }
            }
            JourneyEndButtons(use: onUse)
        }
    }

    @ViewBuilder private var goAndOpen: some View {
        Button {
            isPreparingJourney = true
            Task {
                await onGo()
                isPreparingJourney = false
            }
        } label: {
            ActionLabel(title: Strings.text("go"), iconName: "journey_black")
        }
        .buttonStyle(.bordered)
        .disabled(isPreparingJourney)
        .accessibilityIdentifier("go")
        Button {
            openURL(.appleMaps(showing: place)) { isMapAppMissing = !$0 }
        } label: {
            ActionLabel(title: Strings.text("open_in_maps_app"), iconName: "open_outside")
        }
        .buttonStyle(.bordered)
        .accessibilityIdentifier("openInMaps")
    }
}

private struct HeaderIcon: View {
    let name: String
    let label: String

    var body: some View {
        Icon(name, label: label).frame(minWidth: 44, minHeight: 44).contentShape(Rectangle())
    }
}

/// Saves the stop as a favourite or removes it. Undoing a removal by mistake keeps its filters and position.
private struct PlaceFavouriteButton: View {
    @Environment(AppContainer.self) private var container
    let place: Place
    let isExactStop: Bool
    @State private var removed: (favourite: Favourite, index: Int)?
    @State private var hasFailed = false

    private var index: Int? {
        container.favourites.favourites.firstIndex { $0.stopId == place.stopId }
    }

    var body: some View {
        Button { hasFailed = !toggle() } label: {
            HeaderIcon(
                name: index == nil ? "favourite_empty" : "favourite_full",
                label: Strings.text("favourite_content_description")
            )
        }
        .foregroundStyle(Palette.primary)
        .accessibilityAddTraits(index == nil ? [] : .isSelected)
        .accessibilityIdentifier("favourite")
        .alert(Strings.text("cannot_save_favourite"), isPresented: $hasFailed) {
            Button(Strings.text("ok"), role: .cancel) {}
        }
    }

    private func toggle() -> Bool {
        guard let stopId = place.stopId else { return false }
        if let index {
            let favourite = container.favourites.favourites[index]
            guard container.favourites.remove(stopId: stopId) else { return false }
            removed = (favourite, index)
            return true
        }
        if let removed { return container.favourites.restore(removed.favourite, at: removed.index) }
        return container.favourites.save(Favourite(
            stopId: stopId, stopName: place.name, lineNames: [], platforms: [], isExactStop: isExactStop
        ))
    }
}

extension URL {
    /// Opens Apple Maps, or the website where that was removed.
    static func appleMaps(showing place: Place) -> URL {
        var parts = URLComponents(string: "https://maps.apple.com/")!
        let position = "\(place.position.latitude),\(place.position.longitude)"
        parts.queryItems = [URLQueryItem(name: "ll", value: position), URLQueryItem(name: "q", value: place.name)]
        return parts.url!
    }
}
