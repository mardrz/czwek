// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import MapLibre
import SwiftUI

/// A MapLibre map in the style chosen in the settings, for every screen with a map.
///
/// It keeps no content of its own. A screen adds sources and layers in `onStyle`, which runs again
/// when the style changes between light and dark, and updates them in `onUpdate`.
struct MapCanvas: UIViewRepresentable {
    @Environment(AppContainer.self) private var container
    @Environment(\.colorScheme) private var colourScheme
    /// Where the map starts. Later changes have no effect; move the map in `onUpdate`.
    let camera: MapCamera
    var showsUser = false
    /// Space covered by bars and sheets.
    var insets = UIEdgeInsets.zero
    var onStyle: (MLNMapView, MLNStyle) -> Void = { _, _ in }
    var onUpdate: (MLNMapView) -> Void = { _ in }
    /// The map stopped moving, whether or not its tiles have arrived. The reason tells who moved it.
    var onMove: (MLNMapView, MLNCameraChangeReason) -> Void = { _, _ in }
    /// The style could not be loaded, for example without a connection.
    var onFailure: (MLNMapView) -> Void = { _ in }
    /// The map came to rest after moving, with all its tiles.
    var onIdle: (MLNMapView) -> Void = { _ in }
    var onTap: (MLNMapView, CGPoint) -> Void = { _, _ in }
    var onLongPress: (MLNMapView, CGPoint) -> Void = { _, _ in }

    func makeUIView(context: Context) -> MLNMapView {
        let map = MLNMapView(frame: .zero, styleURL: styleURL)
        map.delegate = context.coordinator
        map.setCenter(camera.centre.coordinate, zoomLevel: camera.zoom, animated: false)
        map.logoView.isHidden = true
        map.accessibilityIdentifier = "map"
        let tap = UITapGestureRecognizer(target: context.coordinator, action: #selector(Coordinator.tapped))
        for case let other as UITapGestureRecognizer in map.gestureRecognizers ?? []
            where other.numberOfTapsRequired > 1 {
            tap.require(toFail: other)
        }
        map.addGestureRecognizer(tap)
        map.addGestureRecognizer(UILongPressGestureRecognizer(
            target: context.coordinator, action: #selector(Coordinator.pressed)
        ))
        return map
    }

    func updateUIView(_ map: MLNMapView, context: Context) {
        context.coordinator.canvas = self
        if map.styleURL != styleURL { map.styleURL = styleURL }
        if map.showsUserLocation != showsUser { map.showsUserLocation = showsUser }
        if map.contentInset != insets {
            map.setContentInset(insets, animated: false, completionHandler: nil)
        }
        if map.style != nil { onUpdate(map) }
    }

    func makeCoordinator() -> Coordinator {
        Coordinator(canvas: self)
    }

    private var styleURL: URL {
        container.mapStyle(isDeviceDark: colourScheme == .dark)
    }

    final class Coordinator: NSObject, MLNMapViewDelegate {
        var canvas: MapCanvas

        init(canvas: MapCanvas) {
            self.canvas = canvas
        }

        func mapView(_ mapView: MLNMapView, didFinishLoading style: MLNStyle) {
            canvas.onStyle(mapView, style)
            canvas.onUpdate(mapView)
        }

        func mapViewDidFailLoadingMap(_ mapView: MLNMapView, withError error: Error) {
            canvas.onFailure(mapView)
        }

        func mapView(
            _ mapView: MLNMapView, regionDidChangeWith reason: MLNCameraChangeReason, animated: Bool
        ) {
            canvas.onMove(mapView, reason)
        }

        func mapViewDidBecomeIdle(_ mapView: MLNMapView) {
            canvas.onIdle(mapView)
        }

        @objc func tapped(_ recogniser: UITapGestureRecognizer) {
            guard let map = recogniser.view as? MLNMapView else { return }
            canvas.onTap(map, recogniser.location(in: map))
        }

        @objc func pressed(_ recogniser: UILongPressGestureRecognizer) {
            guard recogniser.state == .began, let map = recogniser.view as? MLNMapView else { return }
            canvas.onLongPress(map, recogniser.location(in: map))
        }
    }
}
