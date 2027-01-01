// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import sharedKit
import SwiftUI

/// Times, duration and lines of a journey.
struct JourneySummary: View {
    @Environment(AppContainer.self) private var container
    @Environment(\.dynamicTypeSize) private var textSize
    let journey: Journey
    let anchor: ZonedTime

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            let layout = textSize.isAccessibilitySize
                ? AnyLayout(VStackLayout(alignment: .leading, spacing: 4))
                : AnyLayout(HStackLayout(alignment: .lastTextBaseline, spacing: 8))
            layout {
                HStack(alignment: .lastTextBaseline, spacing: 4) {
                    TimePiece(time: journey.start, scheduled: journey.legs.first?.scheduledStart, anchor: anchor)
                    Text("–").accessibilityHidden(true)
                    TimePiece(time: journey.end, scheduled: journey.legs.last?.scheduledEnd, anchor: anchor)
                }
                if !textSize.isAccessibilitySize { Spacer() }
                Text(container.texts.duration(seconds: journey.durationSeconds, isRelative: false))
                    .bimbaFont(.subheadline)
                    .accessibilityLabel(
                        container.texts.spokenDuration(seconds: journey.durationSeconds, isRelative: false)
                    )
            }
            if isForeignTime {
                Text(Strings.text("local_time")).bimbaFont(.caption).foregroundStyle(Palette.onSurfaceVariant)
            }
            ChipFlow(spacing: 6) {
                ForEach(Array(journey.legs.enumerated()), id: \.offset) { _, leg in
                    if let line = leg.line {
                        LineChip(line: line)
                    } else {
                        Icon(leg.iconName, size: 20, label: leg.spokenKind)
                            .padding(.vertical, 4)
                            .foregroundStyle(Palette.onSurfaceVariant)
                    }
                }
            }
            if journey.legs.contains(where: \.isCancelled) {
                CancelledNote()
            }
        }
    }

    private var isForeignTime: Bool {
        [journey.start, journey.end].contains { time in
            let date = Date(timeIntervalSince1970: time.epochSeconds)
            return TimeZone(identifier: time.timeZoneId)?.secondsFromGMT(for: date)
                != TimeZone.current.secondsFromGMT(for: date)
        }
    }
}

struct CancelledNote: View {
    var body: some View {
        HStack(spacing: 6) {
            Icon("warning", size: 18)
            Text(Strings.text("service_cancelled")).bimbaFont(.subheadline)
        }
        .foregroundStyle(Palette.error)
        .accessibilityElement(children: .combine)
    }
}

/// A journey in the list. Opening it shows its legs and the button that starts the companion.
struct JourneyCard: View {
    let journey: Journey
    let anchor: ZonedTime
    let isOpen: Bool
    let toggle: () -> Void

    var body: some View {
        VStack(alignment: .leading, spacing: 16) {
            Button(action: toggle) {
                HStack(alignment: .top, spacing: 8) {
                    JourneySummary(journey: journey, anchor: anchor)
                    Icon("dropdown")
                        .rotationEffect(.degrees(isOpen ? 180 : 0))
                        .foregroundStyle(Palette.onSurfaceVariant)
                }
                .contentShape(Rectangle())
            }
            .buttonStyle(.plain)
            .accessibilityAddTraits(isOpen ? .isSelected : [])
            .accessibilityIdentifier("journeyCard")
            if isOpen {
                Divider()
                VStack(spacing: 4) {
                    ForEach(Array(journey.legs.enumerated()), id: \.offset) { _, leg in
                        LegView(leg: leg, anchor: anchor)
                    }
                }
                StartCompanionButton(journey: journey)
            }
        }
        .foregroundStyle(Palette.onSurface)
        .padding(16)
        .background(Palette.surfaceContainerHigh, in: RoundedRectangle(cornerRadius: 16))
    }
}

/// Starts the companion, after asking for what it needs.
private struct StartCompanionButton: View {
    @Environment(AppContainer.self) private var container
    @Environment(Router.self) private var router
    @Environment(\.openURL) private var openURL
    let journey: Journey
    @State private var isStarting = false
    @State private var isRefused = false

    var body: some View {
        Button {
            isStarting = true
            Task {
                defer { isStarting = false }
                guard await container.companion.requestPermissions() else {
                    isRefused = true
                    return
                }
                container.companion.start(journey)
                router.open(.companion)
            }
        } label: {
            HStack(spacing: 8) {
                Icon("navigation_arrow")
                Text(Strings.text("start_journey_companion"))
            }
            .foregroundStyle(Palette.onPrimary)
            .frame(maxWidth: .infinity)
        }
        .buttonStyle(.borderedProminent)
        .controlSize(.large)
        .disabled(isStarting)
        .accessibilityIdentifier("startCompanion")
        .alert(Strings.text("no_location_access"), isPresented: $isRefused) {
            Button(Strings.text("title_settings")) {
                if let url = URL(string: UIApplication.openSettingsURLString) { openURL(url) }
            }
            Button(Strings.text("cancel"), role: .cancel) {}
        } message: {
            Text(Strings.text("no_location_message_journey"))
        }
    }
}
