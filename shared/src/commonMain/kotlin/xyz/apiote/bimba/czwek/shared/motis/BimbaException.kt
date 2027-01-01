// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.motis

/**
 * Why an operation failed. [messageKey] is the string to show, [iconName] the Android drawable.
 * [isReportable] marks failures that point to a bug in the app instead of the network or the user.
 */
enum class ErrorKind(val messageKey: String, val iconName: String, val isReportable: Boolean) {
	OFFLINE("error_offline", "error_net", false),
	TIMEOUT("error_50x", "error_server", false),
	SERVER("error_50x", "error_server", false),
	INVALID_SERVER_ADDRESS("error_url", "error_app", false),
	BAD_REQUEST("error_400", "error_app", true),
	UNAUTHORISED("error_401", "error_sec", true),
	FORBIDDEN("error_403", "error_sec", true),
	NOT_FOUND("error_404", "error_search", false),
	NOT_ACCEPTABLE("error_406", "error_accept", true),
	RATE_LIMITED("error_429", "error_limit", false),
	INVALID_RESPONSE("error_unknown", "error_other", true),
	LOCATION_NEEDED("error_gps", "error_gps", false),
	PLACE_NOT_RECOGNISED("error_geocoding", "geocoding", false),
	UNKNOWN("error_unknown", "error_other", true);

	internal companion object {
		fun ofStatus(status: Int): ErrorKind = when (status) {
			400, 422 -> BAD_REQUEST
			401 -> UNAUTHORISED
			403 -> FORBIDDEN
			404 -> NOT_FOUND
			406 -> NOT_ACCEPTABLE
			408 -> TIMEOUT
			429 -> RATE_LIMITED
			in 500..599 -> SERVER
			else -> UNKNOWN
		}
	}
}

/**
 * The only failure, besides cancellation, that functions of this module throw.
 *
 * @property statusCode HTTP status, or 0 when there was no response
 * @property technicalMessage details for logs, not for the user
 */
class BimbaException(
	val kind: ErrorKind,
	val statusCode: Int,
	val technicalMessage: String,
	cause: Throwable?
) : Exception(technicalMessage, cause)
