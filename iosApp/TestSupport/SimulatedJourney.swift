// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import CoreLocation
import Foundation

/// A short journey in Poznań that tests can travel from beginning to end: a walk with three steps to
/// Most Teatralny, tram 99 for three stops, and a walk to the destination.
///
/// Times are relative to `start`, so that the journey can take place in real time.
struct SimulatedJourney {
    let start: Date
    /// Seconds from `start` to the departure of the tram.
    var departure: TimeInterval = 120
    /// Seconds between stops.
    var interval: TimeInterval = 30

    static let tripId = "simulated-trip"
    static let walkToStop = [
        point(52.4080, 16.9120), point(52.4090, 16.9120), point(52.4090, 16.9140), point(52.4100, 16.9140),
    ]
    static let stops: [(name: String, position: CLLocationCoordinate2D)] = [
        ("Most Teatralny", point(52.4100, 16.9140)), ("Słowiańska", point(52.4140, 16.9140)),
        ("Nad Wierzbakiem", point(52.4180, 16.9140)), ("Kurpińskiego", point(52.4220, 16.9140)),
    ]
    static let walkToEnd = [point(52.4220, 16.9140), point(52.4220, 16.9160), point(52.4230, 16.9160)]

    /// Seconds from `start` to the arrival of the tram.
    var arrival: TimeInterval { departure + interval * Double(Self.stops.count - 1) }

    /// When the tram calls at a stop, in seconds from `start`.
    func call(_ index: Int) -> TimeInterval { departure + interval * Double(index) }

    /// The answer to a search for journeys.
    var plan: String {
        let end = arrival + 120
        let legs = [
            walk(
                Self.walkToStop, from: place("START", Self.walkToStop[0]), to: stop(0),
                time: (0, departure - 10), directions: ["CONTINUE", "RIGHT", "LEFT"]
            ),
            tram(calls: Self.stops.indices.map { stop($0) }),
            walk(
                Self.walkToEnd, from: stop(3), to: place("END", Self.walkToEnd[2]), time: (arrival, end),
                directions: ["RIGHT", "LEFT"]
            ),
        ]
        return json([
            "requestParameters": [:] as [String: String], "debugOutput": [:] as [String: Int],
            "from": place("START", Self.walkToStop[0]), "to": place("END", Self.walkToEnd[2]),
            "direct": [] as [String], "previousPageCursor": "", "nextPageCursor": "",
            "itineraries": [[
                "id": "simulated", "duration": Int(end), "startTime": time(0), "endTime": time(end),
                "transfers": 0, "legs": legs,
            ] as [String: Any]],
        ])
    }

    /// The answer to a request for the trip of the tram.
    var trip: String {
        let leg = tram(calls: Self.stops.indices.map { stop($0) })
        return json([
            "id": "trip", "duration": Int(arrival - departure), "startTime": time(departure),
            "endTime": time(arrival), "transfers": 0, "legs": [leg],
        ])
    }

    private func tram(calls: [[String: Any]]) -> [String: Any] {
        leg("TRAM", from: calls[0], to: calls[calls.count - 1], time: (departure, arrival), shape: Self.tramShape)
            .merging([
                "intermediateStops": Array(calls[1..<(calls.count - 1)]), "tripId": Self.tripId,
                "routeId": "simulated-route", "routeShortName": "99", "displayName": "99",
                "headsign": "Os. Sobieskiego", "routeColor": "3cdbc0", "routeTextColor": "000000",
                "routeType": 0, "agencyName": "Test", "realTime": true, "scheduled": true,
            ]) { $1 }
    }

    /// More points than stops, as the app does not trust coarser shapes.
    private static let tramShape = (0...12).map { point(52.4100 + 0.001 * Double($0), 16.9140) }

    private func walk(
        _ points: [CLLocationCoordinate2D], from: [String: Any], to: [String: Any],
        time: (TimeInterval, TimeInterval), directions: [String]
    ) -> [String: Any] {
        let steps = directions.enumerated().map { index, direction in
            [
                "relativeDirection": direction, "distance": 110.0, "fromLevel": 0.0, "toLevel": 0.0,
                "polyline": Self.encoded([points[index], points[index + 1]]), "streetName": "Street \(index + 1)",
                "exit": "", "stayOn": false, "area": false,
            ] as [String: Any]
        }
        return leg("WALK", from: from, to: to, time: time, shape: points)
            .merging(["distance": 110.0 * Double(steps.count), "steps": steps]) { $1 }
    }

    private func leg(
        _ mode: String, from: [String: Any], to: [String: Any], time span: (TimeInterval, TimeInterval),
        shape: [CLLocationCoordinate2D]
    ) -> [String: Any] {
        [
            "mode": mode, "from": from, "to": to, "duration": Int(span.1 - span.0),
            "startTime": time(span.0), "endTime": time(span.1), "scheduledStartTime": time(span.0),
            "scheduledEndTime": time(span.1), "realTime": false, "scheduled": false,
            "legGeometry": Self.encoded(shape),
        ]
    }

    private func place(_ name: String, _ position: CLLocationCoordinate2D) -> [String: Any] {
        ["name": name, "lat": position.latitude, "lon": position.longitude, "vertexType": "NORMAL"]
    }

    private func stop(_ index: Int) -> [String: Any] {
        let stop = Self.stops[index]
        let moment = time(call(index))
        return place(stop.name, stop.position).merging([
            "stopId": "simulated-\(index)", "tz": "Europe/Warsaw", "vertexType": "TRANSIT",
            "arrival": moment, "departure": moment, "scheduledArrival": moment, "scheduledDeparture": moment,
            "pickupType": "NORMAL", "dropoffType": "NORMAL",
        ]) { $1 }
    }

    private func time(_ seconds: TimeInterval) -> String {
        start.addingTimeInterval(seconds).formatted(.iso8601)
    }

    private func json(_ object: [String: Any]) -> String {
        guard let data = try? JSONSerialization.data(withJSONObject: object) else { return "" }
        return String(decoding: data, as: UTF8.self)
    }

    private static func point(_ latitude: Double, _ longitude: Double) -> CLLocationCoordinate2D {
        CLLocationCoordinate2D(latitude: latitude, longitude: longitude)
    }

    /// Google's polyline format with six decimals, as MOTIS sends it.
    private static func encoded(_ points: [CLLocationCoordinate2D]) -> [String: Any] {
        var text = ""
        var previous = (latitude: 0, longitude: 0)
        func append(_ difference: Int) {
            var rest = difference < 0 ? ~(difference << 1) : difference << 1
            while rest >= 0x20 {
                text.unicodeScalars.append(UnicodeScalar(UInt8(rest & 0x1f | 0x20) + 63))
                rest >>= 5
            }
            text.unicodeScalars.append(UnicodeScalar(UInt8(rest) + 63))
        }
        for point in points {
            let next = (Int((point.latitude * 1e6).rounded()), Int((point.longitude * 1e6).rounded()))
            append(next.0 - previous.latitude)
            append(next.1 - previous.longitude)
            previous = next
        }
        return ["points": text, "precision": 6, "length": points.count]
    }
}
