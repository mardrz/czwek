// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import SwiftUI

/// The Search tab: suggestions while the user types a stop, a place, coordinates or a plus code.
///
/// Placeholder for work package 3.
struct SearchScreen: View {
    var body: some View {
        PlaceholderView(iconName: "search", title: Strings.text("search_placeholder"))
            .screen(title: Strings.text("title_search"), isRoot: true)
    }
}
