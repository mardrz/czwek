// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.motis

import kotlinx.coroutines.test.runTest
import java.net.ConnectException
import java.net.UnknownHostException
import java.nio.channels.UnresolvedAddressException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class OfflineErrorTest {
	private suspend fun kindOf(error: Throwable) =
		assertFailsWith<BimbaException> { mappingErrors { throw error } }.kind

	@Test
	fun unresolvedHostMeansOffline() = runTest {
		assertEquals(ErrorKind.OFFLINE, kindOf(UnknownHostException("motis.test")))
		assertEquals(ErrorKind.OFFLINE, kindOf(UnresolvedAddressException()))
	}

	@Test
	fun refusedConnectionIsTheServersFault() = runTest {
		assertEquals(ErrorKind.SERVER, kindOf(ConnectException("refused")))
	}
}
