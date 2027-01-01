// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import SwiftUI

/// The number of a platform in a frame, filled when it is not the scheduled one.
struct PlatformBadge: View {
    let platform: String
    var isChanged = false

    var body: some View {
        Text(platform)
            .bimbaFont(.callout)
            .lineLimit(1)
            .foregroundStyle(isChanged ? Palette.onTertiaryContainer : Palette.onSurface)
            .padding(.horizontal, 6)
            .padding(.vertical, 2)
            .frame(minWidth: 28)
            .background(isChanged ? Palette.tertiaryContainer : .clear, in: shape)
            .overlay(shape.strokeBorder(Palette.outline, lineWidth: 1))
            .accessibilityElement(children: .ignore)
            .accessibilityLabel(
                Strings.text("platform", platform) + (isChanged ? ", " + Strings.text("platform_changed") : "")
            )
    }

    private var shape: RoundedRectangle {
        RoundedRectangle(cornerRadius: 7)
    }
}
