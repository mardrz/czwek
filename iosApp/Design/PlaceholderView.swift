// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import SwiftUI

/// Stands in for a feature until its work package is done.
struct PlaceholderView: View {
    let iconName: String
    let title: String
    var details = ""

    var body: some View {
        MessageView(iconName: iconName, text: details.isEmpty ? title : "\(title)\n\(details)")
    }
}
