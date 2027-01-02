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
        keepEvidenceOfFailure()
        server.stop()
    }

    /// Keeps what is on the screen after a failure: a picture, and all elements in the log.
    ///
    /// It counts failures, as `record` also gets warnings that do not fail the test.
    private func keepEvidenceOfFailure() {
        guard let testRun, testRun.totalFailureCount > 0 else { return }
        let test = name.split(separator: " ").last.map { $0.trimmingCharacters(in: .punctuationCharacters) } ?? name
        screenshot("failure-\(test)")
        let app = XCUIApplication()
        if app.state == .runningForeground { print("Elements at the failure of \(test):\n\(app.debugDescription)") }
    }

    /// - Parameters:
    ///   - screen: a name from `SampleRoutes`, or nil to start as usual
    ///   - language: a language code such as `pl`; English with British formats when nil
    ///   - favourites: the content of the favourites file, or nil for none
    ///   - textSize: a name such as `UICTContentSizeCategoryAccessibilityL`
    ///   - location: the user's position, or nil to use the one of the Simulator, with its permission
    ///   - arguments: further arguments, such as settings in the form `-key value`
    @discardableResult
    func launch(
        _ screen: String? = nil, dark: Bool = false, language: String? = nil, textSize: String? = nil,
        favourites: String? = nil,
        location: String? = "52.4103,16.9143", arguments: [String] = []
    ) -> XCUIApplication {
        let app = XCUIApplication()
        app.launchArguments = [
            "-BimbaMockServer", server.address, "-BimbaAppearance", dark ? "dark" : "light",
            "-AppleLanguages", "(\(language ?? "en-GB"))", "-AppleLocale", language ?? "en_GB",
        ] + arguments
        if let location { app.launchArguments += ["-BimbaLocation", location] }
        if let screen { app.launchArguments += ["-BimbaOpen", screen] }
        if let favourites { app.launchArguments += ["-BimbaFavourites", favourites] }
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
