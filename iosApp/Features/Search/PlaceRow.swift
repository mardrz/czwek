// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import sharedKit
import SwiftUI

/// A place in a list: kind, name, what tells it apart, vehicles, and for stops nearby the way there.
struct PlaceRow: View {
    @Environment(AppContainer.self) private var container
    @Environment(\.dynamicTypeSize) private var textSize
    let place: Place
    var distanceMetres: Double?
    /// Degrees clockwise from the top of the screen, nil without a compass.
    var direction: Double?

    var body: some View {
        let layout = textSize.isAccessibilitySize
            ? AnyLayout(VStackLayout(alignment: .leading, spacing: 8)) : AnyLayout(HStackLayout(spacing: 16))
        layout {
            PlaceIcon(place: place)
            VStack(alignment: .leading, spacing: 4) {
                HStack(spacing: 8) {
                    Text(container.texts.name(of: place))
                        .bimbaFont(.body)
                        .foregroundStyle(Palette.onSurface)
                    if let platform = place.platform { PlatformBadge(platform: platform) }
                }
                if !details.isEmpty {
                    Text(details)
                        .bimbaFont(.footnote)
                        .foregroundStyle(Palette.onSurfaceVariant)
                }
                VehicleIcons(types: place.lineTypes, size: 18)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            if let distanceMetres {
                HStack(spacing: 8) {
                    Text(container.texts.distance(metres: distanceMetres))
                        .bimbaFont(.callout)
                        .foregroundStyle(Palette.onSurface)
                    if let direction {
                        Icon("arrow")
                            .foregroundStyle(Palette.primary)
                            .rotationEffect(.degrees(direction))
                    }
                }
            }
        }
        .padding(.vertical, 4)
        .contentShape(Rectangle())
    }

    /// The icon of a point of interest does not say what it is.
    private var details: String {
        let kind = place.kind == .pointOfInterest ? place.kindName : ""
        return [kind, place.subtitle].filter { !$0.isEmpty }.joined(separator: " · ")
    }

    /// Everything above in one sentence for VoiceOver.
    func label(texts: TextResolver) -> String {
        var parts = [texts.name(of: place), place.kindName]
        if let platform = place.platform { parts.append(Strings.text("platform", platform)) }
        parts.append(place.subtitle)
        parts += VehicleIcons.distinct(place.lineTypes).map(\.spokenName)
        if let distanceMetres { parts.append(texts.spokenDistance(metres: distanceMetres)) }
        if let direction { parts.append(Strings.text("arrow_direction", String(Direction.hour(of: direction)))) }
        return parts.filter { !$0.isEmpty }.joined(separator: ", ")
    }
}

/// A `PlaceRow` that does something when touched.
struct PlaceButton: View {
    @Environment(AppContainer.self) private var container
    let row: PlaceRow
    let action: () -> Void

    var body: some View {
        Button(action: action) { row }
            .buttonStyle(.plain)
            .accessibilityLabel(row.label(texts: container.texts))
            .accessibilityIdentifier("place.\(row.place.id)")
            .listRowBackground(Palette.surface)
            .listRowSeparator(.hidden, edges: .top)
    }
}

/// Stops have the colour of their marker on the map.
struct PlaceIcon: View {
    @Environment(\.colorScheme) private var colourScheme
    let place: Place

    var body: some View {
        Icon(place.iconName, size: 28).foregroundStyle(colour)
    }

    private var colour: Color {
        place.kind == .stop
            ? Color(StopColours.shared.colour(stopName: place.name, isDark: colourScheme == .dark))
            : Palette.onSurfaceVariant
    }
}

/// The kinds of vehicles that stop somewhere, each picture once.
struct VehicleIcons: View {
    let types: [LineType]
    var size: CGFloat = 24

    var body: some View {
        if !types.isEmpty {
            HStack(spacing: 4) {
                ForEach(Self.distinct(types), id: \.name) { type in
                    Icon(type.iconName, size: size, label: type.spokenName)
                }
            }
            .foregroundStyle(Palette.onSurfaceVariant)
        }
    }

    static func distinct(_ types: [LineType]) -> [LineType] {
        var names: Set<String> = []
        return types.filter { names.insert($0.iconName).inserted }
    }
}

extension Place {
    /// What tells this place apart from others with the same name.
    var subtitle: String {
        [details, areaText, stopCode].compactMap { $0 }.filter { !$0.isEmpty }.joined(separator: " · ")
    }

    var iconName: String {
        switch kind {
        case .stop: "stop"
        case .address: "map_black"
        case .currentLocation: "gps"
        default: "position"
        }
    }

    var kindName: String {
        switch kind {
        case .stop: Strings.text("stop_content_description")
        case .address: Strings.text("address_suggestion")
        case .pointOfInterest: Strings.text("point_of_interest")
        default: ""
        }
    }
}
