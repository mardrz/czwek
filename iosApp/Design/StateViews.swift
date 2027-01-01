// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import sharedKit
import SwiftUI

/// A picture with a text in the middle of the screen, and a button when there is something to do.
struct MessageView: View {
    let iconName: String
    let text: String
    var buttonTitle: String?
    var action: () -> Void = {}

    var body: some View {
        ScrollView {
            VStack(spacing: 16) {
                Icon(iconName, size: 72)
                    .foregroundStyle(Palette.primary)
                Text(text)
                    .bimbaFont(.title3)
                    .multilineTextAlignment(.center)
                    .foregroundStyle(Palette.onSurface)
                if let buttonTitle {
                    Button(buttonTitle, action: action)
                        .buttonStyle(.borderedProminent)
                        .foregroundStyle(Palette.onPrimary)
                }
            }
            .padding(24)
            .frame(maxWidth: 480)
            .containerRelativeFrame([.horizontal, .vertical])
        }
        .scrollBounceBehavior(.basedOnSize)
    }
}

/// What went wrong, with a way to try again.
struct ErrorView: View {
    let kind: ErrorKind
    var retry: (() -> Void)?

    var body: some View {
        MessageView(
            iconName: kind.iconName, text: Strings.text(kind.messageKey),
            buttonTitle: retry == nil ? nil : Strings.text("try_again"), action: retry ?? {}
        )
    }
}

/// Shown while content is on its way.
struct LoadingView: View {
    var text = Strings.text("loading")

    var body: some View {
        VStack(spacing: 16) {
            ProgressView().controlSize(.large)
            Text(text)
                .bimbaFont(.body)
                .foregroundStyle(Palette.onSurfaceVariant)
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .accessibilityElement(children: .combine)
    }
}

/// Chooses between loading, an error and the content.
struct LoadableView<Value, Content: View>: View {
    let state: Loadable<Value>
    var retry: (() -> Void)?
    @ViewBuilder let content: (Value) -> Content

    var body: some View {
        switch state {
        case .loading: LoadingView()
        case let .failed(kind): ErrorView(kind: kind, retry: retry)
        case let .loaded(value): content(value)
        }
    }
}
