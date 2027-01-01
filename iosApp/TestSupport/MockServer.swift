// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import Foundation
import Network

/// A server on this device that answers like MOTIS, OpenFreeMap and the crowdsourcing service.
///
/// It replays the files in `Fixtures`, with all times moved so that they were recorded just now.
/// Change single answers with `replies`, for example to test an error:
///
///     server.replies["/api/v6/stoptimes"] = .status(500)
///
/// The app uses it when started with `-BimbaMockServer` and `address`.
final class MockServer: @unchecked Sendable {
    enum Reply {
        /// A file from `Fixtures`, such as `plan.json`.
        case fixture(String)
        case json(String)
        case status(Int)
        /// Never answers, to keep a screen in its loading state.
        case silence
    }

    struct Request {
        let method: String
        let path: String
        let query: [String: String]
        let userAgent: String
        let body: String
    }

    private let listener: NWListener
    private let queue = DispatchQueue(label: "MockServer", attributes: .concurrent)
    private let lock = NSLock()
    private var ownReplies: [String: Reply] = [:]
    private var received: [Request] = []
    private var pending: [NWConnection] = []
    private var port: UInt16 = 0

    /// Starts on a free port and waits until it accepts connections.
    init() throws {
        listener = try NWListener(using: .tcp, on: .any)
        let ready = DispatchSemaphore(value: 0)
        listener.stateUpdateHandler = { state in
            switch state {
            case .ready, .failed: ready.signal()
            default: break
            }
        }
        listener.newConnectionHandler = { [weak self] connection in
            guard let self else { return connection.cancel() }
            connection.start(queue: queue)
            receive(on: connection, buffer: Data())
        }
        listener.start(queue: queue)
        guard ready.wait(timeout: .now() + 10) == .success, let port = listener.port?.rawValue, port != 0 else {
            throw URLError(.cannotConnectToHost)
        }
        self.port = port
    }

    var address: String { "http://localhost:\(port)" }

    /// Answers that replace the recorded ones, by path.
    var replies: [String: Reply] {
        get { lock.withLock { ownReplies } }
        set { lock.withLock { ownReplies = newValue } }
    }

    /// Everything that the app asked for, oldest first.
    var requests: [Request] { lock.withLock { received } }

    func stop() {
        listener.cancel()
        lock.withLock {
            pending.forEach { $0.cancel() }
            pending = []
        }
    }

    private func receive(on connection: NWConnection, buffer: Data) {
        connection.receive(minimumIncompleteLength: 1, maximumLength: 65536) { [weak self] data, _, isComplete, error in
            guard let self else { return connection.cancel() }
            let buffer = buffer + (data ?? Data())
            if let request = Self.parse(buffer) {
                answer(request, on: connection)
            } else if isComplete || error != nil {
                connection.cancel()
            } else {
                receive(on: connection, buffer: buffer)
            }
        }
    }

    /// The request in `data`, or nil while a part of it is missing. Ktor writes spaces as `+`.
    private static func parse(_ data: Data) -> Request? {
        guard let end = data.range(of: Data("\r\n\r\n".utf8)) else { return nil }
        let head = String(decoding: data[..<end.lowerBound], as: UTF8.self).components(separatedBy: "\r\n")
        let start = head[0].split(separator: " ")
        guard start.count == 3,
              let url = URLComponents(string: start[1].replacingOccurrences(of: "+", with: "%20"))
        else { return nil }
        var headers: [String: String] = [:]
        for line in head.dropFirst() {
            let parts = line.split(separator: ":", maxSplits: 1)
            guard parts.count == 2 else { continue }
            headers[parts[0].lowercased()] = parts[1].trimmingCharacters(in: .whitespaces)
        }
        let body = data[end.upperBound...]
        guard body.count >= Int(headers["content-length"] ?? "0") ?? 0 else { return nil }
        return Request(
            method: String(start[0]), path: url.path,
            query: Dictionary((url.queryItems ?? []).map { ($0.name, $0.value ?? "") }) { first, _ in first },
            userAgent: headers["user-agent"] ?? "", body: String(decoding: body, as: UTF8.self)
        )
    }

    private func answer(_ request: Request, on connection: NWConnection) {
        let own = lock.withLock {
            received.append(request)
            return ownReplies[request.path]
        }
        switch own ?? Self.recorded(for: request) {
        case let .fixture(name):
            guard let content = Self.fixture(name) else { return send(404, Data(), name, on: connection) }
            send(200, name.hasSuffix(".json") ? prepared(content) : content, name, on: connection)
        case let .json(text):
            send(200, Data(text.utf8), ".json", on: connection)
        case let .status(code):
            send(code, Data("{}".utf8), ".json", on: connection)
        case .silence:
            lock.withLock { pending.append(connection) }
        }
    }

    private static func recorded(for request: Request) -> Reply {
        switch request.path {
        case "/api/v1/geocode": .fixture("geocode.json")
        case "/api/v1/reverse-geocode": .fixture("reverse-geocode.json")
        case "/api/v6/map/stops": .fixture("stops.json")
        case "/api/v6/stoptimes":
            .fixture(request.query["pageCursor"] == nil ? "stoptimes.json" : "stoptimes-later.json")
        case "/api/v6/plan": .fixture("plan.json")
        case "/api/v6/trip": .fixture("trip.json")
        case "/api/experimental/map/routes": .fixture("routes.json")
        case "/api/experimental/map/route-details":
            .fixture("route-details-\(request.query["routeIdx"] ?? "").json")
        case "/styles/bright": .fixture("style-bright.json")
        case "/styles/dark": .fixture("style-dark.json")
        case "/crowdsourcing": .json("{}")
        case let path where path.hasPrefix("/tiles/"): .fixture("tile.png")
        default: .status(404)
        }
    }

    private func send(_ status: Int, _ body: Data, _ name: String, on connection: NWConnection) {
        let type = name.hasSuffix(".png") ? "image/png" : "application/json"
        let head = "HTTP/1.1 \(status) Mock\r\nContent-Type: \(type)\r\nContent-Length: \(body.count)\r\n"
            + "Connection: close\r\n\r\n"
        connection.send(content: Data(head.utf8) + body, completion: .contentProcessed { _ in connection.cancel() })
    }

    static func fixture(_ name: String) -> Data? {
        Bundle(for: MockServer.self).url(forResource: name, withExtension: nil).flatMap { try? Data(contentsOf: $0) }
    }

    /// Fills in the address of this server and moves the times by whole minutes.
    private func prepared(_ content: Data) -> Data {
        let text = String(decoding: content, as: UTF8.self).replacing("{server}", with: address)
        let shift = Self.minutesSinceRecording * 60
        return Data(text.replacing(#/"(\d{4}-\d\d-\d\dT\d\d:\d\d:\d\dZ)"/#) { match in
            guard let time = try? Date(String(match.1), strategy: .iso8601) else { return String(match.0) }
            return "\"\(time.addingTimeInterval(shift).formatted(.iso8601))\""
        }.utf8)
    }

    private static let recordingTime: Date = {
        let recording = fixture("recording.json").flatMap { try? JSONDecoder().decode([String: String].self, from: $0) }
        return recording?["time"].flatMap { try? Date($0, strategy: .iso8601) } ?? .now
    }()

    private static var minutesSinceRecording: TimeInterval {
        (Date.now.timeIntervalSince(recordingTime) / 60).rounded(.down)
    }
}
