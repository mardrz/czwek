// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

@testable import Bimba
import sharedKit
import XCTest

@MainActor
final class JourneySearchTests: XCTestCase {
    private var server: MockServer!
    private var container: AppContainer!
    private var search: JourneySearch!

    override func setUp() async throws {
        server = try MockServer()
        container = makeContainer(["-BimbaLocation", "52.4103,16.9143"])
        search = JourneySearch(container: container)
    }

    override func tearDown() async throws {
        server.stop()
    }

    private func makeContainer(_ arguments: [String]) -> AppContainer {
        AppContainer.make(options: LaunchOptions(arguments: ["-BimbaMockServer", server.address] + arguments))
    }

    private func request(
        origin: Place = SampleRoutes.stop, time: ZonedTime? = nil, _ departArrive: DepartArrive = .depart
    ) -> JourneyRequest {
        JourneyRequest(
            origin: origin, destination: SampleRoutes.address, time: time, departArrive: departArrive,
            isWheelchairNeeded: true, isBicycleTaken: true, pageCursor: nil
        )
    }

    func testFindsJourneys() async {
        await search.load(request())
        XCTAssertEqual(search.state.value?.count, 2)
        XCTAssertEqual(search.best?.id, search.state.value?.first?.id)
        XCTAssertEqual(search.best?.legs.last?.destination.place.name, SampleRoutes.address.name)
        let query = server.requests.last?.query
        XCTAssertEqual(query?["pedestrianProfile"], "WHEELCHAIR")
        XCTAssertEqual(query?["requireBikeTransport"], "true")
        XCTAssertNil(query?["time"])
    }

    func testPagesAreAddedOnTheirSide() async throws {
        await search.load(request())
        let first = try XCTUnwrap(search.state.value).map(\.id)
        server.replies["/api/v6/plan"] = .fixture("plan-disrupted.json")
        await search.loadPage(.after)
        XCTAssertEqual(search.state.value?.map(\.id), first + ["disrupted-0", "disrupted-1"])
        XCTAssertEqual(server.requests.last?.query["pageCursor"]?.hasPrefix("LATER"), true)
        await search.loadPage(.before)
        XCTAssertEqual(server.requests.last?.query["pageCursor"]?.hasPrefix("EARLIER"), true)
        XCTAssertEqual(search.state.value?.count, 4, "the same journeys are not shown twice")
    }

    func testEarlierJourneysFollowWhenSortedByArrival() async {
        await search.load(request(.arrive))
        XCTAssertEqual(server.requests.last?.query["arriveBy"], "true")
        let ends = (search.state.value ?? []).map(\.end.epochMilliseconds)
        XCTAssertEqual(ends, ends.sorted(by: >))
        await search.loadPage(.after)
        XCTAssertEqual(server.requests.last?.query["pageCursor"]?.hasPrefix("EARLIER"), true)
    }

    func testFailedPageKeepsTheList() async {
        await search.load(request())
        server.replies["/api/v6/plan"] = .status(429)
        await search.loadPage(.after)
        XCTAssertEqual(search.pageError, .rateLimited)
        XCTAssertEqual(search.state.value?.count, 2)
        XCTAssertTrue(search.loadingPages.isEmpty)
        XCTAssertTrue(search.hasPage(.after))
    }

    func testErrorsAndRecovery() async {
        server.replies["/api/v6/plan"] = .status(500)
        await search.load(request())
        guard case .failed(.server) = search.state else { return XCTFail("\(search.state)") }
        server.replies = [:]
        await search.load(request())
        XCTAssertNotNil(search.best)
    }

    func testHereIsThePresentPosition() async {
        let old = Place.currentLocation(position: GeoPoint(latitude: 1, longitude: 2))
        await search.load(request(origin: old))
        XCTAssertEqual(server.requests.last?.query["fromPlace"], "52.4103,16.9143")
    }

    func testPickedTimeIsLocalAtTheDecidingEnd() throws {
        let draft = container.journeyDraft
        draft.origin = SampleRoutes.stop
        draft.destination = Place.companion.coordinate(
            name: "Tokyo", position: SampleRoutes.address.position, timeZoneId: "Asia/Tokyo"
        )
        let clock = DateComponents(calendar: .current, year: 2027, month: 1, day: 5, hour: 9, minute: 30)
        draft.time = try XCTUnwrap(clock.date)
        for (departArrive, zone) in [(DepartArrive.depart, "Europe/Warsaw"), (.arrive, "Asia/Tokyo")] {
            draft.departArrive = departArrive
            let time = try XCTUnwrap(draft.request?.time)
            XCTAssertEqual(time.timeZoneId, zone)
            XCTAssertEqual([time.dayOfMonth, time.hour, time.minute], [5, 9, 30])
        }
    }

    func testMapShowsShortWalksWithSomeSurroundings() throws {
        let point = GeoPoint(latitude: 52, longitude: 17)
        let bounds = try XCTUnwrap(JourneyMapRenderer.bounds([point, point]))
        XCTAssertEqual(bounds.ne.latitude - bounds.sw.latitude, 0.003, accuracy: 1e-9)
        XCTAssertEqual((bounds.ne.longitude + bounds.sw.longitude) / 2, 17, accuracy: 1e-9)
        XCTAssertNil(JourneyMapRenderer.bounds([]))
    }
}
