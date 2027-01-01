// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import ActivityKit
import Foundation
import sharedKit

/// The Live Activity on the Lock Screen and in the Dynamic Island.
@MainActor
final class CompanionActivity: CompanionActivityShowing {
    private var activity: Activity<CompanionAttributes>?
    private var shown: CompanionAttributes.ContentState?
    /// Whether an activity found in the system may belong to the journey that is being resumed.
    private var canAdopt = true

    /// Does nothing when the user has turned Live Activities off. Starting one works only in the
    /// foreground; after a failure the next update tries again.
    func show(_ content: CompanionAttributes.ContentState) {
        guard content != shown else { return }
        let new = ActivityContent(state: content, staleDate: content.countdownTo)
        if activity == nil, canAdopt { activity = Activity<CompanionAttributes>.activities.first }
        canAdopt = false
        if let activity {
            Task { await activity.update(new) }
        } else {
            guard ActivityAuthorizationInfo().areActivitiesEnabled else { return }
            activity = try? Activity.request(attributes: CompanionAttributes(), content: new)
            guard activity != nil else { return }
        }
        shown = content
    }

    func end() -> Task<Void, Never> {
        let all = Activity<CompanionAttributes>.activities
        activity = nil
        shown = nil
        canAdopt = false
        return Task {
            for activity in all { await activity.end(nil, dismissalPolicy: .immediate) }
        }
    }
}

extension CompanionAttributes.ContentState {
    /// - Parameter texts: should use plain digits, as the system font has no dozenal ones
    @MainActor
    init?(state: CompanionState, now: Date, texts: TextResolver, usesSystemFont: Bool) {
        let presenter = CompanionPresenter.shared
        guard let content = presenter.present(state: state, nowMilliseconds: now.milliseconds),
              let leg = state.currentLeg
        else { return nil }
        let total = Double(content.segments.reduce(0) { $0 + $1.durationSeconds })
        self.init(
            title: texts.text(content.title), text: content.text.map(texts.text) ?? "",
            lineName: content.line?.shortName, iconName: leg.iconName,
            fill: content.line?.colour.hex, foreground: content.line?.textColour.hex,
            segments: content.segments.map {
                Segment(share: total > 0 ? Double($0.durationSeconds) / total : 0, colour: $0.line?.colour.hex)
            },
            progress: (content.progress * 100).rounded() / 100,
            countdownTo: content.countdownTo.map { Date(timeIntervalSince1970: $0.epochSeconds) },
            destination: state.journey.legs.last.map { texts.name(of: $0.destination.place) } ?? "",
            usesSystemFont: usesSystemFont
        )
    }
}

extension RgbColour {
    /// The colour as `0xRRGGBB`.
    var hex: UInt32 {
        UInt32(red) << 16 | UInt32(green) << 8 | UInt32(blue)
    }
}

extension Leg {
    /// The picture of the vehicle, or of walking, cycling and driving.
    var iconName: String {
        switch kind {
        case .walk: "walk_black"
        case .bicycle: "bike"
        case .car: "taxi_black"
        default: line?.type.iconName ?? "vehicle_black"
        }
    }

    /// The name of `iconName` for VoiceOver.
    var spokenKind: String {
        switch kind {
        case .walk: Strings.text("vehicle_walk")
        case .bicycle: Strings.text("vehicle_bicycle")
        case .car: Strings.text("vehicle_car")
        default: line?.type.spokenName ?? Strings.text("vehicle_vehicle")
        }
    }
}
