// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import SwiftUI

/// The space that the floating bar takes from the tabs. A safe area does not reach into a
/// `NavigationStack` from outside, so each tab adds it to its own.
struct BottomBar: Equatable {
    /// With the banner of the companion, if there is one.
    var height: CGFloat = 0
    /// The bar makes room for the keyboard.
    var isHidden = false

    /// What the safe area of a tab contains now.
    var coveredHeight: CGFloat { isHidden ? 0 : height }
}

private struct BottomBarKey: EnvironmentKey {
    static let defaultValue = BottomBar()
}

extension EnvironmentValues {
    var bottomBar: BottomBar {
        get { self[BottomBarKey.self] }
        set { self[BottomBarKey.self] = newValue }
    }
}

/// The floating toolbar of the Android dashboard: the tabs, and a button for stops nearby.
struct FloatingBar: View {
    @Environment(AppContainer.self) private var container
    @Environment(Router.self) private var router

    /// Belongs to the backgrounds alone, so that icons and the selected tab have none.
    private static let shadow = ShadowStyle.drop(color: .black.opacity(0.25), radius: 4, y: 2)

    var body: some View {
        HStack(spacing: 8) {
            HStack(spacing: 0) {
                ForEach(AppTab.allCases) { tab in
                    TabButton(tab: tab, hasBadge: tab == .journey && container.journeyDraft.hasUnseenPlace)
                }
            }
            .padding(8)
            .background(Palette.surfaceContainerHigh.shadow(Self.shadow), in: Capsule())
            .accessibilityElement(children: .contain)
            .accessibilityAddTraits(.isTabBar)

            Button { router.open(.stopsNearby) } label: {
                Icon("gps", label: Strings.text("stops_nearby"))
                    .padding(16)
                    .foregroundStyle(Palette.onPrimaryContainer)
                    .background(Palette.primaryContainer.shadow(Self.shadow), in: RoundedRectangle(cornerRadius: 16))
            }
            .accessibilityIdentifier("stopsNearby")
        }
        .dynamicTypeSize(...DynamicTypeSize.xxxLarge)
        .padding(.horizontal, 8)
    }
}

private struct TabButton: View {
    @Environment(Router.self) private var router
    let tab: AppTab
    let hasBadge: Bool

    private var isSelected: Bool { router.tab == tab }

    var body: some View {
        Button { router.show(tab) } label: {
            Icon(tab.iconName(isSelected: isSelected))
                .overlay(alignment: .topTrailing) {
                    if hasBadge {
                        Circle().fill(Palette.error).frame(width: 8, height: 8).offset(x: 3, y: -3)
                    }
                }
                .frame(minWidth: 56, minHeight: 44)
                .foregroundStyle(isSelected ? Palette.onSecondaryContainer : Palette.onSurfaceVariant)
                .background(isSelected ? Palette.secondaryContainer : .clear, in: Capsule())
                .contentShape(Capsule())
        }
        .accessibilityLabel(tab.title)
        .accessibilityValue(hasBadge ? Strings.text("new_place") : "")
        .accessibilityAddTraits(isSelected ? .isSelected : [])
        .accessibilityShowsLargeContentViewer {
            Image(tab.iconName(isSelected: isSelected))
            Text(tab.title)
        }
        .accessibilityIdentifier("tab.\(tab.rawValue)")
    }
}

/// Settings and about at the side of wide screens. As wide as its longest label, so that none breaks
/// inside a word.
struct SideRail: View {
    @Environment(Router.self) private var router

    var body: some View {
        VStack(spacing: 24) {
            ForEach(SideScreen.allCases) { screen in
                Button { router.open(screen.route) } label: {
                    VStack(spacing: 4) {
                        Icon(screen.iconName)
                        Text(screen.title).bimbaFont(.caption).lineLimit(1)
                    }
                    .frame(minWidth: 80)
                    .contentShape(Rectangle())
                }
                .accessibilityShowsLargeContentViewer {
                    Image(screen.iconName)
                    Text(screen.title)
                }
                .accessibilityIdentifier("rail.\(screen.iconName)")
            }
        }
        .dynamicTypeSize(...DynamicTypeSize.xxxLarge)
        .foregroundStyle(Palette.onSurfaceVariant)
        .padding(.horizontal, 8)
        .fixedSize(horizontal: true, vertical: false)
        .frame(maxHeight: .infinity)
    }
}
