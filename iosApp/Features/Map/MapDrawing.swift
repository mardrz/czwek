// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import MapLibre
import sharedKit
import SwiftUI

/// Draws stops, the chosen place and the user on a map, and finds the stop that was touched.
@MainActor
final class MapDrawing {
    /// Everything to draw.
    struct Content {
        var stops: [Place] = []
        var selected: Place?
        var user: GeoPoint?
        /// Where the device points, in degrees clockwise from north.
        var heading: Double?
        var isDark = false
        var target: MapModel.Target?
        /// Height covered by the sheet.
        var coveredHeight: CGFloat = 0
        /// Width covered by the card that replaces the sheet on wide screens.
        var coveredWidth: CGFloat = 0
    }

    private static let stopsID = "bimba-stops"
    private static let selectedID = "bimba-selected"
    private static let userID = "bimba-user"
    private static let touchSize: CGFloat = 44

    /// What the current style shows; nil while it is new and empty.
    private var drawn: Content?
    private var performedMove = 0

    /// Adds empty layers to a new style, the chosen place on top.
    func install(in style: MLNStyle) {
        for id in [Self.userID, Self.stopsID, Self.selectedID] {
            let source = MLNShapeSource(identifier: id, shape: nil, options: nil)
            style.addSource(source)
            let layer = MLNSymbolStyleLayer(identifier: id, source: source)
            layer.iconImageName = NSExpression(forKeyPath: "icon")
            layer.iconAllowsOverlap = NSExpression(forConstantValue: true)
            layer.iconIgnoresPlacement = NSExpression(forConstantValue: true)
            if id == Self.stopsID {
                layer.iconAnchor = NSExpression(forConstantValue: "bottom")
                layer.iconScale = NSExpression(
                    mglJSONObject: ["interpolate", ["linear"], ["zoom"], 12, 0.5, 16, 1] as [Any]
                )
            }
            if id == Self.userID {
                layer.iconRotation = NSExpression(forKeyPath: "rotation")
                layer.iconRotationAlignment = NSExpression(forConstantValue: "map")
            }
            style.addLayer(layer)
        }
        drawn = nil
    }

    /// Changes only what differs from the last time.
    func update(_ map: MLNMapView, with content: Content) {
        if let style = map.style, style.source(withIdentifier: Self.stopsID) != nil {
            let isNew = drawn == nil || drawn?.isDark != content.isDark
            if isNew { map.attributionButton.tintColor = MapImages.colour(Palette.primary, isDark: content.isDark) }
            if isNew || drawn?.stops != content.stops { draw(content.stops, in: style, isDark: content.isDark) }
            if isNew || drawn?.selected != content.selected {
                draw(content.selected, in: style, isDark: content.isDark)
            }
            if isNew || drawn?.user != content.user || drawn?.heading != content.heading {
                draw(user: content.user, heading: content.heading, in: style, isDark: content.isDark)
            }
            drawn = content
        }
        if let target = content.target, target.number != performedMove, !map.bounds.isEmpty {
            performedMove = target.number
            move(map, to: target, content: content)
        }
    }

    /// The closest stop with its marker under a finger at `point`.
    func stop(at point: CGPoint, in map: MLNMapView) -> Place? {
        guard let stops = drawn?.stops, map.style?.layer(withIdentifier: Self.stopsID) != nil else { return nil }
        let area = CGRect(origin: point, size: .zero).insetBy(dx: -Self.touchSize / 2, dy: -Self.touchSize / 2)
        let features = map.visibleFeatures(in: area, styleLayerIdentifiers: [Self.stopsID])
        let ids = Set(features.compactMap { $0.attribute(forKey: "id") as? String })
        func distance(_ place: Place) -> CGFloat {
            let tip = map.convert(place.position.coordinate, toPointTo: map)
            return hypot(tip.x - point.x, tip.y - MapImages.stopHeight / 2 - point.y)
        }
        return stops.filter { ids.contains($0.id) }.min { distance($0) < distance($1) }
    }

    private func draw(_ stops: [Place], in style: MLNStyle, isDark: Bool) {
        let features = stops.map { stop in
            let colour = StopColours.shared.colour(stopName: stop.name, isDark: isDark)
            let icon = "stop-\(isDark)-\(colour.red)-\(colour.green)-\(colour.blue)"
            if style.image(forName: icon) == nil {
                style.setImage(MapImages.stop(UIColor(Color(colour)), isDark: isDark), forName: icon)
            }
            return feature(at: stop.position, ["id": stop.id, "icon": icon])
        }
        show(features, in: Self.stopsID, of: style)
    }

    private func draw(_ selected: Place?, in style: MLNStyle, isDark: Bool) {
        guard let selected else { return show([], in: Self.selectedID, of: style) }
        let icon = "selected-\(isDark)-\(selected.platform ?? "")"
        style.setImage(MapImages.selected(platform: selected.platform, isDark: isDark), forName: icon)
        show([feature(at: selected.position, ["icon": icon])], in: Self.selectedID, of: style)
    }

    private func draw(user: GeoPoint?, heading: Double?, in style: MLNStyle, isDark: Bool) {
        guard let user else { return show([], in: Self.userID, of: style) }
        let icon = "user-\(isDark)-\(heading != nil)"
        if style.image(forName: icon) == nil {
            style.setImage(MapImages.user(hasHeading: heading != nil, isDark: isDark), forName: icon)
        }
        show([feature(at: user, ["icon": icon, "rotation": heading ?? 0])], in: Self.userID, of: style)
    }

    private func feature(at position: GeoPoint, _ attributes: [String: Any]) -> MLNPointFeature {
        let feature = MLNPointFeature()
        feature.coordinate = position.coordinate
        feature.attributes = attributes
        return feature
    }

    private func show(_ features: [MLNPointFeature], in id: String, of style: MLNStyle) {
        (style.source(withIdentifier: id) as? MLNShapeSource)?.shape = MLNShapeCollectionFeature(shapes: features)
    }

    private func move(_ map: MLNMapView, to target: MapModel.Target, content: Content) {
        let zoom = max(map.zoomLevel, target.minimumZoom ?? map.zoomLevel)
        let camera = MLNMapCamera(
            lookingAtCenter: target.centre.coordinate,
            altitude: MLNAltitudeForZoomLevel(zoom, 0, target.centre.latitude, map.bounds.size),
            pitch: 0, heading: map.direction
        )
        map.setCamera(
            camera, withDuration: UIAccessibility.isReduceMotionEnabled ? 0 : 0.5,
            animationTimingFunction: CAMediaTimingFunction(name: .easeInEaseOut),
            edgePadding: UIEdgeInsets(
                top: 0, left: min(content.coveredWidth, map.bounds.width / 2),
                bottom: max(0, content.coveredHeight - map.contentInset.bottom), right: 0
            ),
            completionHandler: nil
        )
    }
}

/// The pictures on the map. They are drawn here, as a map cannot tint or combine icons by itself.
@MainActor
enum MapImages {
    /// The icon fills 22 of the 24 points of its square; cutting the rest puts the tip at the edge.
    private static let stopSize: CGFloat = 36
    static let stopHeight = stopSize * 22 / 24

    /// The stop icon in the colour of a stop, on a background that stays readable on any map.
    static func stop(_ colour: UIColor, isDark: Bool) -> UIImage {
        UIGraphicsImageRenderer(size: CGSize(width: stopSize, height: stopHeight)).image { context in
            let scale = stopSize / 24
            let background: UIColor = isDark ? .black : .white
            background.setFill()
            context.cgContext.fillEllipse(
                in: CGRect(x: 6 * scale, y: 3 * scale, width: 12 * scale, height: 12 * scale)
            )
            context.cgContext.setShadow(offset: .zero, blur: 2, color: background.cgColor)
            UIImage(named: "stop")?.withTintColor(colour, renderingMode: .alwaysOriginal)
                .draw(in: CGRect(x: 0, y: 0, width: stopSize, height: stopSize))
        }
    }

    /// The pill of Android's `SelectedPlacePill`, with the platform above a dot, or a ring around the dot
    /// when there is no platform to show. The dot is in the middle of the picture, so that it lies on
    /// the place.
    static func selected(platform: String?, isDark: Bool) -> UIImage {
        let (width, dot): (CGFloat, CGFloat) = (32, 18)
        let bottom = platform == nil ? (width - dot) / 2 : 9
        let pill = CGSize(width: width, height: platform == nil ? width : 72)
        let margin: CGFloat = 4
        let centre = CGPoint(x: pill.width / 2 + margin, y: margin + pill.height - bottom - dot / 2)
        let size = CGSize(width: centre.x * 2, height: centre.y * 2)
        return UIGraphicsImageRenderer(size: size).image { context in
            let frame = CGRect(origin: CGPoint(x: margin, y: margin), size: pill)
            let shape = UIBezierPath(roundedRect: frame, cornerRadius: pill.width / 2)
            context.cgContext.saveGState()
            context.cgContext.setShadow(offset: .zero, blur: 3, color: UIColor.black.withAlphaComponent(0.5).cgColor)
            colour(Palette.background, isDark: isDark).setFill()
            shape.fill()
            context.cgContext.restoreGState()
            colour(Palette.outline, isDark: isDark).setStroke()
            shape.stroke()
            colour(Palette.primary, isDark: isDark).setFill()
            context.cgContext.fillEllipse(
                in: CGRect(x: centre.x - dot / 2, y: centre.y - dot / 2, width: dot, height: dot)
            )
            if let platform {
                draw(platform, in: CGRect(x: margin + 3, y: margin + 8, width: pill.width - 6, height: 24), isDark: isDark)
            }
        }
    }

    /// The user's position, with a beam towards `heading` when it is known.
    static func user(hasHeading: Bool, isDark: Bool) -> UIImage {
        let size: CGFloat = 48
        return UIGraphicsImageRenderer(size: CGSize(width: size, height: size)).image { context in
            let fill = colour(Palette.primary, isDark: isDark)
            let middle = size / 2
            if hasHeading {
                let beam = UIBezierPath()
                beam.move(to: CGPoint(x: middle, y: 0))
                beam.addLine(to: CGPoint(x: middle + 9, y: 15))
                beam.addLine(to: CGPoint(x: middle - 9, y: 15))
                beam.close()
                fill.setFill()
                beam.fill()
            }
            context.cgContext.setShadow(offset: .zero, blur: 3, color: UIColor.black.withAlphaComponent(0.5).cgColor)
            UIColor.white.setFill()
            context.cgContext.fillEllipse(in: CGRect(x: middle - 11, y: middle - 11, width: 22, height: 22))
            context.cgContext.setShadow(offset: .zero, blur: 0, color: nil)
            (isDark ? colour(Palette.primary, isDark: false) : fill).setFill()
            context.cgContext.fillEllipse(in: CGRect(x: middle - 8, y: middle - 8, width: 16, height: 16))
        }
    }

    /// Writes `text` in the middle of `frame`, smaller when it is long.
    private static func draw(_ text: String, in frame: CGRect, isDark: Bool) {
        var size: CGFloat = 16
        var attributes: [NSAttributedString.Key: Any] = [:]
        var bounds = CGSize.zero
        repeat {
            attributes = [
                .font: UIFont(name: Typography.fontName, size: size) ?? .systemFont(ofSize: size),
                .foregroundColor: colour(Palette.onBackground, isDark: isDark),
            ]
            bounds = (text as NSString).size(withAttributes: attributes)
            size -= 1
        } while bounds.width > frame.width && size >= 6
        (text as NSString).draw(
            at: CGPoint(x: frame.midX - bounds.width / 2, y: frame.midY - bounds.height / 2),
            withAttributes: attributes
        )
    }

    /// A colour that fits the map, which can be dark while the device is light.
    static func colour(_ colour: Color, isDark: Bool) -> UIColor {
        UIColor(colour).resolvedColor(with: UITraitCollection(userInterfaceStyle: isDark ? .dark : .light))
    }
}

extension View {
    /// Puts the view on a panel floating above the map. The shadow belongs to the panel only, as
    /// `shadow(color:)` would also blur the texts on it.
    func floating(_ colour: Color = Palette.surfaceContainerHigh, in shape: some Shape) -> some View {
        background(colour.shadow(.drop(color: .black.opacity(0.25), radius: 4, y: 2)), in: shape)
    }
}
