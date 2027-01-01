// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

@testable import Bimba
import sharedKit
import XCTest

final class StringsTests: XCTestCase {
    private var resolver: TextResolver {
        TextResolver(units: Metric.shared, locale: Locale(identifier: "en_GB"))
    }

    func testArgumentsKeepTheirPositions() {
        XCTAssertEqual(Strings.text("vehicle_headsign", "16", "Franowo"), "16 » Franowo")
        XCTAssertEqual(Strings.text("step_stairs_up", "a", "b", "2"), "Take the stairs up 2 levels")
    }

    func testPluralUsesCountForFormAndArgumentForNumber() {
        XCTAssertEqual(Strings.plural("distance_in_m_cd", count: 1, "1"), "1 metre")
        XCTAssertEqual(Strings.plural("distance_in_m_cd", count: 5, "five"), "five metres")
    }

    func testSegmentsAreDividedByLanguage() {
        let segments = Strings.segments("approaching_stop", arguments: ["Śródka & <Rondo>"])
        XCTAssertEqual(segments, [
            .init(text: "Approaching stop", language: "en", isDecorated: false),
            .init(text: " ", language: nil, isDecorated: false),
            .init(text: "Śródka & <Rondo>.", language: "stop", isDecorated: false),
        ])
    }

    func testUnknownKeyIsShownAsItIs() {
        XCTAssertEqual(Strings.text("no_such_key"), "no_such_key")
    }

    func testEveryErrorHasTextAndPicture() {
        for kind in ErrorKind.entries {
            XCTAssertNotEqual(Strings.text(kind.messageKey), kind.messageKey)
            XCTAssertNotNil(UIImage(named: kind.iconName), kind.iconName)
        }
    }

    func testEveryLineTypeHasNameAndPicture() {
        for type in LineType.entries {
            XCTAssertFalse(type.spokenName.contains("_"), type.spokenName)
            XCTAssertNotNil(UIImage(named: type.iconName), type.iconName)
        }
    }

    func testAllShippedLanguagesAreInTheApp() {
        XCTAssertEqual(Set(Bundle.main.localizations).subtracting(["Base"]), [
            "ar", "de", "en", "en-GB", "en-US", "es", "et", "fr", "it", "pl", "ru", "ta", "tr",
        ])
    }

    /// Polish has more forms than English, and lacks a form for fractions on Android.
    func testPolishPlurals() throws {
        let path = try XCTUnwrap(Bundle.main.path(forResource: "pl", ofType: "lproj"))
        let format = try XCTUnwrap(Bundle(path: path)).localizedString(forKey: "distance_in_m_cd", value: nil, table: nil)
        let texts = [1, 2, 5, 22].map {
            String(format: format, locale: Locale(identifier: "pl"), arguments: [$0, String($0) as NSString])
        }
        XCTAssertEqual(texts, ["1 metr", "2 metry", "5 metrów", "22 metry"])
    }

    func testDistances() {
        XCTAssertEqual(resolver.distance(metres: 250.9), "250 m")
        XCTAssertEqual(resolver.distance(metres: 1250), "1.25 km")
        XCTAssertEqual(resolver.spokenDistance(metres: 1250), "1 kilometre and 250 metres")
    }

    func testDurations() {
        XCTAssertEqual(resolver.duration(seconds: 30, isRelative: true), "in <1 min")
        XCTAssertEqual(resolver.duration(seconds: 300, isRelative: true), "in 5 min")
        XCTAssertEqual(resolver.duration(seconds: -300, isRelative: true), "5 min ago")
        XCTAssertEqual(resolver.spokenDuration(seconds: 3660, isRelative: false), "1 hour and 1 minute")
    }

    func testDozenalUnits() {
        let units = Tgm(base: 12)
        let resolver = TextResolver(units: units, usesPlainDigits: true, locale: Locale(identifier: "en_GB"))
        XCTAssertEqual(resolver.spokenDuration(seconds: -600, isRelative: true), "two trinatims ago")
        XCTAssertEqual(resolver.duration(seconds: 3000, isRelative: false), "X ³Tm")
    }

    func testNestedArgumentsUseUnitsAndLanguages() {
        let text = LocalisedText(
            key: "step_left_onto",
            arguments: [TextArgument.Distance(metres: 50), TextArgument.Text(value: "Fredry")], quantity: nil
        )
        XCTAssertEqual(resolver.text(text), "In 50 m, turn left onto Fredry")
        XCTAssertEqual(resolver.segments(text).map(\.text), ["In 50 metres, turn left onto Fredry"])
    }

    func testClockUsesZoneOfThePlace() {
        let time = ZonedTime(epochMilliseconds: 1_767_265_200_000, timeZoneId: "Asia/Tokyo")
        XCTAssertEqual(resolver.clock(time), "20:00")
    }
}
