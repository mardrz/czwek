// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import SwiftUI

/// The field for names, coordinates and plus codes. Its button clears the text, then closes the keyboard.
struct SearchField: View {
    @Binding var text: String
    var isFocused: FocusState<Bool>.Binding
    var onSubmit: () -> Void = {}

    var body: some View {
        HStack(spacing: 12) {
            Icon("search").foregroundStyle(Palette.onSurfaceVariant)
            TextField(
                "", text: $text,
                prompt: Text(Strings.text("title_search")).foregroundStyle(Palette.onSurfaceVariant)
            )
            .bimbaFont(.body)
            .foregroundStyle(Palette.onSurface)
            .focused(isFocused)
            .submitLabel(.search)
            .autocorrectionDisabled()
            .onSubmit(onSubmit)
            .accessibilityLabel(Strings.text("title_search"))
            .accessibilityHint(Strings.text("search_hint"))
            .accessibilityIdentifier("searchField")
            if !text.isEmpty || isFocused.wrappedValue {
                Button {
                    if text.isEmpty { isFocused.wrappedValue = false }
                    text = ""
                } label: {
                    Icon("cancel", label: Strings.text(text.isEmpty ? "close" : "clear_date_selection"))
                        .frame(minWidth: 44, minHeight: 44)
                        .contentShape(Rectangle())
                }
                .foregroundStyle(Palette.onSurfaceVariant)
                .accessibilityIdentifier("clearSearch")
            }
        }
        .padding(.leading, 16)
        .padding(.trailing, text.isEmpty && !isFocused.wrappedValue ? 16 : 4)
        .frame(minHeight: 52)
        .background(Palette.surfaceContainerHigh, in: RoundedRectangle(cornerRadius: 26))
        .contentShape(Rectangle())
        .onTapGesture { isFocused.wrappedValue = true }
    }
}
