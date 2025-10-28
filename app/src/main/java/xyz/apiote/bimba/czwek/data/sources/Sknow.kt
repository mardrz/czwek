// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.data.sources

import android.content.Context
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.client.request.header
import io.ktor.websocket.Frame
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.channels.SendChannel
import kotlinx.coroutines.launch
import kotlinx.serialization.decodeFromByteArray
import kotlinx.serialization.encodeToByteArray
import net.orandja.obor.codec.Cbor
import net.orandja.obor.data.CborObject
import net.orandja.obor.data.CborTagged
import xyz.apiote.bimba.czwek.data.sknow.StopA
import xyz.apiote.bimba.czwek.data.sknow.StopResponse
import xyz.apiote.bimba.czwek.data.sknow.StopResponseMessage
import xyz.apiote.bimba.czwek.data.sknow.StopUpdate
import xyz.apiote.bimba.czwek.repo.User

enum class StopKind {
	STOP_RESPONSE,
	STOP_A;

	fun tag() = when (this) {
		STOP_RESPONSE -> 80000L
		STOP_A -> 80001L
	}
}

class Sknow {
	companion object {
		private var sknow: Sknow? = null
		fun get(): Sknow {
			if (sknow == null) {
				sknow = Sknow()
			}
			return sknow!!
		}
	}

	private var websocketClient: HttpClient? = null

	private constructor() {
		if (websocketClient != null) {
			websocketClient = HttpClient(CIO) {
				install(WebSockets)
			}
		}
	}

	suspend fun startStop(
		context: Context,
		lat: Double,
		lon: Double,
		updates: ReceiveChannel<StopUpdate>,
		stops: SendChannel<StopResponse>
	) {
		websocketClient?.webSocket(
			"wss://bimba.apiote.xyz/sknow/stops?lat=${lat}&?lon=${lon}",
			request = {
				header("Content-Type", "application/x.bimba.sknow.stops.alanais+cbor")
				header("Accept", "application/x.bimba.sknow.stops.alanais+cbor")
				User.load(context).authState?.accessToken?.let {
					header("Authorization", "Bearer $it")
				}
			}) {
			launch {
				handleIncomigStops(incoming, stops)
			}
			launch {
				for (update in updates) {
					val data = Cbor.encodeToByteArray(update)
					val frame = Frame.Binary(true, data)
					outgoing.send(frame)
				}
			}
		}
	}

	private suspend fun handleIncomigStops(
		incoming: ReceiveChannel<Frame>,
		stops: SendChannel<StopResponse>
	) {
		val codec = Cbor {
			ingnoreUnknownKeys = true
		}

		for (message in incoming) {
			(message as? Frame.Binary)?.data?.let { data ->
				val tag = (codec.decodeFromByteArray<CborObject>(data) as CborTagged).tag
				val stopResponse = when (tag) {
					StopKind.STOP_RESPONSE.tag() -> codec.decodeFromByteArray<StopResponseMessage>(data)

					StopKind.STOP_A.tag() -> codec.decodeFromByteArray<StopA>(data)

					else -> {
						TODO("not supported")
					}
				}
				stops.send(stopResponse)
			}
		}
	}
}