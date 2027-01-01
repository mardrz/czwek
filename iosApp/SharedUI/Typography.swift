// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import SwiftUI

/// The app's own font, yellowcircle8, or the system font when the user prefers it.
///
/// Both follow Dynamic Type. yellowcircle8 has one weight and no Cyrillic, Arabic or Tamil letters;
/// iOS takes those from the system font by itself.
enum Typography {
    static let fontName = "YellowCircle8"

    static func font(_ style: Font.TextStyle, usesSystemFont: Bool) -> Font {
        usesSystemFont
            ? .system(style)
            : .custom(fontName, size: UIFont.preferredFont(
                forTextStyle: style.uiStyle, compatibleWith: UITraitCollection(preferredContentSizeCategory: .large)
            ).pointSize, relativeTo: style)
    }

    /// For UIKit parts, such as navigation bars.
    static func uiFont(_ style: UIFont.TextStyle, usesSystemFont: Bool) -> UIFont {
        let standard = UITraitCollection(preferredContentSizeCategory: .large)
        let size = UIFont.preferredFont(forTextStyle: style, compatibleWith: standard).pointSize
        guard !usesSystemFont, let font = UIFont(name: fontName, size: size) else {
            return .preferredFont(forTextStyle: style)
        }
        return UIFontMetrics(forTextStyle: style).scaledFont(for: font)
    }
}

private extension Font.TextStyle {
    var uiStyle: UIFont.TextStyle {
        switch self {
        case .largeTitle: .largeTitle
        case .title: .title1
        case .title2: .title2
        case .title3: .title3
        case .headline: .headline
        case .subheadline: .subheadline
        case .callout: .callout
        case .footnote: .footnote
        case .caption: .caption1
        case .caption2: .caption2
        default: .body
        }
    }
}

private struct UsesSystemFontKey: EnvironmentKey {
    static let defaultValue = false
}

extension EnvironmentValues {
    /// Whether the user switched the app's own font off.
    var usesSystemFont: Bool {
        get { self[UsesSystemFontKey.self] }
        set { self[UsesSystemFontKey.self] = newValue }
    }
}

private struct BimbaFont: ViewModifier {
    @Environment(\.usesSystemFont) private var usesSystemFont
    let style: Font.TextStyle

    func body(content: Content) -> some View {
        content.font(Typography.font(style, usesSystemFont: usesSystemFont))
    }
}

extension View {
    /// Use instead of `.font`, so that the font setting works everywhere.
    func bimbaFont(_ style: Font.TextStyle) -> some View {
        modifier(BimbaFont(style: style))
    }
}
