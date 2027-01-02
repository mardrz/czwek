// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

@testable import Bimba
import Foundation
import sharedKit

/// Departures made up for tests, without a server.
enum TestDepartures {
    static let zone = "Europe/Warsaw"

    static func stop(_ id: String, name: String = "Most Teatralny") -> Place {
        Place(
            kind: .stop, name: name, areas: [], position: GeoPoint(latitude: 52.41, longitude: 16.91),
            timeZoneId: zone, stopId: id, parentStopId: nil, stopCode: nil, level: nil, lineTypes: []
        )
    }

    /// A departure of a tram `minutes` after `start`, late by `delay` minutes.
    static func departure(
        _ line: String, in minutes: Int, delay: Int = 0, platform: String? = nil, stopId: String = "stop",
        headsign: String = "Franowo", stay: Int = 0, isCancelled: Bool = false, start: Date = .now
    ) -> Departure {
        func time(_ minutes: Int) -> ZonedTime {
            ZonedTime(epochMilliseconds: start.milliseconds + Int64(minutes) * 60000, timeZoneId: zone)
        }
        let call = StopCall(
            place: stop(stopId), arrival: time(minutes + delay - stay), scheduledArrival: time(minutes - stay),
            departure: time(minutes + delay), scheduledDeparture: time(minutes), platform: platform,
            scheduledPlatform: platform, boarding: .possible, isRealtime: delay != 0, isCancelled: isCancelled,
            alerts: []
        )
        return Departure(
            id: "\(line)@\(minutes)", tripId: "\(line)@\(minutes)", call: call,
            line: LineInfo(
                routeId: "test_\(line)", name: line, shortName: line, type: .tram,
                colour: RgbColour(red: 0, green: 0x66, blue: 0xcc)
            ),
            headsign: headsign, agencyName: "ZTM", destination: stop("end", name: headsign),
            isCancelled: isCancelled, areBikesAllowed: false, isWheelchairAccessible: false
        )
    }

    static func board(_ departures: [Departure], next: String? = nil) -> DepartureBoard {
        DepartureBoard(
            stop: stop("stop"), departures: departures, previousPageCursor: nil, nextPageCursor: next
        )
    }

    static func offline() -> Error {
        URLError(.notConnectedToInternet)
    }
}

/// Answers requests for departures by page cursor, and remembers them.
@MainActor
final class DeparturesStub {
    var boards: [String?: DepartureBoard] = [:]
    var error: Error?
    /// Keeps the answer to the next request back until `release` is called.
    var holdsNextAnswer = false
    private(set) var requests: [DeparturesRequest] = []
    private var held: CheckedContinuation<Void, Never>?

    func release() {
        held?.resume()
        held = nil
    }

    func fetch(_ request: DeparturesRequest) async throws -> DepartureBoard {
        requests.append(request)
        if holdsNextAnswer {
            holdsNextAnswer = false
            await withCheckedContinuation { held = $0 }
        }
        if let error { throw error }
        return boards[request.pageCursor] ?? TestDepartures.board([])
    }
}
