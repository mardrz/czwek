// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

@testable import Bimba
import sharedKit
import XCTest

final class GraphLayoutTests: XCTestCase {
    private func assertApart(_ layout: GraphLayout, file: StaticString = #filePath, line: UInt = #line) {
        for (index, first) in layout.positions.enumerated() {
            XCTAssertGreaterThanOrEqual(first.x, -0.001, file: file, line: line)
            for second in layout.positions.dropFirst(index + 1) where first.y == second.y {
                XCTAssertGreaterThanOrEqual(abs(first.x - second.x), 0.999, file: file, line: line)
            }
            for edge in layout.edges where !edge.isBackward && edge.from != index && edge.to != index {
                for point in edge.points where point.y == first.y {
                    XCTAssertGreaterThanOrEqual(
                        abs(point.x - first.x), GraphLayout.edgeDistance - 0.001, file: file, line: line
                    )
                }
            }
        }
    }

    func testLineWithoutBranchesIsStraight() {
        let layout = GraphLayout(next: [[1], [2], []], rows: [0, 1, 2])
        XCTAssertEqual(layout.positions.map(\.x), [0, 0, 0])
        XCTAssertEqual(layout.width, 0)
        XCTAssertEqual(layout.rowCount, 3)
        XCTAssertEqual(layout.edges.count, 2)
    }

    func testBranchesAreBesideEachOther() {
        let layout = GraphLayout(next: [[2], [2], [3, 4], [5], [5], []], rows: [0, 0, 1, 2, 2, 3])
        assertApart(layout)
        XCTAssertEqual(layout.positions[2].x, 0.5, accuracy: 0.01)
        XCTAssertEqual(layout.positions[5].x, 0.5, accuracy: 0.01)
    }

    func testShortcutGoesAroundTheStopsItSkips() {
        let layout = GraphLayout(next: [[1, 3], [2], [3], []], rows: [0, 1, 2, 3])
        assertApart(layout)
        let shortcut = layout.edges.first { $0.from == 0 && $0.to == 3 }
        XCTAssertEqual(shortcut?.points.count, 4)
    }

    /// Two branches whose stops are listed in opposite orders would cross if drawn as they come.
    func testCrossingsAreAvoided() {
        let layout = GraphLayout(next: [[3], [2], [], []], rows: [0, 0, 1, 1])
        let order = layout.positions
        XCTAssertEqual(order[0].x < order[1].x, order[3].x < order[2].x)
    }

    func testCircleLeadsBackBesideTheStops() throws {
        let layout = GraphLayout(next: [[1], [2], [0]], rows: [0, 1, 2])
        let circle = try XCTUnwrap(layout.edges.first(where: \.isBackward))
        XCTAssertEqual([circle.from, circle.to], [2, 0])
        XCTAssertGreaterThan(layout.width, 0.5)
        XCTAssertEqual(circle.points.map(\.x).max(), layout.width)
    }

    func testEmptyGraph() {
        let layout = GraphLayout(next: [], rows: [])
        XCTAssertEqual(layout.rowCount, 0)
        XCTAssertTrue(layout.readingOrder.isEmpty)
    }

    /// The line with branches, a shortcut and a loop that the UI tests show.
    @MainActor
    func testRecordedLineIsDrawnWithoutOverlaps() async throws {
        let server = try MockServer()
        defer { server.stop() }
        server.replies["/api/experimental/map/routes"] = .fixture("routes-branching.json")
        let container = AppContainer.make(options: LaunchOptions(arguments: ["-BimbaMockServer", server.address]))
        let line = try await container.motis.line(routeId: "pl-Poznań_16", stop: SampleRoutes.stop)
        XCTAssertEqual(line.directions.count, 2)
        for direction in line.directions {
            let graph = DirectionGraph(direction.graph, stop: SampleRoutes.stop)
            assertApart(graph.layout)
            XCTAssertEqual(graph.current.map { graph.stops[$0].name }, "Most Teatralny")
            XCTAssertEqual(Set(graph.layout.readingOrder), Set(graph.stops.indices))
        }
        XCTAssertTrue(line.directions.contains { direction in
            DirectionGraph(direction.graph, stop: SampleRoutes.stop).layout.edges.contains(where: \.isBackward)
        })
    }
}
