// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

#if DEBUG
import sharedKit

/// Screens that UI tests open directly with `-BimbaOpen`, filled with data that the mock server knows.
@MainActor
enum SampleRoutes {
    static func open(_ screen: String, router: Router, container: AppContainer) {
        if let tab = AppTab(rawValue: screen) {
            router.tab = tab
        } else if screen == "plannedJourney" {
            container.journeyDraft.origin = stop
            container.journeyDraft.destination = address
            router.tab = .journey
        } else if let route = route(screen) {
            router.open(route)
        }
    }

    private static func route(_ screen: String) -> Route? {
        switch screen {
        case "searchResults": .searchResults(text: "Most Teatralny")
        case "stopsNearby": .stopsNearby
        case "departures": .departures(DeparturesInput(stop: stop))
        case "lineGraph": .lineGraph(LineGraphInput(line: line, stop: stop))
        case "journeys": .journeys(JourneyRequest.companion.departingNow(origin: stop, destination: address))
        case "companion": .companion
        case "settings": .settings
        case "about": .about
        default: nil
        }
    }

    static let stop = Place(
        kind: .stop, name: "Most Teatralny", areas: ["Poznań", "Polska"],
        position: GeoPoint(latitude: 52.410336, longitude: 16.914349), timeZoneId: "Europe/Warsaw",
        stopId: "pl-Poznań_5", parentStopId: nil, stopCode: "MT72", level: nil, lineTypes: [.tram, .bus]
    )

    static let address = Place.companion.coordinate(
        name: "9F4RFW4J+CX", position: GeoPoint(latitude: 52.4560, longitude: 16.9300),
        timeZoneId: "Europe/Warsaw"
    )

    static let line = LineInfo(
        routeId: "pl-Poznań_16", name: "16", shortName: "16", type: .tram,
        colour: RgbColour(red: 0x44, green: 0x00, blue: 0x99)
    )
}
#endif
