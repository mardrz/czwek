// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import sharedKit
import SwiftUI

/// The stops of one direction in a list, which is easier to read with VoiceOver or large text.
struct LineStopList: View {
    let graph: DirectionGraph
    let line: LineInfo
    let open: (Place) -> Void

    var body: some View {
        let order = graph.layout.readingOrder
        List {
            ForEach(Array(order.enumerated()), id: \.element) { position, index in
                let following = position + 1 < order.count ? order[position + 1] : nil
                let isCurrent = index == graph.current
                Button { open(graph.stops[index]) } label: {
                    HStack(spacing: 14) {
                        StopDot(line: line, isFilled: isCurrent)
                        VStack(alignment: .leading, spacing: 2) {
                            Text(graph.stops[index].name)
                                .bimbaFont(isCurrent ? .headline : .body)
                                .foregroundStyle(Palette.onSurface)
                            if let branches = branches(after: index, following: following) {
                                Text(branches)
                                    .bimbaFont(.footnote)
                                    .foregroundStyle(Palette.onSurfaceVariant)
                            }
                        }
                        .multilineTextAlignment(.leading)
                        .frame(maxWidth: .infinity, alignment: .leading)
                    }
                    .frame(minHeight: 36)
                    .contentShape(Rectangle())
                    .accessibilityElement(children: .combine)
                }
                .buttonStyle(.plain)
                .accessibilityAddTraits(isCurrent ? .isSelected : [])
                .accessibilityHint(Strings.text("show_departures"))
                .accessibilityIdentifier("stop.\(graph.stops[index].id)")
                .listRowBackground(Palette.surface)
                .listRowSeparator(position == 0 ? .hidden : .automatic, edges: .top)
            }
        }
        .listStyle(.plain)
        .scrollContentBackground(.hidden)
    }

    /// Where vehicles go next, unless it is simply the next row.
    private func branches(after index: Int, following: Int?) -> String? {
        let next = graph.next[index]
        guard !next.isEmpty, next != [following] else { return nil }
        return "\(Strings.text("then")) \(next.map { graph.stops[$0].name }.joined(separator: ", "))"
    }
}

private struct StopDot: View {
    let line: LineInfo
    let isFilled: Bool

    var body: some View {
        Circle()
            .fill(isFilled ? Color(line.colour) : .clear)
            .overlay(Circle().strokeBorder(Palette.onSurfaceVariant, lineWidth: 2))
            .frame(width: 16, height: 16)
            .accessibilityHidden(true)
    }
}
