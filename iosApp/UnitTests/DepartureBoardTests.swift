// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

@testable import Bimba
import sharedKit
import XCTest

@MainActor
final class DepartureBoardTests: XCTestCase {
    private var stub: DeparturesStub!

    override func setUp() async throws {
        stub = DeparturesStub()
    }

    private func model(lines: [String] = [], platforms: [String] = [], isExact: Bool = false) -> DepartureBoardModel {
        let input = DeparturesInput(
            stop: TestDepartures.stop("stop"), isExactStop: isExact, lineNames: lines, platforms: platforms
        )
        return DepartureBoardModel(input: input) { [stub] in try await stub!.fetch($0) }
    }

    private func names(_ model: DepartureBoardModel) -> [String] {
        model.departures.map(\.id)
    }

    func testPagesAreJoinedWithoutRepetitions() async {
        stub.boards[nil] = TestDepartures.board(
            [TestDepartures.departure("9", in: 1), TestDepartures.departure("16", in: 2)], next: "b"
        )
        stub.boards["b"] = TestDepartures.board(
            [TestDepartures.departure("16", in: 2), TestDepartures.departure("9", in: 11)]
        )
        let model = model(isExact: true)
        await model.refresh()
        XCTAssertTrue(model.loadsMoreByItself)
        await model.loadMore()
        XCTAssertEqual(names(model), ["9@1", "16@2", "9@11"])
        XCTAssertFalse(model.hasMore)
        XCTAssertEqual(stub.requests.map(\.pageCursor), [nil, "b"])
        XCTAssertEqual(stub.requests.map(\.isExactStop), [true, true])
    }

    func testRefreshLoadsAllPagesAgain() async {
        stub.boards[nil] = TestDepartures.board([TestDepartures.departure("9", in: 1)], next: "b")
        stub.boards["b"] = TestDepartures.board([TestDepartures.departure("9", in: 11)], next: "c")
        let model = model()
        await model.refresh()
        await model.loadMore()
        stub.boards["b"] = TestDepartures.board([TestDepartures.departure("9", in: 11, delay: 3)], next: "c")
        await model.refresh()
        XCTAssertEqual(names(model), ["9@1", "9@11"])
        XCTAssertTrue(model.departures[1].call.isRealtime)
        XCTAssertEqual(model.cursor, "c")
    }

    /// A refresh asks for a few pages only, but must not throw away what the user scrolled to.
    func testRefreshKeepsDeparturesFurtherDown() async {
        let cursors: [String?] = [nil, "1", "2", "3", "4"]
        for (index, cursor) in cursors.enumerated() {
            stub.boards[cursor] = TestDepartures.board(
                [TestDepartures.departure("9", in: 1 + index * 10)], next: "\(index + 1)"
            )
        }
        let model = model()
        await model.refresh()
        for _ in 0..<4 { await model.loadMore() }
        XCTAssertEqual(model.departures.count, 5)
        let before = stub.requests.count
        await model.refresh()
        XCTAssertEqual(stub.requests.count - before, DepartureBoardModel.refreshedPages)
        XCTAssertEqual(model.departures.count, 5)
        XCTAssertEqual(model.cursor, "5")
    }

    /// iOS can stop and start the task of a screen while the first request is on its way.
    func testBoardStartedAgainDoesNotWaitForTheNextRefresh() async {
        stub.boards[nil] = TestDepartures.board([TestDepartures.departure("9", in: 1)])
        stub.holdsNextAnswer = true
        let model = model()
        let first = Task { await model.run() }
        while stub.requests.isEmpty { await Task.yield() }
        first.cancel()
        let second = Task { await model.run() }
        for _ in 0..<200 where model.state.value == nil { try? await Task.sleep(for: .milliseconds(10)) }
        XCTAssertEqual(names(model), ["9@1"])
        XCTAssertEqual(stub.requests.count, 2)
        stub.release()
        await first.value
        XCTAssertEqual(names(model), ["9@1"])
        second.cancel()
        await second.value
    }

    func testFailedRefreshKeepsDepartures() async {
        stub.boards[nil] = TestDepartures.board([TestDepartures.departure("9", in: 1)])
        let model = model()
        await model.refresh()
        let update = model.lastUpdate
        stub.error = TestDepartures.offline()
        await model.refresh()
        XCTAssertNotNil(model.refreshError)
        XCTAssertEqual(names(model), ["9@1"])
        XCTAssertEqual(model.lastUpdate, update)
        stub.error = nil
        await model.refresh()
        XCTAssertNil(model.refreshError)
    }

    func testFirstErrorIsShownAndForgottenAfterSuccess() async {
        stub.error = TestDepartures.offline()
        let model = model()
        await model.refresh()
        guard case .failed = model.state else { return XCTFail("no error") }
        stub.error = nil
        stub.boards[nil] = TestDepartures.board([TestDepartures.departure("9", in: 1)])
        await model.refresh()
        XCTAssertEqual(names(model), ["9@1"])
    }

    func testFailedPageCanBeTriedAgain() async {
        stub.boards[nil] = TestDepartures.board([TestDepartures.departure("9", in: 1)], next: "b")
        stub.boards["b"] = TestDepartures.board([TestDepartures.departure("9", in: 11)])
        let model = model()
        await model.refresh()
        stub.error = TestDepartures.offline()
        await model.loadMore()
        XCTAssertNotNil(model.pageError)
        XCTAssertFalse(model.loadsMoreByItself)
        XCTAssertTrue(model.hasMore)
        stub.error = nil
        await model.continueLoading()
        XCTAssertNil(model.pageError)
        XCTAssertEqual(names(model), ["9@1", "9@11"])
    }

    func testFilterDoesNotStopPaging() async {
        stub.boards[nil] = TestDepartures.board([TestDepartures.departure("9", in: 1)], next: "b")
        stub.boards["b"] = TestDepartures.board([TestDepartures.departure("16", in: 11)], next: "c")
        let model = model(lines: ["16"])
        await model.refresh()
        XCTAssertTrue(model.departures.isEmpty)
        XCTAssertTrue(model.loadsMoreByItself)
        await model.loadMore()
        XCTAssertEqual(names(model), ["16@11"])
        XCTAssertTrue(model.loadsMoreByItself)
    }

    func testSearchForRareLineStopsAfterAFewPages() async {
        for index in 0...9 {
            stub.boards[index == 0 ? nil : "\(index)"] = TestDepartures.board(
                [TestDepartures.departure("9", in: index)], next: "\(index + 1)"
            )
        }
        let model = model(lines: ["16"])
        await model.refresh()
        while model.loadsMoreByItself { await model.loadMore() }
        XCTAssertEqual(stub.requests.count, 1 + DepartureBoardModel.fruitlessPageLimit)
        XCTAssertTrue(model.hasMore)
        await model.continueLoading()
        XCTAssertTrue(model.loadsMoreByItself)
    }

    func testPagingEndsWhenServerRepeatsItself() async {
        stub.boards[nil] = TestDepartures.board([TestDepartures.departure("9", in: 1)], next: "b")
        stub.boards["b"] = TestDepartures.board([TestDepartures.departure("9", in: 1)], next: "b")
        let model = model()
        await model.refresh()
        await model.loadMore()
        XCTAssertFalse(model.hasMore)
    }

    func testChoosingLinesDoesNotLoadAgainButADayDoes() async throws {
        stub.boards[nil] = TestDepartures.board([TestDepartures.departure("9", in: 1)])
        let model = model()
        await model.refresh()
        await model.apply(BoardFilter(lineNames: ["16"]))
        XCTAssertEqual(stub.requests.count, 1)
        XCTAssertTrue(model.departures.isEmpty)
        var day = CalendarDay(.now)
        day.year += 1
        await model.apply(BoardFilter(period: BoardPeriod(day: day, start: ClockTime(hour: 7, minute: 30))))
        XCTAssertEqual(stub.requests.count, 2)
        let time = try XCTUnwrap(stub.requests.last?.time)
        XCTAssertEqual([time.year, time.hour, time.minute], [Int32(day.year), 7, 30])
        XCTAssertEqual(time.timeZoneId, TestDepartures.zone)
    }

    func testPagingStopsAtTheEndOfThePeriod() async throws {
        let day = CalendarDay(year: 2027, month: 1, day: 4)
        let start = try XCTUnwrap(day.at(ClockTime(hour: 10, minute: 0), timeZoneId: TestDepartures.zone))
        let date = Date(timeIntervalSince1970: start.epochSeconds)
        stub.boards[nil] = TestDepartures.board([
            TestDepartures.departure("9", in: 5, start: date), TestDepartures.departure("9", in: 61, start: date),
        ], next: "b")
        let model = model()
        await model.apply(BoardFilter(period: BoardPeriod(
            day: day, start: ClockTime(hour: 10, minute: 0), end: ClockTime(hour: 11, minute: 0)
        )))
        XCTAssertEqual(names(model), ["9@5"])
        XCTAssertFalse(model.hasMore)
    }

    func testChoicesKeepWhatIsChosen() async {
        stub.boards[nil] = TestDepartures.board([
            TestDepartures.departure("10", in: 1, platform: "2"),
            TestDepartures.departure("9", in: 2, stopId: "side", headsign: "Dębiec"),
            TestDepartures.departure("9", in: 3, stopId: "side", headsign: "Ogrody"),
        ])
        let model = model(lines: ["N1"], platforms: ["7"])
        await model.refresh()
        XCTAssertEqual(model.lineChoices.map(\.name), ["9", "10", "N1"])
        XCTAssertEqual(model.platformChoices.map(\.key), ["2", "side", "7"])
        XCTAssertEqual(model.platformChoices[1].services, "9 » Dębiec, Ogrody")
        await model.apply(BoardFilter(platforms: ["side"]))
        XCTAssertEqual(names(model), ["9@2", "9@3"])
    }

    func testPlaceThatIsNoStopHasNoBoard() async {
        let model = DepartureBoardModel(input: DeparturesInput(stop: SampleRoutes.address)) { [stub] in
            try await stub!.fetch($0)
        }
        await model.refresh()
        guard case .failed(.notFound) = model.state else { return XCTFail("no error") }
        XCTAssertTrue(stub.requests.isEmpty)
    }
}

final class BoardPeriodTests: XCTestCase {
    private let day = CalendarDay(year: 2026, month: 12, day: 31)

    private func contains(_ period: BoardPeriod, _ day: CalendarDay, _ hour: Int, _ minute: Int) throws -> Bool {
        let time = ClockTime(hour: hour, minute: minute)
        return period.contains(
            try XCTUnwrap(day.at(time, timeZoneId: TestDepartures.zone)), timeZoneId: TestDepartures.zone
        )
    }

    func testWholeDayGoesOnToTheNext() throws {
        let period = BoardPeriod(day: day)
        XCTAssertTrue(try contains(period, day, 0, 0))
        XCTAssertTrue(try contains(period, day.next, 1, 0))
        XCTAssertEqual(day.next, CalendarDay(year: 2027, month: 1, day: 1))
    }

    func testHoursIncludeTheLastMinute() throws {
        let period = BoardPeriod(
            day: day, start: ClockTime(hour: 7, minute: 30), end: ClockTime(hour: 8, minute: 0)
        )
        XCTAssertFalse(try contains(period, day, 7, 29))
        XCTAssertTrue(try contains(period, day, 7, 30))
        XCTAssertTrue(try contains(period, day, 8, 0))
        XCTAssertFalse(try contains(period, day, 8, 1))
        XCTAssertFalse(try contains(period, day.next, 7, 45))
    }

    func testHoursCanPassMidnight() throws {
        let period = BoardPeriod(
            day: day, start: ClockTime(hour: 22, minute: 0), end: ClockTime(hour: 2, minute: 0)
        )
        XCTAssertFalse(try contains(period, day, 1, 0))
        XCTAssertTrue(try contains(period, day, 23, 0))
        XCTAssertTrue(try contains(period, day.next, 1, 59))
        XCTAssertFalse(try contains(period, day.next, 2, 1))
    }

    /// West of Greenwich Android shows the day before the chosen one.
    func testPickedDayDoesNotDependOnTheZone() throws {
        for name in ["America/Los_Angeles", "UTC", "Pacific/Auckland"] {
            let zone = try XCTUnwrap(TimeZone(identifier: name))
            XCTAssertEqual(CalendarDay(day.date(in: zone), in: zone), day)
        }
    }
}

final class DepartureDescriptionTests: XCTestCase {
    private let now = Date(timeIntervalSince1970: 1_799_060_280)
    private let texts = TextResolver(units: Metric.shared, locale: Locale(identifier: "en_GB"))

    private func description(_ departure: Departure) -> DepartureDescription {
        DepartureDescription(departure: departure, texts: texts)
    }

    func testLateDepartureIsSpokenWithItsSchedule() {
        let late = TestDepartures.departure("16", in: 5, delay: 2, platform: "2", start: now)
        XCTAssertEqual(
            description(late).spoken(now: now, isRelative: true),
            "tram 16 towards Franowo, in 7 minutes, at 12:05, scheduled 12:03, Platform: 2, departure is realtime"
        )
    }

    func testCancelledDepartureHasNoCountdown() {
        let cancelled = TestDepartures.departure("16", in: 5, isCancelled: true, start: now)
        let text = description(cancelled).spoken(now: now, isRelative: true)
        XCTAssertTrue(text.contains("Service cancelled, at 12:03"), text)
    }

    func testArrivalIsShownOnlyWhenTheVehicleWaits() {
        XCTAssertEqual(description(TestDepartures.departure("16", in: 5)).moments.map(\.label), [nil])
        XCTAssertEqual(
            description(TestDepartures.departure("16", in: 5, stay: 3)).moments.map(\.label), ["arrival", "departure"]
        )
    }

    func testLocalTimeIsNotedOnlyWhenClocksDiffer() throws {
        let description = description(TestDepartures.departure("16", in: 5, start: now))
        XCTAssertFalse(description.isInOtherZone(than: try XCTUnwrap(TimeZone(identifier: "Europe/Berlin"))))
        XCTAssertTrue(description.isInOtherZone(than: .gmt))
    }

    func testMeasuredTimeHasSeconds() {
        let time = ZonedTime(epochMilliseconds: now.milliseconds + 5000, timeZoneId: TestDepartures.zone)
        XCTAssertEqual(texts.exactClock(time), "11:58:05")
    }
}
