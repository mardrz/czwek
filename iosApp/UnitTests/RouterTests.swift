// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

@testable import Bimba
import XCTest

@MainActor
final class RouterTests: XCTestCase {
    func testEachTabKeepsItsScreens() {
        let router = Router()
        router.open(.settings)
        router.show(.map)
        XCTAssertTrue(router.isAtRoot)
        router.open(.about, in: .search)
        XCTAssertEqual(router[path: .search], [.settings, .about])
    }

    func testSameScreenOpensOnce() {
        let router = Router()
        router.open(.settings)
        router.open(.settings)
        XCTAssertEqual(router[path: .search].count, 1)
    }

    func testChoosingCurrentTabReturnsToItsRoot() {
        let router = Router()
        router.open(.departures(DeparturesInput(stop: SampleRoutes.stop)))
        router.show(.search)
        XCTAssertTrue(router.isAtRoot)
        router.goBack()
        XCTAssertTrue(router.isAtRoot)
    }

    func testFontIsInTheApp() {
        XCTAssertNotNil(UIFont(name: Typography.fontName, size: 12))
    }
}
