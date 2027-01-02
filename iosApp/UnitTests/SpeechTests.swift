// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

@testable import Bimba
import sharedKit
import UserNotifications
import XCTest

@MainActor
final class SpeechTests: XCTestCase {
    func testStopNamesAreReadInTheirLanguage() {
        let parts = [
            Strings.Segment(text: "Approaching stop", language: "en", isDecorated: false),
            Strings.Segment(text: " ", language: nil, isDecorated: false),
            Strings.Segment(text: "Rondo Kaponiera.", language: "stop", isDecorated: false),
        ]
        XCTAssertEqual(SpeechVoices.passages(parts, stopLanguage: "pl", userLanguage: "en"), [
            .init(text: "Approaching stop ", language: "en"), .init(text: "Rondo Kaponiera.", language: "pl"),
        ])
        XCTAssertEqual(
            SpeechVoices.passages(parts, stopLanguage: nil, userLanguage: "en"),
            [.init(text: "Approaching stop Rondo Kaponiera.", language: "en")]
        )
    }

    func testVoiceFollowsTheUsersVariant() {
        let installed = ["en-AU", "en-GB", "en-US", "pl-PL"]
        func choose(_ language: String, _ preferred: [String]) -> String? {
            SpeechVoices.identifier(for: language, preferred: preferred, installed: installed)
        }
        XCTAssertEqual(choose("en", ["pl-PL", "en-GB"]), "en-GB")
        XCTAssertEqual(choose("en", ["pl-PL"]), "en-AU")
        XCTAssertEqual(choose("pl", ["en-GB"]), "pl-PL")
        XCTAssertNil(choose("ta", ["en-GB"]))
    }

    func testLanguageOfAPlace() {
        XCTAssertEqual(SpeechVoices.language(timeZoneId: "Europe/Warsaw"), "pl")
        XCTAssertNil(SpeechVoices.language(timeZoneId: "Europe/Brussels"))
    }

    /// The real synthesizer and audio session, as far as they work without listening.
    func testSpeakingCanBeStopped() async throws {
        let speech = CompanionSpeech()
        let parts = [Strings.Segment(text: "Test", language: "en", isDecorated: false)]
        speech.say(parts, stopLanguage: "pl")
        speech.say(parts, stopLanguage: "pl")
        speech.stop()
        try await Task.sleep(for: .milliseconds(200))
    }

    /// Provisional permission, which the system gives without asking, as it keeps no requests without any.
    func testRemindersAreReplacedAndRemoved() async throws {
        let reminders = CompanionReminders()
        let center = UNUserNotificationCenter.current()
        let isAllowed = try await center.requestAuthorization(options: [.alert, .sound, .provisional])
        XCTAssertTrue(isAllowed)
        func notice(_ id: String) -> CompanionNotice {
            CompanionNotice(id: id, time: .now.addingTimeInterval(600), title: "Title", text: "Text")
        }
        reminders.schedule([notice("a"), notice("b")])
        reminders.schedule([notice("b"), notice("c")])
        var ids = await center.pendingNotificationRequests().map(\.identifier)
        XCTAssertEqual(Set(ids), ["b", "c"])
        reminders.removeAll()
        ids = await center.pendingNotificationRequests().map(\.identifier)
        XCTAssertEqual(ids, [])
    }
}
