// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import ActivityKit
import SwiftUI
import WidgetKit

@main
struct BimbaWidgets: WidgetBundle {
    var body: some Widget {
        CompanionLiveActivity()
    }
}

/// The companion on the Lock Screen and in the Dynamic Island. Plain layout for work package 5 to replace.
struct CompanionLiveActivity: Widget {
    var body: some WidgetConfiguration {
        ActivityConfiguration(for: CompanionAttributes.self) { context in
            CompanionSummary(state: context.state)
                .padding()
                .activityBackgroundTint(Palette.surface)
        } dynamicIsland: { context in
            DynamicIsland {
                DynamicIslandExpandedRegion(.bottom) { CompanionSummary(state: context.state) }
            } compactLeading: {
                Icon(context.state.iconName, size: 20)
            } compactTrailing: {
                Countdown(date: context.state.countdownTo)
            } minimal: {
                Icon(context.state.iconName, size: 20)
            }
        }
    }
}

private struct CompanionSummary: View {
    let state: CompanionAttributes.ContentState

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            HStack {
                Icon(state.iconName)
                Text(state.title).bimbaFont(.headline)
                Spacer()
                Countdown(date: state.countdownTo)
            }
            Text(state.text).bimbaFont(.subheadline)
            ProgressView(value: min(max(state.progress, 0), 1))
        }
    }
}

private struct Countdown: View {
    let date: Date?

    var body: some View {
        if let date, date > .now {
            Text(timerInterval: .now...date, countsDown: true)
                .monospacedDigit()
                .frame(maxWidth: 64)
        }
    }
}
