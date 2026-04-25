// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.api

import org.openapitools.client.infrastructure.ServerException
import xyz.apiote.bimba.czwek.R

data class Error(val statusCode: Int, val stringResource: Int, val imageResource: Int) :
	Throwable() {
	companion object {
		fun fromTransitous(e: ServerException): Error =
			Error(e.statusCode, R.string.error, R.drawable.error_other)
	}
}