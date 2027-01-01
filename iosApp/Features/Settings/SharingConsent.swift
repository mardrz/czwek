// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import SwiftUI

/// Explains what crowdsourcing sends and to whom, and turns it on only if the user agrees.
struct SharingConsent: View {
    @Environment(AppContainer.self) private var container
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        ScrollView {
            VStack(spacing: 20) {
                Icon("il_position_send", size: 96)
                Text(Strings.text("crowdsource_vehicle_position"))
                    .bimbaFont(.title2)
                    .accessibilityAddTraits(.isHeader)
                Text(Strings.text("crowdsourcing_consent", container.settings.crowdsourcingAddress))
                    .frame(maxWidth: .infinity, alignment: .leading)
                Button {
                    container.settings.agreeToSharePosition()
                    dismiss()
                } label: {
                    Text(Strings.text("agree_and_share"))
                        .foregroundStyle(Palette.onPrimary)
                        .frame(maxWidth: .infinity)
                }
                .buttonStyle(.borderedProminent)
                .accessibilityIdentifier("agree")
                Button { dismiss() } label: {
                    Text(Strings.text("do_not_share")).frame(maxWidth: .infinity)
                }
                .buttonStyle(.bordered)
                .accessibilityIdentifier("refuse")
            }
            .controlSize(.large)
            .foregroundStyle(Palette.onSurface)
            .padding(24)
            .frame(maxWidth: 560)
            .frame(maxWidth: .infinity)
        }
        .background(Palette.surface)
    }
}
