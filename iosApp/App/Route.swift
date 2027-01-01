// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import sharedKit

/// Top-level screens, in the order of the floating bar.
enum AppTab: String, CaseIterable, Identifiable {
    case map, search, favourites, journey

    var id: String { rawValue }

    var title: String {
        switch self {
        case .map: Strings.text("title_map")
        case .search: Strings.text("title_search")
        case .favourites: Strings.text("title_favourites")
        case .journey: Strings.text("title_journey")
        }
    }

    func iconName(isSelected: Bool) -> String {
        switch self {
        case .map: isSelected ? "map_black" : "map_outline"
        case .search: "search"
        case .favourites: isSelected ? "favourite_full" : "favourite_empty"
        case .journey: isSelected ? "journey_black" : "journey_outline"
        }
    }
}

/// Screens that open on top of a tab. Show one with `Router.open`.
enum Route: Hashable {
    /// Everything that matches a typed text: a name, coordinates or a plus code.
    case searchResults(text: String)
    case stopsNearby
    /// Stops around a place that is not a stop itself, such as an address.
    case stopsNear(Place)
    case departures(DeparturesInput)
    case lineGraph(LineGraphInput)
    case journeys(JourneyRequest)
    /// The running companion. Start it with `AppContainer.companion` before opening this.
    case companion
    case settings
    case about
}

/// What a departure board shows at first.
struct DeparturesInput: Hashable {
    /// Must be a stop, as only stops have departures.
    let stop: Place
    /// Leaves out other platforms and stops with a similar name.
    var isExactStop = false
    /// Short names of the lines to show, or empty for all.
    var lineNames: [String] = []
    var platforms: [String] = []
}

/// The line whose stops to draw, and the stop from which the user came.
struct LineGraphInput: Hashable {
    let line: LineInfo
    let stop: Place
}
