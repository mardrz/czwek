// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import Foundation
import sharedKit

/// Turns texts from the shared module into the user's language and units.
///
/// Get one from `AppContainer.texts`. This is the only place that interprets `LocalisedText`.
struct TextResolver {
    let units: UnitSystem
    /// Writes dozenal numbers with X and E, where the app's own font is not available.
    var usesPlainDigits = false
    var locale = Locale.current

    /// The text to show.
    func text(_ text: LocalisedText) -> String {
        resolve(text, isSpoken: false)
    }

    /// The text for VoiceOver, with units in full words.
    func spoken(_ text: LocalisedText) -> String {
        resolve(text, isSpoken: true)
    }

    /// The text for speech, divided by the language in which to read each part.
    func segments(_ text: LocalisedText) -> [Strings.Segment] {
        if let quantity = text.quantity {
            let content = Strings.plural(
                text.key, count: quantity.intValue, arguments: text.arguments.map { argument($0, isSpoken: true) }
            )
            return [Strings.Segment(text: content, language: nil, isDecorated: false)]
        }
        return Strings.segments(text.key, arguments: text.arguments.map { argument($0, isSpoken: true) })
    }

    func distance(metres: Double) -> String {
        text(units.distance(metres: metres, usesPlainDigits: usesPlainDigits))
    }

    func spokenDistance(metres: Double) -> String {
        spoken(units.spokenDistance(metres: metres))
    }

    /// A time span, or with `isRelative` the time until an event, which is negative in the past.
    func duration(seconds: Int64, isRelative: Bool) -> String {
        text(units.duration(seconds: seconds, isRelative: isRelative, usesPlainDigits: usesPlainDigits))
    }

    func spokenDuration(seconds: Int64, isRelative: Bool) -> String {
        spoken(units.spokenDuration(seconds: seconds, isRelative: isRelative))
    }

    /// The clock time in the time's own zone, such as that of the stop.
    func clock(_ time: ZonedTime) -> String {
        let formatter = DateFormatter()
        formatter.locale = locale
        formatter.timeZone = TimeZone(identifier: time.timeZoneId) ?? .gmt
        formatter.dateStyle = .none
        formatter.timeStyle = .short
        return formatter.string(from: Date(timeIntervalSince1970: time.epochSeconds))
    }

    /// The name of a place, where the user's position is called "here".
    func name(of place: Place) -> String {
        place.kind == .currentLocation ? Strings.text("here") : place.name
    }

    private func resolve(_ text: LocalisedText, isSpoken: Bool) -> String {
        let arguments = text.arguments.map { argument($0, isSpoken: isSpoken) }
        if let quantity = text.quantity {
            return Strings.plural(text.key, count: quantity.intValue, arguments: arguments)
        }
        return Strings.text(text.key, arguments: arguments)
    }

    private func argument(_ argument: TextArgument, isSpoken: Bool) -> String {
        switch argument {
        case let text as TextArgument.Text:
            text.value
        case let number as TextArgument.Number:
            format(number.value, style: .decimal, maximumFractionDigits: Int(number.maximumFractionDigits))
        case let ordinal as TextArgument.Ordinal:
            format(Double(ordinal.value), style: .ordinal, maximumFractionDigits: 0)
        case let number as TextArgument.SpokenDozenal:
            Dozenal.shared.spell(value: number.value, digits: Self.digits, multipliers: Self.multipliers)
        case let time as TextArgument.Time:
            clock(time.value)
        case let distance as TextArgument.Distance:
            isSpoken ? spokenDistance(metres: distance.metres) : self.distance(metres: distance.metres)
        case let duration as TextArgument.Duration:
            isSpoken
                ? spokenDuration(seconds: duration.seconds, isRelative: duration.isRelative)
                : self.duration(seconds: duration.seconds, isRelative: duration.isRelative)
        case let nested as TextArgument.Nested:
            resolve(nested.text, isSpoken: isSpoken)
        default:
            ""
        }
    }

    /// Ordinals appear only in sentences that exist in English alone, hence their language.
    private func format(_ value: Double, style: NumberFormatter.Style, maximumFractionDigits: Int) -> String {
        let formatter = NumberFormatter()
        formatter.locale = style == .ordinal ? Locale(identifier: "en") : locale
        formatter.numberStyle = style
        formatter.maximumFractionDigits = maximumFractionDigits
        formatter.roundingMode = .down
        return formatter.string(from: NSNumber(value: value)) ?? String(value)
    }

    private static var digits: [String] {
        ["zero", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten", "elv"]
            .map { Strings.text($0) }
    }

    private static var multipliers: [String] {
        [""] + ["zen", "duna", "trin", "quedra", "quen", "hes", "sev", "ak", "neen", "dex", "lef"]
            .map { Strings.text($0) }
    }
}
