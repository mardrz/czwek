// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import XCTest

/// Saved stops with their next departures, on an iPhone.
final class FavouritesTests: BimbaUITestCase {
    private static let three = favourites(
        ("pl-Poznań_5", "Most Teatralny", ["16"]), ("pl-Poznań_6", "Fredry", []), ("pl-Poznań_4", "Rondo Kaponiera", ["8"])
    )

    private func card(_ id: String, in app: XCUIApplication) -> XCUIElement {
        app.buttons["favourite.pl-Poznań_\(id)"]
    }

    /// The IDs of all cards from top to bottom.
    private func order(_ app: XCUIApplication) -> [String] {
        ["4", "5", "6"].filter { card($0, in: app).exists }.sorted {
            card($0, in: app).frame.minY < card($1, in: app).frame.minY
        }
    }

    /// Tram 8 to Ogrody comes first in the timetable, but is late, so the one to Miłostowo leaves sooner.
    func testCardsShowTheNextMatchingDeparture() {
        let app = launch("favourites", favourites: Self.three)
        XCTAssertTrue(card("5", in: app).waitForExistence(timeout: 20))
        waitFor(card("5", in: app), "label CONTAINS 'tram 16 towards FRANOWO'")
        waitFor(card("4", in: app), "label CONTAINS 'tram 8 towards MIŁOSTOWO'")
        XCTAssertTrue(card("6", in: app).label.hasPrefix("Fredry, tram 11"), card("6", in: app).label)
        XCTAssertEqual(order(app), ["5", "6", "4"])
    }

    func testOpeningACardAppliesItsFilters() {
        let app = launch("favourites", favourites: Self.three)
        XCTAssertTrue(card("5", in: app).waitForExistence(timeout: 20))
        card("5", in: app).tap()
        XCTAssertTrue(app.navigationBars["Most Teatralny"].waitForExistence(timeout: 5))
        XCTAssertTrue(departure("tram 16 ", in: app).exists)
        XCTAssertTrue(app.buttons["activeFilters"].label.contains("line 16"))
        XCTAssertTrue(app.buttons["favourite"].isSelected)
    }

    func testDeleteAndUndo() {
        let app = launch("favourites", favourites: Self.three)
        let card = card("6", in: app)
        XCTAssertTrue(card.waitForExistence(timeout: 20))
        card.swipeLeft()
        app.buttons["Delete"].firstMatch.tap()
        XCTAssertTrue(app.buttons["undo"].waitForExistence(timeout: 5))
        XCTAssertTrue(card.waitForNonExistence(timeout: 5))
        screenshot("favourites-undo")
        app.buttons["undo"].tap()
        XCTAssertTrue(card.waitForExistence(timeout: 5))
        XCTAssertEqual(order(app), ["5", "6", "4"])
        XCTAssertFalse(app.buttons["undo"].exists)
    }

    func testReorder() {
        let app = launch("favourites", favourites: Self.three)
        XCTAssertTrue(card("5", in: app).waitForExistence(timeout: 20))
        app.buttons["edit"].tap()
        let handles = app.descendants(matching: .any).matching(NSPredicate(format: "label BEGINSWITH 'Reorder'"))
        XCTAssertTrue(handles.firstMatch.waitForExistence(timeout: 5))
        screenshot("favourites-edit")
        let first = handles.element(boundBy: 0)
        let last = handles.element(boundBy: handles.count - 1)
        first.press(forDuration: 0.6, thenDragTo: last)
        app.buttons["edit"].tap()
        wait(for: [expectation(for: NSPredicate { [weak self] _, _ in
            self?.order(app).first == "6"
        }, evaluatedWith: nil)], timeout: 5)
        XCTAssertEqual(order(app).count, 3)
    }

    func testEmptyListLeadsToTheSearch() {
        let app = launch("favourites")
        XCTAssertTrue(app.staticTexts["No favourites yet"].waitForExistence(timeout: 20))
        XCTAssertFalse(app.buttons["edit"].exists)
        app.buttons["Search"].firstMatch.tap()
        XCTAssertTrue(app.navigationBars["Search"].waitForExistence(timeout: 5))
    }

    func testDamagedDataIsKeptUntilTheUserGivesUp() {
        let app = launch("favourites", favourites: "damaged")
        XCTAssertTrue(app.staticTexts["The saved favourites cannot be read"].waitForExistence(timeout: 20))
        screenshot("favourites-damaged")
        app.buttons["Delete and start again"].tap()
        XCTAssertTrue(app.staticTexts["All saved favourites will be lost."].waitForExistence(timeout: 5))
        app.buttons["confirmDiscard"].firstMatch.tap()
        XCTAssertTrue(app.staticTexts["No favourites yet"].waitForExistence(timeout: 5))
    }

    func testErrorsAndNoDepartures() {
        server.replies[Self.stopTimes] = .status(500)
        var app = launch("favourites", favourites: Self.three)
        XCTAssertTrue(card("5", in: app).waitForExistence(timeout: 20))
        waitFor(card("5", in: app), "label CONTAINS 'There was an error'")
        screenshot("favourites-error")
        server.replies[Self.stopTimes] = .json(Self.emptyBoard)
        app = launch("favourites", favourites: Self.three)
        waitFor(card("5", in: app), "label CONTAINS 'No departures'", timeout: 20)
    }

    func testHiddenTabDoesNotRefresh() {
        let app = launch("favourites", favourites: Self.three)
        XCTAssertTrue(card("5", in: app).waitForExistence(timeout: 20))
        waitFor(card("5", in: app), "label CONTAINS 'tram 16'")
        app.buttons["tab.journey"].tap()
        sleep(2)
        let count = server.requests.filter { $0.path == Self.stopTimes }.count
        sleep(33)
        XCTAssertEqual(server.requests.filter { $0.path == Self.stopTimes }.count, count)
    }
}
