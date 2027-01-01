// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import SwiftUI

/// The Journey tab: where from, where to, when and how.
///
/// Placeholder for work package 5. The form edits `AppContainer.journeyDraft`, which the map and the
/// search can change too; choose places with `PlacePicker`.
struct JourneyScreen: View {
    var body: some View {
        PlaceholderView(iconName: "journey_outline", title: Strings.text("title_journey"))
            .screen(title: Strings.text("title_journey"), isRoot: true)
    }
}
