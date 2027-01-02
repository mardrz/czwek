// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import Foundation
import UserNotifications

/// Notifications for boarding and alighting, in case the app cannot speak at that moment.
///
/// Nothing else in the app uses notifications, so it may always remove all of them. While the app is
/// open they do not appear, as the screen shows the same.
@MainActor
final class CompanionReminders: NSObject, CompanionReminding {
    var onOpen: (() -> Void)?
    private var center: UNUserNotificationCenter { .current() }

    override init() {
        super.init()
        center.delegate = self
    }

    func requestPermission() async {
        _ = try? await center.requestAuthorization(options: [.alert, .sound])
    }

    func schedule(_ notices: [CompanionNotice]) {
        center.removeAllPendingNotificationRequests()
        for notice in notices {
            let content = UNMutableNotificationContent()
            content.title = notice.title
            content.body = notice.text
            content.sound = .default
            content.threadIdentifier = "companion"
            let trigger = UNTimeIntervalNotificationTrigger(
                timeInterval: max(1, notice.time.timeIntervalSinceNow), repeats: false
            )
            center.add(UNNotificationRequest(identifier: notice.id, content: content, trigger: trigger))
        }
    }

    func removeAll() {
        center.removeAllPendingNotificationRequests()
        center.removeAllDeliveredNotifications()
    }
}

extension CompanionReminders: UNUserNotificationCenterDelegate {
    nonisolated func userNotificationCenter(
        _ center: UNUserNotificationCenter, didReceive response: UNNotificationResponse,
        withCompletionHandler completionHandler: @escaping () -> Void
    ) {
        Task { @MainActor in
            onOpen?()
            completionHandler()
        }
    }
}
