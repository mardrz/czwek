// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import ActivityKit
import Foundation

/// What the Live Activity shows. The app fills it with texts from `CompanionPresenter`.
///
/// First version for work package 5, which owns this folder and the extension.
struct CompanionAttributes: ActivityAttributes {
    struct ContentState: Codable, Hashable {
        var title: String
        var text: String
        var lineName: String?
        /// Name of the vehicle icon in the asset catalog.
        var iconName: String
        /// How much of the journey is done, from 0 to 1.
        var progress: Double
        /// The moment to count down to, such as the departure.
        var countdownTo: Date?
    }

    let destination: String
}
