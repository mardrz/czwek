// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import MapLibre
import sharedKit
import SwiftUI

/// The route of a journey, with pins at both ends. Without a journey it shows only the ends.
struct JourneyMap: View {
    @State private var renderer = JourneyMapRenderer()
    let journey: Journey?
    let origin: GeoPoint
    let destination: GeoPoint
    /// Where the user is, when a journey is in progress.
    var user: GeoPoint?
    var vehicle: Vehicle?
    /// What to show at first and whenever its key changes, instead of the whole journey.
    var focus: Focus?

    struct Vehicle: Equatable {
        let position: GeoPoint
        let line: LineInfo
    }

    struct Focus {
        let key: String
        let points: [GeoPoint]
    }

    var body: some View {
        MapCanvas(
            camera: MapCamera(centre: origin, zoom: 13),
            onStyle: { renderer.prepare($1, isDark: $0.styleURL?.lastPathComponent == "dark") },
            onUpdate: { renderer.update($0, content: self) }
        )
    }
}

/// Draws a `JourneyMap`. It remembers what the map shows, to change only what is different.
@MainActor
final class JourneyMapRenderer {
    private var traits = UITraitCollection(userInterfaceStyle: .light)
    private var drawnRoute: String?
    private var shownFocus: String?
    private var vehicleLine: LineInfo?
    private var user: MLNShapeSource?
    private var vehicle: MLNShapeSource?
    private var ends: MLNShapeSource?

    private static let prefix = "journey-"
    /// Keeps the map from zooming in too far when both ends of the focus are close, in degrees.
    private static let minimumSpan = 0.003

    /// Adds markers to a new style, in which nothing is left of the previous one.
    func prepare(_ style: MLNStyle, isDark: Bool) {
        traits = UITraitCollection(userInterfaceStyle: isDark ? .dark : .light)
        drawnRoute = nil
        vehicleLine = nil
        if let pin = UIImage(named: "pin", in: nil, compatibleWith: traits) {
            style.setImage(pin.flattened(height: 40), forName: Self.prefix + "pin")
        }
        ends = addSource("ends", to: style)
        vehicle = addSource("vehicle", to: style)
        user = addSource("user", to: style)
        guard let ends, let vehicle, let user else { return }

        let pins = MLNSymbolStyleLayer(identifier: Self.prefix + "pins", source: ends)
        pins.iconImageName = NSExpression(forConstantValue: Self.prefix + "pin")
        pins.iconAnchor = NSExpression(forConstantValue: "bottom")
        pins.iconAllowsOverlap = NSExpression(forConstantValue: true)
        style.addLayer(pins)

        let dot = MLNCircleStyleLayer(identifier: Self.prefix + "user-dot", source: user)
        dot.circleRadius = NSExpression(forConstantValue: 8)
        dot.circleColor = NSExpression(forConstantValue: resolved(Palette.primary))
        dot.circleStrokeWidth = NSExpression(forConstantValue: 3)
        dot.circleStrokeColor = NSExpression(forConstantValue: resolved(Palette.onPrimary))
        style.addLayer(dot)

        let marker = MLNSymbolStyleLayer(identifier: Self.prefix + "vehicle-marker", source: vehicle)
        marker.iconImageName = NSExpression(forConstantValue: Self.prefix + "vehicle")
        marker.iconAllowsOverlap = NSExpression(forConstantValue: true)
        style.addLayer(marker)
    }

    func update(_ map: MLNMapView, content: JourneyMap) {
        guard let style = map.style, ends != nil else { return }
        drawRoute(content, in: style)
        user?.shape = content.user.map(Self.point)
        if let line = content.vehicle?.line, line != vehicleLine {
            vehicleLine = line
            style.setImage(.vehicle(line), forName: Self.prefix + "vehicle")
        }
        vehicle?.shape = content.vehicle.map { Self.point($0.position) }
        moveCamera(map, content: content)
    }

    private func drawRoute(_ content: JourneyMap, in style: MLNStyle) {
        let key = content.journey.map { "\($0.id) \($0.legs.map(\.shape.count))" } ?? "none"
        guard key != drawnRoute else { return }
        drawnRoute = key
        for layer in style.layers where layer.identifier.hasPrefix(Self.prefix + "leg-") { style.removeLayer(layer) }
        for source in style.sources where source.identifier.hasPrefix(Self.prefix + "leg-") {
            style.removeSource(source)
        }
        let first = content.journey?.legs.first?.shape.first ?? content.origin
        let last = content.journey?.legs.last?.shape.last ?? content.destination
        ends?.shape = MLNShapeCollectionFeature(shapes: [first, last].map(Self.point))
        guard let pins = style.layer(withIdentifier: Self.prefix + "pins") else { return }
        for (index, leg) in (content.journey?.legs ?? []).enumerated() where leg.shape.count > 1 {
            var coordinates = leg.shape.map(\.coordinate)
            let source = MLNShapeSource(
                identifier: "\(Self.prefix)leg-\(index)",
                shape: MLNPolyline(coordinates: &coordinates, count: UInt(coordinates.count)), options: nil
            )
            style.addSource(source)
            for layer in layers(for: leg, source: source) { style.insertLayer(layer, below: pins) }
        }
    }

    /// Rides have the colour of their line with a contrasting edge; walks are dotted.
    private func layers(for leg: Leg, source: MLNShapeSource) -> [MLNLineStyleLayer] {
        func layer(_ name: String, colour: UIColor, width: Double) -> MLNLineStyleLayer {
            let layer = MLNLineStyleLayer(identifier: "\(source.identifier)-\(name)", source: source)
            layer.lineColor = NSExpression(forConstantValue: colour)
            layer.lineWidth = NSExpression(forConstantValue: width)
            layer.lineCap = NSExpression(forConstantValue: "round")
            layer.lineJoin = NSExpression(forConstantValue: "round")
            return layer
        }
        let edge = resolved(Palette.onBackground)
        guard let line = leg.line else {
            let dots = layer("dots", colour: edge, width: 5)
            dots.lineDashPattern = NSExpression(forConstantValue: [0, 2])
            return [dots]
        }
        return [layer("edge", colour: edge, width: 8), layer("line", colour: UIColor(Color(line.colour)), width: 5)]
    }

    /// The colour that suits the map, which can be dark while the app is light.
    private func resolved(_ colour: Color) -> UIColor {
        UIColor(colour).resolvedColor(with: traits)
    }

    private func moveCamera(_ map: MLNMapView, content: JourneyMap) {
        let key = content.focus?.key ?? "route \(drawnRoute ?? "")"
        guard key != shownFocus, map.bounds.width > 0, map.bounds.height > 0 else { return }
        let points = content.focus?.points ?? content.journey.map { $0.legs.flatMap(\.shape) } ?? []
        let isFirst = shownFocus == nil
        shownFocus = key
        guard let bounds = Self.bounds(points.isEmpty ? [content.origin, content.destination] : points) else { return }
        let side = min(40, map.bounds.width / 6)
        let padding = UIEdgeInsets(
            top: min(56, map.bounds.height / 4), left: side, bottom: min(24, map.bounds.height / 8), right: side
        )
        map.setVisibleCoordinateBounds(bounds, edgePadding: padding, animated: !isFirst, completionHandler: nil)
    }

    static func bounds(_ points: [GeoPoint]) -> MLNCoordinateBounds? {
        let latitudes = points.map(\.latitude)
        let longitudes = points.map(\.longitude)
        guard let south = latitudes.min(), let north = latitudes.max(), let west = longitudes.min(),
              let east = longitudes.max()
        else { return nil }
        let height = max(0, minimumSpan - (north - south)) / 2
        let width = max(0, minimumSpan - (east - west)) / 2
        return MLNCoordinateBounds(
            sw: CLLocationCoordinate2D(latitude: south - height, longitude: west - width),
            ne: CLLocationCoordinate2D(latitude: north + height, longitude: east + width)
        )
    }

    private func addSource(_ name: String, to style: MLNStyle) -> MLNShapeSource {
        let source = MLNShapeSource(identifier: Self.prefix + name, shape: nil, options: nil)
        style.addSource(source)
        return source
    }

    private static func point(_ point: GeoPoint) -> MLNPointFeature {
        let feature = MLNPointFeature()
        feature.coordinate = point.coordinate
        return feature
    }
}

private extension UIImage {
    /// A bitmap of a vector image, which MapLibre needs.
    func flattened(height: CGFloat) -> UIImage {
        let size = CGSize(width: size.width * height / size.height, height: height)
        return UIGraphicsImageRenderer(size: size).image { _ in draw(in: CGRect(origin: .zero, size: size)) }
    }

    /// The icon of a line's vehicle on a disc in the line's colours.
    static func vehicle(_ line: LineInfo) -> UIImage {
        let side: CGFloat = 36
        let foreground = UIColor(Color(line.textColour))
        return UIGraphicsImageRenderer(size: CGSize(width: side, height: side)).image { _ in
            let disc = UIBezierPath(ovalIn: CGRect(x: 1, y: 1, width: side - 2, height: side - 2))
            UIColor(Color(line.colour)).setFill()
            disc.fill()
            foreground.setStroke()
            disc.lineWidth = 2
            disc.stroke()
            UIImage(named: line.type.iconName)?.withTintColor(foreground, renderingMode: .alwaysOriginal)
                .draw(in: CGRect(x: 7, y: 7, width: side - 14, height: side - 14))
        }
    }
}
