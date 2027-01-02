// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import Foundation

/// Places the stops of a line for drawing, in the way of Sugiyama: stops lie in rows, lines between
/// them cross as rarely as possible, and a stop is close to those before and after it.
///
/// Positions are in columns and rows, from 0. Stops in a row are at least one column apart.
struct GraphLayout {
    struct Point: Equatable {
        var x: Double
        var y: Double
    }

    struct Edge: Equatable {
        let from: Int
        let to: Int
        /// From stop to stop, with a point in every row that the edge passes.
        let points: [Point]
        /// Whether it leads back up, where the line runs in a circle.
        let isBackward: Bool
    }

    /// Distance between the centres of a stop and an edge that passes it.
    static let edgeDistance = 0.62
    /// Distance between two edges that run side by side.
    static let edgeGap = 0.16
    private static let sweeps = 12

    let positions: [Point]
    let edges: [Edge]
    /// Columns between the leftmost and the rightmost centre of a stop or edge.
    let width: Double
    let rowCount: Int

    /// - Parameters:
    ///   - next: for each stop, the indices of the stops that follow it
    ///   - rows: for each stop, its row
    init(next: [[Int]], rows: [Int]) {
        var grid = Grid(stopCount: next.count, rows: rows)
        var forward: [(from: Int, to: Int, path: [Int])] = []
        var backward: [(from: Int, to: Int)] = []
        for (from, targets) in next.enumerated() {
            for to in targets {
                if rows[to] > rows[from] {
                    forward.append((from, to, grid.connect(from, to)))
                } else {
                    backward.append((from, to))
                }
            }
        }
        grid.reduceCrossings(sweeps: Self.sweeps)
        let x = grid.columns(sweeps: Self.sweeps)
        let right = x.max() ?? 0
        positions = rows.indices.map { Point(x: x[$0], y: Double(rows[$0])) }
        var edges = forward.map { edge in
            Edge(
                from: edge.from, to: edge.to,
                points: edge.path.map { Point(x: x[$0], y: Double(grid.rows[$0])) }, isBackward: false
            )
        }
        for (index, edge) in backward.enumerated() {
            let side = right + Self.edgeDistance + Double(index) * Self.edgeGap
            edges.append(Edge(
                from: edge.from, to: edge.to,
                points: [
                    Point(x: x[edge.from], y: Double(rows[edge.from])), Point(x: side, y: Double(rows[edge.from])),
                    Point(x: side, y: Double(rows[edge.to])), Point(x: x[edge.to], y: Double(rows[edge.to])),
                ],
                isBackward: true
            ))
        }
        self.edges = edges
        width = backward.isEmpty ? right : right + Self.edgeDistance + Double(backward.count - 1) * Self.edgeGap
        rowCount = (rows.max() ?? -1) + 1
    }

    /// Indices of the stops as one would read them: row by row, from left to right.
    var readingOrder: [Int] {
        positions.indices.sorted {
            (positions[$0].y, positions[$0].x, Double($0)) < (positions[$1].y, positions[$1].x, Double($1))
        }
    }
}

/// Stops and the bends of long edges, each in a row. Indices from `stopCount` on are bends.
private struct Grid {
    let stopCount: Int
    private(set) var rows: [Int]
    /// Items of each row, from left to right.
    private var order: [[Int]]
    private var above: [[Int]]
    private var below: [[Int]]

    init(stopCount: Int, rows: [Int]) {
        self.stopCount = stopCount
        self.rows = rows
        order = Array(repeating: [], count: (rows.max() ?? -1) + 1)
        above = Array(repeating: [], count: stopCount)
        below = above
        for (item, row) in rows.enumerated() { order[row].append(item) }
    }

    /// Adds an edge, with a bend in every row between its ends, and returns what it goes through.
    mutating func connect(_ from: Int, _ to: Int) -> [Int] {
        var path = [from]
        for row in (rows[from] + 1)..<rows[to] {
            path.append(rows.count)
            order[row].append(rows.count)
            rows.append(row)
            above.append([])
            below.append([])
        }
        path.append(to)
        for (upper, lower) in zip(path, path.dropFirst()) {
            below[upper].append(lower)
            above[lower].append(upper)
        }
        return path
    }

    /// Sorts rows by the mean position of their neighbours, down and up in turns, and keeps the best order.
    mutating func reduceCrossings(sweeps: Int) {
        var best = order
        var fewest = crossings
        for sweep in 0..<sweeps where fewest > 0 {
            let isDown = sweep.isMultiple(of: 2)
            for row in isDown ? Array(order.indices) : order.indices.reversed() {
                sort(row, by: isDown ? above : below)
            }
            let count = crossings
            if count < fewest {
                fewest = count
                best = order
            }
        }
        order = best
    }

    private mutating func sort(_ row: Int, by neighbours: [[Int]]) {
        let places = self.places
        let keys = order[row].enumerated().map { place, item in
            let values = neighbours[item].map { Double(places[$0]) }
            return (item: item, key: values.isEmpty ? Double(place) : values.reduce(0, +) / Double(values.count), place: place)
        }
        order[row] = keys.sorted { ($0.key, $0.place) < ($1.key, $1.place) }.map(\.item)
    }

    /// The place of each item within its row.
    private var places: [Int] {
        var places = Array(repeating: 0, count: rows.count)
        for row in order {
            for (place, item) in row.enumerated() { places[item] = place }
        }
        return places
    }

    private var crossings: Int {
        let places = self.places
        return order.reduce(0) { sum, row in
            let ends = row.flatMap { item in below[item].map { (places[item], places[$0]) } }
            var count = 0
            for first in ends.indices {
                for second in ends.indices.dropFirst(first + 1)
                    where (ends[first].0 - ends[second].0) * (ends[first].1 - ends[second].1) < 0 {
                    count += 1
                }
            }
            return sum + count
        }
    }

    /// The column of each item. Each row moves towards its neighbours as far as the distances allow.
    func columns(sweeps: Int) -> [Double] {
        var x = Array(repeating: 0.0, count: rows.count)
        for row in order { place(row, at: row.map { _ in 0 }, in: &x) }
        for sweep in 0..<sweeps {
            let isDown = sweep.isMultiple(of: 2)
            for row in isDown ? order : order.reversed() {
                let wishes = row.map { item in
                    let near = isDown ? above[item] : below[item]
                    let others = near.isEmpty ? (isDown ? below[item] : above[item]) : near
                    return others.isEmpty ? x[item] : others.map { x[$0] }.reduce(0, +) / Double(others.count)
                }
                place(row, at: wishes, in: &x)
            }
        }
        let left = x.min() ?? 0
        return x.map { $0 - left }
    }

    /// Puts the items of a row as close to `wishes` as possible while keeping their order and distances.
    /// Items that would collide form blocks around their mean.
    private func place(_ row: [Int], at wishes: [Double], in x: inout [Double]) {
        guard !row.isEmpty else { return }
        var offsets = [0.0]
        for (left, right) in zip(row, row.dropFirst()) {
            offsets.append((offsets.last ?? 0) + distance(left, right))
        }
        var blocks: [(sum: Double, count: Int)] = []
        for (wish, offset) in zip(wishes, offsets) {
            blocks.append((wish - offset, 1))
            while blocks.count > 1, mean(blocks[blocks.count - 2]) > mean(blocks[blocks.count - 1]) {
                let last = blocks.removeLast()
                blocks[blocks.count - 1].sum += last.sum
                blocks[blocks.count - 1].count += last.count
            }
        }
        let bases = blocks.flatMap { Array(repeating: mean($0), count: $0.count) }
        for (index, item) in row.enumerated() { x[item] = bases[index] + offsets[index] }
    }

    private func mean(_ block: (sum: Double, count: Int)) -> Double {
        block.sum / Double(block.count)
    }

    private func distance(_ left: Int, _ right: Int) -> Double {
        switch (left < stopCount, right < stopCount) {
        case (true, true): 1
        case (false, false): GraphLayout.edgeGap
        default: GraphLayout.edgeDistance
        }
    }
}
