// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import Foundation
import Observation
import sharedKit

/// What the Map tab shows: stops in the visible area, the chosen place and where the map should go.
@MainActor @Observable
final class MapModel {
    /// A place chosen on the map or in its search.
    struct Selection: Equatable {
        var place: Place
        /// Markers stand for single platforms, found stops for all of them.
        let isExactStop: Bool
    }

    /// A move that the map should make. A new number makes it happen again.
    struct Target: Equatable {
        let number: Int
        let centre: GeoPoint
        /// Zooms in to at least this level, or not at all when nil.
        let minimumZoom: Double?
    }

    /// Looking for the user after a touch on the location button.
    enum Locating: Equatable {
        case waiting, failed
    }

    /// The server cuts larger areas, so below this zoom stops would fill only the middle of the map.
    static let minimumZoom = 11.0
    static let placeZoom = 17.0
    static let userZoom = 15.0

    private(set) var stops: [Place] = []
    private(set) var isLoading = false
    private(set) var failure: ErrorKind?
    private(set) var isZoomedOut = false
    private(set) var selection: Selection?
    private(set) var target: Target?
    private(set) var locating: Locating?
    /// Whether the map follows the user until the next gesture.
    private(set) var isTracking = false
    /// Loads the style of the map again after that has failed.
    var reloadMap: (() -> Void)?

    /// Whether the user has not moved the map away from the chosen place.
    @ObservationIgnored private var showsSelection = false
    @ObservationIgnored private let container: AppContainer
    @ObservationIgnored private var area: GeoArea?
    @ObservationIgnored private(set) var loading: Task<Void, Never>?

    init(container: AppContainer) {
        self.container = container
    }

    /// Loads the stops of the visible area, unless they are there already.
    func show(_ visible: GeoArea, zoom: Double) {
        isZoomedOut = zoom < Self.minimumZoom
        guard !isZoomedOut else {
            loading?.cancel()
            (area, stops, failure, isLoading) = (nil, [], nil, false)
            return
        }
        guard visible != area else { return }
        area = visible
        load()
    }

    func retry() {
        reloadMap?()
        if area != nil { load() }
    }

    private func load() {
        guard let area else { return }
        loading?.cancel()
        isLoading = true
        loading = Task {
            let result = await Loadable.from { try await container.motis.stopsIn(area: area) }
            guard let result, !Task.isCancelled else { return }
            isLoading = false
            switch result {
            case let .loaded(new): (stops, failure) = (new, nil)
            case let .failed(kind): failure = kind
            case .loading: break
            }
        }
    }

    func select(_ place: Place, isExactStop: Bool, minimumZoom: Double? = nil) {
        isTracking = false
        showsSelection = true
        selection = Selection(place: place, isExactStop: isExactStop)
        move(to: place.position, minimumZoom: minimumZoom)
    }

    /// Moves the chosen place back into the part of the map that the sheet leaves visible.
    func sheetResized() {
        guard showsSelection, let selection else { return }
        move(to: selection.place.position, minimumZoom: target?.minimumZoom)
    }

    func deselect() {
        selection = nil
    }

    /// Chooses a bare point, named with its plus code. Its town and time zone follow when they are known.
    func pick(_ position: GeoPoint) async {
        let point = Place.companion.coordinate(
            name: QueryParser.shared.plusCode(point: position), position: position,
            timeZoneId: TimeZone.current.identifier
        )
        select(point, isExactStop: false)
        guard let place = try? await container.motis.placeAt(position: position) else { return }
        if selection?.place == point { selection?.place = place }
    }

    /// Moves to the user and follows them, asking for permission first if needed.
    func locate() async {
        guard locating != .waiting else { return }
        locating = .waiting
        guard let position = await container.location.currentPosition() else {
            locating = .failed
            return
        }
        locating = nil
        isTracking = true
        move(to: position, minimumZoom: Self.userZoom)
    }

    func dismissLocating() {
        locating = nil
    }

    func userMoved(to position: GeoPoint?) {
        if isTracking, let position { move(to: position, minimumZoom: nil) }
    }

    /// The user moved the map themselves.
    func stopTracking() {
        isTracking = false
        showsSelection = false
    }

    /// Prepares a journey from here to the chosen place. Without a position the user fills in the origin.
    func go() async -> JourneyRequest? {
        guard let place = selection?.place else { return nil }
        let position = await container.location.currentPosition(timeout: 15)
        let draft = container.journeyDraft
        draft.origin = position.map {
            Place.companion.currentLocation(position: $0, timeZoneId: TimeZone.current.identifier)
        }
        draft.destination = place
        draft.departArrive = .depart
        draft.time = nil
        return draft.request
    }

    private func move(to centre: GeoPoint, minimumZoom: Double?) {
        target = Target(number: (target?.number ?? 0) + 1, centre: centre, minimumZoom: minimumZoom)
    }
}

extension GeoArea {
    /// An area whose longitudes may lie beyond the 180th meridian, as maps report them.
    static func visible(south: Double, west: Double, north: Double, east: Double) -> GeoArea {
        guard east - west < 360 else {
            return GeoArea(south: max(south, -90), west: -180, north: min(north, 90), east: 180)
        }
        return GeoArea(
            south: max(south, -90), west: normalised(west), north: min(north, 90), east: normalised(east)
        )
    }

    private static func normalised(_ longitude: Double) -> Double {
        let rest = (longitude + 180).truncatingRemainder(dividingBy: 360)
        return (rest < 0 ? rest + 360 : rest) - 180
    }
}
