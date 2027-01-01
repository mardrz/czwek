// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import XCTest

/// Pictures of departures, favourites and the line graph, on an iPhone and on an iPad.
extension ScreenshotTests {
    private static let largeText = "UICTContentSizeCategoryAccessibilityL"

    private func waitForDepartures(_ app: XCUIApplication) {
        XCTAssertTrue(departures(in: app).firstMatch.waitForExistence(timeout: 20))
    }

    func testDepartureScreens() {
        for dark in [false, true] {
            let suffix = dark ? "-dark" : ""
            let app = launch("departures", dark: dark)
            waitForDepartures(app)
            screenshot("departures\(suffix)")
            departure("Platform: 2, changed", in: app).tap()
            XCTAssertTrue(app.buttons["closeDetails"].waitForExistence(timeout: 5))
            sleep(1)
            screenshot("departure-details\(suffix)")
            app.buttons["closeDetails"].tap()
            XCTAssertTrue(app.buttons["closeDetails"].waitForNonExistence(timeout: 5))
            app.buttons["filter"].tap()
            XCTAssertTrue(app.buttons["line.16"].waitForExistence(timeout: 5))
            app.buttons["line.16"].tap()
            screenshot("departures-filter\(suffix)")
            app.swipeUp()
            sleep(1)
            screenshot("departures-filter-platforms\(suffix)")
        }
    }

    func testFavouriteScreens() {
        let favourites = Self.favourites(
            ("pl-Poznań_5", "Most Teatralny", ["16"]), ("pl-Poznań_6", "Fredry", []),
            ("pl-Poznań_4", "Rondo Kaponiera", ["8", "11"])
        )
        for dark in [false, true] {
            let app = launch("favourites", dark: dark, favourites: favourites)
            waitFor(app.buttons["favourite.pl-Poznań_4"], "label CONTAINS 'tram '", timeout: 20)
            screenshot("favourites-cards\(dark ? "-dark" : "")")
        }
    }

    func testLineScreens() {
        for dark in [false, true] {
            let suffix = dark ? "-dark" : ""
            server.replies[Self.routes] = nil
            var app = launch("lineGraph", dark: dark)
            XCTAssertTrue(app.buttons["stop.pl-Poznań_5"].waitForExistence(timeout: 20))
            screenshot("line-graph\(suffix)")
            server.replies[Self.routes] = .fixture("routes-branching.json")
            app = launch("lineGraph", dark: dark)
            XCTAssertTrue(app.buttons["stop.pl-Poznań_5"].waitForExistence(timeout: 20))
            screenshot("line-graph-branches\(suffix)")
            app.buttons["direction.1"].tap()
            sleep(1)
            screenshot("line-graph-loop\(suffix)")
            app.buttons["graphMode"].tap()
            sleep(1)
            screenshot("line-graph-list\(suffix)")
        }
    }

    func testDepartureScreensWithLargeText() {
        var app = launch("departures", textSize: Self.largeText)
        waitForDepartures(app)
        screenshot("departures-large-text")
        departures(in: app).firstMatch.tap()
        XCTAssertTrue(app.buttons["closeDetails"].waitForExistence(timeout: 5))
        sleep(1)
        screenshot("departure-details-large-text")
        app = launch(
            "favourites", textSize: Self.largeText, favourites: Self.favourites(("pl-Poznań_5", "Most Teatralny", ["16"]))
        )
        waitFor(app.buttons["favourite.pl-Poznań_5"], "label CONTAINS 'tram '", timeout: 20)
        screenshot("favourites-large-text")
        app = launch("lineGraph", textSize: Self.largeText)
        XCTAssertTrue(app.buttons["stop.pl-Poznań_5"].waitForExistence(timeout: 20))
        screenshot("line-graph-large-text")
        app = launch("departures", language: "pl")
        waitForDepartures(app)
        screenshot("departures-polish")
    }
}
