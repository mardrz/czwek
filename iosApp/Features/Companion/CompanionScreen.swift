// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import sharedKit
import SwiftUI

/// Guidance through the journey in progress.
struct CompanionScreen: View {
    @Environment(AppContainer.self) private var container
    @Environment(Router.self) private var router

    var body: some View {
        Group {
            if let state = container.companion.state {
                TimelineView(.periodic(from: .now, by: 1)) { context in
                    guidance(state, now: context.date.milliseconds)
                }
            } else {
                MessageView(
                    iconName: "no_companion",
                    text: container.companion.hasArrived
                        ? Strings.text("companion_arrived") : Strings.text("companion_not_running"),
                    buttonTitle: Strings.text("ok")
                ) { router.goBack() }
            }
        }
        .screen(title: Strings.text("companion"))
        .toolbarBackground(Palette.surface, for: .navigationBar)
        .toolbarBackground(.visible, for: .navigationBar)
        .toolbar {
            ToolbarItem(placement: .principal) {
                Text(Strings.text("companion"))
                    .bimbaFont(.headline)
                    .lineLimit(1)
                    .foregroundStyle(Palette.onSurface)
                    .accessibilityAddTraits(.isHeader)
            }
            if container.companion.state != nil {
                ToolbarItem(placement: .topBarTrailing) {
                    Button(Strings.text("stop_journey"), role: .destructive) {
                        container.companion.stop()
                        router.goBack()
                    }
                    .tint(Palette.error)
                    .accessibilityIdentifier("stopJourney")
                }
            }
        }
    }

    @ViewBuilder
    private func guidance(_ state: CompanionState, now: Int64) -> some View {
        if state.phaseAt(nowMilliseconds: now) == .riding, let leg = state.currentLeg, let line = leg.line {
            RideGuidance(state: state, leg: leg, line: line)
        } else {
            WalkGuidance(state: state, now: now)
        }
    }
}

/// What is wrong while the journey goes on.
struct CompanionProblems: View {
    @Environment(AppContainer.self) private var container
    @Environment(\.openURL) private var openURL

    var body: some View {
        if container.location.isRefused {
            VStack(alignment: .leading, spacing: 8) {
                JourneyWarning(text: Strings.text("no_location_message_journey"))
                Button(Strings.text("title_settings")) {
                    if let url = URL(string: UIApplication.openSettingsURLString) { openURL(url) }
                }
                .buttonStyle(.borderedProminent)
                .foregroundStyle(Palette.onPrimary)
            }
        }
        if let error = container.companion.refreshError {
            JourneyWarning(text: "\(Strings.text(error.messageKey))\n\(Strings.text("times_may_be_outdated"))")
        }
    }
}

/// Previous, next and skip, as on Android.
struct CompanionControls: View {
    @Environment(AppContainer.self) private var container
    let canGoBack: Bool
    let canGoOn: Bool
    let canSkip: Bool
    var colour = Palette.onSurface

    var body: some View {
        HStack(spacing: 12) {
            button("fn_previous", label: Strings.text("previous_step"), isEnabled: canGoBack) {
                container.companion.previous()
            }
            button("fn_next", label: Strings.text("next_step"), isEnabled: canGoOn) {
                container.companion.next()
            }
            if canSkip {
                button("fn_next_leg", label: Strings.text("skip_to_next_leg"), isEnabled: true) {
                    container.companion.skipLeg()
                }
            }
        }
        .dynamicTypeSize(...DynamicTypeSize.xxxLarge)
        .padding(.vertical, 12)
        .frame(maxWidth: .infinity)
    }

    private func button(
        _ iconName: String, label: String, isEnabled: Bool, action: @escaping () -> Void
    ) -> some View {
        Button(action: action) {
            Icon(iconName, label: label)
                .frame(width: 72, height: 52)
                .overlay(Capsule().strokeBorder(colour, lineWidth: 1.5))
                .contentShape(Capsule())
        }
        .buttonStyle(.plain)
        .foregroundStyle(colour)
        .opacity(isEnabled ? 1 : 0.38)
        .disabled(!isEnabled)
        .accessibilityIdentifier(iconName)
    }
}

/// A shortcut to the running companion above the floating bar. Empty while it is not running.
struct CompanionBanner: View {
    @Environment(AppContainer.self) private var container
    @Environment(Router.self) private var router

    var body: some View {
        if let state = container.companion.state, let leg = state.currentLeg {
            TimelineView(.periodic(from: .now, by: 15)) { context in
                let content = CompanionPresenter.shared.present(
                    state: state, nowMilliseconds: context.date.milliseconds
                )
                Button { router.open(.companion) } label: {
                    HStack(spacing: 12) {
                        if let line = leg.line { LineChip(line: line) } else { Icon(leg.iconName) }
                        Text(content.map { container.texts.text($0.title) } ?? Strings.text("companion"))
                            .bimbaFont(.subheadline)
                            .lineLimit(2)
                            .multilineTextAlignment(.leading)
                        Spacer(minLength: 0)
                    }
                    .padding(.horizontal, 16)
                    .padding(.vertical, 8)
                    .frame(maxWidth: 480, minHeight: 48)
                    .foregroundStyle(Palette.onTertiaryContainer)
                    .background(
                        Palette.tertiaryContainer.shadow(.drop(color: .black.opacity(0.25), radius: 4, y: 2)),
                        in: RoundedRectangle(cornerRadius: 16)
                    )
                }
                .buttonStyle(.plain)
                .dynamicTypeSize(...DynamicTypeSize.xxxLarge)
                .padding(.horizontal, 16)
                .accessibilityElement(children: .combine)
                .accessibilityIdentifier("companionBanner")
            }
        }
    }
}
