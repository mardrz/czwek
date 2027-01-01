// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import SwiftUI

/// Everything that matches `text`. Placeholder for work package 3.
struct SearchResultsScreen: View {
    let text: String

    var body: some View {
        PlaceholderView(iconName: "search", title: text)
            .screen(title: Strings.text("results_for", text))
    }
}
