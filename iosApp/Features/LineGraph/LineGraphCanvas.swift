// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import sharedKit
import SwiftUI
import UIKit

/// The graph of one direction, to zoom and move around in. Every stop is a button.
///
/// UIKit draws it, because SwiftUI cannot zoom a scroll view around the fingers.
struct LineGraphCanvas: UIViewRepresentable {
    @Environment(\.usesSystemFont) private var usesSystemFont
    @Environment(\.dynamicTypeSize) private var textSize
    let graph: DirectionGraph
    let line: LineInfo
    let open: (Place) -> Void

    func makeUIView(context: Context) -> GraphScrollView {
        let view = GraphScrollView()
        view.accessibilityIdentifier = "lineGraph"
        return view
    }

    func updateUIView(_ view: GraphScrollView, context: Context) {
        view.open = open
        view.show(graph, line: line, style: .init(usesSystemFont: usesSystemFont, textSize: textSize))
    }
}

/// Zooms and centres a `GraphContentView`, and starts at the current stop.
final class GraphScrollView: UIScrollView, UIScrollViewDelegate {
    /// What the size of the drawing depends on, besides the graph.
    struct Style: Equatable {
        let usesSystemFont: Bool
        let textSize: DynamicTypeSize
    }

    private static let largestZoom: CGFloat = 4
    /// Sharper text than this would take too much memory for no visible gain.
    private static let largestDetail: CGFloat = 2.5

    var open: (Place) -> Void = { _ in }
    private var content: GraphContentView?
    private var style: Style?
    private var laidOutSize = CGSize.zero

    override init(frame: CGRect) {
        super.init(frame: frame)
        delegate = self
        backgroundColor = .clear
        contentInsetAdjustmentBehavior = .never
        let tap = UITapGestureRecognizer(target: self, action: #selector(doubleTapped))
        tap.numberOfTapsRequired = 2
        addGestureRecognizer(tap)
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("not used")
    }

    /// The graph itself never changes, as each direction has a view of its own.
    func show(_ graph: DirectionGraph, line: LineInfo, style: Style) {
        guard style != self.style else { return }
        self.style = style
        content?.removeFromSuperview()
        zoomScale = 1
        let content = GraphContentView(graph: graph, line: line, usesSystemFont: style.usesSystemFont) { [weak self] in
            self?.open($0)
        }
        addSubview(content)
        contentSize = content.bounds.size
        self.content = content
        laidOutSize = .zero
        setNeedsLayout()
    }

    override func layoutSubviews() {
        super.layoutSubviews()
        guard let content, bounds.width > 0, bounds.height > 0, bounds.size != laidOutSize else { return }
        let isFirst = laidOutSize == .zero
        laidOutSize = bounds.size
        let size = content.bounds.size
        minimumZoomScale = min(1, bounds.width / size.width, visibleHeight / size.height)
        maximumZoomScale = Self.largestZoom
        if isFirst {
            zoomScale = max(minimumZoomScale, min(1, bounds.width / size.width), 0.6)
        } else {
            zoomScale = max(zoomScale, minimumZoomScale)
        }
        centre()
        if isFirst { scrollToCurrentStop() }
    }

    override func safeAreaInsetsDidChange() {
        super.safeAreaInsetsDidChange()
        centre()
    }

    /// Lets a finger that rests on a stop still move or zoom the graph, instead of pressing the stop.
    override func touchesShouldCancel(in view: UIView) -> Bool {
        true
    }

    /// The height above the home indicator. The graph goes on behind it, but can be moved out.
    private var visibleHeight: CGFloat {
        bounds.height - safeAreaInsets.bottom
    }

    func viewForZooming(in scrollView: UIScrollView) -> UIView? {
        content
    }

    func scrollViewDidZoom(_ scrollView: UIScrollView) {
        centre()
    }

    func scrollViewDidEndZooming(_ scrollView: UIScrollView, with view: UIView?, atScale scale: CGFloat) {
        content?.draw(atScale: traitCollection.displayScale * min(max(1, scale), Self.largestDetail))
    }

    /// Keeps a graph that is smaller than the screen in the middle.
    private func centre() {
        contentInset = UIEdgeInsets(
            top: max(0, (visibleHeight - contentSize.height) / 2), left: max(0, (bounds.width - contentSize.width) / 2),
            bottom: safeAreaInsets.bottom, right: 0
        )
    }

    private func scrollToCurrentStop() {
        guard let content else { return }
        let target = content.convert(content.currentCentre, to: self)
        contentOffset = CGPoint(
            x: offset(target.x, visible: bounds.width, total: contentSize.width, inset: contentInset.left),
            y: offset(target.y, visible: visibleHeight, total: contentSize.height, inset: contentInset.top)
        )
    }

    private func offset(_ target: CGFloat, visible: CGFloat, total: CGFloat, inset: CGFloat) -> CGFloat {
        total <= visible ? -inset : min(max(0, target - visible / 2), total - visible)
    }

    @objc private func doubleTapped(_ recogniser: UITapGestureRecognizer) {
        guard let content else { return }
        if zoomScale > 1.5 {
            setZoomScale(max(minimumZoomScale, min(1, bounds.width / content.bounds.width)), animated: true)
        } else {
            let centre = recogniser.location(in: content)
            let size = CGSize(width: bounds.width / 2, height: bounds.height / 2)
            zoom(
                to: CGRect(
                    x: centre.x - size.width / 2, y: centre.y - size.height / 2, width: size.width, height: size.height
                ),
                animated: true
            )
        }
    }
}

/// The drawing: a card for each stop, over the lines that join them.
final class GraphContentView: UIView {
    private let graph: DirectionGraph
    private let cards: [StopCard]
    private let lines = CAShapeLayer()
    private let circles = CAShapeLayer()
    private let arrows = CAShapeLayer()
    private let metrics: Metrics

    /// Sizes that grow with the text, but not so much that only one stop fits on the screen.
    private struct Metrics {
        private let scale = min(UIFontMetrics(forTextStyle: .body).scaledValue(for: 100) / 100, 1.8)
        let margin: CGFloat = 24
        let arrow: CGFloat = 7

        var card: CGSize { CGSize(width: 160 * scale, height: 52 * scale) }
        var column: CGFloat { card.width + 24 }
        var row: CGFloat { card.height + 36 }

        func centre(_ point: GraphLayout.Point) -> CGPoint {
            CGPoint(
                x: margin + card.width / 2 + point.x * column, y: margin + card.height / 2 + point.y * row
            )
        }

        func size(_ layout: GraphLayout) -> CGSize {
            CGSize(
                width: 2 * margin + card.width + layout.width * column,
                height: 2 * margin + card.height + CGFloat(max(0, layout.rowCount - 1)) * row
            )
        }
    }

    init(graph: DirectionGraph, line: LineInfo, usesSystemFont: Bool, open: @escaping (Place) -> Void) {
        let metrics = Metrics()
        self.graph = graph
        self.metrics = metrics
        cards = graph.stops.enumerated().map { index, stop in
            let card = StopCard(stop: stop, line: index == graph.current ? line : nil, usesSystemFont: usesSystemFont)
            card.bounds = CGRect(origin: .zero, size: metrics.card)
            card.center = metrics.centre(graph.layout.positions[index])
            card.addAction(UIAction { _ in open(stop) }, for: .touchUpInside)
            return card
        }
        super.init(frame: CGRect(origin: .zero, size: metrics.size(graph.layout)))
        for layer in [lines, circles, arrows] {
            layer.frame = bounds
            layer.fillColor = nil
            layer.lineWidth = 3
            layer.lineJoin = .round
            self.layer.addSublayer(layer)
        }
        circles.lineDashPattern = [7, 5]
        drawEdges()
        cards.forEach(addSubview)
        accessibilityElements = graph.layout.readingOrder.map { cards[$0] }
        setColours()
        registerForTraitChanges([UITraitUserInterfaceStyle.self]) { (view: GraphContentView, _) in
            view.setColours()
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("not used")
    }

    /// The middle of the stop from which the user came, or of the first one.
    var currentCentre: CGPoint {
        let index = graph.current ?? graph.layout.readingOrder.first
        return index.map { cards[$0].center } ?? .zero
    }

    /// Draws again with more pixels, so that enlarged text is sharp.
    func draw(atScale scale: CGFloat) {
        cards.forEach { $0.draw(atScale: scale) }
        for layer in [lines, circles, arrows] { layer.contentsScale = scale }
    }

    private func setColours() {
        let colour = UIColor(Palette.onSurfaceVariant).resolvedColor(with: traitCollection).cgColor
        lines.strokeColor = colour
        circles.strokeColor = colour
        arrows.fillColor = colour
        arrows.strokeColor = nil
    }

    private func drawEdges() {
        let paths = (lines: CGMutablePath(), circles: CGMutablePath(), arrows: CGMutablePath())
        for edge in graph.layout.edges {
            if edge.isBackward {
                drawCircle(edge, on: paths.circles, arrows: paths.arrows)
            } else {
                drawLine(edge, on: paths.lines, arrows: paths.arrows)
            }
        }
        lines.path = paths.lines
        circles.path = paths.circles
        arrows.path = paths.arrows
    }

    /// From the bottom of a card to the top of another, straight past the cards in the rows between.
    private func drawLine(_ edge: GraphLayout.Edge, on path: CGMutablePath, arrows: CGMutablePath) {
        let half = metrics.card.height / 2
        let centres = edge.points.map(metrics.centre)
        guard var end = centres.first else { return }
        end.y += half
        path.move(to: end)
        for (index, centre) in centres.enumerated().dropFirst() {
            let isLast = index == centres.count - 1
            let top = CGPoint(x: centre.x, y: centre.y - half - (isLast ? metrics.arrow : 0))
            let middle = (end.y + top.y) / 2
            path.addCurve(
                to: top, control1: CGPoint(x: end.x, y: middle), control2: CGPoint(x: top.x, y: middle)
            )
            end = CGPoint(x: centre.x, y: centre.y + half)
            if !isLast { path.addLine(to: end) }
        }
        guard let last = centres.last else { return }
        let tip = CGPoint(x: last.x, y: last.y - half - 1)
        arrows.addLines(between: [
            tip, CGPoint(x: tip.x - metrics.arrow, y: tip.y - metrics.arrow - 2),
            CGPoint(x: tip.x + metrics.arrow, y: tip.y - metrics.arrow - 2),
        ])
        arrows.closeSubpath()
    }

    /// Around the right side of all cards, back up to an earlier stop.
    private func drawCircle(_ edge: GraphLayout.Edge, on path: CGMutablePath, arrows: CGMutablePath) {
        let half = metrics.card.width / 2
        var points = edge.points.map(metrics.centre)
        guard points.count == 4 else { return }
        points[0].x += half
        points[3].x += half + metrics.arrow
        path.move(to: points[0])
        path.addArc(tangent1End: points[1], tangent2End: points[2], radius: 12)
        path.addArc(tangent1End: points[2], tangent2End: points[3], radius: 12)
        path.addLine(to: points[3])
        let tip = CGPoint(x: points[3].x - metrics.arrow + 1, y: points[3].y)
        arrows.addLines(between: [
            tip, CGPoint(x: tip.x + metrics.arrow + 2, y: tip.y - metrics.arrow),
            CGPoint(x: tip.x + metrics.arrow + 2, y: tip.y + metrics.arrow),
        ])
        arrows.closeSubpath()
    }
}

/// The name of a stop on a card. The stop from which the user came has the colours of the line.
private final class StopCard: UIControl {
    private let label = UILabel()
    private let border: UIColor

    /// - Parameter line: the line, only for the current stop
    init(stop: Place, line: LineInfo?, usesSystemFont: Bool) {
        border = UIColor(line == nil ? Palette.outline : Palette.onSurface)
        super.init(frame: .zero)
        backgroundColor = line.map { UIColor(Color($0.colour)) } ?? UIColor(Palette.surfaceContainerHigh)
        layer.cornerRadius = 12
        layer.borderWidth = line == nil ? 1 : 2
        label.text = stop.name
        label.textColor = line.map { UIColor(Color($0.textColour)) } ?? UIColor(Palette.onSurface)
        label.font = Typography.uiFont(.subheadline, usesSystemFont: usesSystemFont)
        label.numberOfLines = 2
        label.textAlignment = .center
        label.adjustsFontSizeToFitWidth = true
        label.minimumScaleFactor = 0.6
        addSubview(label)
        isAccessibilityElement = true
        accessibilityLabel = stop.name
        accessibilityTraits = line == nil ? .button : [.button, .selected]
        accessibilityHint = Strings.text("show_departures")
        accessibilityIdentifier = "stop.\(stop.id)"
        setBorder()
        registerForTraitChanges([UITraitUserInterfaceStyle.self]) { (card: StopCard, _) in card.setBorder() }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("not used")
    }

    override var isHighlighted: Bool {
        didSet { alpha = isHighlighted ? 0.6 : 1 }
    }

    override func layoutSubviews() {
        super.layoutSubviews()
        label.frame = bounds.insetBy(dx: 8, dy: 4)
    }

    func draw(atScale scale: CGFloat) {
        label.contentScaleFactor = scale
        layer.contentsScale = scale
    }

    private func setBorder() {
        layer.borderColor = border.resolvedColor(with: traitCollection).cgColor
    }
}
