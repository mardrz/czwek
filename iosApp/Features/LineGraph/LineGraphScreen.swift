// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import SwiftUI

/// The stops of a line as a graph, one for each direction. Placeholder for work package 4.
struct LineGraphScreen: View {
    let input: LineGraphInput

    var body: some View {
        VStack {
            LineChip(line: input.line).padding(.top)
            PlaceholderView(iconName: input.line.type.iconName, title: input.line.shortName)
        }
        .screen(title: input.line.shortName)
    }
}
