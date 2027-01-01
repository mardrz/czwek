// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import SwiftUI

/// The fixed colours of Bimba, the same as in `Theme.kt` on Android without dynamic colour.
///
/// Names follow Material: text on `primary` has the colour `onPrimary`, and so on.
enum Palette {
    static let primary = dynamic(0x0c6780, 0x89d0ed)
    static let onPrimary = dynamic(0xffffff, 0x003544)
    static let primaryContainer = dynamic(0xbaeaff, 0x004d62)
    static let onPrimaryContainer = dynamic(0x004d62, 0xbaeaff)
    static let secondary = dynamic(0x4c626b, 0xb3cad5)
    static let onSecondary = dynamic(0xffffff, 0x1e333c)
    static let secondaryContainer = dynamic(0xcfe6f1, 0x354a53)
    static let onSecondaryContainer = dynamic(0x354a53, 0xcfe6f1)
    static let tertiary = dynamic(0x3e6837, 0xa4d397)
    static let onTertiary = dynamic(0xffffff, 0x0f380d)
    static let tertiaryContainer = dynamic(0xbff0b1, 0x275021)
    static let onTertiaryContainer = dynamic(0x275021, 0xbff0b1)
    static let error = dynamic(0x904b3d, 0xffb4a5)
    static let onError = dynamic(0xffffff, 0x561e14)
    static let errorContainer = dynamic(0xffdad3, 0x733428)
    static let onErrorContainer = dynamic(0x733428, 0xffdad3)
    static let background = dynamic(0xffffff, 0x000000)
    static let onBackground = dynamic(0x181c20, 0xe0e2e8)
    static let surface = dynamic(0xf7f9ff, 0x101418)
    static let onSurface = dynamic(0x181c20, 0xe0e2e8)
    static let onSurfaceVariant = dynamic(0x404943, 0xc0c9c1)
    static let outline = dynamic(0x707973, 0x8a938c)
    static let outlineVariant = dynamic(0xc0c9c1, 0x404943)
    static let surfaceContainerLow = dynamic(0xf1f4f9, 0x181c20)
    static let surfaceContainer = dynamic(0xebeef3, 0x1c2024)
    static let surfaceContainerHigh = dynamic(0xe6e8ee, 0x272a2e)
    static let surfaceContainerHighest = dynamic(0xe0e2e8, 0x313539)

    private static func dynamic(_ light: UInt32, _ dark: UInt32) -> Color {
        Color(uiColor: UIColor { traits in
            UIColor(hex: traits.userInterfaceStyle == .dark ? dark : light)
        })
    }
}

extension UIColor {
    /// An opaque colour from `0xRRGGBB`.
    convenience init(hex: UInt32) {
        self.init(
            red: CGFloat(hex >> 16 & 0xff) / 255, green: CGFloat(hex >> 8 & 0xff) / 255,
            blue: CGFloat(hex & 0xff) / 255, alpha: 1
        )
    }
}
