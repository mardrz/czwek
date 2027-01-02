// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

@testable import Bimba
import sharedKit
import XCTest

@MainActor
final class NextDeparturesTests: XCTestCase {
    private var stub: DeparturesStub!
    private var model: NextDeparturesModel!

    override func setUp() async throws {
        let stub = DeparturesStub()
        self.stub = stub
        model = NextDeparturesModel { try await stub.fetch($0) }
    }

    private func favourite(_ id: String = "stop", lines: [String] = [], platforms: [String] = []) -> Favourite {
        Favourite(stopId: id, stopName: id, lineNames: lines, platforms: platforms, isExactStop: false)
    }

    private func nextId(_ favourite: Favourite) -> String? {
        if case let .next(departure) = model.card(for: favourite) { departure.id } else { nil }
    }

    func testCancelledAndOtherLinesAreSkipped() async {
        stub.boards[nil] = TestDepartures.board([
            TestDepartures.departure("16", in: 1, isCancelled: true), TestDepartures.departure("9", in: 2),
            TestDepartures.departure("16", in: 3),
        ])
        let filtered = favourite(lines: ["16"])
        let all = favourite("other")
        await model.refresh([filtered, all])
        XCTAssertEqual(nextId(filtered), "16@3")
        XCTAssertEqual(nextId(all), "9@2")
        XCTAssertNotNil(model.lastUpdate)
    }

    func testFollowingPagesAreSearched() async {
        stub.boards[nil] = TestDepartures.board([TestDepartures.departure("9", in: 1)], next: "b")
        stub.boards["b"] = TestDepartures.board([TestDepartures.departure("16", in: 20, platform: "2")])
        let favourite = favourite(platforms: ["2"])
        await model.refresh([favourite])
        XCTAssertEqual(nextId(favourite), "16@20")
    }

    func testNothingFound() async {
        let favourite = favourite()
        guard case .loading = model.card(for: favourite) else { return XCTFail("not loading") }
        await model.refresh([favourite])
        guard case .empty = model.card(for: favourite) else { return XCTFail("not empty") }
    }

    func testErrorKeepsTheKnownDeparture() async {
        stub.boards[nil] = TestDepartures.board([TestDepartures.departure("9", in: 5)])
        let old = favourite()
        let new = favourite("new")
        await model.refresh([old])
        stub.error = TestDepartures.offline()
        await model.refresh([old, new])
        XCTAssertEqual(nextId(old), "9@5")
        guard case .failed = model.card(for: new) else { return XCTFail("no error") }
        XCTAssertNotNil(model.refreshError)
        stub.error = nil
        await model.refresh([old, new])
        XCTAssertNil(model.refreshError)
        XCTAssertEqual(nextId(new), "9@5")
    }

    func testManyFavouritesAreAllAsked() async {
        let favourites = (0..<11).map { favourite("stop\($0)") }
        await model.refresh(favourites)
        XCTAssertEqual(Set(stub.requests.map(\.stopId)), Set(favourites.map(\.stopId)))
    }

    func testOpeningAFavouriteKeepsItsFilters() {
        let input = DeparturesInput(favourite("x", lines: ["16"], platforms: ["2"]))
        XCTAssertEqual(input.stop.stopId, "x")
        XCTAssertEqual(input.lineNames, ["16"])
        XCTAssertEqual(input.platforms, ["2"])
    }

    func testFavouritesCanBeMovedAndRestored() {
        let url = URL.temporaryDirectory.appending(path: UUID().uuidString)
        let favourites = FavouritesModel(storage: FileTextStorage(url: url))
        for id in ["a", "b", "c"] { favourites.save(favourite(id)) }
        favourites.move(from: 0, toOffset: 3)
        XCTAssertEqual(favourites.favourites.map(\.stopId), ["b", "c", "a"])
        let removed = favourites.favourites[1]
        favourites.remove(stopId: removed.stopId)
        favourites.restore(removed, at: 1)
        XCTAssertEqual(FavouritesModel(storage: FileTextStorage(url: url)).favourites.map(\.stopId), ["b", "c", "a"])
    }

    func testDamagedFavouritesAreNotOverwritten() throws {
        let url = URL.temporaryDirectory.appending(path: UUID().uuidString)
        try "damaged".write(to: url, atomically: true, encoding: .utf8)
        let favourites = FavouritesModel(storage: FileTextStorage(url: url))
        XCTAssertTrue(favourites.isDamaged)
        XCTAssertFalse(favourites.save(favourite()))
        XCTAssertEqual(try String(contentsOf: url, encoding: .utf8), "damaged")
        XCTAssertTrue(favourites.discardDamagedData())
        XCTAssertTrue(favourites.save(favourite()))
    }
}
