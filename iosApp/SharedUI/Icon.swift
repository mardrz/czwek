// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import SwiftUI

/// An image converted from an Android drawable with the same name, growing with Dynamic Type.
///
/// Icons are hidden from VoiceOver unless they have a `label`.
struct Icon: View {
    @ScaledMetric private var size: CGFloat
    private let name: String
    private let label: String?

    init(_ name: String, size: CGFloat = 24, label: String? = nil) {
        self.name = name
        self.label = label
        _size = ScaledMetric(wrappedValue: size, relativeTo: .body)
    }

    var body: some View {
        Image(name)
            .resizable()
            .scaledToFit()
            .frame(width: size, height: size)
            .accessibilityHidden(label == nil)
            .accessibilityLabel(label ?? "")
    }
}
