// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import XCTest

/// Opens every screen and keeps a picture of it. Runs on an iPhone and on an iPad.
final class ScreenshotTests: BimbaUITestCase {
    private func capture(_ screen: String, title: String, dark: Bool = false) {
        let app = launch(screen, dark: dark)
        XCTAssertTrue(app.navigationBars[title].waitForExistence(timeout: 20), "\(screen) did not open")
        screenshot(dark ? "\(screen)-dark" : screen)
    }

    func testTabs() {
        capture("search", title: "Search")
        capture("favourites", title: "Favourites")
        capture("journey", title: "Journey")
        capture("journey", title: "Journey", dark: true)
    }

    func testMap() {
        for dark in [false, true] {
            let app = launch("map", dark: dark)
            XCTAssertTrue(app.otherElements["map"].waitForExistence(timeout: 20))
            let isLoaded = expectation(for: NSPredicate { [server] _, _ in
                server!.requests.contains { $0.path.hasPrefix("/tiles/") }
                    && server!.requests.contains { $0.path == (dark ? "/styles/dark" : "/styles/bright") }
            }, evaluatedWith: nil)
            wait(for: [isLoaded], timeout: 30)
            sleep(3)
            screenshot(dark ? "map-dark" : "map")
        }
    }

    func testFeaturePlaceholders() {
        capture("searchResults", title: "Results for ‘Most Teatralny’")
        capture("stopsNearby", title: "Stops nearby")
        capture("departures", title: "Most Teatralny")
        capture("lineGraph", title: "16")
        capture("journeys", title: "Journey")
        capture("companion", title: "Companion")
    }

    func testJourneys() {
        for dark in [false, true] {
            let suffix = dark ? "-dark" : ""
            server.replies["/api/v6/plan"] = nil
            var app = launch("plannedJourney", dark: dark)
            XCTAssertTrue(app.buttons["bestJourney"].waitForExistence(timeout: 30))
            screenshot("journey-planned" + suffix)
            server.replies["/api/v6/plan"] = .fixture("plan-disrupted.json")
            app = launch("journeys", dark: dark)
            XCTAssertTrue(app.buttons["startCompanion"].waitForExistence(timeout: 30))
            sleep(3)
            screenshot("journeys-disrupted" + suffix)
        }
    }

    func testCompanion() {
        for dark in [false, true] {
            let suffix = dark ? "-dark" : ""
            let app = startCompanion(
                SimulatedJourney(start: .now, departure: 600), dark: dark, at: SimulatedJourney.walkToStop[1]
            )
            sleep(3)
            screenshot("companion-walking" + suffix)
            app.buttons["fn_next_leg"].tap()
            XCTAssertTrue(element("nextRide", in: app).waitForExistence(timeout: 10))
            waitUntil("waiting for the tram") { app.staticTexts["instruction"].label.contains("Wait for 99") }
            sleep(3)
            screenshot("companion-waiting" + suffix)
            app.buttons["stopJourney"].tap()
            startCompanion(SimulatedJourney(start: .now, departure: -20, interval: 600), dark: dark)
            XCTAssertTrue(app.staticTexts["currentStop"].waitForExistence(timeout: 10))
            app.buttons["stops"].tap()
            sleep(1)
            screenshot("companion-riding" + suffix)
            app.buttons["stopJourney"].tap()
        }
    }

    func testSettingsAndAbout() {
        capture("settings", title: "Settings")
        capture("settings", title: "Settings", dark: true)
        capture("about", title: "About")
        capture("about", title: "About", dark: true)
    }

    func testLargeTextAndTranslation() {
        var app = launch("settings", textSize: "UICTContentSizeCategoryAccessibilityL")
        XCTAssertTrue(app.navigationBars["Settings"].waitForExistence(timeout: 20))
        screenshot("settings-large-text")
        app = launch("search", textSize: "UICTContentSizeCategoryAccessibilityL")
        XCTAssertTrue(app.navigationBars["Search"].waitForExistence(timeout: 20))
        screenshot("search-large-text")
        app = launch("settings", language: "pl")
        XCTAssertTrue(app.navigationBars["Ustawienia"].waitForExistence(timeout: 20))
        screenshot("settings-polish")
        app = launch("search", language: "ar")
        XCTAssertTrue(app.navigationBars.firstMatch.waitForExistence(timeout: 20))
        screenshot("search-arabic")
    }

    /// The languages with the longest labels in the rail.
    func testLabelsOfTheSideRail() throws {
        try XCTSkipUnless(UIDevice.current.userInterfaceIdiom == .pad, "An iPhone has no rail")
        for language in ["de", "et", "ta"] {
            let app = launch("journey", language: language, textSize: "UICTContentSizeCategoryAccessibilityL")
            XCTAssertTrue(app.buttons["rail.settings"].waitForExistence(timeout: 20))
            screenshot("rail-\(language)")
        }
    }
}
