// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import sharedKit
import SwiftUI

/// Saves the stop as a favourite. Asks first when there is a choice: with or without the filters,
/// or what to do with a favourite that exists already.
struct FavouriteButton: View {
    @Environment(AppContainer.self) private var container
    let stopId: String
    let stopName: String
    let isExactStop: Bool
    let filter: BoardFilter
    @State private var isAsking = false
    @State private var hasFailed = false

    var body: some View {
        let saved = container.favourites.favourite(stopId: stopId)
        Button {
            if saved != nil || filter.hasLinesOrPlatforms { isAsking = true } else { save(BoardFilter()) }
        } label: {
            Icon(saved == nil ? "favourite_empty" : "favourite_full", label: Strings.text("favourite_content_description"))
        }
        .accessibilityAddTraits(saved == nil ? [] : .isSelected)
        .accessibilityIdentifier("favourite")
        .confirmationDialog(title, isPresented: $isAsking, titleVisibility: .visible) {
            if filter.hasLinesOrPlatforms {
                Button(Strings.text("filtered")) { save(filter) }
            }
            if saved?.filter.isEmpty != true {
                Button(Strings.text("unfiltered")) { save(BoardFilter()) }
            }
            if saved != nil {
                Button(Strings.text("delete_favourite"), role: .destructive) {
                    hasFailed = !container.favourites.remove(stopId: stopId)
                }
            }
            Button(Strings.text("cancel"), role: .cancel) {}
        } message: {
            if filter.hasLinesOrPlatforms { Text(Strings.text("filtered_stop_question")) }
        }
        .alert(Strings.text("cannot_save_favourite"), isPresented: $hasFailed) {
            Button(Strings.text("ok")) {}
        }
    }

    private var title: String {
        Strings.text(filter.hasLinesOrPlatforms ? "filtered_departures" : "favourite")
    }

    private func save(_ filter: BoardFilter) {
        hasFailed = !container.favourites.save(Favourite(
            stopId: stopId, stopName: stopName, lineNames: filter.lineNames.sorted(),
            platforms: filter.platforms.sorted(), isExactStop: isExactStop
        ))
    }
}
