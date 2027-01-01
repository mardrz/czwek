// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.motis

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.UserAgent
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.URLParserException
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.io.IOException
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import xyz.apiote.bimba.czwek.shared.api.transitous.model.Mode

private const val TIMEOUT_MILLISECONDS = 60_000L
private const val LOGGED_BODY_LENGTH = 200

/** Whether [error] means that the device has no connection, as opposed to a failing server. */
internal expect fun isOfflineError(error: Throwable): Boolean

internal fun createHttpClient(
	userAgent: String,
	engine: HttpClientEngine?,
	configureMore: HttpClientConfig<*>.() -> Unit = {}
): HttpClient {
	val configure: HttpClientConfig<*>.() -> Unit = {
		expectSuccess = false
		install(HttpTimeout) { requestTimeoutMillis = TIMEOUT_MILLISECONDS }
		install(UserAgent) { agent = userAgent }
		configureMore()
	}
	return if (engine == null) HttpClient(configure) else HttpClient(engine, configure)
}

/** Runs [block] so that it can fail only with [BimbaException] or [CancellationException]. */
internal suspend fun <T> mappingErrors(block: suspend () -> T): T = try {
	block()
} catch (e: BimbaException) {
	throw e
} catch (e: CancellationException) {
	throw e
} catch (e: Throwable) {
	throw BimbaException(kindOf(e), 0, e.toString(), e)
}

private fun kindOf(error: Throwable): ErrorKind = when {
	error is HttpRequestTimeoutException || error is ConnectTimeoutException ||
			error is SocketTimeoutException -> ErrorKind.TIMEOUT

	error is URLParserException -> ErrorKind.INVALID_SERVER_ADDRESS
	isOfflineError(error) -> ErrorKind.OFFLINE
	error is IOException -> ErrorKind.SERVER
	error is SerializationException -> ErrorKind.INVALID_RESPONSE
	else -> ErrorKind.UNKNOWN
}

/** The body of a successful response; any other status becomes a [BimbaException]. */
internal suspend fun HttpResponse.successfulText(): String {
	val text = bodyAsText()
	if (!status.isSuccess()) {
		throw BimbaException(
			ErrorKind.ofStatus(status.value), status.value,
			"HTTP ${status.value}: ${text.take(LOGGED_BODY_LENGTH)}", null
		)
	}
	return text
}

/** Reads responses, tolerating additions that a newer server may make. */
internal object MotisJson {
	private val knownModes = Mode.entries.map { it.value }.toSet()

	private val json = Json {
		ignoreUnknownKeys = true
		coerceInputValues = true
	}

	fun <T> decode(deserializer: DeserializationStrategy<T>, text: String): T =
		json.decodeFromJsonElement(deserializer, replacingUnknownModes(json.parseToJsonElement(text)))

	/** An unknown enum value would otherwise make the whole response unreadable. */
	private fun replacingUnknownModes(element: JsonElement): JsonElement = when (element) {
		is JsonArray -> JsonArray(element.map(::replacingUnknownModes))
		is JsonObject -> JsonObject(element.mapValues { (key, value) ->
			when {
				key == "mode" && value is JsonPrimitive -> knownMode(value)
				key == "modes" && value is JsonArray -> JsonArray(value.map(::knownMode))
				else -> replacingUnknownModes(value)
			}
		})

		is JsonPrimitive -> element
	}

	private fun knownMode(element: JsonElement): JsonElement =
		if (element is JsonPrimitive && element.content !in knownModes) {
			JsonPrimitive(Mode.OTHER.value)
		} else {
			element
		}
}
