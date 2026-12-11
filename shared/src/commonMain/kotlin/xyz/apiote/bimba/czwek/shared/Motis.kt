// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.utils.buildHeaders
import io.ktor.http.ContentType
import io.ktor.serialization.kotlinx.KotlinxSerializationConverter
import kotlinx.serialization.json.Json

fun motisClient(appVersion: String, applicationID: String, engine: HttpClientEngine? = null): HttpClient {
	val configBlock: HttpClientConfig<*>.() -> Unit = {
		install(HttpTimeout) {
			requestTimeoutMillis = 60 * 1000
		}
		install(ContentNegotiation) {
			register(
				ContentType.Any, KotlinxSerializationConverter(
				Json {
					prettyPrint = true
					isLenient = true
					ignoreUnknownKeys = true
				}))
		}
	}

	return if (engine != null) {
		HttpClient(engine, configBlock)
	} else {
		HttpClient(configBlock)
	}.config {
		buildHeaders {
			append(
				"User-Agent", "${applicationID}/${appVersion} (https://bimba.app)"
			)
		}
	}

}
