// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import sharedKit
import SwiftUI

/// One leg of an opened journey: a ride with its stops, or a walk.
struct LegView: View {
    let leg: Leg
    let anchor: ZonedTime

    var body: some View {
        if leg.isTransit { RideLeg(leg: leg, anchor: anchor) } else { WalkLeg(leg: leg, anchor: anchor) }
    }
}

/// A row with a time, a piece of the line that connects the stops, and a description.
private struct LegRow<Time: View, Content: View>: View {
    @Environment(\.dynamicTypeSize) private var textSize
    @ScaledMetric(relativeTo: .body) private var timeWidth = 64
    let rail: LegRail
    @ViewBuilder let time: Time
    @ViewBuilder let content: Content

    var body: some View {
        HStack(alignment: .top, spacing: 8) {
            if !textSize.isAccessibilitySize {
                time
                    .minimumScaleFactor(0.7)
                    .frame(width: timeWidth, alignment: .trailing)
                    .padding(.vertical, 4)
            }
            rail
            VStack(alignment: .leading, spacing: 4) {
                if textSize.isAccessibilitySize { time }
                content
            }
            .padding(.vertical, 4)
            .frame(maxWidth: .infinity, alignment: .leading)
        }
        .fixedSize(horizontal: false, vertical: true)
    }
}

/// A piece of the vertical line in the colour of the vehicle's line.
struct LegRail: View {
    enum Piece {
        case start, middle, stop, end, walk
    }

    let piece: Piece
    var colour = Color.clear
    private let dot: CGFloat = 16
    private let dotCentre: CGFloat = 15

    var body: some View {
        Canvas { context, size in
            let middle = size.width / 2
            if piece == .walk {
                var path = Path()
                path.move(to: CGPoint(x: middle, y: 4))
                path.addLine(to: CGPoint(x: middle, y: size.height - 2))
                context.stroke(
                    path, with: .color(Palette.outline),
                    style: StrokeStyle(lineWidth: 5, lineCap: .round, dash: [0.1, 9])
                )
                return
            }
            let top = piece == .start ? dotCentre : 0
            let bottom = piece == .end ? dotCentre : size.height
            func bar(_ width: CGFloat) -> Path {
                Path(CGRect(x: middle - width / 2, y: top, width: width, height: max(0, bottom - top)))
            }
            func circle(_ diameter: CGFloat) -> Path {
                Path(ellipseIn: CGRect(
                    x: middle - diameter / 2, y: dotCentre - diameter / 2, width: diameter, height: diameter
                ))
            }
            context.fill(bar(8), with: .color(Palette.outline))
            if piece == .start || piece == .end { context.fill(circle(dot), with: .color(Palette.outline)) }
            context.fill(bar(6), with: .color(colour))
            if piece == .start || piece == .end {
                context.fill(circle(dot - 2), with: .color(colour))
                context.fill(circle(6), with: .color(Palette.surface))
            }
            if piece == .stop {
                context.fill(circle(8), with: .color(Palette.outline))
                context.fill(circle(6), with: .color(Palette.surface))
            }
        }
        .frame(width: 16)
        .frame(maxHeight: .infinity)
        .accessibilityHidden(true)
    }
}

private struct RideLeg: View {
    let leg: Leg
    let anchor: ZonedTime
    @State private var isExpanded = false

    private var colour: Color { leg.line.map { Color($0.colour) } ?? Palette.outline }

    var body: some View {
        VStack(spacing: 0) {
            LegRow(rail: LegRail(piece: .start, colour: colour)) {
                TimePiece(time: leg.start, scheduled: leg.scheduledStart, anchor: anchor)
            } content: {
                StopName(call: leg.origin)
            }
            LegRow(rail: LegRail(piece: .middle, colour: colour)) { Color.clear.frame(height: 0) } content: {
                RideDetails(leg: leg, isExpanded: $isExpanded)
            }
            if isExpanded {
                ForEach(Array(leg.intermediateStops.enumerated()), id: \.offset) { _, call in
                    LegRow(rail: LegRail(piece: .stop, colour: colour)) {
                        IntermediateTimes(call: call)
                    } content: {
                        StopName(call: call, isIntermediate: true)
                    }
                }
            }
            LegRow(rail: LegRail(piece: .end, colour: colour)) {
                TimePiece(time: leg.end, scheduled: leg.scheduledEnd, anchor: anchor)
            } content: {
                StopName(call: leg.destination)
            }
        }
        .accessibilityElement(children: .contain)
        .accessibilityIdentifier("ride")
    }
}

/// The name of a stop with its platform. A changed platform has the scheduled one crossed out beside it.
struct StopName: View {
    let call: StopCall
    var isIntermediate = false

    var body: some View {
        ChipFlow(spacing: 6) {
            Text(call.place.name)
                .bimbaFont(isIntermediate ? .subheadline : .body)
                .strikethrough(call.isCancelled)
                .opacity(call.boarding == .notPossible ? 0.62 : 1)
                .accessibilityLabel(
                    call.isCancelled
                        ? "\(call.place.name), \(Strings.text("service_cancelled"))" : call.place.name
                )
            if let platform = call.platform, !isIntermediate || call.isPlatformChanged {
                if call.isPlatformChanged, let old = call.scheduledPlatform {
                    Text(old)
                        .bimbaFont(.callout)
                        .strikethrough()
                        .foregroundStyle(Palette.onSurfaceVariant)
                        .accessibilityHidden(true)
                }
                PlatformBadge(platform: platform, isChanged: call.isPlatformChanged)
            }
        }
    }
}

/// Arrival, and departure when the vehicle waits.
struct IntermediateTimes: View {
    @Environment(AppContainer.self) private var container
    let call: StopCall

    var body: some View {
        VStack(alignment: .trailing, spacing: 0) {
            ForEach(times, id: \.self) { Text($0) }
        }
        .bimbaFont(.subheadline)
        .lineLimit(1)
        .accessibilityElement(children: .combine)
    }

    private var times: [String] {
        var texts: [String] = []
        for time in [call.arrival, call.departure].compactMap({ $0 }) {
            let text = container.texts.clock(time)
            if texts.last != text { texts.append(text) }
        }
        return texts
    }
}

private struct RideDetails: View {
    let leg: Leg
    @Binding var isExpanded: Bool
    @State private var showsAlerts = false

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            ChipFlow(spacing: 8) {
                if let line = leg.line { LineChip(line: line).opacity(leg.isCancelled ? 0.5 : 1) }
                if let headsign = leg.headsign, !headsign.isEmpty {
                    Text(Strings.text("line_headsign", headsign))
                        .bimbaFont(.subheadline)
                        .strikethrough(leg.isCancelled)
                        .padding(.vertical, 4)
                        .accessibilityLabel(Strings.text("line_headsign_content_description", headsign))
                }
                if leg.isRealtime {
                    Icon("radar", size: 20, label: Strings.text("realtime_content_description"))
                        .padding(.vertical, 4)
                }
            }
            if leg.isCancelled { CancelledNote() }
            if leg.isAdditionalService {
                HStack(spacing: 6) {
                    Icon("il_additional_service", size: 24)
                    Text(Strings.text("additional_service")).bimbaFont(.subheadline)
                }
                .accessibilityElement(children: .combine)
            }
            if !alerts.isEmpty {
                Button { showsAlerts = true } label: {
                    HStack(spacing: 6) {
                        Icon("warning", size: 18)
                        Text(Strings.text("alerts")).bimbaFont(.subheadline)
                    }
                }
                .buttonStyle(.bordered)
                .accessibilityLabel(Strings.text("show_alerts_for_this_leg"))
                .accessibilityIdentifier("alerts")
            }
            stops
        }
        .sheet(isPresented: $showsAlerts) { LegAlerts(alerts: alerts) }
    }

    /// Alerts about the trip and about the stops where the user gets on and off.
    private var alerts: [ServiceAlert] {
        (leg.alerts + leg.origin.alerts + leg.destination.alerts).reduce(into: []) { unique, alert in
            if !unique.contains(alert) { unique.append(alert) }
        }
    }

    /// Counts the stops until and including the last one, like on Android.
    private var stops: some View {
        let count = leg.intermediateStops.count + 1
        let text = Strings.plural("number_stops", count: count, String(count))
        return Group {
            if count == 1 {
                Text(text).bimbaFont(.subheadline)
            } else {
                Button { withAnimation { isExpanded.toggle() } } label: {
                    HStack(spacing: 4) {
                        Text(text).bimbaFont(.subheadline)
                        Icon("dropdown", size: 20).rotationEffect(.degrees(isExpanded ? 180 : 0))
                    }
                    .frame(minHeight: 32)
                    .contentShape(Rectangle())
                }
                .buttonStyle(.plain)
                .accessibilityHint(Strings.text("expand_intermediate_stops"))
                .accessibilityIdentifier("stops")
            }
        }
        .foregroundStyle(Palette.onSurfaceVariant)
    }
}

/// A walk, or another way of travelling on one's own.
private struct WalkLeg: View {
    @Environment(AppContainer.self) private var container
    let leg: Leg
    let anchor: ZonedTime

    var body: some View {
        VStack(spacing: 0) {
            if leg.origin.place.stopId == nil {
                LegRow(rail: LegRail(piece: .walk)) {
                    TimePiece(time: leg.start, scheduled: leg.scheduledStart, anchor: anchor)
                } content: {
                    Text(container.texts.name(of: leg.origin.place)).bimbaFont(.body)
                }
            }
            LegRow(rail: LegRail(piece: .walk)) { Color.clear.frame(height: 0) } content: {
                HStack(spacing: 8) {
                    Icon(leg.iconName, label: leg.spokenKind)
                    Text(details)
                        .bimbaFont(.subheadline)
                        .accessibilityLabel(spokenDetails)
                }
                .foregroundStyle(Palette.onSurfaceVariant)
            }
            if leg.destination.place.stopId == nil {
                LegRow(rail: LegRail(piece: .walk)) {
                    TimePiece(time: leg.end, scheduled: leg.scheduledEnd, anchor: anchor)
                } content: {
                    Text(container.texts.name(of: leg.destination.place)).bimbaFont(.body)
                }
            }
        }
    }

    private var details: String {
        let texts = container.texts
        return [
            leg.distanceMetres.map { texts.distance(metres: $0.doubleValue) },
            texts.duration(seconds: leg.durationSeconds, isRelative: false),
        ].compactMap { $0 }.joined(separator: " · ")
    }

    private var spokenDetails: String {
        let texts = container.texts
        return [
            leg.distanceMetres.map { texts.spokenDistance(metres: $0.doubleValue) },
            texts.spokenDuration(seconds: leg.durationSeconds, isRelative: false),
        ].compactMap { $0 }.joined(separator: ", ")
    }
}

private struct LegAlerts: View {
    @Environment(\.dismiss) private var dismiss
    let alerts: [ServiceAlert]

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 24) {
                    ForEach(Array(alerts.enumerated()), id: \.offset) { _, alert in
                        VStack(alignment: .leading, spacing: 8) {
                            if !alert.header.isEmpty { Text(alert.header).bimbaFont(.headline) }
                            Text(alert.details.isEmpty ? Strings.text("no_description") : alert.details)
                                .bimbaFont(.body)
                            if let address = alert.url, let url = SettingsStore.validAddress(address).flatMap({ URL(string: $0) }) {
                                Link(url.host() ?? address, destination: url).bimbaFont(.body)
                            }
                        }
                        .frame(maxWidth: .infinity, alignment: .leading)
                    }
                }
                .foregroundStyle(Palette.onSurface)
                .padding(16)
            }
            .screen(title: Strings.text("alerts"))
            .toolbar {
                ToolbarItem(placement: .confirmationAction) {
                    Button(Strings.text("ok")) { dismiss() }
                }
            }
        }
        .presentationDetents([.medium, .large])
    }
}
