// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import XCTest

extension BimbaUITestCase {
    var springboard: XCUIApplication { XCUIApplication(bundleIdentifier: "com.apple.springboard") }

    func element(_ identifier: String, in app: XCUIApplication) -> XCUIElement {
        app.descendants(matching: .any).matching(identifier: identifier).firstMatch
    }

    /// Opens a list with only this journey, and starts the companion with it.
    @discardableResult
    func startCompanion(_ journey: SimulatedJourney, dark: Bool = false) -> XCUIApplication {
        server.replies["/api/v6/plan"] = .json(journey.plan)
        server.replies["/api/v6/trip"] = .json(journey.trip)
        let app = launch("journeys", dark: dark)
        tapStart(app)
        return app
    }

    /// Starts the companion with the opened journey and allows notifications if the system asks.
    func tapStart(_ app: XCUIApplication) {
        let start = app.buttons["startCompanion"]
        XCTAssertTrue(start.waitForExistence(timeout: 30), "no journeys")
        for _ in 0..<6 where !start.isHittable { app.swipeUp(velocity: .slow) }
        start.tap()
        let stop = app.buttons["stopJourney"]
        for _ in 0..<15 where !stop.waitForExistence(timeout: 1) { answer(["Allow"]) }
        XCTAssertTrue(stop.exists, "the companion did not start")
    }

    /// Taps a button of a question from the system, if there is one.
    @discardableResult
    func answer(_ labels: [String], timeout: TimeInterval = 0) -> Bool {
        let end = Date().addingTimeInterval(timeout)
        repeat {
            for label in labels {
                let button = springboard.alerts.buttons[label]
                if button.exists {
                    button.tap()
                    return true
                }
            }
            if timeout > 0 { usleep(300_000) }
        } while Date() < end
        return false
    }

    func waitUntil(_ what: String, timeout: TimeInterval = 20, _ condition: () -> Bool) {
        let end = Date().addingTimeInterval(timeout)
        while !condition(), Date() < end { usleep(300_000) }
        XCTAssertTrue(condition(), what)
    }
}
