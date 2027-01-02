// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import sharedKit
import SwiftUI

/// Walking to a stop or to the destination, and waiting at a stop.
struct WalkGuidance: View {
    @Environment(AppContainer.self) private var container
    @Environment(\.horizontalSizeClass) private var width
    @Environment(\.verticalSizeClass) private var height
    @Environment(\.dynamicTypeSize) private var textSize
    let state: CompanionState
    let now: Int64

    private var isWaiting: Bool { state.currentLeg?.isTransit == true }

    /// The ride to catch: the one waited for, or the one after this walk.
    private var ride: Leg? {
        isWaiting ? state.currentLeg : state.nextLeg.flatMap { $0.isTransit ? $0 : nil }
    }

    var body: some View {
        Group {
            if width == .regular || height == .compact {
                HStack(spacing: 16) {
                    ScrollView { directions }.frame(maxWidth: 420)
                    map
                }
            } else if textSize.isAccessibilitySize {
                ScrollView {
                    VStack(spacing: 16) {
                        directions
                        map.frame(height: 260)
                    }
                }
            } else {
                VStack(spacing: 16) {
                    directions
                    map.frame(minHeight: 120)
                }
            }
        }
        .padding(.horizontal, 16)
        .padding(.top, 12)
        .safeAreaInset(edge: .bottom, spacing: 0) {
            CompanionControls(
                canGoBack: !isWaiting && state.stepIndex > 0,
                canGoOn: !isWaiting && (state.nextStep != nil || state.nextLeg != nil),
                canSkip: state.nextLeg != nil
            )
            .background(Palette.surface)
        }
    }

    private var directions: some View {
        VStack(alignment: .leading, spacing: 16) {
            CompanionProblems()
            if let ride, let line = ride.line { NextRideCard(leg: ride, line: line) }
            HStack(spacing: 16) {
                Icon(iconName, size: 64)
                VStack(alignment: .leading, spacing: 4) {
                    Text(instruction.shown)
                        .bimbaFont(.title3)
                        .accessibilityLabel(instruction.spoken)
                        .accessibilityIdentifier("instruction")
                    if let arrival {
                        Text(arrival).bimbaFont(.subheadline).foregroundStyle(Palette.onSurfaceVariant)
                    }
                }
                .frame(maxWidth: .infinity, alignment: .leading)
            }
        }
        .foregroundStyle(Palette.onSurface)
    }

    private var iconName: String {
        if isWaiting { return "il_wait_at_stop" }
        return state.currentStep?.iconName ?? state.currentLeg?.iconName ?? "il_companion"
    }

    private var instruction: (shown: String, spoken: String) {
        let texts = container.texts
        if isWaiting, let leg = state.currentLeg {
            let seconds = max(0, (leg.start.epochMilliseconds - now) / 1000)
            func text(_ time: String) -> String {
                Strings.text("step_wait", "", "", "", leg.line?.name ?? "", leg.headsign ?? "", time)
            }
            return (
                text(texts.duration(seconds: seconds, isRelative: false)),
                text(texts.spokenDuration(seconds: seconds, isRelative: false))
            )
        }
        if let text = state.currentStep?.instruction(nextStep: state.nextStep) {
            return (texts.text(text), texts.spoken(text))
        }
        let title = CompanionPresenter.shared.present(state: state, nowMilliseconds: now)?.title
        return (title.map(texts.text) ?? "", title.map(texts.spoken) ?? "")
    }

    /// When the journey ends, during its last walk.
    private var arrival: String? {
        guard state.nextLeg == nil, state.currentStep != nil, let leg = state.currentLeg else { return nil }
        return Strings.text("arrive_at_your_destination_at", container.texts.clock(leg.end))
    }

    private var map: some View {
        let companion = container.companion
        let vehicle = isWaiting
            ? companion.trip.flatMap { $0.vehiclePositionAt(nowMilliseconds: now) } : nil
        let line = ride?.line
        return JourneyMap(
            journey: state.journey,
            origin: state.journey.legs[0].origin.place.position,
            destination: state.journey.legs[state.journey.legs.count - 1].destination.place.position,
            user: state.snappedPosition ?? companion.position,
            vehicle: vehicle.flatMap { position in line.map { JourneyMap.Vehicle(position: position, line: $0) } },
            focus: focus(vehicle: vehicle, user: state.snappedPosition ?? companion.position)
        )
        .clipShape(RoundedRectangle(cornerRadius: 16))
        .accessibilityHidden(true)
    }

    /// While waiting, the vehicle and the stop; otherwise the present step with the user.
    private func focus(vehicle: GeoPoint?, user: GeoPoint?) -> JourneyMap.Focus? {
        guard let leg = state.currentLeg else { return nil }
        if isWaiting {
            return JourneyMap.Focus(
                key: "wait \(state.legIndex) \(vehicle != nil)",
                points: [leg.origin.place.position, vehicle].compactMap { $0 }
            )
        }
        let step = state.currentStep?.shape ?? []
        return JourneyMap.Focus(
            key: "walk \(state.legIndex) \(state.stepIndex) \(user != nil)",
            points: (step.isEmpty ? leg.shape : step) + [user].compactMap { $0 }
        )
    }
}

/// The ride to catch, in the colours of its line.
private struct NextRideCard: View {
    @Environment(AppContainer.self) private var container
    let leg: Leg
    let line: LineInfo

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            ChipFlow(spacing: 8) {
                Text(Strings.text("next_leg")).bimbaFont(.subheadline)
                if let platform = leg.origin.platform {
                    Text(Strings.text("platform", platform)).bimbaFont(.subheadline)
                }
            }
            ChipFlow(spacing: 12) {
                Text(leg.origin.place.name).bimbaFont(.title3)
                RideTime(time: leg.start, scheduled: leg.scheduledStart)
            }
            ChipFlow(spacing: 8) {
                Icon(line.type.iconName, label: line.type.spokenName)
                Text(line.name).bimbaFont(.headline)
                Text(Strings.text("line_headsign", leg.headsign ?? ""))
                    .bimbaFont(.body)
                    .accessibilityLabel(Strings.text("line_headsign_content_description", leg.headsign ?? ""))
            }
            if leg.isCancelled {
                HStack(spacing: 6) {
                    Icon("warning", size: 18)
                    Text(Strings.text("service_cancelled")).bimbaFont(.subheadline)
                }
            }
        }
        .foregroundStyle(Color(line.textColour))
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(Color(line.colour), in: shape)
        .overlay(shape.strokeBorder(Palette.outlineVariant))
        .accessibilityElement(children: .combine)
        .accessibilityIdentifier("nextRide")
    }

    private var shape: RoundedRectangle {
        RoundedRectangle(cornerRadius: 16)
    }
}

/// Like `TimePiece`, but in the colour of the surrounding text, for backgrounds in a line's colour.
struct RideTime: View {
    @Environment(AppContainer.self) private var container
    let time: ZonedTime
    let scheduled: ZonedTime

    var body: some View {
        let new = container.texts.clock(time)
        let old = container.texts.clock(scheduled)
        HStack(alignment: .firstTextBaseline, spacing: 6) {
            if old != new { Text(old).bimbaFont(.subheadline).strikethrough() }
            Text(new).bimbaFont(.title3)
        }
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(old == new ? new : "\(new), \(Strings.text("scheduled_time", old))")
    }
}

extension WalkStep {
    /// The picture of the step. Android has pictures only for these; slight and sharp turns share one here.
    var iconName: String {
        switch direction {
        case .left, .slightlyLeft, .hardLeft: "il_left"
        case .right, .slightlyRight, .hardRight: "il_right"
        case .uturnLeft, .circleCounterclockwise: "il_u_left"
        case .uturnRight, .circleClockwise: "il_u_right"
        case .stairs: levelChange > 0 ? "il_stairs_up" : levelChange < 0 ? "il_stairs_down" : "il_stairs"
        case .elevator: levelChange > 0 ? "il_lift_up" : levelChange < 0 ? "il_lift_down" : "il_lift"
        default: "il_continue"
        }
    }
}
