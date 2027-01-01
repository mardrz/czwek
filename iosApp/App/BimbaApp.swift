// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import SwiftUI

@main
struct BimbaApp: App {
    @State private var container: AppContainer
    @State private var router: Router

    init() {
        let container = AppContainer.make(options: .current)
        let router = Router()
        #if DEBUG
        if let screen = container.options.screen { SampleRoutes.open(screen, router: router, container: container) }
        #endif
        if !LaunchOptions.isHostingTests { _ = container.companion }
        _container = State(initialValue: container)
        _router = State(initialValue: router)
    }

    var body: some Scene {
        WindowGroup {
            if LaunchOptions.isHostingTests {
                Color.clear
            } else {
                RootView()
                    .environment(container)
                    .environment(router)
            }
        }
    }
}
