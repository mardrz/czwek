// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import ActivityKit
import Foundation

/// What the Live Activity shows. The app fills it with texts from `CompanionPresenter`.
struct CompanionAttributes: ActivityAttributes {
    /// Everything can change, because a refreshed trip may change times and stops.
    struct ContentState: Codable, Hashable {
        /// One leg on the progress bar, without a colour when it is not on public transport.
        struct Segment: Codable, Hashable {
            /// Part of the whole journey's time, from 0 to 1.
            var share: Double
            var colour: UInt32?
        }

        /// What to do now, such as boarding a line.
        var title: String
        var text: String
        var lineName: String?
        /// Name of the vehicle icon in the asset catalog.
        var iconName: String
        /// The line's colours as `0xRRGGBB`, nil when not on public transport.
        var fill: UInt32?
        var foreground: UInt32?
        var segments: [Segment]
        /// How much of the journey is done, from 0 to 1.
        var progress: Double
        /// The moment to count down to, such as the departure.
        var countdownTo: Date?
        /// The name of the place where the journey ends.
        var destination: String
        var usesSystemFont: Bool
    }
}
