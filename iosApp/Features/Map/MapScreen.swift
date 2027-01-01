// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import SwiftUI

/// The Map tab: stops around the visible area and what can be done with a place.
///
/// Placeholder for work package 3. It only shows the base map.
struct MapScreen: View {
    @Environment(AppContainer.self) private var container

    var body: some View {
        MapCanvas(camera: container.settings.mapCamera)
            .ignoresSafeArea()
            .screen(title: Strings.text("title_map"), isRoot: true)
    }
}
