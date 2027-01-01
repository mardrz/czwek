// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import SwiftUI

extension View {
    /// The background and title of a screen. Every screen except the map uses it.
    ///
    /// Roots of tabs pass `isRoot`, which adds the menu with settings and about on narrow screens.
    func screen(title: String, isRoot: Bool = false) -> some View {
        modifier(ScreenStyle(title: title, isRoot: isRoot))
    }
}

private struct ScreenStyle: ViewModifier {
    @Environment(\.horizontalSizeClass) private var width
    let title: String
    let isRoot: Bool

    func body(content: Content) -> some View {
        content
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .background(Palette.surface)
            .navigationTitle(title)
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                if isRoot, width == .compact {
                    ToolbarItem(placement: .topBarLeading) { MenuButton() }
                }
            }
    }
}

/// Opens the settings and about. On wide screens the rail beside the content does that instead.
struct MenuButton: View {
    @Environment(Router.self) private var router

    var body: some View {
        Menu {
            ForEach(SideScreen.allCases) { screen in
                Button { router.open(screen.route) } label: {
                    Label(screen.title, image: screen.iconName)
                }
            }
        } label: {
            Icon("menu", label: Strings.text("menu"))
        }
        .accessibilityIdentifier("menu")
    }
}

/// Screens outside the floating bar.
enum SideScreen: CaseIterable, Identifiable {
    case settings, about

    var id: Self { self }

    var route: Route {
        switch self {
        case .settings: .settings
        case .about: .about
        }
    }

    var title: String {
        switch self {
        case .settings: Strings.text("title_settings")
        case .about: Strings.text("title_about")
        }
    }

    var iconName: String {
        switch self {
        case .settings: "settings"
        case .about: "info"
        }
    }
}
