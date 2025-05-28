// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.data.exceptions

import xyz.apiote.bimba.czwek.api.Error


open class ClientException(override val message: String?, override val cause: Error) :
	BimbaException(message, cause) {
	override fun isReportable() = true
}