// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

@testable import Bimba
import CoreLocation
import sharedKit
import XCTest

/// The companion with the real reducer, network and storage, but with fakes for what iOS provides.
@MainActor
final class CompanionSessionTests: XCTestCase {
    private var server: MockServer!
    private var container: AppContainer!
    private var world: FakeWorld!
    private var session: CompanionSession!
    private var simulation: SimulatedJourney!
    private var journey: Journey!

    override func setUp() async throws {
        let start = Date(timeIntervalSince1970: (Date.now.timeIntervalSince1970).rounded())
        simulation = SimulatedJourney(start: start)
        server = try MockServer()
        server.replies["/api/v6/plan"] = .json(simulation.plan)
        server.replies["/api/v6/trip"] = .json(simulation.trip)
        container = AppContainer.make(options: LaunchOptions(arguments: [
            "-BimbaMockServer", server.address, "-BimbaLocation", "52.408,16.912",
        ]))
        world = FakeWorld(now: start)
        session = CompanionSession(container: container, services: world.services(container))
        let request = JourneyRequest.companion.departingNow(origin: SampleRoutes.address, destination: SampleRoutes.address)
        let page = try await container.motis.planJourneys(request: request)
        journey = try XCTUnwrap(page.journeys.first)
    }

    override func tearDown() async throws {
        session.stop()
        server.stop()
    }

    private func walk(_ points: [CLLocationCoordinate2D]) {
        points.forEach { world.location.move(to: $0) }
    }

    private func wait(_ seconds: TimeInterval, tick: Bool = true) {
        world.now = simulation.start.addingTimeInterval(seconds)
        if tick { session.tick() }
    }

    /// Waits until a download that runs beside the test is done.
    private func until(_ what: String, _ condition: () -> Bool) async throws {
        for _ in 0..<100 where !condition() { try await Task.sleep(for: .milliseconds(50)) }
        XCTAssertTrue(condition(), what)
    }

    func testEndsHaveTheNamesThatWereAskedFor() {
        XCTAssertEqual(journey.legs.first?.origin.place.name, SampleRoutes.address.name)
        XCTAssertEqual(journey.legs.last?.destination.place.name, SampleRoutes.address.name)
    }

    func testWholeJourney() async throws {
        container.settings.stopAnnouncements = .every
        container.settings.agreeToSharePosition()
        session.start(journey)
        XCTAssertTrue(world.location.isRunning)
        XCTAssertEqual(session.state?.phaseAt(nowMilliseconds: world.now.milliseconds), .walking)
        XCTAssertTrue(world.speech.last.contains("Most Teatralny"), world.speech.last)
        XCTAssertEqual(
            world.reminders.notices.map(\.id), ["leg-1-penultimate", "leg-1-alight"],
            "it is too late for the reminder two minutes before boarding"
        )

        world.location.move(to: SimulatedJourney.walkToStop[1])
        XCTAssertEqual(session.state?.stepIndex, 1)
        XCTAssertTrue(world.speech.last.contains("turn right"), world.speech.last)
        walk([SimulatedJourney.walkToStop[2], SimulatedJourney.walkToStop[3]])
        XCTAssertEqual(session.state?.legIndex, 1)
        XCTAssertEqual(session.state?.phaseAt(nowMilliseconds: world.now.milliseconds), .waiting)
        XCTAssertTrue(world.speech.last.contains("99"), world.speech.last)
        XCTAssertEqual(world.activity.content?.lineName, "99")
        XCTAssertEqual(world.activity.content?.countdownTo, simulation.start.addingTimeInterval(simulation.departure))
        try await until("the trip is refreshed") { session.trip?.tripId == SimulatedJourney.tripId }

        wait(simulation.departure + 1)
        XCTAssertEqual(session.state?.phaseAt(nowMilliseconds: world.now.milliseconds), .riding)
        XCTAssertTrue(world.uploads.isEmpty)
        for index in 1..<SimulatedJourney.stops.count {
            let stop = SimulatedJourney.stops[index]
            wait(simulation.call(index) - 1, tick: false)
            world.location.move(to: stop.position)
            XCTAssertEqual(session.state?.currentStop?.place.name, stop.name)
            XCTAssertTrue(world.speech.last.contains(stop.name), world.speech.last)
            XCTAssertTrue(session.isSharingPosition)
        }
        try await until("positions are shared") { world.uploads.count == 3 }
        XCTAssertEqual(Set(world.uploads.map(\.tripId)), [SimulatedJourney.tripId])

        wait(simulation.arrival + 1)
        XCTAssertEqual(session.state?.legIndex, 2)
        XCTAssertFalse(session.isSharingPosition)
        walk(Array(SimulatedJourney.walkToEnd.dropFirst()))
        XCTAssertNil(session.state)
        XCTAssertTrue(session.hasArrived)
        assertNothingRuns()
    }

    func testStopEndsEverything() async throws {
        session.start(journey)
        XCTAssertNotNil(world.storage.text)
        session.stop()
        XCTAssertNil(session.journey)
        XCTAssertFalse(session.hasArrived)
        assertNothingRuns()
        let spoken = world.speech.said.count
        world.location.move(to: SimulatedJourney.walkToStop[1])
        session.tick()
        session.next()
        try await Task.sleep(for: .milliseconds(300))
        XCTAssertEqual(world.speech.said.count, spoken)
        XCTAssertNil(session.position)
        assertNothingRuns()
    }

    private func assertNothingRuns(file: StaticString = #filePath, line: UInt = #line) {
        XCTAssertFalse(world.location.isRunning, "location", file: file, line: line)
        XCTAssertFalse(world.speech.isSpeaking, "speech", file: file, line: line)
        XCTAssertTrue(world.reminders.notices.isEmpty, "reminders", file: file, line: line)
        XCTAssertNil(world.activity.content, "Live Activity", file: file, line: line)
        XCTAssertNil(world.storage.text, "saved state", file: file, line: line)
    }

    func testStopFromTheLiveActivity() async {
        session.start(journey)
        await CompanionControl.stop()
        XCTAssertNil(session.journey)
        assertNothingRuns()
    }

    func testResumesAfterRelaunch() throws {
        session.start(journey)
        walk([SimulatedJourney.walkToStop[1]])
        let other = FakeWorld(now: world.now)
        other.storage.text = world.storage.text
        let relaunched = CompanionSession(container: container, services: other.services(container))
        relaunched.resume()
        XCTAssertEqual(relaunched.state?.stepIndex, 1)
        XCTAssertEqual(relaunched.journey, journey)
        XCTAssertTrue(other.location.isRunning)
        XCTAssertTrue(other.speech.said.isEmpty)
        relaunched.stop()
        XCTAssertNil(other.storage.text)
    }

    func testForgetsAnOldOrDamagedJourney() {
        session.start(journey)
        let saved = world.storage.text
        for (text, delay) in [(saved, 24 * 3600.0), ("damaged", 0)] {
            let other = FakeWorld(now: world.now.addingTimeInterval(delay))
            other.storage.text = text
            let relaunched = CompanionSession(container: container, services: other.services(container))
            relaunched.resume()
            XCTAssertNil(relaunched.journey)
            XCTAssertNil(other.storage.text)
            XCTAssertFalse(other.location.isRunning)
        }
    }

    func testEndsByItselfLongAfterTheArrival() {
        session.start(journey)
        wait(simulation.arrival + 3600)
        XCTAssertNotNil(session.journey)
        wait(simulation.arrival + 4 * 3600)
        XCTAssertNil(session.journey)
        assertNothingRuns()
    }

    func testSilentSettings() {
        container.settings.stepAnnouncements = .none
        container.settings.stopAnnouncements = .none
        session.start(journey)
        walk(SimulatedJourney.walkToStop)
        wait(simulation.call(2))
        session.next()
        XCTAssertTrue(world.speech.said.isEmpty, world.speech.last)
    }

    func testChangedSettingsApplyAtOnce() {
        session.start(journey)
        let count = world.speech.said.count
        container.settings.stepAnnouncements = .none
        session.next()
        XCTAssertEqual(session.state?.stepIndex, 1)
        XCTAssertEqual(world.speech.said.count, count)
    }

    func testSharesNothingWithoutConsent() async throws {
        session.start(journey)
        walk(SimulatedJourney.walkToStop)
        wait(simulation.call(1))
        world.location.move(to: SimulatedJourney.stops[1].position)
        XCTAssertFalse(session.isSharingPosition)
        container.settings.agreeToSharePosition()
        world.location.move(to: SimulatedJourney.stops[1].position)
        XCTAssertTrue(session.isSharingPosition)
        container.settings.stopSharingPosition()
        XCTAssertFalse(session.isSharingPosition)
        wait(simulation.call(2))
        world.location.move(to: SimulatedJourney.stops[2].position)
        try await Task.sleep(for: .milliseconds(300))
        XCTAssertLessThanOrEqual(world.uploads.count, 1)
    }

    func testButtons() {
        session.start(journey)
        session.next()
        XCTAssertEqual(session.state?.stepIndex, 1)
        session.previous()
        XCTAssertEqual(session.state?.stepIndex, 0)
        session.skipLeg()
        XCTAssertEqual(session.state?.legIndex, 1)
        session.skipLeg()
        session.skipLeg()
        XCTAssertNil(session.journey)
    }

    func testFailedRefreshIsShownAndRecovers() async throws {
        server.replies["/api/v6/trip"] = .status(503)
        session.start(journey)
        try await until("the failure is known") { session.refreshError == .server }
        XCTAssertNotNil(session.journey)
        server.replies["/api/v6/trip"] = .json(simulation.trip)
        wait(40)
        try await until("the next refresh works") { session.refreshError == nil && session.trip != nil }
    }

    func testStartingAgainReplacesTheJourney() {
        session.start(journey)
        session.skipLeg()
        session.start(journey)
        XCTAssertEqual(session.state?.legIndex, 0)
        XCTAssertTrue(world.location.isRunning)
        XCTAssertNotNil(world.activity.content)
    }

    func testOpeningANotificationAsksForTheScreen() {
        XCTAssertEqual(session.screenRequests, 0)
        world.reminders.onOpen?()
        XCTAssertEqual(session.screenRequests, 1)
    }

    func testLiveActivityContent() throws {
        session.start(journey)
        let walking = try XCTUnwrap(world.activity.content)
        XCTAssertEqual(walking.iconName, "walk_black")
        XCTAssertNil(walking.fill)
        XCTAssertEqual(walking.segments.count, 3)
        XCTAssertEqual(walking.segments.reduce(0) { $0 + $1.share }, 1, accuracy: 0.001)
        XCTAssertEqual(walking.segments[1].colour, 0x3cdbc0)
        XCTAssertTrue(walking.title.contains("Most Teatralny"), walking.title)
        XCTAssertEqual(walking.destination, SampleRoutes.address.name)
        XCTAssertLessThan(try JSONEncoder().encode(walking).count, 4096)
    }

    func testStorageKeepsOneFilePerServer() {
        let storage = CompanionStorage(server: "http://localhost:1")
        storage.save("text")
        XCTAssertEqual(CompanionStorage(server: "http://localhost:1").load(), "text")
        XCTAssertNil(CompanionStorage(server: "http://localhost:2").load())
        storage.remove()
        XCTAssertNil(storage.load())
    }
}

/// Stands in for location, speech, notifications, the Live Activity and the saved file.
@MainActor
final class FakeWorld {
    let location = Location()
    let speech = Speech()
    let reminders = Reminders()
    let activity = LiveActivity()
    let storage = Storage()
    var now: Date
    private(set) var uploads: [(tripId: String, position: GeoPoint)] = []

    init(now: Date) {
        self.now = now
    }

    func services(_ container: AppContainer) -> CompanionServices {
        CompanionServices(
            location: location, speech: speech, reminders: reminders, activity: activity, storage: storage,
            trip: { try await container.motis.trip(tripId: $0) },
            upload: { [weak self] tripId, position in
                await MainActor.run { self?.uploads.append((tripId, position)) }
            },
            now: { [unowned self] in now }
        )
    }

    final class Location: CompanionLocating {
        var onPosition: ((GeoPoint) -> Void)?
        private(set) var isRunning = false

        func start() { isRunning = true }
        func stop() { isRunning = false }
        func move(to position: CLLocationCoordinate2D) { onPosition?(GeoPoint(position)) }
    }

    final class Speech: CompanionSpeaking {
        private(set) var said: [String] = []
        private(set) var isSpeaking = false
        var last: String { said.last ?? "" }

        func say(_ parts: [Strings.Segment], stopLanguage: String?) {
            said.append(parts.map(\.text).joined())
            isSpeaking = true
        }

        func stop() { isSpeaking = false }
    }

    final class Reminders: CompanionReminding {
        var onOpen: (() -> Void)?
        private(set) var notices: [CompanionNotice] = []

        func requestPermission() async {}
        func schedule(_ notices: [CompanionNotice]) { self.notices = notices }
        func removeAll() { notices = [] }
    }

    final class LiveActivity: CompanionActivityShowing {
        private(set) var content: CompanionAttributes.ContentState?

        func show(_ content: CompanionAttributes.ContentState) { self.content = content }
        func end() -> Task<Void, Never> {
            content = nil
            return Task {}
        }
    }

    final class Storage: CompanionStoring {
        var text: String?

        func load() -> String? { text }
        func save(_ text: String) { self.text = text }
        func remove() { text = nil }
    }
}
