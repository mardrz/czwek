// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import sharedKit
import SwiftUI

/// A clock time, with the scheduled one crossed out above it when they differ, and "+ 1 d" below
/// when it is on a later day than `anchor`.
struct TimePiece: View {
    @Environment(AppContainer.self) private var container
    let time: ZonedTime
    let scheduled: ZonedTime?
    var anchor: ZonedTime?
    var alignment = HorizontalAlignment.trailing

    var body: some View {
        VStack(alignment: alignment, spacing: 0) {
            if let old = scheduledText {
                Text(old)
                    .bimbaFont(.caption)
                    .strikethrough()
                    .foregroundStyle(Palette.onSurfaceVariant)
            }
            Text(timeText)
                .bimbaFont(.body)
                .alignmentGuide(.clock) { $0[.lastTextBaseline] }
            if let days {
                Text(days).bimbaFont(.caption)
            }
        }
        .foregroundStyle(Palette.onSurface)
        .lineLimit(1)
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(label)
    }

    private var timeText: String {
        container.texts.clock(time)
    }

    private var scheduledText: String? {
        scheduled.map { container.texts.clock($0) }.flatMap { $0 == timeText ? nil : $0 }
    }

    private var days: String? {
        guard let count = anchor.map({ time.daysSince(other: $0) }), count > 0 else { return nil }
        return Strings.text("plusDays", String(count))
    }

    private var label: String {
        [timeText, days, scheduledText.map { Strings.text("scheduled_time", $0) }]
            .compactMap { $0 }.joined(separator: ", ")
    }
}

extension VerticalAlignment {
    private enum Clock: AlignmentID {
        static func defaultValue(in context: ViewDimensions) -> CGFloat { context[.lastTextBaseline] }
    }

    /// The baseline of the time itself in a `TimePiece`, whatever stands above and below it, and the
    /// last baseline of other views.
    static let clock = VerticalAlignment(Clock.self)
}
