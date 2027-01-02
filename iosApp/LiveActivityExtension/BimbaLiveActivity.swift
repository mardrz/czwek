// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import ActivityKit
import AppIntents
import SwiftUI
import WidgetKit

@main
struct BimbaWidgets: WidgetBundle {
    var body: some Widget {
        CompanionLiveActivity()
    }
}

/// The companion on the Lock Screen and in the Dynamic Island. A tap opens its screen in the app.
struct CompanionLiveActivity: Widget {
    var body: some WidgetConfiguration {
        ActivityConfiguration(for: CompanionAttributes.self) { context in
            LockScreenView(state: context.state, isStale: context.isStale)
                .environment(\.usesSystemFont, context.state.usesSystemFont)
                .activityBackgroundTint(Palette.surface)
                .activitySystemActionForegroundColor(Palette.onSurface)
                .widgetURL(CompanionLink.url)
        } dynamicIsland: { context in
            island(context.state)
        }
    }

    private func island(_ state: CompanionAttributes.ContentState) -> DynamicIsland {
        DynamicIsland {
            DynamicIslandExpandedRegion(.leading) {
                VehicleBadge(state: state).padding(.leading, 4)
            }
            DynamicIslandExpandedRegion(.trailing) {
                Countdown(date: state.countdownTo).bimbaFont(.title3).padding(.trailing, 4)
            }
            DynamicIslandExpandedRegion(.bottom) {
                VStack(alignment: .leading, spacing: 8) {
                    Instructions(state: state)
                    HStack(spacing: 12) {
                        JourneyProgress(state: state)
                        StopButton()
                    }
                }
                .environment(\.usesSystemFont, state.usesSystemFont)
            }
        } compactLeading: {
            CompactVehicle(state: state)
        } compactTrailing: {
            Countdown(date: state.countdownTo).bimbaFont(.caption)
        } minimal: {
            Icon(state.iconName, size: 20)
        }
        .widgetURL(CompanionLink.url)
    }
}

private struct LockScreenView: View {
    let state: CompanionAttributes.ContentState
    let isStale: Bool

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            HStack(alignment: .top, spacing: 12) {
                VehicleBadge(state: state)
                Instructions(state: state)
                Spacer(minLength: 0)
                Countdown(date: state.countdownTo).bimbaFont(.headline)
            }
            .opacity(isStale ? 0.6 : 1)
            HStack(spacing: 12) {
                JourneyProgress(state: state)
                StopButton()
            }
        }
        .foregroundStyle(Palette.onSurface)
        .padding(16)
    }
}

/// What to do now, in at most four lines, as the system cuts off everything above its limit.
private struct Instructions: View {
    let state: CompanionAttributes.ContentState

    var body: some View {
        VStack(alignment: .leading, spacing: 2) {
            Text(state.title).bimbaFont(.headline)
            if !state.text.isEmpty { Text(state.text).bimbaFont(.subheadline) }
        }
        .lineLimit(2)
        .minimumScaleFactor(0.8)
        .accessibilityElement(children: .combine)
    }
}

private struct VehicleBadge: View {
    let state: CompanionAttributes.ContentState

    var body: some View {
        if let name = state.lineName, let fill = state.fill, let foreground = state.foreground {
            LineBadge(
                name: name, iconName: state.iconName, fill: Color(uiColor: UIColor(hex: fill)),
                foreground: Color(uiColor: UIColor(hex: foreground))
            )
        } else {
            Icon(state.iconName, size: 28)
        }
    }
}

/// The Dynamic Island is black, so the name of the line stands beside the icon without a background.
private struct CompactVehicle: View {
    let state: CompanionAttributes.ContentState

    var body: some View {
        HStack(spacing: 2) {
            Icon(state.iconName, size: 20)
            if let name = state.lineName { Text(name).bimbaFont(.caption).lineLimit(1) }
        }
    }
}

/// The legs of the journey in the colours of their lines, with the part done so far filled.
private struct JourneyProgress: View {
    let state: CompanionAttributes.ContentState

    var body: some View {
        GeometryReader { space in
            let gap: CGFloat = 2
            let width = space.size.width - gap * CGFloat(max(0, state.segments.count - 1))
            HStack(spacing: gap) {
                ForEach(Array(parts.enumerated()), id: \.offset) { _, part in
                    Capsule()
                        .fill(part.colour.opacity(0.3))
                        .overlay(alignment: .leading) {
                            Rectangle().fill(part.colour).frame(width: part.share * width * part.done)
                        }
                        .clipShape(Capsule())
                        .overlay(Capsule().strokeBorder(.secondary, lineWidth: 0.5))
                        .frame(width: max(0, part.share * width))
                }
            }
        }
        .frame(height: 8)
        .accessibilityElement()
        .accessibilityLabel(state.destination)
        .accessibilityValue(state.progress.formatted(.percent.precision(.fractionLength(0))))
    }

    private var parts: [(share: Double, done: Double, colour: Color)] {
        var start = 0.0
        return state.segments.map { segment in
            defer { start += segment.share }
            let done = segment.share > 0 ? min(max((state.progress - start) / segment.share, 0), 1) : 0
            return (segment.share, done, segment.colour.map { Color(uiColor: UIColor(hex: $0)) } ?? .gray)
        }
    }
}

private struct StopButton: View {
    var body: some View {
        Button(intent: StopCompanionIntent()) {
            Text(Strings.text("stop_journey")).bimbaFont(.subheadline).lineLimit(1)
        }
        .buttonStyle(.bordered)
        .buttonBorderShape(.capsule)
        .tint(Palette.error)
    }
}

/// Counts by itself, without updates from the app.
private struct Countdown: View {
    let date: Date?

    var body: some View {
        if let date, date > .now {
            Text(timerInterval: .now...date, countsDown: true)
                .monospacedDigit()
                .multilineTextAlignment(.trailing)
                .lineLimit(1)
                .frame(maxWidth: 64, alignment: .trailing)
        }
    }
}
