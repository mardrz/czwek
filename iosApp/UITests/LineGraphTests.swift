// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import XCTest

/// The stops of a line as a graph and as a list, on an iPhone.
final class LineGraphTests: BimbaUITestCase {
    private func stop(_ id: String, in app: XCUIApplication) -> XCUIElement {
        app.buttons["stop.pl-Poznań_\(id)"]
    }

    func testStopOpensItsDeparturesOfTheLine() {
        let app = launch("lineGraph")
        XCTAssertTrue(stop("5", in: app).waitForExistence(timeout: 20))
        XCTAssertTrue(stop("5", in: app).isSelected)
        XCTAssertTrue(stop("5", in: app).isHittable, "the graph does not start at the current stop")
        stop("5", in: app).tap()
        XCTAssertTrue(app.navigationBars["Most Teatralny"].waitForExistence(timeout: 5))
        XCTAssertTrue(departure("tram 16 ", in: app).exists)
        XCTAssertTrue(app.buttons["activeFilters"].label.contains("line 16"))
    }

    func testDirections() {
        let app = launch("lineGraph")
        let first = app.buttons["direction.0"]
        let second = app.buttons["direction.1"]
        XCTAssertTrue(second.waitForExistence(timeout: 20))
        XCTAssertTrue(first.isSelected)
        XCTAssertNotEqual(first.label, second.label)
        second.tap()
        waitFor(second, "selected == true")
        XCTAssertTrue(app.scrollViews["lineGraph"].exists)
        XCTAssertFalse(first.isSelected)
    }

    func testZoomAndPan() {
        let app = launch("lineGraph")
        let graph = app.scrollViews["lineGraph"]
        XCTAssertTrue(stop("5", in: app).waitForExistence(timeout: 20))
        let width = stop("5", in: app).frame.width
        graph.pinch(withScale: 2.5, velocity: 2)
        XCTAssertGreaterThan(stop("5", in: app).frame.width, width * 1.3)
        sleep(1)
        screenshot("line-graph-zoomed")
        let position = stop("5", in: app).frame.midY
        graph.swipeUp(velocity: .slow)
        XCTAssertNotEqual(stop("5", in: app).frame.midY, position)
        graph.pinch(withScale: 0.1, velocity: -4)
        XCTAssertLessThan(stop("5", in: app).frame.width, width)
        sleep(1)
        screenshot("line-graph-whole")
    }

    func testListOfStops() {
        server.replies[Self.routes] = .fixture("routes-branching.json")
        let app = launch("lineGraph")
        XCTAssertTrue(app.buttons["graphMode"].waitForExistence(timeout: 20))
        app.buttons["graphMode"].tap()
        XCTAssertTrue(app.scrollViews["lineGraph"].waitForNonExistence(timeout: 5))
        let crossing = app.buttons.matching(NSPredicate(format: "label BEGINSWITH 'Politechnika'")).firstMatch
        XCTAssertTrue(crossing.waitForExistence(timeout: 5))
        XCTAssertTrue(crossing.label.contains("then: "), crossing.label)
        reveal(stop("5", in: app), in: app)
        stop("5", in: app).tap()
        XCTAssertTrue(app.navigationBars["Most Teatralny"].waitForExistence(timeout: 5))
    }

    func testLoadingNotFoundAndError() {
        server.replies[Self.routes] = .silence
        var app = launch("lineGraph")
        XCTAssertTrue(app.staticTexts["Loading the stops of the line…"].waitForExistence(timeout: 20))
        screenshot("line-graph-loading")
        server.replies[Self.routes] = .json(Self.noRoutes)
        app = launch("lineGraph")
        XCTAssertTrue(app.staticTexts["The stops of this line are not available"].waitForExistence(timeout: 20))
        screenshot("line-graph-not-found")
        server.replies[Self.routes] = .status(500)
        app = launch("lineGraph")
        XCTAssertTrue(app.staticTexts[Self.serverError].waitForExistence(timeout: 20))
        server.replies[Self.routes] = nil
        app.buttons["Try again"].tap()
        XCTAssertTrue(stop("5", in: app).waitForExistence(timeout: 20))
    }
}
