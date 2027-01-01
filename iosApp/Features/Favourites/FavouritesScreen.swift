// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import sharedKit
import SwiftUI

/// The Favourites tab: saved stops, each with its next departure.
struct FavouritesScreen: View {
    @Environment(AppContainer.self) private var container
    @Environment(Router.self) private var router
    @Environment(\.scenePhase) private var phase
    @State private var model: NextDeparturesModel?
    @State private var deleted: DeletedFavourite?
    @State private var hasFailed = false
    @State private var editMode = EditMode.inactive

    var body: some View {
        let favourites = container.favourites
        Group {
            if favourites.isDamaged {
                DamagedFavourites(hasFailed: $hasFailed)
            } else if favourites.favourites.isEmpty {
                MessageView(
                    iconName: "favourite_empty", text: Strings.text("no_favourites"),
                    buttonTitle: Strings.text("title_search")
                ) { router.show(.search) }
            } else if let model {
                FavouriteList(model: model, deleted: $deleted, hasFailed: $hasFailed)
            } else {
                LoadingView()
            }
        }
        .safeAreaInset(edge: .bottom, spacing: 0) {
            if let deleted {
                UndoBar(deleted: deleted) { self.deleted = nil } undo: {
                    hasFailed = !favourites.restore(deleted.favourite, at: deleted.index)
                    self.deleted = nil
                }
            }
        }
        .screen(title: Strings.text("title_favourites"), isRoot: true)
        .toolbar {
            if !favourites.favourites.isEmpty {
                ToolbarItem(placement: .topBarTrailing) { EditButton().accessibilityIdentifier("edit") }
            }
        }
        .environment(\.editMode, $editMode)
        .onChange(of: favourites.favourites.isEmpty) { _, isEmpty in
            if isEmpty { editMode = .inactive }
        }
        .alert(Strings.text("cannot_save_favourite"), isPresented: $hasFailed) {
            Button(Strings.text("ok")) {}
        }
        .onAppear {
            guard model == nil else { return }
            let container = container
            model = NextDeparturesModel { try await container.motis.departures(request: $0) }
        }
        .task(id: isActive) {
            guard isActive else { return }
            await model?.run { favourites.favourites }
        }
    }

    /// Whether the user sees this screen. It stays alive in the background when another tab is open.
    private var isActive: Bool {
        phase == .active && model != nil && router.tab == .favourites && router.isAtRoot
    }
}

/// A favourite that can still be restored.
struct DeletedFavourite: Equatable {
    let favourite: Favourite
    let index: Int
}

private struct FavouriteList: View {
    @Environment(AppContainer.self) private var container
    @Environment(Router.self) private var router
    let model: NextDeparturesModel
    @Binding var deleted: DeletedFavourite?
    @Binding var hasFailed: Bool

    var body: some View {
        TimelineView(.periodic(from: .now, by: 5)) { context in
            list(now: context.date)
        }
    }

    private func list(now: Date) -> some View {
        List {
            if let lastUpdate = model.lastUpdate,
               UpdateNotice.isNeeded(lastUpdate: lastUpdate, error: model.refreshError, now: now) {
                UpdateNotice(lastUpdate: lastUpdate, error: model.refreshError, now: now) {
                    Task { await model.refresh(container.favourites.favourites) }
                }
                .buttonStyle(.borderless)
                .plainRow()
            }
            ForEach(container.favourites.favourites, id: \.stopId) { favourite in
                FavouriteCard(favourite: favourite, state: model.card(for: favourite), now: now) {
                    router.open(.departures(DeparturesInput(favourite)))
                }
                .plainRow()
            }
            .onMove(perform: move)
            .onDelete(perform: delete)
        }
        .listStyle(.plain)
        .scrollContentBackground(.hidden)
        .refreshable { await Task { await model.refresh(container.favourites.favourites) }.value }
    }

    private func move(_ source: IndexSet, _ destination: Int) {
        guard let index = source.first else { return }
        hasFailed = !container.favourites.move(from: index, toOffset: destination)
    }

    private func delete(_ indices: IndexSet) {
        guard let index = indices.first else { return }
        let favourite = container.favourites.favourites[index]
        if container.favourites.remove(stopId: favourite.stopId) {
            deleted = DeletedFavourite(favourite: favourite, index: index)
        } else {
            hasFailed = true
        }
    }
}

private extension View {
    /// A row that is only a place for a card.
    func plainRow() -> some View {
        listRowBackground(Color.clear)
            .listRowSeparator(.hidden)
            .listRowInsets(EdgeInsets(top: 6, leading: 16, bottom: 6, trailing: 16))
    }
}

/// Says that a favourite is gone and offers to bring it back for a while.
private struct UndoBar: View {
    @Environment(\.accessibilityVoiceOverEnabled) private var isVoiceOverOn
    let deleted: DeletedFavourite
    let hide: () -> Void
    let undo: () -> Void

    var body: some View {
        HStack(spacing: 12) {
            Text(Strings.text("favourite_deleted"))
                .bimbaFont(.subheadline)
                .frame(maxWidth: .infinity, alignment: .leading)
            Button(Strings.text("undo"), action: undo)
                .bimbaFont(.headline)
                .accessibilityIdentifier("undo")
        }
        .foregroundStyle(Palette.surface)
        .tint(Palette.surface)
        .padding(.horizontal, 16)
        .padding(.vertical, 12)
        .background(Palette.onSurface, in: RoundedRectangle(cornerRadius: 12))
        .frame(maxWidth: 480)
        .padding(.horizontal, 16)
        .padding(.bottom, 8)
        .task(id: deleted) {
            AccessibilityNotification.Announcement(Strings.text("favourite_deleted")).post()
            try? await Task.sleep(for: .seconds(isVoiceOverOn ? 30 : 8))
            if !Task.isCancelled { hide() }
        }
    }
}

/// The saved file is unreadable. Nothing is overwritten until the user gives up on it.
private struct DamagedFavourites: View {
    @Environment(AppContainer.self) private var container
    @Binding var hasFailed: Bool
    @State private var isAsking = false

    var body: some View {
        MessageView(
            iconName: "error_app", text: Strings.text("favourites_damaged"),
            buttonTitle: Strings.text("discard_favourites")
        ) { isAsking = true }
            .confirmationDialog(
                Strings.text("discard_favourites_question"), isPresented: $isAsking, titleVisibility: .visible
            ) {
                Button(Strings.text("discard_favourites"), role: .destructive) {
                    hasFailed = !container.favourites.discardDamagedData()
                }
                .accessibilityIdentifier("confirmDiscard")
                Button(Strings.text("cancel"), role: .cancel) {}
            }
    }
}

extension DeparturesInput {
    /// The board of a favourite with its filters. Position and zone of the stop are not saved; the
    /// board learns the zone from the server.
    init(_ favourite: Favourite) {
        self.init(
            stop: Place(
                kind: .stop, name: favourite.stopName, areas: [], position: GeoPoint(latitude: 0, longitude: 0),
                timeZoneId: TimeZone.current.identifier, stopId: favourite.stopId, parentStopId: nil,
                stopCode: nil, level: nil, lineTypes: []
            ),
            isExactStop: favourite.isExactStop, lineNames: favourite.lineNames, platforms: favourite.platforms
        )
    }
}
