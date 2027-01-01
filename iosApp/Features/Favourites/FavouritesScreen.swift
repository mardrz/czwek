// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import SwiftUI

/// The Favourites tab: saved stops, each with its next departure.
///
/// Placeholder for work package 4. The data is in `AppContainer.favourites`.
struct FavouritesScreen: View {
    var body: some View {
        PlaceholderView(iconName: "favourite_empty", title: Strings.text("no_favourites"))
            .screen(title: Strings.text("title_favourites"), isRoot: true)
    }
}
