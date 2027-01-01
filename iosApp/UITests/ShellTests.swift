// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import XCTest

/// Moving through the app and changing settings, on an iPhone.
final class ShellTests: BimbaUITestCase {
    func testTabsAndMenu() {
        let app = launch()
        XCTAssertTrue(app.navigationBars["Search"].waitForExistence(timeout: 20))
        for (tab, title) in [("journey", "Journey"), ("favourites", "Favourites"), ("map", "Map"), ("search", "Search")] {
            app.buttons["tab.\(tab)"].tap()
            XCTAssertTrue(app.navigationBars[title].waitForExistence(timeout: 5), title)
            XCTAssertTrue(app.buttons["tab.\(tab)"].isSelected)
        }
        app.buttons["stopsNearby"].tap()
        XCTAssertTrue(app.navigationBars["Stops nearby"].waitForExistence(timeout: 5))
        XCTAssertFalse(app.buttons["tab.map"].exists)
        app.navigationBars.buttons.firstMatch.tap()
        app.buttons["menu"].tap()
        app.buttons["About"].tap()
        XCTAssertTrue(app.navigationBars["About"].waitForExistence(timeout: 5))
        XCTAssertTrue(app.links["link.website"].exists || app.buttons["link.website"].exists)
    }

    func testSharingNeedsConsent() {
        let app = launch("settings")
        let toggle = app.switches["sharePosition"]
        scroll(app, to: toggle)
        XCTAssertEqual(toggle.value as? String, "0")
        flip(toggle)
        XCTAssertTrue(app.buttons["refuse"].waitForExistence(timeout: 5))
        screenshot("consent")
        app.buttons["refuse"].tap()
        XCTAssertTrue(toggle.waitForExistence(timeout: 5))
        XCTAssertEqual(toggle.value as? String, "0")
        flip(toggle)
        XCTAssertTrue(app.buttons["agree"].waitForExistence(timeout: 5))
        app.buttons["agree"].tap()
        wait(for: [expectation(for: NSPredicate(format: "value == '1'"), evaluatedWith: toggle)], timeout: 5)
        flip(toggle)
        wait(for: [expectation(for: NSPredicate(format: "value == '0'"), evaluatedWith: toggle)], timeout: 5)
    }

    func testServerAddressIsValidated() {
        let app = launch("settings")
        scroll(app, to: app.buttons["serverAddress"])
        app.buttons["serverAddress"].tap()
        let field = app.textFields["address"]
        XCTAssertTrue(field.waitForExistence(timeout: 5))
        field.typeText("x y")
        app.buttons["save"].tap()
        XCTAssertTrue(app.staticTexts["The server address is not valid"].waitForExistence(timeout: 5))
        screenshot("server-address")
        app.buttons["Restore default"].tap()
        app.buttons["save"].tap()
        XCTAssertTrue(app.navigationBars["Settings"].waitForExistence(timeout: 5))
    }

    func testSystemFontAppliesAtOnce() {
        let app = launch("settings")
        let toggle = app.switches["systemFont"]
        scroll(app, to: toggle)
        flip(toggle)
        wait(for: [expectation(for: NSPredicate(format: "value == '1'"), evaluatedWith: toggle)], timeout: 5)
        screenshot("settings-system-font")
    }

    /// Scrolls until the element is clear of the bottom edge.
    private func scroll(_ app: XCUIApplication, to element: XCUIElement) {
        XCTAssertTrue(app.navigationBars.firstMatch.waitForExistence(timeout: 20))
        for _ in 0..<6 where !(element.exists && element.isHittable) { app.swipeUp(velocity: .slow) }
        XCTAssertTrue(element.exists && element.isHittable)
    }

    /// A switch in a form reacts only to touches on the control itself, at its trailing edge.
    private func flip(_ toggle: XCUIElement) {
        let inner = toggle.switches.firstMatch
        if inner.exists { inner.tap() } else {
            toggle.coordinate(withNormalizedOffset: CGVector(dx: 0.95, dy: 0.5)).tap()
        }
    }
}
