// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.serialization.kotlinx.KotlinxSerializationConverter
import kotlinx.serialization.json.Json
import xyz.apiote.bimba.czwek.shared.motis.MotisClient
import xyz.apiote.bimba.czwek.shared.motis.MotisConfiguration
import xyz.apiote.bimba.czwek.shared.motis.createHttpClient
import kotlin.experimental.ExperimentalObjCRefinement
import kotlin.native.HiddenFromObjC

@OptIn(ExperimentalObjCRefinement::class)
@HiddenFromObjC
fun motisClient(appVersion: String, applicationID: String, engine: HttpClientEngine? = null): HttpClient =
	createHttpClient("${applicationID}/${appVersion} (https://bimba.app)", engine) {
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

/** Runs one request of the functions that return generated MOTIS models. */
internal suspend fun <T> withMotisClient(
	configuration: MotisConfiguration, engine: HttpClientEngine?, request: suspend MotisClient.() -> T
): T = MotisClient(configuration, engine).use { it.request() }
