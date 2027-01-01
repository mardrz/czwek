// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import sharedKit
import SwiftUI

/// The Search tab: suggestions while the user types a stop, a place, coordinates or a plus code, and
/// favourites before that.
struct SearchScreen: View {
    @Environment(Router.self) private var router
    @State private var text = ""
    @FocusState private var isFocused: Bool

    var body: some View {
        VStack(spacing: 0) {
            SearchField(text: $text, isFocused: $isFocused) {
                if !text.trimmed.isEmpty { router.open(.searchResults(text: text.trimmed)) }
            }
            .padding(.horizontal, 16)
            .padding(.vertical, 8)
            if text.trimmed.isEmpty {
                SearchStartView { place, favourite in
                    router.open(.departures(DeparturesInput(
                        stop: place, isExactStop: favourite?.isExactStop ?? false,
                        lineNames: favourite?.lineNames ?? [], platforms: favourite?.platforms ?? []
                    )))
                }
            } else {
                SuggestionsView(text: text) { place in
                    isFocused = false
                    router.open(.details(of: place))
                }
            }
        }
        .frame(maxWidth: 720)
        .screen(title: Strings.text("title_search"), isRoot: true)
        #if DEBUG
        .modifier(PlacePickerSample())
        #endif
    }
}

extension Route {
    /// What opens for a found place: its departures, or the stops around it when it is not a stop.
    static func details(of place: Place) -> Route {
        place.stopId == nil ? .stopsNear(place) : .departures(DeparturesInput(stop: place))
    }
}
