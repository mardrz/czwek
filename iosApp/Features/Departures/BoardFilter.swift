// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import Foundation
import sharedKit

/// A day in the calendar, without a time zone.
struct CalendarDay: Hashable {
    var year: Int
    var month: Int
    var day: Int

    init(year: Int, month: Int, day: Int) {
        self.year = year
        self.month = month
        self.day = day
    }

    /// The day that a date picker shows for `date`. Pickers work in the zone of the device.
    init(_ date: Date, in zone: TimeZone = .current) {
        let parts = Self.calendar(zone).dateComponents([.year, .month, .day], from: date)
        year = parts.year ?? 1970
        month = parts.month ?? 1
        day = parts.day ?? 1
    }

    /// Noon of this day, for a date picker.
    func date(in zone: TimeZone = .current) -> Date {
        let parts = DateComponents(year: year, month: month, day: day, hour: 12)
        return Self.calendar(zone).date(from: parts) ?? .now
    }

    var next: CalendarDay {
        CalendarDay(date(in: .gmt).addingTimeInterval(86400), in: .gmt)
    }

    /// The moment when clocks in the zone called `timeZoneId` show `time` on this day.
    func at(_ time: ClockTime, timeZoneId: String) -> ZonedTime? {
        ZonedTime.companion.fromLocal(
            year: Int32(year), month: Int32(month), dayOfMonth: Int32(day), hour: Int32(time.hour),
            minute: Int32(time.minute), timeZoneId: timeZoneId
        )
    }

    private static func calendar(_ zone: TimeZone) -> Calendar {
        var calendar = Calendar(identifier: .gregorian)
        calendar.timeZone = zone
        return calendar
    }
}

/// What a clock shows, without a day.
struct ClockTime: Hashable, Comparable {
    var hour: Int
    var minute: Int

    static let midnight = ClockTime(hour: 0, minute: 0)

    init(hour: Int, minute: Int) {
        self.hour = hour
        self.minute = minute
    }

    /// The time that a picker shows for `date`. Pickers work in the zone of the device.
    init(_ date: Date) {
        let parts = Calendar.current.dateComponents([.hour, .minute], from: date)
        self.init(hour: parts.hour ?? 0, minute: parts.minute ?? 0)
    }

    /// Any moment at which the device shows this time, for a date picker.
    var date: Date {
        Calendar.current.date(bySettingHour: hour, minute: minute, second: 0, of: .now) ?? .now
    }

    static func < (left: ClockTime, right: ClockTime) -> Bool {
        (left.hour, left.minute) < (right.hour, right.minute)
    }
}

/// What the user chose to see on a departure board.
struct BoardFilter: Equatable {
    /// Short names of lines, empty for all.
    var lineNames: Set<String> = []
    /// Values of `Departure.platformKey`, empty for all.
    var platforms: Set<String> = []
    /// Nil for the next departures from now on.
    var period: BoardPeriod?

    var isEmpty: Bool {
        period == nil && !hasLinesOrPlatforms
    }

    /// Whether there is anything that can be saved with a favourite.
    var hasLinesOrPlatforms: Bool {
        !lineNames.isEmpty || !platforms.isEmpty
    }

    /// The part that the shared module understands.
    var shared: DepartureFilter {
        DepartureFilter(lineNames: lineNames.sorted(), platforms: platforms.sorted())
    }

    func matches(_ departure: Departure, timeZoneId: String) -> Bool {
        shared.matches(departure: departure)
            && (period?.contains(departure.time, timeZoneId: timeZoneId) ?? true)
    }
}

/// A day with an optional range of hours, in the time of the stop.
struct BoardPeriod: Equatable {
    var day: CalendarDay
    /// Nil from the beginning of the day.
    var start: ClockTime?
    /// Nil without a limit, which also shows the following day. Earlier than `start` means the next day.
    var end: ClockTime?

    func startTime(timeZoneId: String) -> ZonedTime? {
        day.at(start ?? .midnight, timeZoneId: timeZoneId)
    }

    /// The last moment to show, including the whole last minute.
    func endTime(timeZoneId: String) -> ZonedTime? {
        guard let end else { return nil }
        let lastDay = end < start ?? .midnight ? day.next : day
        return lastDay.at(end, timeZoneId: timeZoneId).map {
            ZonedTime(epochMilliseconds: $0.epochMilliseconds + 59999, timeZoneId: timeZoneId)
        }
    }

    func contains(_ time: ZonedTime, timeZoneId: String) -> Bool {
        if let first = startTime(timeZoneId: timeZoneId), time.epochMilliseconds < first.epochMilliseconds {
            return false
        }
        return !isOver(at: time, timeZoneId: timeZoneId)
    }

    func isOver(at time: ZonedTime, timeZoneId: String) -> Bool {
        endTime(timeZoneId: timeZoneId).map { time.epochMilliseconds > $0.epochMilliseconds } ?? false
    }
}
