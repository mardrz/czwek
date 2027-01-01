// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import Observation

/// Decides which screen is visible. Views get it with `@Environment(Router.self)`.
@MainActor @Observable
final class Router {
    /// Android starts with the journey but plans to start with the search.
    var tab: AppTab = .search
    private var paths: [AppTab: [Route]] = [:]

    /// The screens on top of `tab`, the last one being visible.
    subscript(path tab: AppTab) -> [Route] {
        get { paths[tab, default: []] }
        set { paths[tab] = newValue }
    }

    /// Whether the visible screen is a tab itself, with nothing on top.
    var isAtRoot: Bool {
        self[path: tab].isEmpty
    }

    /// Opens a screen on top of the current tab, or switches to another tab first.
    func open(_ route: Route, in tab: AppTab? = nil) {
        if let tab { self.tab = tab }
        guard self[path: self.tab].last != route else { return }
        self[path: self.tab].append(route)
    }

    /// Shows a tab. Choosing the current one again closes the screens on top of it.
    func show(_ tab: AppTab) {
        if self.tab == tab { self[path: tab] = [] }
        self.tab = tab
    }

    func goBack() {
        _ = self[path: tab].popLast()
    }
}
