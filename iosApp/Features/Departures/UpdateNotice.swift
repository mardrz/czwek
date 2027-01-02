// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import sharedKit
import SwiftUI

/// Tells that the times are old, because updates fail or did not happen for a minute.
struct UpdateNotice: View {
    @Environment(AppContainer.self) private var container
    let lastUpdate: Date
    let error: ErrorKind?
    let now: Date
    let retry: () -> Void

    /// Whether there is something to tell.
    static func isNeeded(lastUpdate: Date, error: ErrorKind?, now: Date) -> Bool {
        error != nil || now.timeIntervalSince(lastUpdate) > 59
    }

    var body: some View {
        HStack(spacing: 12) {
            if let error { Icon(error.iconName) }
            VStack(alignment: .leading, spacing: 2) {
                if let error { Text(Strings.text(error.messageKey)).bimbaFont(.subheadline) }
                Text(Strings.text("last_update", age)).bimbaFont(.footnote)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .accessibilityElement(children: .combine)
            .accessibilityIdentifier("lastUpdate")
            Button(Strings.text("try_again"), action: retry)
                .bimbaFont(.subheadline)
                .buttonStyle(.bordered)
                .tint(Palette.onSecondaryContainer)
        }
        .foregroundStyle(Palette.onSecondaryContainer)
        .padding(12)
        .background(Palette.secondaryContainer, in: RoundedRectangle(cornerRadius: 12))
        .padding(.horizontal, 12)
        .padding(.vertical, 8)
    }

    private var age: String {
        let seconds = Int64(min(-1, lastUpdate.timeIntervalSince(now)))
        return container.texts.duration(seconds: seconds, isRelative: true)
    }
}

/// A thin bar that shrinks until the next refresh. It moves in steps, without an endless animation.
struct RefreshProgress: View {
    let lastUpdate: Date?
    let interval: TimeInterval

    var body: some View {
        TimelineView(.periodic(from: .now, by: 1)) { context in
            GeometryReader { geometry in
                Rectangle()
                    .fill(Palette.primary)
                    .frame(width: geometry.size.width * remaining(at: context.date))
            }
        }
        .frame(height: 3)
        .background(Palette.surfaceContainerHighest, ignoresSafeAreaEdges: [])
        .accessibilityHidden(true)
    }

    private func remaining(at now: Date) -> Double {
        guard let lastUpdate else { return 0 }
        return min(1, max(0, 1 - now.timeIntervalSince(lastUpdate) / interval))
    }
}
