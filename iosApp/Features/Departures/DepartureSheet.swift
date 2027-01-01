// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import sharedKit
import SwiftUI

/// Everything known about one departure. It follows the board while it is open.
struct DepartureSheet: View {
    @Environment(AppContainer.self) private var container
    @Environment(\.dismiss) private var dismiss
    let departure: Departure
    /// Opens the stops of the line; nil when the line cannot be looked up.
    let showLine: (() -> Void)?

    var body: some View {
        let description = DepartureDescription(departure: departure, texts: container.texts)
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 20) {
                    SheetHeading(departure: departure, description: description)
                    TimelineView(.periodic(from: .now, by: 5)) { context in
                        SheetTimes(departure: departure, description: description, now: context.date)
                    }
                    SheetFacts(departure: departure)
                    if let showLine {
                        Button(action: showLine) {
                            Label(Strings.text("line_stops"), systemImage: "point.3.connected.trianglepath.dotted")
                                .frame(maxWidth: .infinity, minHeight: 32)
                        }
                        .buttonStyle(.borderedProminent)
                        .foregroundStyle(Palette.onPrimary)
                        .accessibilityIdentifier("showLine")
                    }
                    if !description.alerts.isEmpty { AlertList(alerts: description.alerts) }
                }
                .padding(20)
                .frame(maxWidth: .infinity, alignment: .leading)
            }
            .background(Palette.surface)
            .navigationTitle(departure.call.place.name)
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .confirmationAction) {
                    Button(Strings.text("ok")) { dismiss() }
                        .accessibilityIdentifier("closeDetails")
                }
            }
        }
        .presentationDetents([.medium, .large])
        .presentationDragIndicator(.visible)
    }
}

private struct SheetHeading: View {
    let departure: Departure
    let description: DepartureDescription

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            LineChip(line: departure.line)
            if !description.headsign.isEmpty {
                Text(description.headsign)
                    .bimbaFont(.title2)
                    .foregroundStyle(Palette.onSurface)
            }
            if !departure.agencyName.isEmpty {
                Text(departure.agencyName)
                    .bimbaFont(.footnote)
                    .foregroundStyle(Palette.onSurfaceVariant)
            }
        }
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(
            [description.spokenLine, departure.agencyName].filter { !$0.isEmpty }.joined(separator: ", ")
        )
        .accessibilityAddTraits(.isHeader)
    }
}

/// Arrival and departure, with seconds when they are measured.
private struct SheetTimes: View {
    let departure: Departure
    let description: DepartureDescription
    let now: Date

    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            if departure.isCancelled {
                Text(Strings.text("service_cancelled"))
                    .bimbaFont(.headline)
                    .foregroundStyle(Palette.error)
            }
            ForEach(description.moments) { moment in
                VStack(alignment: .leading, spacing: 2) {
                    if let label = moment.label {
                        Text(label).bimbaFont(.footnote).foregroundStyle(Palette.onSurfaceVariant)
                    }
                    Text(time(of: moment))
                        .bimbaFont(.title)
                        .strikethrough(departure.isCancelled)
                        .foregroundStyle(Palette.onSurface)
                    if let schedule = schedule(of: moment) {
                        Text(schedule).bimbaFont(.subheadline).foregroundStyle(Palette.onSurfaceVariant)
                    }
                    if !departure.isCancelled {
                        Text(description.remaining(until: moment.time, now: now))
                            .bimbaFont(.subheadline)
                            .foregroundStyle(Palette.onSurface)
                    }
                }
                .accessibilityElement(children: .combine)
            }
            if description.isInOtherZone() {
                Text(Strings.text("local_time"))
                    .bimbaFont(.footnote)
                    .foregroundStyle(Palette.onSurfaceVariant)
                    .accessibilityIdentifier("localTime")
            }
        }
    }

    private func time(of moment: DepartureDescription.Moment) -> String {
        let texts = description.texts
        let clock = departure.call.isRealtime ? texts.exactClock(moment.time) : texts.clock(moment.time)
        return Strings.text("at_time_string", clock)
    }

    private func schedule(of moment: DepartureDescription.Moment) -> String? {
        guard let scheduled = moment.scheduled, abs(scheduled.secondsUntil(other: moment.time)) >= 60
        else { return nil }
        return Strings.text("scheduled_time", description.texts.clock(scheduled))
    }
}

/// Platform, source of the times, boarding and accessibility.
private struct SheetFacts: View {
    let departure: Departure

    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            if let platform = departure.call.platform {
                FactRow(iconName: "stop", text: Strings.text("platform", platform), details: platformChange)
            }
            FactRow(
                iconName: departure.call.isRealtime ? "radar" : "calendar",
                text: Strings.text(
                    departure.call.isRealtime ? "realtime_content_description" : "schedule_content_description"
                )
            )
            if let boarding = departure.call.boarding.textKey {
                FactRow(iconName: "transfer", text: Strings.text(boarding))
            }
            if departure.isWheelchairAccessible {
                FactRow(iconName: "wheelchair", text: Strings.text("wheelchair_content_description"))
            }
            if departure.areBikesAllowed {
                FactRow(iconName: "bike", text: Strings.text("bicycles_allowed_content_description"))
            }
        }
    }

    private var platformChange: String? {
        guard departure.call.isPlatformChanged, let scheduled = departure.call.scheduledPlatform else { return nil }
        return Strings.text("scheduled_time", scheduled)
    }
}

private struct FactRow: View {
    let iconName: String
    let text: String
    var details: String?

    var body: some View {
        HStack(spacing: 12) {
            Icon(iconName).foregroundStyle(Palette.primary)
            VStack(alignment: .leading, spacing: 2) {
                Text(text).bimbaFont(.body).foregroundStyle(Palette.onSurface)
                if let details {
                    Text(details).bimbaFont(.footnote).foregroundStyle(Palette.onSurfaceVariant)
                }
            }
        }
        .accessibilityElement(children: .combine)
    }
}

/// Notices of the operator, in the operator's language.
private struct AlertList: View {
    let alerts: [ServiceAlert]

    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack(spacing: 12) {
                Icon("warning")
                Text(Strings.text("alerts")).bimbaFont(.headline)
            }
            .accessibilityElement(children: .combine)
            .accessibilityAddTraits(.isHeader)
            ForEach(Array(alerts.enumerated()), id: \.offset) { _, alert in
                VStack(alignment: .leading, spacing: 6) {
                    Text(alert.header.isEmpty ? Strings.text("alert_header") : alert.header)
                        .bimbaFont(.subheadline)
                    Text(alert.details.isEmpty ? Strings.text("no_description") : alert.details)
                        .bimbaFont(.body)
                        .textSelection(.enabled)
                    if let url = alert.url.flatMap(URL.init(string:)), ["http", "https"].contains(url.scheme) {
                        Link(Strings.text("more_info"), destination: url)
                            .bimbaFont(.body)
                            .underline()
                    }
                }
            }
        }
        .foregroundStyle(Palette.onErrorContainer)
        .tint(Palette.onErrorContainer)
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(Palette.errorContainer, in: RoundedRectangle(cornerRadius: 16))
        .accessibilityElement(children: .contain)
        .accessibilityIdentifier("alerts")
    }
}
