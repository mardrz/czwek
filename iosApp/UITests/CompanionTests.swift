// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import CoreLocation
import XCTest

/// The companion in the running app, with positions from the Simulator's own Core Location.
final class CompanionTests: BimbaUITestCase {
    private func count(_ path: String) -> Int {
        server.requests.filter { $0.path == path }.count
    }

    private func move(to position: CLLocationCoordinate2D) {
        XCUIDevice.shared.location = XCUILocation(
            location: CLLocation(latitude: position.latitude, longitude: position.longitude)
        )
    }

    /// Starts without a fixed position, so that the app asks Core Location.
    private func launchWithCoreLocation(_ screen: String) -> XCUIApplication {
        XCUIApplication().resetAuthorizationStatus(for: .location)
        return launch(screen, location: nil)
    }

    /// A whole journey in real time: two walks by position and a ride by the timetable.
    func testWholeJourney() {
        move(to: SimulatedJourney.walkToStop[0])
        let journey = SimulatedJourney(start: .now, departure: 150)
        server.replies["/api/v6/plan"] = .json(journey.plan)
        server.replies["/api/v6/trip"] = .json(journey.trip)
        let app = launchWithCoreLocation("journeys")
        let start = app.buttons["startCompanion"]
        XCTAssertTrue(start.waitForExistence(timeout: 30))
        for _ in 0..<6 where !start.isHittable { app.swipeUp(velocity: .slow) }
        start.tap()
        XCTAssertTrue(answer(["Allow While Using App"], timeout: 15), "no question about location")
        answer(["Allow"], timeout: 5)
        XCTAssertTrue(app.buttons["stopJourney"].waitForExistence(timeout: 15))

        let instruction = app.staticTexts["instruction"]
        for (point, expected) in [(1, "turn right"), (2, "turn left")] {
            move(to: SimulatedJourney.walkToStop[point])
            waitUntil("instruction: \(expected)", timeout: 30) {
                instruction.exists && instruction.label.contains(expected)
            }
        }
        screenshot("run-walking")
        move(to: SimulatedJourney.walkToStop[3])
        waitUntil("waiting for the tram", timeout: 30) { instruction.label.contains("Wait for 99") }
        screenshot("run-waiting")

        let currentStop = app.staticTexts["currentStop"]
        XCTAssertTrue(currentStop.waitForExistence(timeout: 150), "the ride did not start")
        XCTAssertEqual(count("/crowdsourcing"), 0)
        app.buttons["sharePosition"].tap()
        XCTAssertTrue(app.buttons["agree"].waitForExistence(timeout: 5))
        for _ in 0..<4 where !app.buttons["agree"].isHittable { app.swipeUp() }
        app.buttons["agree"].tap()
        for index in 1..<SimulatedJourney.stops.count {
            let stop = SimulatedJourney.stops[index]
            let arrival = journey.start.addingTimeInterval(journey.call(index))
            Thread.sleep(until: arrival.addingTimeInterval(-10))
            guard Date() < arrival.addingTimeInterval(-1) else { continue }
            move(to: stop.position)
            waitUntil("stop \(stop.name)", timeout: 9) { currentStop.exists && currentStop.label == stop.name }
        }
        screenshot("run-riding")
        XCTAssertGreaterThan(count("/crowdsourcing"), 0)
        XCTAssertGreaterThan(count("/api/v6/trip"), 2)

        waitUntil("the last walk", timeout: 40) { instruction.exists }
        for point in SimulatedJourney.walkToEnd.dropFirst() {
            move(to: point)
            sleep(4)
        }
        XCTAssertTrue(app.staticTexts["You have reached your destination"].waitForExistence(timeout: 30))
        screenshot("run-arrived")

        let requests = server.requests.count
        move(to: SimulatedJourney.walkToStop[0])
        sleep(40)
        XCTAssertEqual(server.requests.filter { !$0.path.hasPrefix("/tiles") }.count,
                       server.requests.prefix(requests).filter { !$0.path.hasPrefix("/tiles") }.count,
                       "something still runs after the end")
    }

    func testRefusedLocation() {
        let app = launchWithCoreLocation("journeys")
        let start = app.buttons["startCompanion"]
        XCTAssertTrue(start.waitForExistence(timeout: 30))
        for _ in 0..<6 where !start.isHittable { app.swipeUp(velocity: .slow) }
        start.tap()
        XCTAssertTrue(answer(["Don’t Allow", "Don't Allow"], timeout: 15), "no question about location")
        XCTAssertTrue(app.alerts["Location access not given"].waitForExistence(timeout: 10))
        screenshot("companion-refused")
        app.alerts.buttons["Cancel"].tap()
        XCTAssertFalse(app.buttons["stopJourney"].exists)
    }

    func testResumesAfterRelaunch() {
        startCompanion(SimulatedJourney(start: .now, departure: 900)).terminate()
        let app = launch()
        let banner = element("companionBanner", in: app)
        XCTAssertTrue(banner.waitForExistence(timeout: 20))
        screenshot("companion-banner")
        banner.tap()
        XCTAssertTrue(app.buttons["stopJourney"].waitForExistence(timeout: 10))
        app.buttons["stopJourney"].tap()
        XCTAssertTrue(banner.waitForNonExistence(timeout: 10))
        app.terminate()
        launch()
        XCTAssertTrue(app.buttons["tab.search"].waitForExistence(timeout: 20))
        XCTAssertFalse(banner.exists, "a stopped journey came back")
    }

    func testFailedRefreshAndArrivalScreen() {
        server.replies["/api/v6/plan"] = .json(SimulatedJourney(start: .now, departure: 900).plan)
        server.replies["/api/v6/trip"] = .status(503)
        let app = launch("journeys")
        tapStart(app)
        XCTAssertTrue(element("warning", in: app).waitForExistence(timeout: 20))
        screenshot("companion-offline")
        app.buttons["stopJourney"].tap()
        XCTAssertTrue(app.buttons["startCompanion"].waitForExistence(timeout: 10))
    }

    func testLargeText() {
        server.replies["/api/v6/plan"] = .json(SimulatedJourney(start: .now, departure: 900).plan)
        let app = launch("journeys", textSize: "UICTContentSizeCategoryAccessibilityL")
        tapStart(app)
        sleep(2)
        screenshot("companion-large-text")
        app.buttons["stopJourney"].tap()
    }

    /// The Live Activity outside the app, and its Stop button.
    func testLiveActivity() throws {
        let app = startCompanion(SimulatedJourney(start: .now, departure: 600))
        addTeardownBlock { XCUIDevice.shared.press(.home) }
        sleep(2)
        XCUIDevice.shared.press(.home)
        sleep(3)
        screenshot("live-activity-compact")
        let island = springboard.coordinate(withNormalizedOffset: CGVector(dx: 0.5, dy: 0.03))
        island.press(forDuration: 1.5)
        sleep(2)
        screenshot("live-activity-expanded")
        XCUIDevice.shared.press(.home)
        lock()
        sleep(2)
        lock()
        sleep(3)
        let allow = springboard.buttons["Allow"].firstMatch
        if allow.waitForExistence(timeout: 5) {
            screenshot("live-activity-question")
            tapCentre(of: allow)
            XCTAssertTrue(allow.waitForNonExistence(timeout: 10))
            sleep(2)
        }
        screenshot("live-activity-lock-screen")
        let stop = springboard.buttons["Stop journey"].firstMatch
        XCTAssertTrue(stop.waitForExistence(timeout: 10), springboard.debugDescription)
        tapCentre(of: stop)
        waitUntil("Live Activity ends from the Lock Screen") { !stop.exists }
        screenshot("live-activity-stopped")
        XCUIDevice.shared.press(.home)
        checkStopped(app)
        sleep(1)
        screenshot("companion-none")
    }

    /// The Stop button in the expanded Dynamic Island.
    func testStopFromDynamicIsland() {
        let app = startCompanion(SimulatedJourney(start: .now, departure: 600))
        sleep(2)
        XCUIDevice.shared.press(.home)
        sleep(3)
        springboard.coordinate(withNormalizedOffset: CGVector(dx: 0.5, dy: 0.03)).press(forDuration: 1.5)
        let stop = springboard.buttons["Stop journey"].firstMatch
        XCTAssertTrue(stop.waitForExistence(timeout: 10), springboard.debugDescription)
        sleep(1)
        tapCentre(of: stop)
        waitUntil("Live Activity ends from the Dynamic Island") { !stop.exists }
        checkStopped(app)
    }

    /// Opens the app, in which the journey must have ended.
    private func checkStopped(_ app: XCUIApplication) {
        app.activate()
        waitUntil("no journey in progress") {
            !app.buttons["stopJourney"].exists && app.staticTexts["No journey in progress"].exists
        }
    }

    /// XCTest finds no point to tap in the elements of a Live Activity on the Lock Screen.
    private func tapCentre(of element: XCUIElement) {
        let frame = element.frame
        springboard.coordinate(withNormalizedOffset: .zero)
            .withOffset(CGVector(dx: frame.midX, dy: frame.midY)).tap()
    }

    /// The side button. XCTest has no public function for it.
    private func lock() {
        let press = NSSelectorFromString("pressLockButton")
        guard XCUIDevice.shared.responds(to: press) else { return XCTFail("cannot lock the screen") }
        XCUIDevice.shared.perform(press)
    }
}
