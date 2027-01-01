// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import sharedKit
import SwiftUI

/// The ride in progress on a background in the colour of its line: the present stop, those that
/// follow, and where to get off.
struct RideGuidance: View {
    @Environment(AppContainer.self) private var container
    let state: CompanionState
    let leg: Leg
    let line: LineInfo
    @State private var isExpanded = false

    private var stopIndex: Int { Int(state.stepIndex) }
    private var textColour: Color { Color(line.textColour) }

    /// The stops between the present and the last one.
    private var stopsBetween: [StopCall] {
        Array(leg.intermediateStops.dropFirst(stopIndex))
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 24) {
                CompanionProblems()
                RideHeader(leg: leg, line: line)
                section(title: Strings.text("current_stop")) {
                    Text(state.currentStop?.place.name ?? "")
                        .bimbaFont(.largeTitle)
                        .accessibilityIdentifier("currentStop")
                }
                if let next = stopsBetween.first { following(next) }
                VStack(alignment: .leading, spacing: 4) {
                    Text(Strings.text("alight_at_destination_at", container.texts.clock(leg.end)))
                        .bimbaFont(.body)
                    if container.texts.clock(leg.scheduledEnd) != container.texts.clock(leg.end) {
                        Text(container.texts.clock(leg.scheduledEnd))
                            .bimbaFont(.subheadline)
                            .strikethrough()
                            .accessibilityLabel(
                                Strings.text("scheduled_time", container.texts.clock(leg.scheduledEnd))
                            )
                    }
                    Text(leg.destination.place.name).bimbaFont(.title)
                    if let platform = leg.destination.platform {
                        Text(Strings.text("platform", platform)).bimbaFont(.subheadline)
                    }
                }
                .accessibilityElement(children: .combine)
                .accessibilityIdentifier("finalStop")
            }
            .padding(16)
            .frame(maxWidth: 640, alignment: .leading)
            .frame(maxWidth: .infinity)
        }
        .foregroundStyle(textColour)
        .safeAreaInset(edge: .bottom, spacing: 0) {
            CompanionControls(
                canGoBack: stopIndex > 0,
                canGoOn: state.stepIndex < leg.lastStopIndex || state.nextLeg != nil,
                canSkip: state.nextLeg != nil, colour: textColour
            )
            .background(Color(line.colour))
        }
        .background(Color(line.colour), ignoresSafeAreaEdges: [.horizontal, .bottom])
    }

    private func section(title: String, @ViewBuilder content: () -> some View) -> some View {
        VStack(alignment: .leading, spacing: 4) {
            Text(title).bimbaFont(.body)
            content()
        }
    }

    /// The only stop in between with its time, or the number of stops with a list to open.
    @ViewBuilder
    private func following(_ next: StopCall) -> some View {
        if stopsBetween.count == 1 {
            section(title: (next.arrival ?? next.departure).map {
                Strings.text("then_at", container.texts.clock($0))
            } ?? Strings.text("then")) {
                Text(next.place.name).bimbaFont(.title2)
            }
        } else {
            section(title: Strings.text("then")) {
                Button { withAnimation { isExpanded.toggle() } } label: {
                    HStack(spacing: 8) {
                        Text(Strings.plural("number_stops", count: stopsBetween.count, String(stopsBetween.count)))
                            .bimbaFont(.title2)
                        Icon("dropdown").rotationEffect(.degrees(isExpanded ? 180 : 0))
                    }
                    .contentShape(Rectangle())
                }
                .buttonStyle(.plain)
                .accessibilityHint(Strings.text("expand_intermediate_stops"))
                .accessibilityIdentifier("stops")
                if isExpanded {
                    ForEach(Array(stopsBetween.enumerated()), id: \.offset) { _, call in
                        HStack(alignment: .firstTextBaseline, spacing: 12) {
                            IntermediateTimes(call: call)
                            Text(call.place.name).bimbaFont(.body).strikethrough(call.isCancelled)
                        }
                        .padding(.vertical, 2)
                    }
                }
            }
        }
    }
}

private struct RideHeader: View {
    let leg: Leg
    let line: LineInfo

    var body: some View {
        HStack(alignment: .top, spacing: 12) {
            ChipFlow(spacing: 8) {
                Icon(line.type.iconName, size: 28, label: line.type.spokenName)
                Text(line.name).bimbaFont(.title2)
                Text(Strings.text("line_headsign", leg.headsign ?? ""))
                    .bimbaFont(.title3)
                    .accessibilityLabel(Strings.text("line_headsign_content_description", leg.headsign ?? ""))
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            if leg.isRealtime {
                Icon("radar", label: Strings.text("realtime_content_description"))
            }
            SharingButton()
        }
    }
}

/// Shows whether the vehicle's position is being shared. Sharing starts only after consent.
private struct SharingButton: View {
    @Environment(AppContainer.self) private var container
    @State private var isAskingForConsent = false
    @State private var isChoosing = false

    private var isSharing: Bool { container.companion.isSharingPosition }

    private var status: String {
        isSharing ? Strings.text("position_is_shared") : Strings.text("position_is_not_shared")
    }

    var body: some View {
        Button {
            container.companion.trace("sharing")
            if container.settings.isSharingPosition { isChoosing = true } else { isAskingForConsent = true }
        } label: {
            Icon(isSharing ? "il_position_send" : "il_position_send_off", size: 36)
                .padding(4)
                .background(Palette.surface, in: RoundedRectangle(cornerRadius: 10))
        }
        .accessibilityLabel(Strings.text("crowdsource_vehicle_position"))
        .accessibilityValue(status)
        .accessibilityIdentifier("sharePosition")
        .confirmationDialog(status, isPresented: $isChoosing, titleVisibility: .visible) {
            Button(Strings.text("stop_sharing_position"), role: .destructive) {
                container.settings.stopSharingPosition()
            }
            Button(Strings.text("cancel"), role: .cancel) {}
        }
        .sheet(isPresented: $isAskingForConsent) { SharingConsent() }
    }
}
