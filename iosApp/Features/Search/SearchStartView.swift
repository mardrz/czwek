// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import sharedKit
import SwiftUI

/// What to choose from before typing: favourites and, for journeys, the user's position.
struct SearchStartView: View {
    @Environment(AppContainer.self) private var container
    @Environment(\.openURL) private var openURL
    var offersPosition = false
    /// The favourite is nil when the user chose their position.
    let onPick: (Place, Favourite?) -> Void
    /// The row whose place is being looked up.
    @State private var pending: String?
    @State private var failure: ErrorKind?

    private static let positionRow = "here"

    var body: some View {
        if !offersPosition, container.favourites.favourites.isEmpty {
            MessageView(iconName: "search", text: Strings.text("search_hint"))
        } else {
            list
        }
    }

    private var list: some View {
        List {
            if offersPosition {
                row(Self.positionRow, icon: "gps", title: Strings.text("here"), action: pickPosition)
                    .foregroundStyle(Palette.primary)
            }
            if !container.favourites.favourites.isEmpty {
                Section {
                    ForEach(container.favourites.favourites, id: \.stopId) { favourite in
                        row(
                            favourite.stopId, icon: "favourite_full", title: favourite.stopName,
                            details: Self.filterText(favourite)
                        ) { await pick(favourite) }
                    }
                } header: {
                    Text(Strings.text("title_favourites"))
                        .bimbaFont(.subheadline)
                        .foregroundStyle(Palette.onSurfaceVariant)
                }
            }
            if offersPosition {
                Text(Strings.text("search_hint"))
                    .bimbaFont(.footnote)
                    .foregroundStyle(Palette.onSurfaceVariant)
                    .listRowBackground(Palette.surface)
                    .listRowSeparator(.hidden)
            }
        }
        .placeListStyle()
        .alert(
            failureTitle, isPresented: Binding(get: { failure != nil }, set: { if !$0 { failure = nil } })
        ) {
            if isRefusal { Button(Strings.text("open_settings")) { openURL(.appSettings) } }
            Button(Strings.text("ok"), role: .cancel) {}
        } message: {
            if isRefusal { Text(Strings.text("no_location_message")) }
        }
    }

    private func row(
        _ id: String, icon: String, title: String, details: String = "", action: @escaping () async -> Void
    ) -> some View {
        Button {
            guard pending == nil else { return }
            pending = id
            Task {
                await action()
                pending = nil
            }
        } label: {
            HStack(spacing: 16) {
                Icon(icon, size: 28)
                VStack(alignment: .leading, spacing: 4) {
                    Text(title).bimbaFont(.body).foregroundStyle(Palette.onSurface)
                    if !details.isEmpty {
                        Text(details).bimbaFont(.footnote).foregroundStyle(Palette.onSurfaceVariant)
                    }
                }
                Spacer(minLength: 0)
                if pending == id { ProgressView() }
            }
            .frame(minHeight: 44)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .foregroundStyle(Palette.primary)
        .listRowBackground(Palette.surface)
        .accessibilityIdentifier("start.\(id)")
    }

    private func pickPosition() async {
        guard let position = await container.location.currentPosition() else {
            failure = .locationNeeded
            return
        }
        onPick(Place.companion.currentLocation(position: position, timeZoneId: TimeZone.current.identifier), nil)
    }

    private func pick(_ favourite: Favourite) async {
        let finder = PlaceFinder(container: container)
        switch await Loadable.from({ try await finder.place(of: favourite) }) {
        case let .loaded(place?): onPick(place, favourite)
        case .loaded: failure = .notFound
        case let .failed(kind): failure = kind
        default: break
        }
    }

    private var isRefusal: Bool {
        failure == .locationNeeded && container.location.isRefused
    }

    private var failureTitle: String {
        isRefusal ? Strings.text("no_location_access") : Strings.text(failure?.messageKey ?? "error")
    }

    /// The lines and platforms that a favourite is limited to.
    static func filterText(_ favourite: Favourite) -> String {
        let platforms = favourite.platforms.map { Strings.text("platform", $0) }
        return (favourite.lineNames + platforms).joined(separator: ", ")
    }
}
