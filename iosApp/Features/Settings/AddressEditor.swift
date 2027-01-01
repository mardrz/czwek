// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import sharedKit
import SwiftUI

/// The address that the user is changing.
enum EditedAddress: Identifiable {
    case server, crowdsourcing

    var id: Self { self }

    var title: String {
        switch self {
        case .server: Strings.text("transitous_address")
        case .crowdsourcing: Strings.text("trips_crowdsourcing_address")
        }
    }

    var initialValue: String {
        switch self {
        case .server: SettingsDefaults.shared.SERVER_ADDRESS
        case .crowdsourcing: SettingsDefaults.shared.CROWDSOURCING_ADDRESS
        }
    }
}

/// Edits a server address and refuses anything that is not a web address.
struct AddressEditor: View {
    @Environment(AppContainer.self) private var container
    @Environment(\.dismiss) private var dismiss
    let edited: EditedAddress
    @State private var text = ""
    @State private var isInvalid = false
    @FocusState private var isFocused: Bool

    var body: some View {
        NavigationStack {
            Form {
                Section {
                    TextField(edited.initialValue, text: $text)
                        .keyboardType(.URL)
                        .textInputAutocapitalization(.never)
                        .autocorrectionDisabled()
                        .focused($isFocused)
                        .onSubmit(save)
                        .accessibilityLabel(edited.title)
                        .accessibilityIdentifier("address")
                } footer: {
                    if isInvalid {
                        Text(Strings.text("error_url")).foregroundStyle(Palette.error)
                    } else if edited == .crowdsourcing {
                        Text(Strings.text("crowdsourcing_address_note"))
                    }
                }
                Button(Strings.text("restore_default")) { text = edited.initialValue }
                    .disabled(text == edited.initialValue)
            }
            .scrollContentBackground(.hidden)
            .screen(title: edited.title)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button(Strings.text("cancel")) { dismiss() }
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button(Strings.text("save"), action: save).accessibilityIdentifier("save")
                }
            }
        }
        .onAppear {
            text = current
            isFocused = true
        }
        .onChange(of: text) { isInvalid = false }
    }

    private var current: String {
        switch edited {
        case .server: container.settings.serverAddress
        case .crowdsourcing: container.settings.crowdsourcingAddress
        }
    }

    private func save() {
        guard let address = SettingsStore.validAddress(text) else {
            isInvalid = true
            return
        }
        switch edited {
        case .server: _ = container.changeServer(to: address)
        case .crowdsourcing: container.settings.crowdsourcingAddress = address
        }
        dismiss()
    }
}
