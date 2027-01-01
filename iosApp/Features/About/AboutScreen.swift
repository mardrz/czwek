// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import SwiftUI

/// The version, links to the project, and credits.
struct AboutScreen: View {
    var body: some View {
        ScrollView {
            VStack(spacing: 24) {
                Image("no_companion")
                    .resizable()
                    .scaledToFit()
                    .frame(width: 96, height: 96)
                    .foregroundStyle(Color(red: 34 / 255, green: 139 / 255, blue: 34 / 255))
                    .accessibilityHidden(true)
                VStack(spacing: 4) {
                    Text(Strings.text("app_name")).bimbaFont(.largeTitle)
                    Text(AppVersion.current).bimbaFont(.title3)
                    Text(Strings.text("app_description")).multilineTextAlignment(.center)
                }
                LinkGrid()
                Credits()
            }
            .foregroundStyle(Palette.onSurface)
            .padding(24)
            .frame(maxWidth: 640)
            .frame(maxWidth: .infinity)
        }
        .screen(title: Strings.text("title_about"))
    }
}

private struct LinkGrid: View {
    private struct Target: Identifiable {
        let iconName: String
        let labelKey: String
        let address: String

        var id: String { iconName }
    }

    private let targets = [
        Target(iconName: "website", labelKey: "website_button_description", address: "https://bimba.app"),
        Target(iconName: "code", labelKey: "code_button_description", address: "https://git.apiote.xyz/Bimba.git"),
        Target(iconName: "mastodon", labelKey: "mastodon_button_description", address: "https://floss.social/@bimba"),
        Target(
            iconName: "translate", labelKey: "translation_button_description",
            address: "https://hosted.weblate.org/projects/bimba/"
        ),
        Target(
            iconName: "matrix", labelKey: "matrix_button_description",
            address: "https://matrix.to/#/#marblearch:nope.chat"
        ),
        Target(iconName: "email", labelKey: "email_button_description", address: "mailto:questions@bimba.app"),
    ]

    var body: some View {
        LazyVGrid(columns: [GridItem(.adaptive(minimum: 80))], spacing: 12) {
            ForEach(targets) { target in
                Link(destination: URL(string: target.address)!) {
                    Icon(target.iconName, size: 28, label: Strings.text(target.labelKey))
                        .padding(14)
                        .foregroundStyle(Palette.onSecondaryContainer)
                        .background(Palette.secondaryContainer, in: Circle())
                }
                .accessibilityIdentifier("link.\(target.iconName)")
            }
        }
    }
}

/// Licences of everything that is part of the app. Addresses in the texts can be tapped.
private struct Credits: View {
    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            ForEach(paragraphs, id: \.self) { Text(Self.linked($0)) }
        }
        .bimbaFont(.footnote)
        .foregroundStyle(Palette.onSurfaceVariant)
        .frame(maxWidth: .infinity, alignment: .leading)
    }

    private var paragraphs: [String] {
        "\(Strings.text("credits"))\n\n\(Strings.text("credits_ios"))".components(separatedBy: "\n\n")
    }

    private static func linked(_ text: String) -> AttributedString {
        var result = AttributedString(text)
        let detector = try? NSDataDetector(types: NSTextCheckingResult.CheckingType.link.rawValue)
        detector?.enumerateMatches(in: text, range: NSRange(text.startIndex..., in: text)) { match, _, _ in
            guard let match, let url = match.url, let range = Range(match.range, in: text),
                  let target = result.range(of: text[range])
            else { return }
            result[target].link = url
        }
        return result
    }
}
