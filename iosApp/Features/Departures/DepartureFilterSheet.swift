// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import sharedKit
import SwiftUI

/// Chooses lines, platforms, a day and hours. Nothing changes until the user confirms.
struct DepartureFilterSheet: View {
    @Environment(\.dismiss) private var dismiss
    let lines: [LineChoice]
    let platforms: [PlatformChoice]
    let apply: (BoardFilter) -> Void
    @State private var draft: BoardFilter

    init(
        filter: BoardFilter, lines: [LineChoice], platforms: [PlatformChoice],
        apply: @escaping (BoardFilter) -> Void
    ) {
        self.lines = lines
        self.platforms = platforms
        self.apply = apply
        _draft = State(initialValue: filter)
    }

    var body: some View {
        NavigationStack {
            Form {
                PeriodSection(period: $draft.period)
                if !lines.isEmpty {
                    Section {
                        LineGrid(lines: lines, selection: $draft.lineNames)
                    } header: {
                        FilterHeader(key: "title_filter_byline")
                    }
                }
                if !platforms.isEmpty {
                    Section {
                        ForEach(platforms) { PlatformRow(choice: $0, selection: $draft.platforms) }
                    } header: {
                        FilterHeader(key: "title_filter_byplatform")
                    }
                }
            }
            .scrollContentBackground(.hidden)
            .background(Palette.surface)
            .navigationTitle(Strings.text("title_filter"))
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button(Strings.text("cancel")) { dismiss() }
                        .accessibilityIdentifier("cancelFilter")
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button(Strings.text("ok")) {
                        apply(draft)
                        dismiss()
                    }
                    .accessibilityIdentifier("applyFilter")
                }
                ToolbarItem(placement: .bottomBar) {
                    Button(Strings.text("clear_date_selection")) { draft = BoardFilter() }
                        .disabled(draft.isEmpty)
                        .accessibilityIdentifier("clearFilter")
                }
            }
        }
    }
}

private struct FilterHeader: View {
    let key: String

    var body: some View {
        Text(Strings.text(key))
            .bimbaFont(.headline)
            .foregroundStyle(Palette.onSurface)
            .textCase(nil)
    }
}

/// The day, and hours on that day. Pickers show times at the stop.
private struct PeriodSection: View {
    @Binding var period: BoardPeriod?

    var body: some View {
        Section {
            Toggle(Strings.text("title_select_date"), isOn: hasDay)
                .accessibilityIdentifier("hasDay")
            if let period {
                DatePicker(Strings.text("title_select_date"), selection: day(of: period), displayedComponents: .date)
                    .labelsHidden()
                    .accessibilityIdentifier("day")
                ClockRow(titleKey: "title_select_time_start", identifier: "start", time: start, initial: .midnight)
                ClockRow(
                    titleKey: "title_select_time_end", identifier: "end", time: end,
                    initial: ClockTime(hour: 23, minute: 59)
                )
            }
        } header: {
            FilterHeader(key: "title_filter_bytime")
        }
    }

    private var hasDay: Binding<Bool> {
        Binding {
            period != nil
        } set: { isOn in
            period = isOn ? BoardPeriod(day: CalendarDay(.now)) : nil
        }
    }

    private func day(of period: BoardPeriod) -> Binding<Date> {
        Binding { period.day.date() } set: { self.period?.day = CalendarDay($0) }
    }

    private var start: Binding<ClockTime?> {
        Binding { period?.start } set: { period?.start = $0 }
    }

    private var end: Binding<ClockTime?> {
        Binding { period?.end } set: { period?.end = $0 }
    }
}

/// A time that can be switched off.
private struct ClockRow: View {
    let titleKey: String
    let identifier: String
    @Binding var time: ClockTime?
    let initial: ClockTime

    var body: some View {
        Toggle(Strings.text(titleKey), isOn: Binding { time != nil } set: { time = $0 ? initial : nil })
            .accessibilityIdentifier("has.\(identifier)")
        if let value = time {
            DatePicker(
                Strings.text(titleKey), selection: Binding { value.date } set: { time = ClockTime($0) },
                displayedComponents: .hourAndMinute
            )
            .labelsHidden()
            .accessibilityIdentifier(identifier)
        }
    }
}

private struct LineGrid: View {
    @ScaledMetric(relativeTo: .body) private var width = 108.0
    let lines: [LineChoice]
    @Binding var selection: Set<String>

    var body: some View {
        LazyVGrid(columns: [GridItem(.adaptive(minimum: width), alignment: .leading)], alignment: .leading, spacing: 8) {
            ForEach(lines) { choice in
                let isSelected = selection.contains(choice.name)
                Button { selection.formSymmetricDifference([choice.name]) } label: {
                    HStack(spacing: 6) {
                        SelectionMark(isSelected: isSelected)
                        if let line = choice.line {
                            LineChip(line: line)
                        } else {
                            Text(choice.name).bimbaFont(.subheadline).foregroundStyle(Palette.onSurface)
                        }
                    }
                    .frame(minHeight: 44)
                    .contentShape(Rectangle())
                }
                .buttonStyle(.plain)
                .accessibilityAddTraits(isSelected ? .isSelected : [])
                .accessibilityIdentifier("line.\(choice.name)")
            }
        }
    }
}

private struct PlatformRow: View {
    let choice: PlatformChoice
    @Binding var selection: Set<String>

    var body: some View {
        let isSelected = selection.contains(choice.key)
        Button { selection.formSymmetricDifference([choice.key]) } label: {
            HStack(spacing: 10) {
                SelectionMark(isSelected: isSelected)
                if !choice.label.isEmpty { PlatformBadge(platform: choice.label) }
                Text(choice.services.isEmpty && choice.label.isEmpty ? choice.key : choice.services)
                    .bimbaFont(.subheadline)
                    .foregroundStyle(Palette.onSurface)
                    .multilineTextAlignment(.leading)
                    .frame(maxWidth: .infinity, alignment: .leading)
            }
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityAddTraits(isSelected ? .isSelected : [])
        .accessibilityIdentifier("platform.\(choice.key)")
    }
}

private struct SelectionMark: View {
    let isSelected: Bool

    var body: some View {
        Image(systemName: isSelected ? "checkmark.circle.fill" : "circle")
            .imageScale(.large)
            .foregroundStyle(isSelected ? Palette.primary : Palette.outline)
            .accessibilityHidden(true)
    }
}
