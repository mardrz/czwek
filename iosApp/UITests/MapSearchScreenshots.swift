// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import XCTest

/// Pictures of the map and the search on both devices, in both appearances.
extension ScreenshotTests {
    func testMapWithStops() {
        for dark in [false, true] {
            let app = launch("map", dark: dark)
            XCTAssertTrue(app.buttons["showLocation"].waitForExistence(timeout: 20))
            waitForRequest("/api/v6/map/stops")
            app.buttons["showLocation"].tap()
            sleep(4)
            screenshot(dark ? "map-around-dark" : "map-around")
            let field = app.textFields["searchField"]
            field.tap()
            field.typeText("Most")
            XCTAssertTrue(app.buttons["place.pl-Poznań_5"].waitForExistence(timeout: 10))
            screenshot(dark ? "map-suggestions-dark" : "map-suggestions")
            app.buttons["place.pl-Poznań_5"].tap()
            XCTAssertTrue(app.staticTexts["placeName"].waitForExistence(timeout: 10))
            sleep(3)
            screenshot(dark ? "map-place-dark" : "map-place")
        }
    }

    func testSearchLists() {
        for dark in [false, true] {
            let suffix = dark ? "-dark" : ""
            var app = launch("searchResults", dark: dark)
            XCTAssertTrue(app.buttons["place.pl-Poznań_5"].waitForExistence(timeout: 20))
            screenshot("results" + suffix)
            app = launch("stopsNearby", dark: dark, arguments: ["-BimbaHeading", "30"])
            XCTAssertTrue(app.buttons["place.pl-Poznań_6"].waitForExistence(timeout: 20))
            screenshot("nearby" + suffix)
        }
    }

    func testMapAndSearchWithLargeText() {
        let size = "UICTContentSizeCategoryAccessibilityL"
        var app = launch("stopsNearby", textSize: size, arguments: ["-BimbaHeading", "30"])
        XCTAssertTrue(app.buttons["place.pl-Poznań_6"].waitForExistence(timeout: 20))
        screenshot("nearby-large-text")
        app = launch("map", textSize: size)
        let field = app.textFields["searchField"]
        XCTAssertTrue(field.waitForExistence(timeout: 20))
        field.tap()
        field.typeText("Most")
        XCTAssertTrue(app.buttons["place.pl-Poznań_5"].waitForExistence(timeout: 10))
        app.buttons["place.pl-Poznań_5"].tap()
        XCTAssertTrue(app.staticTexts["placeName"].waitForExistence(timeout: 10))
        sleep(3)
        screenshot("map-place-large-text")
    }
}
