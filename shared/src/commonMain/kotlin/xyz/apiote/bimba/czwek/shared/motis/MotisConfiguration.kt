// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.motis

import kotlinx.datetime.TimeZoneContext

/**
 * How to talk to a MOTIS server.
 *
 * @property baseUrl address without a path, such as [DEFAULT_BASE_URL]
 * @property applicationId sent with [appVersion] as the User-Agent
 * @property languages preferred languages of names as BCP 47 tags, may be empty
 * @property timeZoneId zone for places whose zone the server does not know, normally the device's
 */
data class MotisConfiguration(
	val baseUrl: String,
	val applicationId: String,
	val appVersion: String,
	val languages: List<String>,
	val timeZoneId: String
) {
	internal val userAgent: String
		get() = "$applicationId/$appVersion (https://bimba.app)"

	companion object {
		const val DEFAULT_BASE_URL = "https://api.transitous.org"
		const val DEFAULT_CROWDSOURCING_ADDRESS = "https://crowdsourcing.transitous.org/api/v1/submit"

		/** What the functions written for the Android dashboard use. */
		internal val legacy: MotisConfiguration
			get() = MotisConfiguration(
				DEFAULT_BASE_URL, "xyz.apiote.bimba.czwek", "4.0.0", emptyList(),
				TimeZoneContext.System.currentTimeZone().id
			)
	}
}
