// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import SwiftUI

/// The departure board of a stop, with filters, details and the favourite button.
///
/// Placeholder for work package 4.
struct DeparturesScreen: View {
    let input: DeparturesInput

    var body: some View {
        PlaceholderView(iconName: "departure", title: input.stop.name, details: input.stop.areaText)
            .screen(title: input.stop.name)
    }
}
