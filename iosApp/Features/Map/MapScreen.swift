// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import MapLibre
import sharedKit
import SwiftUI

/// The Map tab: stops in the visible area, a search, and what can be done with a place.
struct MapScreen: View {
    @Environment(AppContainer.self) private var container

    var body: some View {
        MapContent(container: container)
            .screen(title: Strings.text("title_map"), isRoot: true)
            .toolbarBackground(Palette.surface, for: .navigationBar)
            .toolbarBackground(.visible, for: .navigationBar)
            .toolbar { ToolbarItem(placement: .principal) { title } }
    }

    /// The usual title would be in the system font, because the bar has its own background here.
    private var title: some View {
        Text(Strings.text("title_map"))
            .bimbaFont(.headline)
            .lineLimit(1)
            .dynamicTypeSize(...DynamicTypeSize.xxxLarge)
            .accessibilityAddTraits(.isHeader)
    }
}

private struct MapContent: View {
    private static let searchHeight: CGFloat = 68
    /// About the height of the sheet for a stop at the usual text size, for placing the map at once.
    private static let sheetHeight: CGFloat = 340
    /// The search and the card on wide screens.
    private static let panelWidth: CGFloat = 420

    @Environment(AppContainer.self) private var container
    @Environment(Router.self) private var router
    @Environment(\.colorScheme) private var colourScheme
    @Environment(\.horizontalSizeClass) private var width
    @Environment(\.bottomBar) private var bar
    @State private var model: MapModel
    @State private var drawing = MapDrawing()
    @State private var compass = Compass()
    @State private var text = ""
    @State private var cardHeight = MapContent.sheetHeight
    @FocusState private var isFocused: Bool

    init(container: AppContainer) {
        _model = State(initialValue: MapModel(container: container))
    }

    private var isVisible: Bool { router.tab == .map && router.isAtRoot }
    private var isCompact: Bool { width != .regular }
    private var isSearching: Bool { !text.trimmed.isEmpty }

    var body: some View {
        ZStack(alignment: .topLeading) {
            GeometryReader { geometry in
                map(safeArea: geometry.safeAreaInsets).ignoresSafeArea()
            }
            .ignoresSafeArea(.keyboard)
            locationButton
            if isSearching, isCompact { Palette.surface.ignoresSafeArea() }
            VStack(alignment: .leading, spacing: 8) {
                SearchField(text: $text, isFocused: $isFocused) { isFocused = false }
                    .floating(in: Capsule())
                    .padding(.horizontal, isSearching && isCompact ? 16 : 0)
                if isSearching {
                    suggestions
                } else {
                    MapNotices(model: model)
                    if !isCompact, let selection = model.selection {
                        card(selection)
                            .padding(16)
                            .floating(Palette.surfaceContainerLow, in: RoundedRectangle(cornerRadius: 28))
                    }
                }
            }
            .frame(maxWidth: isCompact ? .infinity : Self.panelWidth)
            .padding(.horizontal, isSearching && isCompact ? 0 : 16)
            .padding(.vertical, 8)
        }
        .sheet(isPresented: isSheetPresented) { sheet }
        .onChange(of: container.location.position) { _, position in model.userMoved(to: position) }
        .onChange(of: container.settings.serverAddress) { model.retry() }
        .onChange(of: cardHeight) { old, new in
            if abs(new - old) > 20 { model.sheetResized() }
        }
        .task(id: isVisible && container.location.isAllowed) { await followUser() }
    }

    private var suggestions: some View {
        SuggestionsView(text: text) { place in
            isFocused = false
            text = ""
            model.select(place, isExactStop: false, minimumZoom: MapModel.placeZoom)
        }
        .background(Palette.surface, in: RoundedRectangle(cornerRadius: isCompact ? 0 : 28))
        .clipShape(RoundedRectangle(cornerRadius: isCompact ? 0 : 28))
    }

    /// The map keeps clear of the bar also while the keyboard hides it, or it would jump.
    private func map(safeArea: EdgeInsets) -> some View {
        let deviceBottom = safeArea.bottom - bar.coveredHeight
        let content = MapDrawing.Content(
            stops: model.stops, selected: model.selection?.place, user: userPosition, heading: compass.heading,
            isDark: container.isMapDark(isDeviceDark: colourScheme == .dark), target: model.target,
            coveredHeight: isCompact && model.selection != nil ? cardHeight + deviceBottom : 0,
            coveredWidth: isCompact || model.selection == nil ? 0 : Self.panelWidth + 16
        )
        return MapCanvas(
            camera: container.settings.mapCamera,
            insets: UIEdgeInsets(
                top: safeArea.top + Self.searchHeight, left: 0, bottom: deviceBottom + bar.height, right: 0
            ),
            onStyle: { map, style in
                map.attributionButtonPosition = .bottomLeft
                drawing.install(in: style)
                model.reloadMap = nil
                showStops(in: map)
            },
            onUpdate: { drawing.update($0, with: content) },
            onMove: { map, reason in
                if reason.isGesture { model.stopTracking() }
                showStops(in: map)
            },
            onFailure: { map in
                model.reloadMap = { [weak map] in map?.reloadStyle(nil) }
                showStops(in: map)
            },
            onIdle: { showStops(in: $0) },
            onTap: { map, point in
                guard !isFocused else { return isFocused = false }
                if let stop = drawing.stop(at: point, in: map) {
                    model.select(stop, isExactStop: true)
                } else {
                    pick(point, on: map)
                }
            },
            onLongPress: { map, point in pick(point, on: map) }
        )
    }

    private func pick(_ point: CGPoint, on map: MLNMapView) {
        let position = GeoPoint(map.convert(point, toCoordinateFrom: map))
        Task { await model.pick(position) }
    }

    /// Remembers the camera and loads stops. Waits for the end of the current view update, as the map
    /// reports a move while it is being updated.
    private func showStops(in map: MLNMapView) {
        guard !map.bounds.isEmpty else { return }
        let bounds = map.visibleCoordinateBounds
        let camera = MapCamera(centre: GeoPoint(map.centerCoordinate), zoom: map.zoomLevel)
        Task {
            container.settings.mapCamera = camera
            model.show(
                .visible(
                    south: bounds.sw.latitude, west: bounds.sw.longitude,
                    north: bounds.ne.latitude, east: bounds.ne.longitude
                ),
                zoom: camera.zoom
            )
        }
    }

    private var userPosition: GeoPoint? {
        container.location.isAllowed ? container.location.position : nil
    }

    private func followUser() async {
        guard isVisible, container.location.isAllowed else { return }
        container.location.follow()
        compass.start()
        while !Task.isCancelled { try? await Task.sleep(for: .seconds(3600)) }
        container.location.unfollow()
        compass.stop()
    }

    private var locationButton: some View {
        Button {
            isFocused = false
            Task { await model.locate() }
        } label: {
            Icon(model.isTracking ? "gps_black" : "gps", label: Strings.text("show_user_location"))
                .padding(14)
                .foregroundStyle(Palette.onSecondaryContainer)
                .floating(Palette.secondaryContainer, in: Circle())
        }
        .accessibilityAddTraits(model.isTracking ? .isSelected : [])
        .accessibilityIdentifier("showLocation")
        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .bottomTrailing)
        .padding(16)
    }

    private var isSheetPresented: Binding<Bool> {
        Binding(
            get: { isCompact && isVisible && model.selection != nil },
            set: { if !$0, isVisible { model.deselect() } }
        )
    }

    private var sheet: some View {
        ScrollView {
            if let selection = model.selection {
                card(selection)
                    .padding(.horizontal, 24)
                    .padding(.top, 24)
                    .padding(.bottom, 16)
                    .onGeometryChange(for: CGFloat.self) { $0.size.height } action: { cardHeight = $0 }
            }
        }
        .scrollBounceBehavior(.basedOnSize)
        .presentationDetents([.height(cardHeight), .large])
        .presentationDragIndicator(.visible)
        .presentationBackground(Palette.surfaceContainerLow)
        .presentationBackgroundInteraction(.enabled(upThrough: .height(cardHeight)))
    }

    private func card(_ selection: MapModel.Selection) -> some View {
        PlaceCard(
            selection: selection,
            onDepartures: {
                router.open(.departures(
                    DeparturesInput(stop: selection.place, isExactStop: selection.isExactStop)
                ))
            },
            onGo: {
                let request = await model.go()
                model.deselect()
                if let request {
                    router.open(.journeys(request), in: .journey)
                } else {
                    router.show(.journey)
                }
            },
            onUse: { isOrigin in
                container.journeyDraft.use(selection.place, asOrigin: isOrigin)
                model.deselect()
            },
            onClose: { model.deselect() }
        )
    }
}

private extension MLNCameraChangeReason {
    var isGesture: Bool {
        !isDisjoint(with: [
            .gesturePan, .gesturePinch, .gestureRotate, .gestureZoomIn, .gestureZoomOut, .gestureOneFingerZoom,
            .gestureTilt,
        ])
    }
}
