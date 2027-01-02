// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

@testable import Bimba
import sharedKit
import XCTest

/// Searching in all modes, against the mock server. The user is at 52.4103, 16.9143.
@MainActor
final class PlaceFinderTests: XCTestCase {
    private var server: MockServer!
    private var container: AppContainer!
    private var finder: PlaceFinder { PlaceFinder(container: container) }
    private let centre = GeoPoint(latitude: 52.4103, longitude: 16.9143)

    override func setUp() async throws {
        server = try MockServer()
        container = AppContainer.make(options: LaunchOptions(
            arguments: ["-BimbaMockServer", server.address, "-BimbaLocation", "52.4103,16.9143"]
        ))
    }

    override func tearDown() async throws {
        server.stop()
    }

    private func geocodeRequests() -> [MockServer.Request] {
        server.requests.filter { $0.path == "/api/v1/geocode" }
    }

    func testNamesPreferPlacesCloseToTheUser() async throws {
        let places = try await finder.places(matching: "Most Teatralny")
        XCTAssertEqual(places.count, 5)
        XCTAssertEqual(places.first?.stopId, "pl-Poznań_5")
        XCTAssertNil(places[1].stopId)
        let request = try XCTUnwrap(geocodeRequests().first)
        XCTAssertEqual(request.query["text"], "Most Teatralny")
        XCTAssertTrue(request.query["place"]?.hasPrefix("52.4103,16.9143") == true, "\(request.query)")
    }

    func testCoordinatesAndFullPlusCodeGiveOnePoint() async throws {
        let code = QueryParser.shared.plusCode(point: centre)
        for text in ["52.4103, 16.9143", "52.4103 16.9143", code] {
            let places = try await finder.places(matching: text)
            XCTAssertEqual(places.count, 1, text)
            XCTAssertEqual(places[0].name, code)
            XCTAssertLessThan(places[0].position.distanceTo(other: centre), 20, text)
            XCTAssertTrue(PlaceFinder.isPoint(text))
        }
        XCTAssertTrue(geocodeRequests().isEmpty)
    }

    func testShortPlusCodeIsNearTheUser() async throws {
        let code = QueryParser.shared.plusCode(point: centre)
        let short = String(code.dropFirst(4))
        XCTAssertTrue(PlaceFinder.needsPosition(short))
        let places = try await finder.places(matching: short)
        XCTAssertEqual(places.map(\.name), [code])
        XCTAssertTrue(geocodeRequests().isEmpty)
    }

    func testShortPlusCodeWithTownIsNearThatTown() async throws {
        let code = QueryParser.shared.plusCode(point: centre)
        let places = try await finder.places(matching: "\(code.dropFirst(4)) Poznań")
        XCTAssertEqual(places.map(\.name), [code])
        XCTAssertEqual(geocodeRequests().first?.query["text"], "Poznań")
    }

    func testShortPlusCodeWithoutPositionIsRefused() async {
        let result = await Loadable.from {
            try await self.container.motis.search(text: "CW67+4P", currentLocation: nil, stopsOnly: false)
        }
        guard case let .failed(kind) = result else { return XCTFail("no error") }
        XCTAssertEqual(kind, .locationNeeded)
    }

    func testNamesAreNotPoints() {
        for text in ["Most Teatralny", "16", ""] { XCTAssertFalse(PlaceFinder.isPoint(text), text) }
        XCTAssertFalse(PlaceFinder.needsPosition("Poznań"))
    }

    func testStopsAroundAreClosestFirst() async throws {
        let stops = try await finder.stops(around: centre)
        XCTAssertEqual(stops.count, 12)
        XCTAssertEqual(stops.first?.place.stopId, "pl-Poznań_6")
        XCTAssertEqual(stops.map(\.distanceMetres), stops.map(\.distanceMetres).sorted())
        XCTAssertLessThanOrEqual(stops.last?.distanceMetres ?? .infinity, PlaceFinder.radiusMetres)
    }

    func testFavouriteGetsItsPositionFromTheServer() async throws {
        let favourite = Favourite(
            stopId: "pl-Poznań_5", stopName: "My stop", lineNames: ["16"], platforms: [], isExactStop: false
        )
        let found = try await finder.place(of: favourite)
        let place = try XCTUnwrap(found)
        XCTAssertEqual(place.stopId, "pl-Poznań_5")
        XCTAssertEqual(place.name, "My stop")
        XCTAssertLessThan(place.position.distanceTo(other: centre), 500)
    }

    func testFilterTextNamesLinesAndPlatforms() {
        let favourite = Favourite(
            stopId: "a", stopName: "A", lineNames: ["16", "N1"], platforms: ["2"], isExactStop: false
        )
        XCTAssertEqual(SearchStartView.filterText(favourite), "16, N1, Platform: 2")
    }
}

@MainActor
final class PlaceRowTests: XCTestCase {
    private let texts = TextResolver(units: Metric.shared, locale: Locale(identifier: "en_GB"))

    private let platform = Place(
        kind: .stop, name: "Amo-Straße", areas: [], position: GeoPoint(latitude: 52.5, longitude: 13.3),
        timeZoneId: "Europe/Berlin", stopId: "a", parentStopId: nil, stopCode: "U6", level: nil,
        lineTypes: [.metroUnderground, .bus, .busNight, .busRegio], platform: "1", details: "Gleis 1"
    )

    func testEverythingIsSpoken() {
        let row = PlaceRow(place: platform, distanceMetres: 250, direction: 91)
        XCTAssertEqual(
            row.label(texts: texts),
            "Amo-Straße, stop, Platform: 1, Gleis 1 · U6, underground, bus, night bus, 250 metres, "
                + "Arrow pointing to the stop, at 3 o’clock"
        )
    }

    func testSubtitleTellsPlacesApart() {
        XCTAssertEqual(platform.subtitle, "Gleis 1 · U6")
        XCTAssertEqual(SampleRoutes.address.subtitle, "")
    }

    func testEachVehicleIconAppearsOnce() {
        XCTAssertEqual(
            VehicleIcons.distinct(platform.lineTypes).map(\.iconName),
            ["underground_black", "bus_black", "bus_night_black"]
        )
    }
}

final class DirectionTests: XCTestCase {
    private let origin = GeoPoint(latitude: 52, longitude: 17)

    func testBearings() {
        let expected: [(Double, Double, Double)] = [(53, 17, 0), (52, 17.01, 90), (51, 17, 180), (52, 16.99, 270)]
        for (latitude, longitude, bearing) in expected {
            let found = Direction.bearing(from: origin, to: GeoPoint(latitude: latitude, longitude: longitude))
            XCTAssertEqual(found, bearing, accuracy: 0.1)
        }
    }

    func testBearingAcrossThe180thMeridian() {
        let west = GeoPoint(latitude: 0, longitude: 179.9)
        XCTAssertEqual(Direction.bearing(from: west, to: GeoPoint(latitude: 0, longitude: -179.9)), 90, accuracy: 0.1)
    }

    func testArrowTurnsAgainstTheDevice() {
        XCTAssertEqual(Direction.turn(towards: 90, heading: 0), 90)
        XCTAssertEqual(Direction.turn(towards: 10, heading: 350), 20)
        XCTAssertEqual(Direction.turn(towards: 350, heading: 10), 340)
    }

    func testClockHours() {
        XCTAssertEqual([0, 14, 16, 90, 180, 344, 346].map { Direction.hour(of: $0) }, [12, 12, 1, 3, 6, 11, 12])
    }
}
