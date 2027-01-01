// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import XCTest

/// Starts the app against the mock server and saves named screenshots.
class BimbaUITestCase: XCTestCase {
    private(set) var server: MockServer!

    override func setUpWithError() throws {
        continueAfterFailure = false
        server = try MockServer()
    }

    override func tearDown() {
        server.stop()
    }

    /// - Parameters:
    ///   - screen: a name from `SampleRoutes`, or nil to start as usual
    ///   - language: a language code such as `pl`; English with British formats when nil
    ///   - textSize: a name such as `UICTContentSizeCategoryAccessibilityL`
    ///   - location: the user's position, or nil to use the one of the Simulator, with its permission
    ///   - arguments: further arguments, such as settings in the form `-key value`
    @discardableResult
    func launch(
        _ screen: String? = nil, dark: Bool = false, language: String? = nil, textSize: String? = nil,
        location: String? = "52.4103,16.9143", arguments: [String] = []
    ) -> XCUIApplication {
        XCUIDevice.shared.appearance = dark ? .dark : .light
        let app = XCUIApplication()
        app.launchArguments = [
            "-BimbaMockServer", server.address,
            "-AppleLanguages", "(\(language ?? "en-GB"))", "-AppleLocale", language ?? "en_GB",
        ] + arguments
        if let location { app.launchArguments += ["-BimbaLocation", location] }
        if let screen { app.launchArguments += ["-BimbaOpen", screen] }
        if let textSize { app.launchArguments += ["-UIPreferredContentSizeCategoryName", textSize] }
        app.launch()
        return app
    }

    /// Keeps a picture of the whole screen under `name`, with `-ipad` added on an iPad.
    func screenshot(_ name: String) {
        let suffix = UIDevice.current.userInterfaceIdiom == .pad ? "-ipad" : ""
        let attachment = XCTAttachment(screenshot: XCUIScreen.main.screenshot())
        attachment.name = name + suffix
        attachment.lifetime = .keepAlways
        add(attachment)
    }
}
