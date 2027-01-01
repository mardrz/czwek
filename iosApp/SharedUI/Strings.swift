// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import Foundation

/// Texts from the String Catalogs, under the names they have on Android.
///
/// A text that is missing in the user's language appears in English. Arguments are already formatted
/// strings; argument 1 replaces `%1$@`. Convert texts coming from the shared module with `TextResolver`.
enum Strings {
    /// A part of a text that is spoken in one language.
    struct Segment: Equatable {
        let text: String
        /// A language code, `stop` for the language of the stop's area, or nil for the user's.
        let language: String?
        /// Whether Android draws this part as the name of a line.
        let isDecorated: Bool
    }

    static func text(_ key: String, _ arguments: String...) -> String {
        text(key, arguments: arguments)
    }

    static func text(_ key: String, arguments: [String]) -> String {
        fill(find(key, in: nil)?.format ?? key, with: arguments)
    }

    /// The form of a text that suits `count`. The count itself is shown only if it is an argument too.
    static func plural(_ key: String, count: Int, _ arguments: String...) -> String {
        plural(key, count: count, arguments: arguments)
    }

    static func plural(_ key: String, count: Int, arguments: [String]) -> String {
        guard let found = find(key, in: nil) else { return key }
        let values: [CVarArg] = [count] + arguments.map { $0 as NSString }
        return String(format: found.format, locale: Locale(identifier: found.language), arguments: values)
    }

    /// A text divided by language, for speech. Texts without such marks are a single segment.
    static func segments(_ key: String, arguments: [String]) -> [Segment] {
        guard let marked = find(key, in: "Annotated")?.format else {
            return [Segment(text: text(key, arguments: arguments), language: nil, isDecorated: false)]
        }
        return parse(marked).map {
            Segment(text: fill($0.text, with: arguments), language: $0.language, isDecorated: $0.isDecorated)
        }
    }

    /// The language that texts are shown in, which can differ from the one used for numbers.
    static var language: String {
        Bundle.main.preferredLocalizations.first ?? "en"
    }

    private static func find(_ key: String, in table: String?) -> (format: String, language: String)? {
        let missing = "\u{0}"
        let own = Bundle.main.localizedString(forKey: key, value: missing, table: table)
        if own != missing, own != key { return (own, language) }
        guard let path = Bundle.main.path(forResource: "en", ofType: "lproj"),
              let english = Bundle(path: path)?.localizedString(forKey: key, value: missing, table: table),
              english != missing, english != key
        else { return nil }
        return (english, "en")
    }

    private static func fill(_ format: String, with arguments: [String]) -> String {
        format.replacing(#/%(\d+)\$@/#) { match in
            guard let position = Int(match.1), arguments.indices.contains(position - 1) else { return "" }
            return arguments[position - 1]
        }
    }

    private static func parse(_ marked: String) -> [Segment] {
        var segments: [Segment] = []
        var end = marked.startIndex
        func add(_ text: Substring, _ attributes: Substring) {
            guard !text.isEmpty else { return }
            segments.append(Segment(
                text: String(
                    text.replacing("&lt;", with: "<").replacing("&gt;", with: ">").replacing("&amp;", with: "&")
                ),
                language: attributes.firstMatch(of: #/lang="([^"]+)"/#).map { String($0.1) },
                isDecorated: attributes.contains("decoration=")
            ))
        }
        for match in marked.matches(of: #/<s([^>]*)>(.*?)</s>/#) {
            add(marked[end..<match.range.lowerBound], "")
            add(match.2, match.1)
            end = match.range.upperBound
        }
        add(marked[end...], "")
        return segments
    }
}
