// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import sharedKit
import SwiftUI

/// The most important thing to say about the map: no position, no connection, loading, or too far out.
struct MapNotices: View {
    @Environment(AppContainer.self) private var container
    @Environment(\.openURL) private var openURL
    let model: MapModel

    var body: some View {
        if model.locating == .waiting {
            MapNotice(text: Strings.text("waiting_position"), isBusy: true)
        } else if model.locating == .failed {
            locationFailure
        } else if let kind = model.failure ?? (model.reloadMap == nil ? nil : .server) {
            MapNotice(
                iconName: kind.iconName, text: Strings.text(kind.messageKey),
                buttonTitle: Strings.text("try_again")
            ) { model.retry() }
        } else if model.isZoomedOut {
            MapNotice(iconName: "info", text: Strings.text("zoom_in_for_stops"))
        } else if model.isLoading, model.stops.isEmpty {
            MapNotice(text: Strings.text("loading"), isBusy: true)
        }
    }

    @ViewBuilder private var locationFailure: some View {
        if container.location.isRefused {
            MapNotice(
                iconName: "error_gps", text: Strings.text("no_location_access"),
                buttonTitle: Strings.text("open_settings"), onClose: model.dismissLocating
            ) { openURL(.appSettings) }
        } else {
            MapNotice(
                iconName: "error_gps", text: Strings.text("error_gps"), buttonTitle: Strings.text("try_again"),
                onClose: model.dismissLocating
            ) { Task { await model.locate() } }
        }
    }
}

private struct MapNotice: View {
    @Environment(\.dynamicTypeSize) private var textSize
    var iconName: String?
    let text: String
    var isBusy = false
    var buttonTitle: String?
    var onClose: (() -> Void)?
    var action: () -> Void = {}

    var body: some View {
        let layout = textSize.isAccessibilitySize
            ? AnyLayout(VStackLayout(alignment: .leading, spacing: 8)) : AnyLayout(HStackLayout(spacing: 12))
        layout {
            if let iconName { Icon(iconName) }
            if isBusy { ProgressView() }
            Text(text)
                .bimbaFont(.subheadline)
                .frame(maxWidth: isBusy ? nil : .infinity, alignment: .leading)
                .accessibilityIdentifier("mapNotice")
            if let buttonTitle {
                Button(action: action) { Text(buttonTitle).bimbaFont(.subheadline).frame(minHeight: 32) }
                    .buttonStyle(.bordered)
                    .accessibilityIdentifier("mapNoticeAction")
            }
            if let onClose {
                Button(action: onClose) {
                    Icon("cancel", label: Strings.text("close")).frame(minWidth: 32, minHeight: 32)
                }
            }
        }
        .foregroundStyle(Palette.onSurface)
        .padding(.horizontal, 16)
        .padding(.vertical, 10)
        .background(Palette.surfaceContainerHigh, in: RoundedRectangle(cornerRadius: 20))
        .shadow(color: .black.opacity(0.25), radius: 4, y: 2)
    }
}
