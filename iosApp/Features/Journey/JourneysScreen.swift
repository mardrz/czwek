// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import sharedKit
import SwiftUI

/// Journeys found for a request, with their route on a map. Placeholder for work package 5.
struct JourneysScreen: View {
    let request: JourneyRequest

    var body: some View {
        PlaceholderView(
            iconName: "journey_black", title: "\(request.origin.name) » \(request.destination.name)"
        )
        .screen(title: Strings.text("title_journey"))
    }
}
