// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import XCTest

/// What the tests of departures, favourites and lines have in common.
extension BimbaUITestCase {
    static let stopTimes = "/api/v6/stoptimes"
    static let routes = "/api/experimental/map/routes"
    /// The text of a server error, with the spelling of the Android app.
    static let serverError = "There was an error on the sever. Try again later"
    static let emptyBoard = """
    {"stopTimes": [], "place": {"name": "Most Teatralny", "stopId": "pl-Poznań_5", "lat": 52.41, "lon": 16.91,
    "tz": "Europe/Warsaw"}, "previousPageCursor": "", "nextPageCursor": ""}
    """
    static let noRoutes = #"{"routes": [], "polylines": [], "stops": [], "zoomFiltered": false}"#

    /// The content of the favourites file.
    static func favourites(_ stops: (id: String, name: String, lines: [String])...) -> String {
        let items = stops.map { stop in
            let lines = stop.lines.map { "\"\($0)\"" }.joined(separator: ",")
            return """
            {"stopId":"\(stop.id)","stopName":"\(stop.name)","lineNames":[\(lines)],"platforms":[],"isExactStop":false}
            """
        }
        return "{\"version\":1,\"favourites\":[\(items.joined(separator: ","))]}"
    }

    func departures(in app: XCUIApplication) -> XCUIElementQuery {
        app.buttons.matching(identifier: "departure")
    }

    /// The first departure whose description contains `text`, scrolling down to it if needed.
    func departure(_ text: String, in app: XCUIApplication) -> XCUIElement {
        let row = departures(in: app).matching(NSPredicate(format: "label CONTAINS %@", text)).firstMatch
        XCTAssertTrue(departures(in: app).firstMatch.waitForExistence(timeout: 20), "no departures")
        for _ in 0..<8 where !(row.exists && row.isHittable) { app.swipeUp(velocity: .slow) }
        XCTAssertTrue(row.exists && row.isHittable, "no departure with \(text)")
        return row
    }

    func waitFor(_ element: XCUIElement, _ condition: String, timeout: TimeInterval = 10) {
        wait(for: [expectation(for: NSPredicate(format: condition), evaluatedWith: element)], timeout: timeout)
    }

    /// Switches in forms react only to touches on the control at their trailing edge.
    func turnOn(_ toggle: XCUIElement) {
        XCTAssertTrue(toggle.waitForExistence(timeout: 5))
        let inner = toggle.switches.firstMatch
        if inner.exists { inner.tap() } else {
            toggle.coordinate(withNormalizedOffset: CGVector(dx: 0.95, dy: 0.5)).tap()
        }
        waitFor(toggle, "value == '1'")
    }

    /// Scrolls the sheet or screen up until `element` can be touched.
    func reveal(_ element: XCUIElement, in app: XCUIApplication) {
        for _ in 0..<8 where !(element.exists && element.isHittable) { app.swipeUp(velocity: .slow) }
        XCTAssertTrue(element.exists && element.isHittable, "\(element) is out of reach")
    }
}
