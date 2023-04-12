package ml.adamsprogs.bimba.dashboard.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ml.adamsprogs.bimba.api.*
import java.io.InputStream

class HomeViewModel : ViewModel() {

	private val mutableItems = MutableLiveData<List<Item>>()
	val items: LiveData<List<Item>> = mutableItems

	fun getItems(query: String) {
		viewModelScope.launch {
			val itemsStream = queryItems(query)
			mutableItems.value = unmarshallItemResponse(itemsStream)
		}
	}

	private suspend fun unmarshallItemResponse(stream: InputStream): List<Item> {
		return withContext(Dispatchers.IO) {
			when (val response = ItemsResponse.unmarshall(stream)) {
				is ItemsSuccess -> {
					return@withContext response.items
				}
				else -> {
					 TODO("Error response")
				}
			}
		}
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