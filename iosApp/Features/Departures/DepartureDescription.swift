// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import Foundation
import sharedKit

/// The texts of a departure, for its row, its sheet and the card of a favourite.
struct DepartureDescription {
    /// A time to show: when the vehicle arrives or when it leaves.
    struct Moment: Identifiable {
        /// Nil when the vehicle arrives and leaves in the same minute.
        let label: String?
        let time: ZonedTime
        let scheduled: ZonedTime?

        var id: String { label ?? "" }
    }

    let departure: Departure
    let texts: TextResolver

    var moments: [Moment] {
        let call = departure.call
        if let arrival = call.arrival, let leaving = call.departure {
            guard abs(arrival.secondsUntil(other: leaving)) >= 60 else {
                return [Moment(label: nil, time: leaving, scheduled: call.scheduledDeparture)]
            }
            return [
                Moment(label: Strings.text("arrival"), time: arrival, scheduled: call.scheduledArrival),
                Moment(label: Strings.text("departure"), time: leaving, scheduled: call.scheduledDeparture),
            ]
        }
        if let arrival = call.arrival {
            return [Moment(label: Strings.text("arrival"), time: arrival, scheduled: call.scheduledArrival)]
        }
        return [Moment(label: nil, time: departure.time, scheduled: departure.scheduledTime)]
    }

    /// "» Franowo", or empty.
    var headsign: String {
        departure.headsign.isEmpty ? "" : Strings.text("line_headsign", departure.headsign)
    }

    /// "in 5 min", "2 min ago".
    func remaining(until time: ZonedTime, now: Date) -> String {
        texts.duration(seconds: Self.seconds(until: time, now: now), isRelative: true)
    }

    /// Everything that the row shows, for VoiceOver.
    func spoken(now: Date, isRelative: Bool) -> String {
        var parts = [spokenLine]
        if departure.isCancelled { parts.append(Strings.text("service_cancelled")) }
        for moment in moments {
            let clock = Strings.text("at_time_string", texts.clock(moment.time))
            let remaining = isRelative && !departure.isCancelled
                ? texts.spokenDuration(seconds: Self.seconds(until: moment.time, now: now), isRelative: true) : nil
            parts += [moment.label, remaining, clock, spokenSchedule(moment)].compactMap { $0 }
        }
        if let platform = departure.call.platform {
            parts.append(Strings.text("platform", platform))
            if departure.call.isPlatformChanged { parts.append(Strings.text("platform_changed")) }
        }
        parts.append(Strings.text(
            departure.call.isRealtime ? "realtime_content_description" : "schedule_content_description"
        ))
        if !departure.call.alerts.isEmpty { parts.append(Strings.text("alerts")) }
        return parts.joined(separator: ", ")
    }

    /// "tram 16 towards Franowo".
    var spokenLine: String {
        let line = "\(departure.line.type.spokenName) \(departure.line.name)"
        return departure.headsign.isEmpty
            ? line : Strings.text("vehicle_headsign_content_description", line, departure.headsign)
    }

    /// Alerts without repetitions.
    var alerts: [ServiceAlert] {
        var unique: [ServiceAlert] = []
        for alert in departure.call.alerts where !unique.contains(alert) { unique.append(alert) }
        return unique
    }

    /// Whether clocks at the stop differ from those of the device at that time.
    func isInOtherZone(than zone: TimeZone = .current) -> Bool {
        let date = Date(timeIntervalSince1970: departure.time.epochSeconds)
        let local = TimeZone(identifier: departure.time.timeZoneId) ?? .gmt
        return local.secondsFromGMT(for: date) != zone.secondsFromGMT(for: date)
    }

    private func spokenSchedule(_ moment: Moment) -> String? {
        guard let scheduled = moment.scheduled.map({ texts.clock($0) }), scheduled != texts.clock(moment.time)
        else { return nil }
        return Strings.text("scheduled_time", scheduled)
    }

    private static func seconds(until time: ZonedTime, now: Date) -> Int64 {
        Int64((time.epochSeconds - now.timeIntervalSince1970).rounded(.down))
    }
}

extension TextResolver {
    /// The clock time with seconds, for times that are measured and not only planned.
    func exactClock(_ time: ZonedTime) -> String {
        let formatter = DateFormatter()
        formatter.locale = locale
        formatter.timeZone = TimeZone(identifier: time.timeZoneId) ?? .gmt
        formatter.dateStyle = .none
        formatter.timeStyle = .medium
        return formatter.string(from: Date(timeIntervalSince1970: time.epochSeconds))
    }
}
