// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import sharedKit
import SwiftUI

/// Lets the user choose an end of a journey. Show it in a sheet.
///
/// Placeholder for work package 3; until then it offers a single stop, so that the journey form can
/// be built and tested. Keep the initialiser when replacing it.
struct PlacePicker: View {
    @Environment(\.dismiss) private var dismiss
    let title: String
    let onPick: (Place) -> Void

    var body: some View {
        NavigationStack {
            List {
                #if DEBUG
                Button(SampleRoutes.stop.name) {
                    onPick(SampleRoutes.stop)
                    dismiss()
                }
                #endif
            }
            .screen(title: title)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button(Strings.text("cancel")) { dismiss() }
                }
            }
        }
    }
}
