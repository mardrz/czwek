// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

@testable import Bimba
import sharedKit
import XCTest

/// The shared module over its real network engine, against the mock server.
@MainActor
final class NetworkTests: XCTestCase {
    private var server: MockServer!
    private var container: AppContainer!

    override func setUp() async throws {
        server = try MockServer()
        container = AppContainer.make(options: LaunchOptions(arguments: ["-BimbaMockServer", server.address]))
    }

    override func tearDown() async throws {
        server.stop()
    }

    func testDepartures() async throws {
        let request = DeparturesRequest.companion.departingNow(stopId: "pl-Poznań_5")
        let board = try await container.motis.departures(request: request)
        XCTAssertEqual(board.stop?.name, "Most Teatralny")
        XCTAssertGreaterThan(board.departures.count, 10)
        XCTAssertTrue(board.departures.contains { $0.isCancelled })
        XCTAssertTrue(board.departures.contains { $0.call.isPlatformChanged })
        let first = try XCTUnwrap(board.departures.first)
        XCTAssertLessThan(abs(first.time.epochMilliseconds - Date.now.milliseconds), 10 * 60_000)
        XCTAssertEqual(server.requests.last?.query["stopId"], "pl-Poznań_5")
        XCTAssertTrue(server.requests.last?.userAgent.hasPrefix("xyz.apiote.bimba.czwek/") == true)
    }

    func testSearchAndMap() async throws {
        let places = try await container.motis.search(text: "Most Teatralny", currentLocation: nil, stopsOnly: false)
        XCTAssertEqual(places.first?.stopId, "pl-Poznań_5")
        let centre = GeoPoint(latitude: 52.4103, longitude: 16.9143)
        let area = GeoArea.companion.around(centre: centre, radiusMetres: 300)
        let stops = try await container.motis.stopsIn(area: area)
        XCTAssertFalse(stops.isEmpty)
        let address = try await container.motis.addressAt(position: centre)
        XCTAssertEqual(address?.kind, .address)
    }

    func testJourneyAndTrip() async throws {
        container.journeyDraft.use(SampleRoutes.stop, asOrigin: true)
        container.journeyDraft.use(SampleRoutes.address, asOrigin: false)
        XCTAssertTrue(container.journeyDraft.hasUnseenPlace)
        let request = try XCTUnwrap(container.journeyDraft.request)
        let page = try await container.motis.planJourneys(request: request)
        let journey = try XCTUnwrap(page.journeys.first)
        XCTAssertGreaterThan(journey.transfers, 0)
        let tripId = try XCTUnwrap(journey.transitLegs.first?.tripId)
        let trip = try await container.motis.trip(tripId: tripId)
        XCTAssertGreaterThan(trip.stops.count, 2)
    }

    func testLine() async throws {
        let line = try await container.motis.line(routeId: "pl-Poznań_16", stop: SampleRoutes.stop)
        XCTAssertEqual(line.line.shortName, "16")
        XCTAssertEqual(line.directions.count, 2)
    }

    func testErrorsArriveWithTheirKind() async {
        let expected: [(Int, ErrorKind)] = [
            (400, .badRequest), (404, .notFound), (429, .rateLimited), (503, .server),
        ]
        for (status, kind) in expected {
            server.replies["/api/v6/trip"] = .status(status)
            let result = await Loadable.from { try await self.container.motis.trip(tripId: "x") }
            guard case let .failed(found) = result else { return XCTFail("no error for \(status)") }
            XCTAssertEqual(found, kind)
        }
        server.replies["/api/v6/trip"] = .json("not json")
        let result = await Loadable.from { try await self.container.motis.trip(tripId: "x") }
        guard case .failed(.invalidResponse) = result else { return XCTFail("\(String(describing: result))") }
    }

    func testUnreachableServer() async {
        server.stop()
        let result = await Loadable.from { try await self.container.motis.trip(tripId: "x") }
        guard case let .failed(kind) = result else { return XCTFail("no error") }
        XCTAssertEqual(kind, .server)
    }

    func testPositionUpload() async throws {
        try await container.motis.uploadPosition(
            address: container.crowdsourcingAddress, tripId: "t",
            position: GeoPoint(latitude: 52, longitude: 17), nowMilliseconds: 5000
        )
        let request = try XCTUnwrap(server.requests.last)
        XCTAssertEqual(request.method, "POST")
        XCTAssertTrue(request.body.contains(#""motis_trip_id":"t""#), request.body)
    }

    func testServerAddressIsReplaced() {
        let old = container.motis
        XCTAssertFalse(container.changeServer(to: "nonsense"))
        XCTAssertTrue(container.motis === old)
        XCTAssertTrue(container.changeServer(to: "https://example.com/"))
        XCTAssertEqual(container.settings.serverAddress, "https://example.com")
        XCTAssertFalse(container.motis === old)
    }
}
