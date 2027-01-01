// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import SwiftUI

/// Guidance through the journey in progress. Placeholder for work package 5.
struct CompanionScreen: View {
    var body: some View {
        PlaceholderView(iconName: "il_companion", title: Strings.text("companion"))
            .screen(title: Strings.text("companion"))
    }
}

/// A shortcut to the running companion above the floating bar. Empty while it is not running.
struct CompanionBanner: View {
    @Environment(AppContainer.self) private var container

    var body: some View {
        if container.companion.journey != nil {
            EmptyView()
        }
    }
}
