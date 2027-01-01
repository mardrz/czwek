// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.motis

import io.ktor.client.engine.darwin.DarwinHttpRequestException
import platform.Foundation.NSError
import platform.Foundation.NSURLErrorDataNotAllowed
import platform.Foundation.NSURLErrorInternationalRoamingOff
import platform.Foundation.NSURLErrorNotConnectedToInternet

internal actual fun isOfflineError(error: Throwable): Boolean =
	error is DarwinHttpRequestException && error.origin.code in setOf(
		NSURLErrorNotConnectedToInternet, NSURLErrorDataNotAllowed, NSURLErrorInternationalRoamingOff
	)

/** Access to Kotlin exceptions from Swift, where they arrive wrapped in an `NSError`. */
object BimbaErrors {
	/** The failure behind [error], or null when it did not come from this module. */
	fun from(error: NSError): BimbaException? = error.userInfo["KotlinException"] as? BimbaException
}
