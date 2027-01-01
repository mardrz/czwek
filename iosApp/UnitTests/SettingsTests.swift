// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

@testable import Bimba
import sharedKit
import XCTest

@MainActor
final class SettingsTests: XCTestCase {
    private var defaults: UserDefaults!
    private var settings: SettingsStore!

    override func setUp() async throws {
        let name = "SettingsTests"
        defaults = UserDefaults(suiteName: name)
        defaults.removePersistentDomain(forName: name)
        settings = SettingsStore(defaults: defaults)
    }

    func testInitialValuesMatchAndroid() {
        XCTAssertEqual(settings.unitSetting, "default")
        XCTAssertEqual(settings.mapAppearance, .device)
        XCTAssertFalse(settings.usesSystemFont)
        XCTAssertEqual(settings.serverAddress, "https://api.transitous.org")
        XCTAssertEqual(settings.stepAnnouncements, .every)
        XCTAssertEqual(settings.stopAnnouncements, .lastTwo)
        XCTAssertFalse(settings.isSharingPosition)
        XCTAssertEqual(settings.mapCamera.zoom, 17)
    }

    func testValuesAreStoredUnderAndroidKeys() {
        settings.unitSetting = "tgm12"
        settings.stopAnnouncements = .lastOne
        settings.agreeToSharePosition()
        XCTAssertEqual(defaults.string(forKey: "unit_system"), "tgm12")
        XCTAssertEqual(defaults.string(forKey: "announce_stops"), "last_one")
        XCTAssertTrue(defaults.bool(forKey: "crowdsource_position"))
        XCTAssertTrue(settings.units is Tgm)
    }

    func testChangeOfCrowdsourcingServerWithdrawsConsent() {
        settings.agreeToSharePosition()
        settings.crowdsourcingAddress = settings.crowdsourcingAddress
        XCTAssertTrue(settings.isSharingPosition)
        settings.crowdsourcingAddress = "https://example.com/submit"
        XCTAssertFalse(settings.isSharingPosition)
    }

    func testAddresses() {
        XCTAssertEqual(SettingsStore.validAddress(" https://example.com/ "), "https://example.com")
        XCTAssertEqual(SettingsStore.validAddress("http://192.168.1.2:8080"), "http://192.168.1.2:8080")
        for text in ["", "example.com", "ftp://example.com", "https://", "https:///path"] {
            XCTAssertNil(SettingsStore.validAddress(text), text)
        }
    }

    func testRegionsHaveTheirUnits() {
        XCTAssertEqual(SettingsStore.region(of: Locale(identifier: "pl_PL")), .metric)
        XCTAssertEqual(SettingsStore.region(of: Locale(identifier: "en_GB")), .unitedKingdom)
        XCTAssertEqual(SettingsStore.region(of: Locale(identifier: "en_US")), .unitedStates)
    }
}

@MainActor
final class FavouritesModelTests: XCTestCase {
    private let url = URL.temporaryDirectory.appending(path: "\(UUID().uuidString)/favourites.json")

    private func favourite(_ id: String) -> Favourite {
        Favourite(stopId: id, stopName: id, lineNames: ["16"], platforms: [], isExactStop: false)
    }

    func testChangesSurviveRestart() {
        let model = FavouritesModel(storage: FileTextStorage(url: url))
        ["a", "b", "c"].forEach { XCTAssertTrue(model.save(favourite($0))) }
        XCTAssertTrue(model.move(from: 0, toOffset: 3))
        XCTAssertTrue(model.remove(stopId: "b"))
        let reopened = FavouritesModel(storage: FileTextStorage(url: url))
        XCTAssertEqual(reopened.favourites.map(\.stopId), ["c", "a"])
        XCTAssertEqual(reopened.favourite(stopId: "a")?.lineNames, ["16"])
    }

    func testDamagedFileIsNotOverwritten() throws {
        let storage = FileTextStorage(url: url)
        XCTAssertTrue(storage.write(text: "{"))
        let model = FavouritesModel(storage: storage)
        XCTAssertTrue(model.isDamaged)
        XCTAssertFalse(model.save(favourite("a")))
        XCTAssertEqual(storage.read(), "{")
        XCTAssertTrue(model.discardDamagedData())
        XCTAssertTrue(model.save(favourite("a")))
    }
}
