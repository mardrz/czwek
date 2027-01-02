// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

@testable import Bimba
import sharedKit
import XCTest

/// Loading stops and choosing places on the map, against the mock server.
@MainActor
final class MapModelTests: XCTestCase {
    private var server: MockServer!
    private var container: AppContainer!
    private var model: MapModel!
    private let centre = GeoPoint(latitude: 52.4103, longitude: 16.9143)
    private let area = GeoArea(south: 52.40, west: 16.90, north: 52.42, east: 16.93)

    override func setUp() async throws {
        server = try MockServer()
        container = AppContainer.make(options: LaunchOptions(
            arguments: ["-BimbaMockServer", server.address, "-BimbaLocation", "52.4103,16.9143"]
        ))
        model = MapModel(container: container)
    }

    override func tearDown() async throws {
        server.stop()
    }

    private var stopRequests: Int { server.requests.filter { $0.path == "/api/v6/map/stops" }.count }

    func testStopsOfAnAreaAreLoadedOnce() async {
        model.show(area, zoom: 15)
        XCTAssertTrue(model.isLoading)
        await model.loading?.value
        XCTAssertEqual(model.stops.count, 30)
        XCTAssertFalse(model.isLoading)
        model.show(GeoArea(south: 52.40, west: 16.90, north: 52.42, east: 16.93), zoom: 15)
        await model.loading?.value
        XCTAssertEqual(stopRequests, 1)
        model.show(GeoArea(south: 52.41, west: 16.90, north: 52.43, east: 16.93), zoom: 15)
        await model.loading?.value
        XCTAssertEqual(stopRequests, 2)
    }

    func testNothingIsLoadedWhenZoomedOut() async {
        model.show(area, zoom: 15)
        await model.loading?.value
        model.show(area, zoom: 8)
        XCTAssertTrue(model.isZoomedOut)
        XCTAssertTrue(model.stops.isEmpty)
        XCTAssertEqual(stopRequests, 1)
        model.show(area, zoom: 15)
        await model.loading?.value
        XCTAssertFalse(model.isZoomedOut)
        XCTAssertEqual(model.stops.count, 30)
    }

    func testFailureKeepsStopsAndCanBeRetried() async {
        model.show(area, zoom: 15)
        await model.loading?.value
        server.replies["/api/v6/map/stops"] = .status(503)
        model.show(GeoArea(south: 52.41, west: 16.90, north: 52.43, east: 16.93), zoom: 15)
        await model.loading?.value
        XCTAssertEqual(model.failure, .server)
        XCTAssertEqual(model.stops.count, 30)
        server.replies = [:]
        model.retry()
        await model.loading?.value
        XCTAssertNil(model.failure)
    }

    func testSheetKeepsThePlaceVisibleUntilTheUserMovesTheMap() {
        model.sheetResized()
        XCTAssertNil(model.target)
        model.select(SampleRoutes.stop, isExactStop: true, minimumZoom: MapModel.placeZoom)
        model.sheetResized()
        XCTAssertEqual(model.target?.number, 2)
        XCTAssertEqual(model.target?.centre, SampleRoutes.stop.position)
        XCTAssertEqual(model.target?.minimumZoom, MapModel.placeZoom)
        model.stopTracking()
        model.sheetResized()
        XCTAssertEqual(model.target?.number, 2)
    }

    func testPointIsNamedWithItsPlusCodeAndTown() async {
        model.select(SampleRoutes.stop, isExactStop: true)
        await model.pick(centre)
        let place = model.selection?.place
        XCTAssertEqual(place?.name, QueryParser.shared.plusCode(point: centre))
        XCTAssertNil(place?.stopId)
        XCTAssertTrue(place?.areaText.contains("Poznań") == true, place?.areaText ?? "")
        XCTAssertEqual(place?.timeZoneId, "Europe/Warsaw")
        XCTAssertEqual(model.target?.centre, centre)
        XCTAssertEqual(model.target?.number, 2)
    }

    func testPointNeedsNoConnection() async {
        server.replies["/api/v1/reverse-geocode"] = .status(500)
        await model.pick(centre)
        XCTAssertEqual(model.selection?.place.name, QueryParser.shared.plusCode(point: centre))
    }

    func testPointInTheSeaIsNoError() async {
        server.replies["/api/v1/reverse-geocode"] = .json("[]")
        await model.pick(GeoPoint(latitude: 55, longitude: 17))
        XCTAssertEqual(model.selection?.place.areaText, "")
    }

    func testMapFollowsTheUserUntilAGesture() async {
        model.userMoved(to: centre)
        XCTAssertNil(model.target)
        await model.locate()
        XCTAssertTrue(model.isTracking)
        XCTAssertNil(model.locating)
        XCTAssertEqual(model.target?.minimumZoom, MapModel.userZoom)
        model.userMoved(to: SampleRoutes.stop.position)
        XCTAssertEqual(model.target?.centre, SampleRoutes.stop.position)
        model.stopTracking()
        model.userMoved(to: centre)
        XCTAssertEqual(model.target?.centre, SampleRoutes.stop.position)
    }

    func testGoStartsHereAndNow() async throws {
        container.journeyDraft.time = .now
        container.journeyDraft.departArrive = .arrive
        model.select(SampleRoutes.stop, isExactStop: true)
        let prepared = await model.go()
        let request = try XCTUnwrap(prepared)
        XCTAssertEqual(request.origin.kind, .currentLocation)
        XCTAssertEqual(request.origin.position, centre)
        XCTAssertEqual(request.destination, SampleRoutes.stop)
        XCTAssertEqual(request.departArrive, .depart)
        XCTAssertNil(request.time)
    }

    func testAreasBeyondThe180thMeridian() {
        XCTAssertEqual(
            GeoArea.visible(south: -10, west: 179, north: 10, east: 181),
            GeoArea(south: -10, west: 179, north: 10, east: -179)
        )
        XCTAssertEqual(
            GeoArea.visible(south: -95, west: -300, north: 95, east: 300),
            GeoArea(south: -90, west: -180, north: 90, east: 180)
        )
    }

    func testCameraIsRemembered() throws {
        let suite = "map-camera-test"
        let defaults = try XCTUnwrap(UserDefaults(suiteName: suite))
        defer { defaults.removePersistentDomain(forName: suite) }
        let camera = MapCamera(centre: GeoPoint(latitude: -33.5, longitude: 151.25), zoom: 12.5)
        SettingsStore(defaults: defaults).mapCamera = camera
        XCTAssertEqual(SettingsStore(defaults: defaults).mapCamera, camera)
    }

    func testMapDarknessFollowsTheSetting() {
        let expected: [(MapAppearance, Bool, Bool)] = [
            (.device, false, false), (.device, true, true), (.light, true, false), (.dark, false, true),
        ]
        for (appearance, isDeviceDark, isDark) in expected {
            container.settings.mapAppearance = appearance
            XCTAssertEqual(container.isMapDark(isDeviceDark: isDeviceDark), isDark)
            XCTAssertTrue(container.mapStyle(isDeviceDark: isDeviceDark).path.hasSuffix(isDark ? "dark" : "bright"))
        }
    }

    func testLinkToMaps() {
        XCTAssertEqual(
            URL.appleMaps(showing: SampleRoutes.stop).absoluteString,
            "https://maps.apple.com/?ll=52.410336,16.914349&q=Most%20Teatralny"
        )
    }

    /// An icon that is missing would leave stops invisible without any error.
    func testMarkersAreDrawn() {
        XCTAssertNotNil(UIImage(named: "stop"))
        XCTAssertEqual(MapImages.stop(.red, isDark: false).size.height, MapImages.stopHeight, accuracy: 0.5)
        let pill = MapImages.selected(platform: "PERON 9", isDark: true).size
        XCTAssertEqual(pill, MapImages.selected(platform: "1", isDark: false).size)
        let ring = MapImages.selected(platform: nil, isDark: false).size
        XCTAssertEqual(ring.width, ring.height)
        XCTAssertEqual(ring.width, pill.width)
        XCTAssertGreaterThan(pill.height, ring.height)
    }
}
