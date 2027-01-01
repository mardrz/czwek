// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import sharedKit
import SwiftUI

/// The chip of a line: vehicle icon and name in the line's colours.
struct LineChip: View {
    let line: LineInfo

    var body: some View {
        LineBadge(
            name: line.name, iconName: line.type.iconName, fill: Color(line.colour),
            foreground: Color(line.textColour)
        )
        .accessibilityElement(children: .ignore)
        .accessibilityLabel("\(line.type.spokenName) \(line.name)")
    }
}

extension Color {
    init(_ colour: RgbColour) {
        self.init(
            .sRGB, red: Double(colour.red) / 255, green: Double(colour.green) / 255,
            blue: Double(colour.blue) / 255
        )
    }
}

extension LineType {
    /// The kind of vehicle for VoiceOver, such as "tram". Android does not name them yet.
    var spokenName: String {
        Strings.text("vehicle_\(iconName.replacing("_black", with: ""))")
    }
}
