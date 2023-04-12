package ml.adamsprogs.bimba.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ml.adamsprogs.bimba.api.Line
import ml.adamsprogs.bimba.api.Stop
import xyz.apiote.fruchtfleisch.Reader
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL

class HomeViewModel : ViewModel() {

	private val _text = MutableLiveData<List<String>>()
	val text: LiveData<List<String>> = _text

	fun getItems(query: String) {
		viewModelScope.launch {
			val itemsStream = queryItems(query)
			_text.value = unmarshallItemResponse(itemsStream)
		}
	}

	@Suppress("BlockingMethodInNonBlockingContext")
	private suspend fun queryItems(query: String): InputStream {
		return withContext(Dispatchers.IO) {
			val url = URL("https://bimba.apiote.xyz/api/poznan_ztm/items?q=${query}")
			val c = (url.openConnection() as HttpURLConnection).apply {
				setRequestProperty("X-Bimba-Token", "ef0179272e7270e1a2da1710a8ba24e1")
			}
			c.inputStream
		}
	}

	private suspend fun unmarshallItemResponse(r: InputStream): List<String> {
		val items = mutableListOf<String>()
		val reader = Reader(r)
		withContext(Dispatchers.IO) {
			// todo ItemResponse from .api.unmarshallItemResponse(stream)
			when (reader.readUInt()) {
				0UL -> {
					TODO("error response")
				}
				1UL -> {
					val itemsNum = reader.readUInt()
					for (i in 0UL until itemsNum) {
						when (reader.readUInt()) {
							0UL -> {
								val stop = Stop.unmarshall(r)
								items.add(stop.toString())
							}
							1UL -> {
								val line = Line.unmarshall(r)
								items.add(line.toString())
							}
							else -> {
								TODO("throw unknown tag")
							}
						}
					}
				}
				else -> {
					TODO("throw unknown tag")
				}
			}
		}
		return items
	}

	private fun String.printable() = map {
		when (Character.getType(it).toByte()) {
			Character.CONTROL, Character.FORMAT, Character.PRIVATE_USE,
			Character.SURROGATE, Character.UNASSIGNED, Character.OTHER_SYMBOL
			-> "\\u%04x".format(it.code)
			else -> it.toString()
		}
	}.joinToString("")
}