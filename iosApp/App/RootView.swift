// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import SwiftUI

/// The dashboard: tabs under a floating bar, and on wide screens a rail with settings and about.
struct RootView: View {
    @Environment(AppContainer.self) private var container
    @Environment(Router.self) private var router
    @Environment(\.horizontalSizeClass) private var width
    @Environment(\.scenePhase) private var phase

    var body: some View {
        HStack(spacing: 0) {
            if width == .regular { SideRail() }
            TabContent()
        }
        .background(Palette.surfaceContainer)
        .tint(Palette.primary)
        .environment(\.usesSystemFont, container.settings.usesSystemFont)
        .environment(\.font, Typography.font(.body, usesSystemFont: container.settings.usesSystemFont))
        .onChange(of: container.settings.usesSystemFont, initial: true) { _, usesSystemFont in
            NavigationBarFont.apply(usesSystemFont: usesSystemFont)
        }
        .onChange(of: phase, initial: true) { _, phase in
            if phase == .active { container.companion.resume() }
        }
        .onChange(of: container.companion.screenRequests, initial: true) { _, requests in
            if requests > 0 { router.open(.companion) }
        }
        .onOpenURL { url in
            if url == CompanionLink.url { container.companion.requestScreen() }
        }
    }
}

/// All tabs at once, so that each keeps its state while another is visible.
private struct TabContent: View {
    @Environment(AppContainer.self) private var container
    @Environment(Router.self) private var router
    @State private var visited: Set<AppTab> = []
    @State private var bar = BottomBar()

    var body: some View {
        ZStack(alignment: .bottom) {
            ForEach(AppTab.allCases) { tab in
                if tab == router.tab || visited.contains(tab) {
                    TabStack(tab: tab)
                        .opacity(tab == router.tab ? 1 : 0)
                        .allowsHitTesting(tab == router.tab)
                        .accessibilityHidden(tab != router.tab)
                }
            }
            if router.isAtRoot, !bar.isHidden {
                VStack(spacing: 8) {
                    CompanionBanner()
                    FloatingBar()
                }
                .padding(.bottom, 8)
                .onGeometryChange(for: CGFloat.self) { $0.size.height } action: { bar.height = $0 }
            }
        }
        .environment(\.bottomBar, bar)
        .onReceive(NotificationCenter.default.publisher(for: UIResponder.keyboardWillShowNotification)) { _ in
            bar.isHidden = true
        }
        .onReceive(NotificationCenter.default.publisher(for: UIResponder.keyboardWillHideNotification)) { _ in
            bar.isHidden = false
        }
        .onChange(of: router.tab, initial: true) { _, tab in
            visited.insert(tab)
            if tab == .journey { container.journeyDraft.markSeen() }
        }
    }
}

private struct TabStack: View {
    @Environment(Router.self) private var router
    @Environment(\.bottomBar) private var bar
    let tab: AppTab

    var body: some View {
        @Bindable var router = router
        NavigationStack(path: $router[path: tab]) {
            root
                .safeAreaInset(edge: .bottom, spacing: 0) { Color.clear.frame(height: bar.coveredHeight) }
                .navigationDestination(for: Route.self) { RouteView(route: $0) }
        }
    }

    @ViewBuilder private var root: some View {
        switch tab {
        case .map: MapScreen()
        case .search: SearchScreen()
        case .favourites: FavouritesScreen()
        case .journey: JourneyScreen()
        }
    }
}

/// The screen that each route opens.
private struct RouteView: View {
    let route: Route

    var body: some View {
        switch route {
        case let .searchResults(text): SearchResultsScreen(text: text)
        case .stopsNearby: StopsNearbyScreen()
        case let .stopsNear(place): StopsNearScreen(place: place)
        case let .departures(input): DeparturesScreen(input: input)
        case let .lineGraph(input): LineGraphScreen(input: input)
        case let .journeys(request): JourneysScreen(request: request)
        case .companion: CompanionScreen()
        case .settings: SettingsScreen()
        case .about: AboutScreen()
        }
    }
}

/// Gives titles of navigation bars the app's font, which SwiftUI cannot do.
private enum NavigationBarFont {
    static func apply(usesSystemFont: Bool) {
        let bar = UINavigationBar.appearance()
        bar.titleTextAttributes = [.font: Typography.uiFont(.headline, usesSystemFont: usesSystemFont)]
        bar.largeTitleTextAttributes = [.font: Typography.uiFont(.largeTitle, usesSystemFont: usesSystemFont)]
    }
}
