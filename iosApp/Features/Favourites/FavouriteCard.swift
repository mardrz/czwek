// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import sharedKit
import SwiftUI

/// A saved stop with the next departure that matches its filters.
struct FavouriteCard: View {
    @Environment(AppContainer.self) private var container
    @Environment(\.editMode) private var editMode
    @Environment(\.dynamicTypeSize) private var textSize
    let favourite: Favourite
    let state: NextDeparturesModel.Card
    let now: Date
    let open: () -> Void

    var body: some View {
        Button {
            if editMode?.wrappedValue.isEditing != true { open() }
        } label: {
            VStack(alignment: .leading, spacing: 10) {
                Text(favourite.stopName)
                    .bimbaFont(.title3)
                    .foregroundStyle(Palette.onSurface)
                    .multilineTextAlignment(.leading)
                if !favourite.filter.isEmpty { filters }
                content
            }
            .padding(16)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(Palette.surfaceContainerHigh, in: RoundedRectangle(cornerRadius: 16))
            .contentShape(RoundedRectangle(cornerRadius: 16))
            .accessibilityElement(children: .ignore)
            .accessibilityLabel(spoken)
        }
        .buttonStyle(.plain)
        .accessibilityIdentifier("favourite.\(favourite.stopId)")
    }

    private var filters: some View {
        HStack(spacing: 6) {
            Icon("filter", size: 16)
            Text(filterText).bimbaFont(.footnote).multilineTextAlignment(.leading)
        }
        .foregroundStyle(Palette.onSurfaceVariant)
    }

    private var filterText: String {
        favourite.lineNames.isEmpty
            ? Strings.text("filtered")
            : Strings.text("vehicle_headsign_no_headsign", favourite.lineNames.joined(separator: ", "))
    }

    @ViewBuilder private var content: some View {
        switch state {
        case let .next(departure):
            let description = DepartureDescription(departure: departure, texts: container.texts)
            let layout = textSize.isAccessibilitySize
                ? AnyLayout(VStackLayout(alignment: .leading, spacing: 8))
                : AnyLayout(HStackLayout(alignment: .center, spacing: 12))
            layout {
                DepartureHeading(departure: departure, description: description)
                    .frame(maxWidth: .infinity, alignment: .leading)
                DepartureTimes(departure: departure, description: description, now: now)
            }
        case .loading: status("loading", colour: Palette.onSurfaceVariant)
        case .empty: status("no_departures", colour: Palette.onSurfaceVariant)
        case let .failed(kind): status(kind.messageKey, colour: Palette.error)
        }
    }

    private func status(_ key: String, colour: Color) -> some View {
        Text(Strings.text(key))
            .bimbaFont(.body)
            .multilineTextAlignment(.leading)
            .foregroundStyle(colour)
    }

    private var spoken: String {
        let details = switch state {
        case let .next(departure):
            DepartureDescription(departure: departure, texts: container.texts).spoken(now: now, isRelative: true)
        case .loading: Strings.text("loading")
        case .empty: Strings.text("no_departures")
        case let .failed(kind): Strings.text(kind.messageKey)
        }
        return [favourite.stopName, favourite.filter.isEmpty ? nil : filterText, details]
            .compactMap { $0 }.joined(separator: ", ")
    }
}
