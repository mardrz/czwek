// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import sharedKit
import SwiftUI

/// Origin and destination, with a button that swaps them.
struct JourneyEnds: View {
    let draft: JourneyDraft
    @State private var edited: End?

    enum End: String, Identifiable {
        case origin, destination

        var id: Self { self }

        var title: String {
            self == .origin ? Strings.text("origin_input_hint") : Strings.text("destination_input_hint")
        }
    }

    var body: some View {
        HStack(spacing: 8) {
            VStack(spacing: 4) {
                row(.origin, place: draft.origin)
                row(.destination, place: draft.destination)
            }
            Button { draft.swapEnds() } label: {
                Icon("swap", label: Strings.text("swap_origin_destination"))
                    .padding(12)
                    .foregroundStyle(Palette.onSurfaceVariant)
                    .overlay(RoundedRectangle(cornerRadius: 12).strokeBorder(Palette.outline))
            }
            .disabled(draft.origin == nil && draft.destination == nil)
            .accessibilityIdentifier("swap")
        }
        .sheet(item: $edited) { end in
            PlacePicker(title: end.title) { place in
                if end == .origin { draft.origin = place } else { draft.destination = place }
            }
        }
    }

    private func row(_ end: End, place: Place?) -> some View {
        HStack(spacing: 0) {
            Button { edited = end } label: {
                EndLabel(end: end, place: place)
            }
            .accessibilityIdentifier(end.rawValue)
            if place != nil {
                Button {
                    if end == .origin { draft.origin = nil } else { draft.destination = nil }
                } label: {
                    Icon("cancel", size: 20, label: "\(Strings.text("clear_date_selection")): \(end.title)")
                        .padding(12)
                        .foregroundStyle(Palette.onSurfaceVariant)
                }
                .accessibilityIdentifier("clear.\(end.rawValue)")
            }
        }
        .buttonStyle(.plain)
        .background(Palette.surfaceContainerHigh, in: UnevenRoundedRectangle(cornerRadii: corners(end)))
    }

    private func corners(_ end: End) -> RectangleCornerRadii {
        let top: CGFloat = end == .origin ? 24 : 8
        let bottom: CGFloat = end == .origin ? 8 : 24
        return RectangleCornerRadii(topLeading: top, bottomLeading: bottom, bottomTrailing: bottom, topTrailing: top)
    }
}

private struct EndLabel: View {
    @Environment(AppContainer.self) private var container
    let end: JourneyEnds.End
    let place: Place?

    var body: some View {
        HStack(spacing: 12) {
            Icon(end.rawValue)
                .foregroundStyle(Palette.onSurfaceVariant)
            VStack(alignment: .leading, spacing: 0) {
                if let place {
                    Text(end.title).bimbaFont(.caption).foregroundStyle(Palette.onSurfaceVariant)
                    Text(container.texts.name(of: place)).bimbaFont(.body).foregroundStyle(Palette.onSurface)
                    if !place.areaText.isEmpty {
                        Text(place.areaText).bimbaFont(.caption).foregroundStyle(Palette.onSurfaceVariant)
                    }
                } else {
                    Text(end.title).bimbaFont(.body).foregroundStyle(Palette.onSurfaceVariant)
                }
            }
            .multilineTextAlignment(.leading)
            Spacer(minLength: 0)
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 8)
        .frame(minHeight: 56)
        .contentShape(Rectangle())
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(end.title)
        .accessibilityValue(place.map { container.texts.name(of: $0) } ?? "")
    }
}

/// When to travel, and what to take into account.
struct JourneyOptions: View {
    @Environment(AppContainer.self) private var container
    @Bindable var draft: JourneyDraft
    @State private var isPickingTime = false

    var body: some View {
        ChipFlow(spacing: 8) {
            Menu {
                Picker(Strings.text("title_select_time_journey"), selection: $draft.departArrive) {
                    Text(Strings.text("depart_after")).tag(DepartArrive.depart)
                    Text(Strings.text("arrive_by")).tag(DepartArrive.arrive)
                }
            } label: {
                OptionChip(
                    text: draft.departArrive == .arrive ? Strings.text("arrive_by") : Strings.text("depart_after"),
                    isSelected: true, isMenu: true
                )
            }
            .accessibilityIdentifier("departArrive")
            Button { isPickingTime = true } label: {
                OptionChip(text: dateText, iconName: "calendar", isSelected: true, isMenu: true)
            }
            .accessibilityIdentifier("date")
            Button { isPickingTime = true } label: {
                OptionChip(text: timeText, isSelected: true, isMenu: true)
            }
            .accessibilityIdentifier("time")
            toggle("wheelchair", key: Strings.text("wheelchair_accessible"), isOn: $draft.isWheelchairNeeded)
            toggle("bike", key: Strings.text("bicycles_allowed_content_description"), isOn: $draft.isBicycleTaken)
        }
        .buttonStyle(.plain)
        .frame(maxWidth: .infinity, alignment: .leading)
        .sheet(isPresented: $isPickingTime) { JourneyTimePicker(draft: draft) }
    }

    private func toggle(_ iconName: String, key text: String, isOn: Binding<Bool>) -> some View {
        Button { isOn.wrappedValue.toggle() } label: {
            OptionChip(text: text, iconName: iconName, isSelected: isOn.wrappedValue)
        }
        .accessibilityAddTraits(isOn.wrappedValue ? .isSelected : [])
        .accessibilityIdentifier(iconName)
    }

    private var dateText: String {
        guard let time = draft.time, !Calendar.current.isDateInToday(time) else { return Strings.text("today") }
        return time.formatted(.dateTime.weekday(.abbreviated).day().month(.abbreviated))
    }

    private var timeText: String {
        draft.time?.formatted(date: .omitted, time: .shortened) ?? Strings.text("now")
    }
}

private struct OptionChip: View {
    let text: String
    var iconName: String?
    let isSelected: Bool
    var isMenu = false

    var body: some View {
        HStack(spacing: 8) {
            if let iconName { Icon(iconName, size: 18) }
            Text(text).bimbaFont(.subheadline).multilineTextAlignment(.leading)
            if isMenu { Icon("dropdown", size: 18) }
        }
        .padding(.horizontal, 12)
        .padding(.vertical, 6)
        .frame(minHeight: 44)
        .foregroundStyle(isSelected ? Palette.onSecondaryContainer : Palette.onSurfaceVariant)
        .background(isSelected ? Palette.secondaryContainer : .clear, in: shape)
        .overlay(shape.strokeBorder(isSelected ? .clear : Palette.outline))
        .contentShape(shape)
    }

    private var shape: RoundedRectangle {
        RoundedRectangle(cornerRadius: 10)
    }
}

/// The day and time of the journey, as shown by a clock at the place to which they apply.
private struct JourneyTimePicker: View {
    @Environment(\.dismiss) private var dismiss
    let draft: JourneyDraft
    @State private var time = Date.now

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: 16) {
                    DatePicker(
                        Strings.text("title_select_date_journey"), selection: $time,
                        displayedComponents: [.date, .hourAndMinute]
                    )
                    .datePickerStyle(.graphical)
                    .labelsHidden()
                    .accessibilityIdentifier("datePicker")
                    if let name = foreignPlace {
                        Text(Strings.text("time_is_local_in", name))
                            .bimbaFont(.footnote)
                            .foregroundStyle(Palette.onSurfaceVariant)
                    }
                    Button {
                        draft.time = nil
                        dismiss()
                    } label: {
                        Text(Strings.text("now")).frame(maxWidth: .infinity)
                    }
                    .buttonStyle(.bordered)
                    .controlSize(.large)
                    .accessibilityIdentifier("now")
                }
                .padding(16)
            }
            .screen(title: Strings.text("title_select_time_journey"))
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button(Strings.text("cancel")) { dismiss() }
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button(Strings.text("ok")) {
                        draft.time = time
                        dismiss()
                    }
                    .accessibilityIdentifier("confirmTime")
                }
            }
        }
        .onAppear { time = draft.time ?? .now }
    }

    /// The place that decides about the zone, if its clocks differ from this device's.
    private var foreignPlace: String? {
        guard let place = draft.departArrive == .arrive ? draft.destination : draft.origin,
              let zone = TimeZone(identifier: place.timeZoneId),
              zone.secondsFromGMT(for: time) != TimeZone.current.secondsFromGMT(for: time)
        else { return nil }
        return place.name
    }
}

/// Puts views side by side and continues in the next row when there is no more room.
struct ChipFlow: Layout {
    var spacing: CGFloat = 8

    func sizeThatFits(proposal: ProposedViewSize, subviews: Subviews, cache: inout Void) -> CGSize {
        arrange(subviews, width: proposal.width ?? .infinity).size
    }

    func placeSubviews(in bounds: CGRect, proposal: ProposedViewSize, subviews: Subviews, cache: inout Void) {
        for (subview, frame) in zip(subviews, arrange(subviews, width: bounds.width).frames) {
            subview.place(
                at: CGPoint(x: bounds.minX + frame.minX, y: bounds.minY + frame.minY),
                proposal: ProposedViewSize(frame.size)
            )
        }
    }

    /// The bounds can be a fraction of a point narrower than the measured size, which must not start a new row.
    private func arrange(_ subviews: Subviews, width: CGFloat) -> (frames: [CGRect], size: CGSize) {
        let limit = width + 0.5
        var frames: [CGRect] = []
        var origin = CGPoint.zero
        var rowHeight: CGFloat = 0
        for subview in subviews {
            let ideal = subview.sizeThatFits(.unspecified)
            let size = ideal.width > limit
                ? subview.sizeThatFits(ProposedViewSize(width: width, height: nil)) : ideal
            if origin.x > 0, origin.x + size.width > limit {
                origin = CGPoint(x: 0, y: origin.y + rowHeight + spacing)
                rowHeight = 0
            }
            frames.append(CGRect(origin: origin, size: size))
            origin.x += size.width + spacing
            rowHeight = max(rowHeight, size.height)
        }
        return (frames, CGSize(width: frames.map(\.maxX).max() ?? 0, height: origin.y + rowHeight))
    }
}
