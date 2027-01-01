// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import XCTest

/// The departure board with its filters, details and errors, on an iPhone.
final class DeparturesTests: BimbaUITestCase {
    private func requestCount(firstPage: Bool) -> Int {
        server.requests.filter { $0.path == Self.stopTimes && ($0.query["pageCursor"] == nil) == firstPage }.count
    }

    func testBoardTellsTheStateOfEachService() {
        let app = launch("departures")
        XCTAssertTrue(departure("tram 9 towards OGRODY, Service cancelled", in: app).exists)
        let late = departure("Platform: 2, changed", in: app)
        XCTAssertTrue(late.label.contains("tram 8 towards OGRODY"), late.label)
        XCTAssertTrue(late.label.contains("scheduled "), late.label)
        XCTAssertTrue(late.label.contains("departure is realtime"), late.label)
        XCTAssertTrue(late.label.contains("Alerts"), late.label)
    }

    func testDetails() {
        let app = launch("departures")
        departure("Platform: 2, changed", in: app).tap()
        XCTAssertTrue(app.buttons["closeDetails"].waitForExistence(timeout: 5))
        XCTAssertTrue(app.staticTexts["localTime"].exists)
        app.swipeUp()
        for text in ["vehicle is wheelchair accessible", "can board", "departure is realtime"] {
            XCTAssertTrue(app.staticTexts[text].waitForExistence(timeout: 5), text)
        }
        reveal(app.staticTexts["Status updates"], in: app)
        screenshot("departure-details-alerts")
        app.buttons["closeDetails"].tap()
        XCTAssertTrue(app.buttons["closeDetails"].waitForNonExistence(timeout: 5))
    }

    func testDetailsLeadToTheLine() {
        let app = launch("departures")
        departure("tram 16 towards FRANOWO", in: app).tap()
        let button = app.buttons["showLine"]
        XCTAssertTrue(button.waitForExistence(timeout: 5))
        reveal(button, in: app)
        button.tap()
        XCTAssertTrue(app.navigationBars["16"].waitForExistence(timeout: 10))
        XCTAssertTrue(app.buttons["stop.pl-Poznań_5"].waitForExistence(timeout: 20))
        app.navigationBars.buttons.firstMatch.tap()
        XCTAssertTrue(app.navigationBars["Most Teatralny"].waitForExistence(timeout: 5))
        XCTAssertTrue(departures(in: app).firstMatch.exists)
    }

    func testPagingUntilTheEnd() {
        let app = launch("departures")
        XCTAssertTrue(departures(in: app).firstMatch.waitForExistence(timeout: 20))
        reveal(app.staticTexts["endOfBoard"], in: app)
        XCTAssertGreaterThan(requestCount(firstPage: false), 0)
        XCTAssertEqual(
            server.requests.last { $0.query["pageCursor"] != nil }?.query["pageCursor"]?.hasPrefix("LATER|"), true
        )
    }

    func testFilterByLineAndSaveAsFavourite() {
        let app = launch("departures")
        XCTAssertTrue(departures(in: app).firstMatch.waitForExistence(timeout: 20))
        app.buttons["filter"].tap()
        reveal(app.buttons["line.16"], in: app)
        app.buttons["line.16"].tap()
        XCTAssertTrue(app.buttons["line.16"].isSelected)
        app.buttons["applyFilter"].tap()
        let filters = app.buttons["activeFilters"]
        XCTAssertTrue(filters.waitForExistence(timeout: 5))
        XCTAssertTrue(filters.label.contains("line 16"), filters.label)
        waitFor(app.staticTexts["endOfBoard"], "exists == true")
        for row in departures(in: app).allElementsBoundByIndex {
            XCTAssertTrue(row.label.hasPrefix("tram 16 "), row.label)
        }
        XCTAssertEqual(departures(in: app).count, 2)
        screenshot("departures-filtered")

        app.buttons["favourite"].tap()
        XCTAssertTrue(app.buttons["Filtered"].waitForExistence(timeout: 5))
        screenshot("departures-save-filtered")
        app.buttons["Filtered"].tap()
        waitFor(app.buttons["favourite"], "selected == true")

        app.buttons["clearFilters"].tap()
        XCTAssertTrue(filters.waitForNonExistence(timeout: 5))
        XCTAssertGreaterThan(departures(in: app).count, 2)

        app.navigationBars.buttons.firstMatch.tap()
        app.buttons["tab.favourites"].tap()
        let card = app.buttons["favourite.pl-Poznań_5"]
        XCTAssertTrue(card.waitForExistence(timeout: 5))
        waitFor(card, "label CONTAINS 'tram 16'")
        XCTAssertTrue(card.label.hasPrefix("Most Teatralny, line 16"), card.label)
    }

    func testFavouriteWithoutFilterIsSavedAtOnceAndCanBeDeleted() {
        let app = launch("departures")
        XCTAssertTrue(departures(in: app).firstMatch.waitForExistence(timeout: 20))
        app.buttons["favourite"].tap()
        waitFor(app.buttons["favourite"], "selected == true")
        app.buttons["favourite"].tap()
        XCTAssertTrue(app.buttons["Delete favourite"].waitForExistence(timeout: 5))
        app.buttons["Delete favourite"].tap()
        waitFor(app.buttons["favourite"], "selected == false")
    }

    func testFavouriteThatCannotBeSaved() {
        let app = launch("departures", favourites: "damaged")
        XCTAssertTrue(departures(in: app).firstMatch.waitForExistence(timeout: 20))
        app.buttons["favourite"].tap()
        XCTAssertTrue(app.alerts["Couldn’t save the favourite"].waitForExistence(timeout: 5))
        app.alerts.buttons["OK"].tap()
        XCTAssertFalse(app.buttons["favourite"].isSelected)
    }

    func testFilterByPlatformThatMatchesNothing() {
        let app = launch("departures")
        XCTAssertTrue(departures(in: app).firstMatch.waitForExistence(timeout: 20))
        app.buttons["filter"].tap()
        reveal(app.buttons["platform.2"], in: app)
        XCTAssertTrue(app.buttons["platform.2"].label.contains("8 » OGRODY"), app.buttons["platform.2"].label)
        app.buttons["platform.2"].tap()
        app.buttons["applyFilter"].tap()
        XCTAssertTrue(app.buttons["activeFilters"].waitForExistence(timeout: 5))
        waitFor(app.staticTexts["endOfBoard"], "exists == true")
        XCTAssertEqual(departures(in: app).count, 1)

        app.buttons["activeFilters"].tap()
        XCTAssertTrue(app.buttons["line.4"].waitForExistence(timeout: 5))
        reveal(app.buttons["line.4"], in: app)
        app.buttons["line.4"].tap()
        app.buttons["applyFilter"].tap()
        XCTAssertTrue(app.staticTexts["No departures match the filters"].waitForExistence(timeout: 10))
        screenshot("departures-no-match")
        app.buttons["clearFilters"].tap()
        XCTAssertTrue(departures(in: app).firstMatch.waitForExistence(timeout: 5))
    }

    func testDateAndTime() {
        let app = launch("departures")
        XCTAssertTrue(departure("in ", in: app).exists)
        app.buttons["filter"].tap()
        turnOn(app.switches["hasDay"])
        turnOn(app.switches["has.start"])
        XCTAssertTrue(app.switches["has.end"].exists)
        screenshot("departures-date")
        app.buttons["applyFilter"].tap()
        XCTAssertTrue(app.buttons["activeFilters"].waitForExistence(timeout: 10))
        let row = departures(in: app).firstMatch
        XCTAssertTrue(row.waitForExistence(timeout: 10))
        XCTAssertFalse(row.label.contains("minute"), row.label)
        XCTAssertNotNil(server.requests.last { $0.query["pageCursor"] == nil }?.query["time"])
        screenshot("departures-on-a-day")
    }

    func testCancellingTheFilterChangesNothing() {
        let app = launch("departures")
        XCTAssertTrue(departures(in: app).firstMatch.waitForExistence(timeout: 20))
        app.buttons["filter"].tap()
        reveal(app.buttons["line.16"], in: app)
        app.buttons["line.16"].tap()
        app.buttons["cancelFilter"].tap()
        XCTAssertTrue(app.buttons["applyFilter"].waitForNonExistence(timeout: 5))
        XCTAssertFalse(app.buttons["activeFilters"].exists)
    }

    func testErrorAndRetry() {
        server.replies[Self.stopTimes] = .status(500)
        let app = launch("departures")
        XCTAssertTrue(app.staticTexts[Self.serverError].waitForExistence(timeout: 20))
        screenshot("departures-error")
        server.replies[Self.stopTimes] = nil
        app.buttons["Try again"].tap()
        XCTAssertTrue(departures(in: app).firstMatch.waitForExistence(timeout: 10))
    }

    func testUnreachableServer() {
        server.stop()
        let app = launch("departures")
        XCTAssertTrue(app.buttons["Try again"].waitForExistence(timeout: 30))
        XCTAssertFalse(departures(in: app).firstMatch.exists)
    }

    func testLoadingAndEmptyBoard() {
        server.replies[Self.stopTimes] = .silence
        var app = launch("departures")
        XCTAssertTrue(app.staticTexts["loading…"].waitForExistence(timeout: 20))
        screenshot("departures-loading")
        server.replies[Self.stopTimes] = .json(Self.emptyBoard)
        app = launch("departures")
        XCTAssertTrue(app.staticTexts["No departures"].waitForExistence(timeout: 20))
        screenshot("departures-empty")
    }

    func testFailedRefreshKeepsTheBoard() {
        let app = launch("departures")
        let first = departures(in: app).firstMatch
        XCTAssertTrue(first.waitForExistence(timeout: 20))
        server.replies[Self.stopTimes] = .status(503)
        pullToRefresh(first)
        let notice = app.staticTexts["lastUpdate"]
        XCTAssertTrue(notice.waitForExistence(timeout: 10))
        XCTAssertTrue(notice.label.contains("Last update: "), notice.label)
        XCTAssertTrue(first.exists)
        screenshot("departures-old")
        server.replies[Self.stopTimes] = nil
        app.buttons["Try again"].tap()
        XCTAssertTrue(notice.waitForNonExistence(timeout: 10))
    }

    func testBoardRefreshesByItself() {
        let app = launch("departures")
        XCTAssertTrue(departures(in: app).firstMatch.waitForExistence(timeout: 20))
        let count = requestCount(firstPage: true)
        let hasRefreshed = expectation(for: NSPredicate { [weak self] _, _ in
            (self?.requestCount(firstPage: true) ?? 0) > count
        }, evaluatedWith: nil)
        wait(for: [hasRefreshed], timeout: 45)
    }

    private func pullToRefresh(_ row: XCUIElement) {
        let start = row.coordinate(withNormalizedOffset: CGVector(dx: 0.5, dy: 0.5))
        start.press(forDuration: 0.1, thenDragTo: start.withOffset(CGVector(dx: 0, dy: 450)))
    }
}
