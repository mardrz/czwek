// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import AVFoundation

/// Speaks announcements, turning down music and podcasts for that time.
@MainActor
final class CompanionSpeech: CompanionSpeaking {
    private let speaker = Speaker()

    func say(_ parts: [Strings.Segment], stopLanguage: String?) {
        speaker.say(SpeechVoices.passages(parts, stopLanguage: stopLanguage, userLanguage: Strings.language))
    }

    func stop() {
        speaker.say([])
    }
}

/// Does the work on a queue of its own, as switching the audio session on and off and looking up
/// voices can take long enough to hold up the screen. Everything happens in the order of the calls.
private final class Speaker: NSObject, AVSpeechSynthesizerDelegate, @unchecked Sendable {
    private let queue = DispatchQueue(label: "CompanionSpeech")
    private var synthesizer: AVSpeechSynthesizer?
    /// What is being said or waits for its turn. The audio session ends when it is empty.
    private var pending: [AVSpeechUtterance] = []
    private var isSessionActive = false

    /// Speaks in place of what is being said. Without passages it only becomes silent.
    func say(_ passages: [SpeechVoices.Passage]) {
        queue.async { [self] in
            synthesizer?.stopSpeaking(at: .immediate)
            pending = passages.map { passage in
                let utterance = AVSpeechUtterance(string: passage.text)
                utterance.voice = SpeechVoices.voice(for: passage.language)
                return utterance
            }
            guard !pending.isEmpty else { return endSession() }
            startSession()
            let synthesizer = synthesizer ?? AVSpeechSynthesizer()
            synthesizer.delegate = self
            self.synthesizer = synthesizer
            pending.forEach(synthesizer.speak)
        }
    }

    private func startSession() {
        let session = AVAudioSession.sharedInstance()
        try? session.setCategory(
            .playback, mode: .voicePrompt, options: [.duckOthers, .interruptSpokenAudioAndMixWithOthers]
        )
        try? session.setActive(true)
        isSessionActive = true
    }

    /// Lets other apps play at their usual volume again.
    private func endSession() {
        guard isSessionActive else { return }
        isSessionActive = false
        try? AVAudioSession.sharedInstance().setActive(false, options: .notifyOthersOnDeactivation)
    }

    private func ended(_ utterance: AVSpeechUtterance) {
        queue.async { [self] in
            guard let index = pending.firstIndex(where: { $0 === utterance }) else { return }
            pending.remove(at: index)
            if pending.isEmpty { endSession() }
        }
    }

    func speechSynthesizer(_ synthesizer: AVSpeechSynthesizer, didFinish utterance: AVSpeechUtterance) {
        ended(utterance)
    }

    func speechSynthesizer(_ synthesizer: AVSpeechSynthesizer, didCancel utterance: AVSpeechUtterance) {
        ended(utterance)
    }
}

/// Chooses voices, so that for example an English sentence names a Polish stop in Polish.
enum SpeechVoices {
    /// A text read by one voice.
    struct Passage: Equatable {
        var text: String
        let language: String
    }

    /// Joins neighbouring parts in the same language, as there is a pause between passages.
    static func passages(_ parts: [Strings.Segment], stopLanguage: String?, userLanguage: String) -> [Passage] {
        var passages: [Passage] = []
        for part in parts {
            let language = part.language == "stop" ? stopLanguage ?? userLanguage : part.language ?? userLanguage
            if let last = passages.last, last.language == language {
                passages[passages.count - 1].text += part.text
            } else if part.text.contains(where: { $0.isLetter || $0.isNumber }) {
                passages.append(Passage(text: part.text, language: language))
            }
        }
        return passages
    }

    /// The installed voice for a language code. Nil leaves the choice to the system.
    static func voice(for language: String) -> AVSpeechSynthesisVoice? {
        identifier(
            for: language, preferred: Locale.preferredLanguages,
            installed: AVSpeechSynthesisVoice.speechVoices().map(\.language)
        ).flatMap { AVSpeechSynthesisVoice(language: $0) }
    }

    /// Prefers the variant that the user has chosen for the device, such as British English.
    static func identifier(for language: String, preferred: [String], installed: [String]) -> String? {
        func matches(_ other: String) -> Bool { other == language || other.hasPrefix("\(language)-") }
        return preferred.first { matches($0) && installed.contains($0) } ?? installed.first(where: matches)
    }

    /// The main language of the place with this time zone, or nil where it is not clear.
    static func language(timeZoneId: String) -> String? {
        languages[timeZoneId]
    }

    private static let languages = [
        "Europe/Amsterdam": "nl", "Europe/Athens": "el", "Europe/Berlin": "de", "Europe/Bratislava": "sk",
        "Europe/Bucharest": "ro", "Europe/Budapest": "hu", "Europe/Busingen": "de", "Europe/Copenhagen": "da",
        "Europe/Dublin": "en", "Europe/Helsinki": "fi", "Europe/Istanbul": "tr", "Europe/Kiev": "uk",
        "Europe/Kyiv": "uk", "Europe/Lisbon": "pt", "Europe/Ljubljana": "sl", "Europe/London": "en",
        "Europe/Madrid": "es", "Europe/Oslo": "no", "Europe/Paris": "fr", "Europe/Prague": "cs",
        "Europe/Riga": "lv", "Europe/Rome": "it", "Europe/Sofia": "bg", "Europe/Stockholm": "sv",
        "Europe/Tallinn": "et", "Europe/Vaduz": "de", "Europe/Vienna": "de", "Europe/Vilnius": "lt",
        "Europe/Warsaw": "pl", "Europe/Zagreb": "hr", "Atlantic/Reykjavik": "is",
        "America/Chicago": "en", "America/Denver": "en", "America/Los_Angeles": "en", "America/New_York": "en",
        "America/Sao_Paulo": "pt", "America/Toronto": "en", "America/Vancouver": "en",
        "Asia/Seoul": "ko", "Asia/Tokyo": "ja", "Australia/Brisbane": "en", "Australia/Melbourne": "en",
        "Australia/Perth": "en", "Australia/Sydney": "en", "Pacific/Auckland": "en",
    ]
}
