// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import XCTest

/// The Map tab, on an iPhone. The stop closest to the user has the code MT73.
final class MapTests: BimbaUITestCase {
    private static let stopsPath = "/api/v6/map/stops"

    /// Opens the map centred on the user.
    private func openMap(dark: Bool = false, arguments: [String] = []) -> XCUIApplication {
        let app = launch("map", dark: dark, arguments: arguments)
        XCTAssertTrue(app.buttons["showLocation"].waitForExistence(timeout: 20))
        waitForRequest(Self.stopsPath)
        app.buttons["showLocation"].tap()
        sleep(3)
        return app
    }

    func testStop() {
        let app = openMap()
        screenshot("map-stops")
        tapStop(in: app)
        XCTAssertEqual(app.staticTexts["placeName"].label, "Most Teatralny")
        XCTAssertEqual(app.staticTexts["placeDetails"].label, "MT73")
        sleep(2)
        screenshot("map-stop")

        XCTAssertFalse(app.buttons["favourite"].isSelected)
        app.buttons["favourite"].tap()
        wait(for: [expectation(for: NSPredicate(format: "selected == true"), evaluatedWith: app.buttons["favourite"])], timeout: 5)

        app.buttons["showDepartures"].tap()
        XCTAssertTrue(app.navigationBars["Most Teatralny"].waitForExistence(timeout: 10))
        app.navigationBars["Most Teatralny"].buttons.firstMatch.tap()
        XCTAssertTrue(app.staticTexts["placeName"].waitForExistence(timeout: 10), "the sheet did not return")

        app.buttons["use_as_destination"].tap()
        XCTAssertTrue(app.buttons["use_as_destination"].waitForNonExistence(timeout: 5))
        XCTAssertEqual(app.buttons["tab.journey"].value as? String, "new place")

        app.buttons["tab.search"].tap()
        let favourite = app.buttons["start.pl-Poznań_6"]
        XCTAssertTrue(favourite.waitForExistence(timeout: 5))
        screenshot("search-favourites")
        favourite.tap()
        XCTAssertTrue(app.navigationBars["Most Teatralny"].waitForExistence(timeout: 10))
    }

    /// Poznań has no numbers of platforms, unlike railway stations.
    func testPlatform() {
        server.replies[Self.stopsPath] = .json("""
        [{"name":"Dworzec","stopId":"test_1","lat":52.41034,"lon":16.91435,"track":"4a",
        "description":"Towards the centre","modes":["REGIONAL_RAIL"]}]
        """)
        let app = openMap()
        tapStop(in: app)
        XCTAssertEqual(app.staticTexts["placeName"].label, "Dworzec")
        XCTAssertEqual(app.staticTexts["placeDetails"].label, "Towards the centre")
        sleep(2)
        screenshot("map-platform")
    }

    func testEmptyMapGivesAPlusCode() {
        let app = openMap()
        tap(app, x: -110, y: 120)
        let name = app.staticTexts["placeName"]
        XCTAssertTrue(name.waitForExistence(timeout: 10))
        XCTAssertNotNil(name.label.range(of: #"^9F4RCW[0-9A-Z]{2}\+[0-9A-Z]{2}$"#, options: .regularExpression), name.label)
        XCTAssertTrue(app.staticTexts["placeDetails"].waitForExistence(timeout: 5))
        XCTAssertTrue(app.staticTexts["placeDetails"].label.contains("Poznań"))
        XCTAssertFalse(app.buttons["showDepartures"].exists)
        XCTAssertFalse(app.buttons["favourite"].exists)
        sleep(2)
        screenshot("map-point")
        app.buttons["go"].tap()
        XCTAssertTrue(app.navigationBars["Journey"].waitForExistence(timeout: 10))
    }

    func testClosingTheSheet() {
        let app = openMap()
        tapStop(in: app)
        app.buttons["closePlace"].tap()
        XCTAssertTrue(app.staticTexts["placeName"].waitForNonExistence(timeout: 5))
        XCTAssertTrue(app.buttons["tab.map"].isHittable)
    }

    func testOpeningInMapsApp() {
        let app = openMap()
        tapStop(in: app)
        app.buttons["openInMaps"].tap()
        let maps = XCUIApplication(bundleIdentifier: "com.apple.Maps")
        XCTAssertTrue(maps.wait(for: .runningForeground, timeout: 30))
        maps.terminate()
    }

    func testSearch() {
        let app = launch("map")
        let field = app.textFields["searchField"]
        XCTAssertTrue(field.waitForExistence(timeout: 20))
        field.tap()
        field.typeText("Most")
        let suggestion = app.buttons["place.pl-Poznań_5"]
        XCTAssertTrue(suggestion.waitForExistence(timeout: 10))
        screenshot("map-search")
        suggestion.tap()
        XCTAssertTrue(app.staticTexts["placeName"].waitForExistence(timeout: 10))
        XCTAssertEqual(app.staticTexts["placeName"].label, "Most Teatralny")
        sleep(2)
        screenshot("map-found")
    }

    func testFailureAndRetry() {
        server.replies[Self.stopsPath] = .status(503)
        let app = launch("map")
        let notice = app.staticTexts["mapNotice"]
        XCTAssertTrue(notice.waitForExistence(timeout: 20))
        wait(for: [expectation(for: NSPredicate(format: "label BEGINSWITH 'There was an error'"), evaluatedWith: notice)], timeout: 15)
        screenshot("map-error")
        server.replies = [:]
        app.buttons["mapNoticeAction"].tap()
        XCTAssertTrue(notice.waitForNonExistence(timeout: 15))
    }

    func testMissingStyleAndRetry() {
        server.replies["/styles/bright"] = .status(500)
        let app = launch("map")
        XCTAssertTrue(app.buttons["mapNoticeAction"].waitForExistence(timeout: 30))
        server.replies = [:]
        app.buttons["mapNoticeAction"].tap()
        XCTAssertTrue(app.buttons["mapNoticeAction"].waitForNonExistence(timeout: 30))
        waitForRequest("/tiles/")
    }

    func testZoomedOut() {
        let app = openMap()
        for _ in 0..<10 where !app.staticTexts["Zoom in to see stops"].exists {
            app.otherElements["map"].twoFingerTap()
            sleep(1)
        }
        XCTAssertTrue(app.staticTexts["Zoom in to see stops"].waitForExistence(timeout: 5))
        screenshot("map-zoomed-out")
    }

    func testMapCanBeDarkOnALightDevice() {
        _ = openMap(arguments: ["-map_mode_dark_light", "dark"])
        waitForRequest("/styles/dark")
        XCTAssertFalse(server.requests.contains { $0.path == "/styles/bright" })
        screenshot("map-always-dark")
    }

    func testRefusedLocation() {
        XCUIApplication().resetAuthorizationStatus(for: .location)
        let app = launch("map", location: nil)
        XCTAssertTrue(app.buttons["showLocation"].waitForExistence(timeout: 20))
        app.buttons["showLocation"].tap()
        refuseLocation()
        XCTAssertTrue(app.staticTexts["Location access not given"].waitForExistence(timeout: 10))
        screenshot("map-location-refused")
        app.buttons["Close"].tap()
        XCTAssertTrue(app.staticTexts["Location access not given"].waitForNonExistence(timeout: 5))
    }

    private func tapStop(in app: XCUIApplication) {
        tap(app, x: 5, y: -20)
        XCTAssertTrue(app.staticTexts["placeName"].waitForExistence(timeout: 10), "no stop was touched")
    }

    /// Touches the map at a distance from the middle of its uncovered part, where the user is.
    private func tap(_ app: XCUIApplication, x: CGFloat, y: CGFloat) {
        let top = app.textFields["searchField"].frame.midY + 34
        let bottom = app.buttons["tab.map"].frame.minY - 8
        app.coordinate(withNormalizedOffset: .zero)
            .withOffset(CGVector(dx: app.frame.midX + x, dy: (top + bottom) / 2 + y)).tap()
    }
}

extension BimbaUITestCase {
    /// Waits until the app has asked for something whose path starts with `path`.
    func waitForRequest(_ path: String, timeout: TimeInterval = 30) {
        let isSent = expectation(for: NSPredicate { [server] _, _ in
            server!.requests.contains { $0.path.hasPrefix(path) }
        }, evaluatedWith: nil)
        wait(for: [isSent], timeout: timeout)
    }

    /// Answers the system's question for the location.
    func refuseLocation() {
        let alert = XCUIApplication(bundleIdentifier: "com.apple.springboard").alerts.firstMatch
        XCTAssertTrue(alert.waitForExistence(timeout: 15))
        alert.buttons.matching(NSPredicate(format: "label BEGINSWITH 'Don'")).firstMatch.tap()
    }
}
