// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import XCTest

/// Planning a journey and reading the list of journeys.
final class JourneyTests: BimbaUITestCase {
    private func plans() -> [MockServer.Request] {
        server.requests.filter { $0.path == "/api/v6/plan" }
    }

    func testFormWithOptions() {
        let app = launch("plannedJourney")
        XCTAssertTrue(app.buttons["bestJourney"].waitForExistence(timeout: 30))
        XCTAssertEqual(app.buttons["origin"].value as? String, "Most Teatralny")
        XCTAssertEqual(plans().last?.query["fromPlace"], "pl-Poznań_5")

        app.buttons["swap"].tap()
        XCTAssertEqual(app.buttons["destination"].value as? String, "Most Teatralny")
        waitUntil("the swapped journey is searched") { self.plans().last?.query["toPlace"] == "pl-Poznań_5" }

        app.buttons["wheelchair"].tap()
        app.buttons["bike"].tap()
        waitUntil("the options are sent") {
            let query = self.plans().last?.query
            return query?["pedestrianProfile"] == "WHEELCHAIR" && query?["requireBikeTransport"] == "true"
        }
        XCTAssertTrue(app.buttons["wheelchair"].isSelected)

        app.buttons["departArrive"].tap()
        app.buttons["Arrive by"].tap()
        waitUntil("the direction is sent") { self.plans().last?.query["arriveBy"] == "true" }

        app.buttons["time"].tap()
        XCTAssertTrue(app.buttons["confirmTime"].waitForExistence(timeout: 5))
        screenshot("journey-time")
        app.buttons["confirmTime"].tap()
        waitUntil("the time is sent") { self.plans().last?.query["time"] != nil }
        XCTAssertNotEqual(app.buttons["time"].label, "Now")
        app.buttons["date"].tap()
        app.buttons["now"].tap()
        waitUntil("the time is forgotten") { self.plans().last?.query["time"] == nil }

        app.buttons["clear.origin"].tap()
        XCTAssertTrue(app.staticTexts["Choose the origin and the destination to find journeys"].waitForExistence(timeout: 5))
    }

    func testStartsHereAndPicksAPlace() {
        let app = launch("journey")
        XCTAssertTrue(app.buttons["origin"].waitForExistence(timeout: 20))
        waitUntil("the origin is here") { app.buttons["origin"].value as? String == "here" }
        screenshot("journey-empty")
        app.buttons["destination"].tap()
        let place = app.buttons.matching(NSPredicate(format: "label CONTAINS 'Most Teatralny'")).firstMatch
        if !place.waitForExistence(timeout: 5) {
            let field = app.searchFields.firstMatch.exists ? app.searchFields.firstMatch : app.textFields.firstMatch
            field.tap()
            field.typeText("Most Teatralny")
        }
        XCTAssertTrue(place.waitForExistence(timeout: 20))
        place.tap()
        XCTAssertTrue(app.buttons["bestJourney"].waitForExistence(timeout: 20))
        XCTAssertEqual(plans().last?.query["fromPlace"], "52.4103,16.9143")
        app.buttons["bestJourney"].tap()
        XCTAssertTrue(app.buttons["startCompanion"].waitForExistence(timeout: 20))
    }

    func testFormErrors() {
        server.replies["/api/v6/plan"] = .status(503)
        let app = launch("plannedJourney")
        XCTAssertTrue(app.buttons["Try again"].waitForExistence(timeout: 30))
        screenshot("journey-error")
        server.replies["/api/v6/plan"] = nil
        app.buttons["Try again"].tap()
        XCTAssertTrue(app.buttons["bestJourney"].waitForExistence(timeout: 20))
    }

    func testListWithDisruptions() {
        server.replies["/api/v6/plan"] = .fixture("plan-disrupted.json")
        let app = launch("journeys")
        XCTAssertTrue(app.buttons["startCompanion"].waitForExistence(timeout: 30))
        XCTAssertTrue(app.staticTexts["Service cancelled"].exists, "the second journey is cancelled")
        XCTAssertTrue(app.staticTexts["additional service"].exists)
        XCTAssertFalse(app.staticTexts["Słowiańska"].exists)
        app.buttons["stops"].firstMatch.tap()
        XCTAssertTrue(app.staticTexts["Słowiańska"].waitForExistence(timeout: 5))
        screenshot("journeys-stops")
        app.swipeUp(velocity: .slow)
        screenshot("journeys-stops-below")
        app.swipeDown()
        app.buttons["alerts"].firstMatch.tap()
        XCTAssertTrue(app.staticTexts["Track works"].waitForExistence(timeout: 5))
        XCTAssertTrue(app.staticTexts["No description given"].exists)
        screenshot("journeys-alerts")
        app.buttons["OK"].tap()

        let cards = app.buttons.matching(identifier: "journeyCard")
        cards.element(boundBy: 0).tap()
        XCTAssertTrue(app.buttons["startCompanion"].waitForNonExistence(timeout: 5))
        screenshot("journeys-closed")
    }

    func testEarlierAndLater() {
        let app = launch("journeys")
        XCTAssertTrue(app.buttons["earlier"].waitForExistence(timeout: 30))
        app.buttons.matching(identifier: "journeyCard").element(boundBy: 0).tap()
        server.replies["/api/v6/plan"] = .fixture("plan-disrupted.json")
        app.buttons["earlier"].tap()
        waitUntil("the earlier page is asked for") {
            self.plans().last?.query["pageCursor"]?.hasPrefix("EARLIER") == true
        }
        let later = app.buttons["later"]
        for _ in 0..<8 where !(later.exists && later.isHittable) { app.swipeUp(velocity: .slow) }
        server.replies["/api/v6/plan"] = .status(429)
        later.tap()
        waitUntil("the later page is asked for") {
            self.plans().last?.query["pageCursor"]?.hasPrefix("LATER") == true
        }
        for _ in 0..<6 where !element("warning", in: app).exists { app.swipeDown() }
        XCTAssertTrue(element("warning", in: app).waitForExistence(timeout: 5))
        screenshot("journeys-page-error")
    }

    /// Cards of different heights that open and close once made the list hang while scrolling.
    func testScrollingWhileCardsChange() {
        let app = launch("journeys")
        let cards = app.buttons.matching(identifier: "journeyCard")
        XCTAssertTrue(cards.firstMatch.waitForExistence(timeout: 30))
        /// Swipes over the whole app can begin on the map and move that instead.
        let list = app.scrollViews.firstMatch
        for _ in 0..<4 {
            cards.firstMatch.tap()
            for _ in 0..<3 { list.swipeUp(velocity: .fast) }
            for _ in 0..<4 { list.swipeDown(velocity: .fast) }
            waitUntil("the first card is back") { cards.firstMatch.isHittable }
        }
    }

    func testListStates() {
        server.replies["/api/v6/plan"] = .silence
        var app = launch("journeys")
        XCTAssertTrue(app.navigationBars["Journey"].waitForExistence(timeout: 20))
        XCTAssertTrue(app.staticTexts["loading…"].waitForExistence(timeout: 5) || app.activityIndicators.firstMatch.exists)
        screenshot("journeys-loading")

        server.replies["/api/v6/plan"] = .json(
            #"{"requestParameters":{},"debugOutput":{},"from":{"name":"","lat":0,"lon":0},"#
                + #""to":{"name":"","lat":0,"lon":0},"direct":[],"itineraries":[],"#
                + #""previousPageCursor":"","nextPageCursor":""}"#
        )
        app = launch("journeys")
        XCTAssertTrue(app.staticTexts["No journeys found"].waitForExistence(timeout: 30))
        screenshot("journeys-none")

        server.replies["/api/v6/plan"] = .status(500)
        app = launch("journeys")
        XCTAssertTrue(app.buttons["Try again"].waitForExistence(timeout: 30))
        screenshot("journeys-error")
        server.replies["/api/v6/plan"] = nil
        app.buttons["Try again"].tap()
        XCTAssertTrue(app.buttons["startCompanion"].waitForExistence(timeout: 20))
    }

    func testUnreachableServer() {
        server.stop()
        let app = launch("journeys")
        XCTAssertTrue(app.buttons["Try again"].waitForExistence(timeout: 90))
    }

    func testLargeText() {
        server.replies["/api/v6/plan"] = .fixture("plan-disrupted.json")
        let size = "UICTContentSizeCategoryAccessibilityL"
        var app = launch("plannedJourney", textSize: size)
        XCTAssertTrue(app.buttons["origin"].waitForExistence(timeout: 30))
        sleep(2)
        screenshot("journey-large-text")
        app.swipeUp()
        screenshot("journey-large-text-below")
        app = launch("journeys", textSize: size)
        XCTAssertTrue(app.buttons["journeyCard"].firstMatch.waitForExistence(timeout: 30))
        app.swipeUp()
        sleep(1)
        screenshot("journeys-large-text")
    }
}
