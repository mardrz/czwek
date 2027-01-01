// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.motis

import java.net.NoRouteToHostException
import java.net.UnknownHostException
import java.nio.channels.UnresolvedAddressException

internal actual fun isOfflineError(error: Throwable): Boolean =
	generateSequence(error) { it.cause }.take(5).any {
		it is UnknownHostException || it is UnresolvedAddressException || it is NoRouteToHostException
	}
