// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import SwiftUI

/// The name of a line with the icon of its vehicle, in the line's colours.
///
/// This one has no dependency on `sharedKit`, so that the Live Activity can use it. Inside the app
/// use `LineChip`.
struct LineBadge: View {
    let name: String
    let iconName: String
    let fill: Color
    let foreground: Color

    var body: some View {
        HStack(spacing: 4) {
            Icon(iconName, size: 20)
            if !name.isEmpty {
                Text(name)
                    .bimbaFont(.subheadline)
                    .lineLimit(1)
            }
        }
        .padding(.vertical, 4)
        .padding(.leading, 4)
        .padding(.trailing, name.isEmpty ? 4 : 8)
        .foregroundStyle(foreground)
        .background(fill, in: shape)
        .overlay(shape.strokeBorder(foreground, lineWidth: 1))
    }

    private var shape: RoundedRectangle {
        RoundedRectangle(cornerRadius: 8)
    }
}
