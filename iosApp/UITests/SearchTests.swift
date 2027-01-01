// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import XCTest

/// The Search tab, results, stops nearby and the place picker, on an iPhone.
final class SearchTests: BimbaUITestCase {
    private static let geocodePath = "/api/v1/geocode"
    private static let stopsPath = "/api/v6/map/stops"
    /// The bicycle parking among the recorded results for Most Teatralny.
    private static let pointOfInterest = "place.52.4105186,16.9127418"

    private func search(_ text: String, submit: Bool = false) -> XCUIApplication {
        let app = launch("search")
        type(text + (submit ? "\n" : ""), in: app)
        return app
    }

    private func type(_ text: String, in app: XCUIApplication) {
        let field = app.textFields["searchField"]
        XCTAssertTrue(field.waitForExistence(timeout: 20))
        field.tap()
        field.typeText(text)
    }

    func testSuggestionOpensDepartures() {
        let app = launch("search")
        XCTAssertTrue(app.staticTexts["Search for a stop, an address, coordinates or a plus code"].waitForExistence(timeout: 20))
        screenshot("search-start")
        type("Most", in: app)
        let stop = app.buttons["place.pl-Poznań_5"]
        XCTAssertTrue(stop.waitForExistence(timeout: 10))
        XCTAssertTrue(stop.label.hasPrefix("Most Teatralny, stop"), stop.label)
        XCTAssertEqual(server.requests.filter { $0.path == Self.geocodePath }.count, 1, "typing was not debounced")
        screenshot("search-suggestions")
        stop.tap()
        XCTAssertTrue(app.navigationBars["Most Teatralny"].waitForExistence(timeout: 10))
    }

    func testPlaceShowsStopsAroundIt() {
        let app = search("Most")
        let place = app.buttons[Self.pointOfInterest]
        XCTAssertTrue(place.waitForExistence(timeout: 10))
        place.tap()
        XCTAssertTrue(app.navigationBars["Stops near Most Teatralny"].waitForExistence(timeout: 10))
        XCTAssertTrue(app.buttons["place.pl-Poznań_6"].waitForExistence(timeout: 10))
        screenshot("stops-near")
        app.buttons["use_as_origin"].tap()
        XCTAssertTrue(app.navigationBars["Journey"].waitForExistence(timeout: 10))
    }

    func testResultsForAName() {
        let app = search("Most Teatralny", submit: true)
        XCTAssertTrue(app.navigationBars["Results for ‘Most Teatralny’"].waitForExistence(timeout: 10))
        XCTAssertTrue(app.buttons["place.pl-Poznań_5"].waitForExistence(timeout: 10))
        let label = app.buttons[Self.pointOfInterest].label
        XCTAssertTrue(label.contains("Point of interest, Jeżyce"), label)
        XCTAssertTrue(label.hasSuffix("yards"), label)
        screenshot("results-name")
    }

    func testResultsForCoordinatesAndPlusCodes() {
        for (number, text) in ["52.4103, 16.9143", "9F4RCW67+4P", "CW67+4P", "CW67+4P Poznań"].enumerated() {
            let app = search(text, submit: true)
            XCTAssertTrue(app.navigationBars["Stops near \(text)"].waitForExistence(timeout: 10), text)
            XCTAssertTrue(app.buttons["place.pl-Poznań_6"].waitForExistence(timeout: 10), text)
            screenshot("results-point-\(number)")
        }
    }

    func testNothingFound() {
        server.replies[Self.geocodePath] = .json("[]")
        let app = search("Nowhere")
        XCTAssertTrue(app.staticTexts["Not found"].waitForExistence(timeout: 10))
        screenshot("search-empty")
        app.buttons["clearSearch"].tap()
        XCTAssertTrue(app.staticTexts["Not found"].waitForNonExistence(timeout: 5))
        XCTAssertFalse(app.buttons["tab.map"].exists, "the bar covers the keyboard")
        app.buttons["clearSearch"].tap()
        XCTAssertTrue(app.buttons["tab.map"].waitForExistence(timeout: 5))
    }

    func testUnknownTownOfAPlusCode() {
        server.replies[Self.geocodePath] = .json("[]")
        let app = search("CW67+4P Nowhere")
        XCTAssertTrue(app.staticTexts["City not found"].waitForExistence(timeout: 10))
    }

    func testFailureAndRetry() {
        server.replies[Self.geocodePath] = .status(500)
        let app = search("Most")
        XCTAssertTrue(app.buttons["Try again"].waitForExistence(timeout: 10))
        screenshot("search-error")
        server.replies = [:]
        app.buttons["Try again"].tap()
        XCTAssertTrue(app.buttons["place.pl-Poznań_5"].waitForExistence(timeout: 10))
    }

    func testLoading() {
        server.replies[Self.geocodePath] = .silence
        let app = search("Most")
        XCTAssertTrue(app.staticTexts["loading…"].waitForExistence(timeout: 10) || app.otherElements["loading…"].exists)
        screenshot("search-loading")
    }

    func testStopsNearby() {
        let app = launch("stopsNearby", arguments: ["-BimbaHeading", "90"])
        let closest = app.buttons["place.pl-Poznań_6"]
        XCTAssertTrue(closest.waitForExistence(timeout: 20))
        XCTAssertTrue(closest.label.contains("yards"), closest.label)
        XCTAssertTrue(closest.label.contains("o’clock"), closest.label)
        XCTAssertEqual(app.buttons.matching(NSPredicate(format: "identifier BEGINSWITH 'place.'")).firstMatch.identifier, closest.identifier)
        screenshot("stops-nearby")
        closest.tap()
        XCTAssertTrue(app.navigationBars["Most Teatralny"].waitForExistence(timeout: 10))
    }

    func testNoStopsNearby() {
        server.replies[Self.stopsPath] = .json("[]")
        let app = launch("stopsNearby")
        XCTAssertTrue(app.staticTexts["No stops within 546 yd"].waitForExistence(timeout: 20))
        screenshot("stops-nearby-empty")
    }

    func testStopsNearbyFailureAndRetry() {
        server.replies[Self.stopsPath] = .status(503)
        let app = launch("stopsNearby")
        XCTAssertTrue(app.buttons["Try again"].waitForExistence(timeout: 20))
        server.replies = [:]
        app.buttons["Try again"].tap()
        XCTAssertTrue(app.buttons["place.pl-Poznań_6"].waitForExistence(timeout: 10))
    }

    func testStopsNearbyWithoutPermission() {
        XCUIApplication().resetAuthorizationStatus(for: .location)
        let app = launch("stopsNearby", location: nil)
        refuseLocation()
        XCTAssertTrue(app.buttons["Open settings"].waitForExistence(timeout: 10))
        screenshot("stops-nearby-refused")
    }

    func testPlacePicker() {
        var app = launch("placePicker")
        XCTAssertTrue(app.navigationBars["Origin"].waitForExistence(timeout: 20))
        XCTAssertTrue(app.buttons["start.here"].waitForExistence(timeout: 5))
        screenshot("picker")
        app.buttons["start.here"].tap()
        XCTAssertTrue(app.navigationBars["Origin"].waitForNonExistence(timeout: 10))
        XCTAssertEqual(app.buttons["tab.journey"].value as? String, "new place")

        app = launch("placePicker")
        let field = app.navigationBars["Origin"].waitForExistence(timeout: 20)
            ? app.textFields.matching(identifier: "searchField").allElementsBoundByIndex.last! : app.textFields.firstMatch
        field.tap()
        field.typeText("Most")
        let place = app.buttons[Self.pointOfInterest]
        XCTAssertTrue(place.waitForExistence(timeout: 10))
        screenshot("picker-suggestions")
        place.tap()
        XCTAssertTrue(app.navigationBars["Origin"].waitForNonExistence(timeout: 10))
        XCTAssertEqual(app.buttons["tab.journey"].value as? String, "new place")
    }

    func testPlacePickerWithoutPermission() {
        XCUIApplication().resetAuthorizationStatus(for: .location)
        let app = launch("placePicker", location: nil)
        XCTAssertTrue(app.buttons["start.here"].waitForExistence(timeout: 20))
        app.buttons["start.here"].tap()
        refuseLocation()
        XCTAssertTrue(app.alerts["Location access not given"].waitForExistence(timeout: 10))
        screenshot("picker-refused")
        app.alerts.buttons["OK"].tap()
        XCTAssertTrue(app.navigationBars["Origin"].exists)
    }
}
