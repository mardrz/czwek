// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.motis

/** Linux serves only for running tests, so the cause of connection errors is not examined. */
internal actual fun isOfflineError(error: Throwable): Boolean = false
