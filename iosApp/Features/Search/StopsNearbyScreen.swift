// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import SwiftUI

/// Stops within 500 m with their distance and direction. Placeholder for work package 3.
struct StopsNearbyScreen: View {
    var body: some View {
        PlaceholderView(iconName: "gps", title: Strings.text("stops_nearby"))
            .screen(title: Strings.text("stops_nearby"))
    }
}
