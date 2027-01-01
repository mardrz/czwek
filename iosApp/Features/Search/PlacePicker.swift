// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import sharedKit
import SwiftUI

/// Lets the user choose an end of a journey: their position, a favourite, or whatever they search for.
/// Show it in a sheet.
struct PlacePicker: View {
    @Environment(\.dismiss) private var dismiss
    let title: String
    let onPick: (Place) -> Void
    @State private var text = ""
    @FocusState private var isFocused: Bool

    var body: some View {
        NavigationStack {
            VStack(spacing: 0) {
                SearchField(text: $text, isFocused: $isFocused) { isFocused = false }
                    .padding(.horizontal, 16)
                    .padding(.vertical, 8)
                if text.trimmed.isEmpty {
                    SearchStartView(offersPosition: true) { place, _ in pick(place) }
                } else {
                    SuggestionsView(text: text, onPick: pick)
                }
            }
            .screen(title: title)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button(Strings.text("cancel")) { dismiss() }
                }
            }
            .onAppear { isFocused = true }
        }
    }

    private func pick(_ place: Place) {
        onPick(place)
        dismiss()
    }
}

#if DEBUG
/// Lets UI tests open the picker alone, with `-BimbaOpen placePicker`. The place becomes the origin.
struct PlacePickerSample: ViewModifier {
    @Environment(AppContainer.self) private var container
    @State private var isPresented = false

    func body(content: Content) -> some View {
        content
            .onAppear { isPresented = container.options.screen == "placePicker" && container.journeyDraft.origin == nil }
            .sheet(isPresented: $isPresented) {
                PlacePicker(title: Strings.text("origin_input_hint")) {
                    container.journeyDraft.use($0, asOrigin: true)
                }
            }
    }
}
#endif
