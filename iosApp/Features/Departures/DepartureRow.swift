// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import sharedKit
import SwiftUI

/// A departure on a board: line, direction and state at the start, times at the end.
struct DepartureRow: View {
    @Environment(AppContainer.self) private var container
    @Environment(\.dynamicTypeSize) private var textSize
    let departure: Departure
    let now: Date
    /// The chosen day, which makes the row show clock times only.
    var anchor: ZonedTime?

    var body: some View {
        let description = DepartureDescription(departure: departure, texts: container.texts)
        let layout = textSize.isAccessibilitySize
            ? AnyLayout(VStackLayout(alignment: .leading, spacing: 8))
            : AnyLayout(HStackLayout(alignment: .center, spacing: 12))
        layout {
            DepartureHeading(departure: departure, description: description)
                .frame(maxWidth: .infinity, alignment: .leading)
            DepartureTimes(
                departure: departure, description: description, now: now, anchor: anchor,
                isRelative: anchor == nil
            )
        }
        .padding(.vertical, 8)
        .contentShape(Rectangle())
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(description.spoken(now: now, isRelative: anchor == nil))
    }
}

/// The chip of the line, where it goes, and signs for its state.
struct DepartureHeading: View {
    let departure: Departure
    let description: DepartureDescription

    var body: some View {
        VStack(alignment: .leading, spacing: 6) {
            LineChip(line: departure.line)
            if !description.headsign.isEmpty {
                Text(description.headsign)
                    .bimbaFont(.body)
                    .foregroundStyle(Palette.onSurface)
                    .multilineTextAlignment(.leading)
                    .fixedSize(horizontal: false, vertical: true)
            }
            if departure.isCancelled {
                Text(Strings.text("service_cancelled"))
                    .bimbaFont(.subheadline)
                    .foregroundStyle(Palette.error)
            }
            HStack(spacing: 8) {
                Icon(departure.call.isRealtime ? "radar" : "calendar", size: 16)
                    .foregroundStyle(departure.call.isRealtime ? Palette.tertiary : Palette.onSurfaceVariant)
                if !departure.call.alerts.isEmpty {
                    Icon("warning", size: 16).foregroundStyle(Palette.error)
                }
                if let platform = departure.call.platform {
                    PlatformBadge(platform: platform, isChanged: departure.call.isPlatformChanged)
                }
            }
        }
    }
}

/// How long until the vehicle comes, and the clock time with the scheduled one when it is late.
struct DepartureTimes: View {
    @Environment(\.dynamicTypeSize) private var textSize
    let departure: Departure
    let description: DepartureDescription
    let now: Date
    var anchor: ZonedTime?
    var isRelative = true

    var body: some View {
        let isWide = textSize.isAccessibilitySize
        VStack(alignment: isWide ? .leading : .trailing, spacing: 6) {
            ForEach(description.moments) { moment in
                VStack(alignment: isWide ? .leading : .trailing, spacing: 2) {
                    if let label = moment.label {
                        Text(label)
                            .bimbaFont(.caption)
                            .foregroundStyle(Palette.onSurfaceVariant)
                    }
                    if isRelative, !departure.isCancelled {
                        Text(description.remaining(until: moment.time, now: now))
                            .bimbaFont(.headline)
                            .foregroundStyle(Palette.onSurface)
                            .lineLimit(1)
                    }
                    TimePiece(
                        time: moment.time, scheduled: moment.scheduled, anchor: anchor,
                        alignment: isWide ? .leading : .trailing
                    )
                        .strikethrough(departure.isCancelled)
                }
            }
        }
    }
}
