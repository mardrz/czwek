// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

@testable import Bimba
import sharedKit
import XCTest

/// Reads every recorded response with the shared module, because a missing field makes all of it unreadable.
@MainActor
final class FixtureTests: XCTestCase {
    func testEveryFixtureCanBeRead() async throws {
        let server = try MockServer()
        defer { server.stop() }
        let container = AppContainer.make(options: LaunchOptions(arguments: ["-BimbaMockServer", server.address]))
        let motis = container.motis
        let stop = SampleRoutes.stop
        let files = Bundle(for: MockServer.self).urls(forResourcesWithExtension: "json", subdirectory: nil) ?? []
        XCTAssertGreaterThan(files.count, 10)

        for name in files.map({ $0.deletingPathExtension().lastPathComponent }) {
            do {
                switch name {
                case "geocode":
                    let places = try await motis.findPlaces(text: stop.name, near: nil, stopsOnly: false)
                    XCTAssertFalse(places.isEmpty, name)
                case "reverse-geocode":
                    let address = try await motis.addressAt(position: stop.position)
                    XCTAssertNotNil(address, name)
                case "stops":
                    let area = GeoArea.companion.around(centre: stop.position, radiusMetres: 300)
                    let stops = try await motis.stopsIn(area: area)
                    XCTAssertFalse(stops.isEmpty, name)
                case "stoptimes":
                    let board = try await motis.departures(request: DeparturesRequest.companion.departingNow(stopId: "pl-Poznań_5"))
                    XCTAssertFalse(board.departures.isEmpty, name)
                case "stoptimes-later":
                    let first = DeparturesRequest.companion.departingNow(stopId: "pl-Poznań_5")
                    let board = try await motis.departures(request: first.withPage(cursor: "LATER|1"))
                    XCTAssertFalse(board.departures.isEmpty, name)
                    XCTAssertNil(board.nextPageCursor, name)
                case "plan":
                    let request = JourneyRequest.companion.departingNow(origin: stop, destination: SampleRoutes.address)
                    let page = try await motis.planJourneys(request: request)
                    XCTAssertEqual(page.journeys.count, 2, name)
                case "plan-disrupted":
                    server.replies["/api/v6/plan"] = .fixture("plan-disrupted.json")
                    defer { server.replies["/api/v6/plan"] = nil }
                    let request = JourneyRequest.companion.departingNow(origin: stop, destination: SampleRoutes.address)
                    let legs = try await motis.planJourneys(request: request).journeys.flatMap(\.legs)
                    XCTAssertTrue(legs.contains { $0.isCancelled }, name)
                    XCTAssertTrue(legs.contains { $0.isAdditionalService }, name)
                    XCTAssertTrue(legs.contains { $0.origin.isPlatformChanged }, name)
                    XCTAssertTrue(legs.contains { $0.alerts.count == 2 }, name)
                case "trip":
                    let trip = try await motis.trip(tripId: "x")
                    XCTAssertGreaterThan(trip.stops.count, 2, name)
                case "routes":
                    let line = try await motis.line(routeId: "pl-Poznań_16", stop: stop)
                    XCTAssertEqual(line.directions.count, 2, name)
                case "routes-branching":
                    server.replies["/api/experimental/map/routes"] = .fixture("routes-branching.json")
                    let line = try await motis.line(routeId: "pl-Poznań_16", stop: stop)
                    XCTAssertEqual(line.directions.count, 2, name)
                    server.replies = [:]
                case let name where name.hasPrefix("route-details-"):
                    let index = name.replacing("route-details-", with: "")
                    if index.count == 1 {
                        server.replies["/api/experimental/map/routes"] = .fixture("routes-branching.json")
                    }
                    _ = try await motis.line(routeId: "pl-Poznań_16", stop: stop)
                    server.replies = [:]
                    XCTAssertTrue(server.requests.contains { $0.query["routeIdx"] == index }, "\(name) is not in routes")
                case "recording", "style-bright", "style-dark":
                    continue
                default:
                    XCTFail("\(name) has no check here")
                }
            } catch {
                XCTFail("\(name): \(error)")
            }
        }
    }
}
