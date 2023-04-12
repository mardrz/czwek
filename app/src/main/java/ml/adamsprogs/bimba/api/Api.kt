package ml.adamsprogs.bimba.api

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

suspend fun queryItems(query: String): InputStream? {
	return request("https://bimba.apiote.xyz", "poznan_ztm", "items", mapOf("q" to query))
}

suspend fun locateItems(plusCode: String): InputStream? {
	return request("https://bimba.apiote.xyz", "poznan_ztm", "items", mapOf("near" to plusCode))
}

suspend fun getDepartures(stop: String, line: String?): InputStream? {
	return request("https://bimba.apiote.xyz", "poznan_ztm", "departures", mapOf("code" to stop))
}

@Suppress("BlockingMethodInNonBlockingContext")
suspend fun request(
	host: String,
	feed: String,
	resource: String,
	params: Map<String, String>
): InputStream? {
	return withContext(Dispatchers.IO) {
		val url = URL(
			"$host/api/$feed/$resource${
				params.map {
					"${it.key}=${
						URLEncoder.encode(
							it.value,
							"utf-8"
						)
					}"
				}.joinToString("&", "?")
			}"
		)
		val c = (url.openConnection() as HttpURLConnection).apply {
			setRequestProperty("X-Bimba-Token", "ef0179272e7270e1a2da1710a8ba24e1")
		}
		try {
			c.inputStream
		} catch (e: Exception) {
			Log.e("request", e.stackTraceToString())
			null
		}
	}
}