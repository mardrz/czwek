package ml.adamsprogs.bimba.dashboard.ui.home

import android.content.SharedPreferences
import android.net.ConnectivityManager
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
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

	fun getItems(cm: ConnectivityManager, server: Server, query: String) {
		viewModelScope.launch {
			val itemsResult = queryItems(cm, server, query, limit = 6)
			if (itemsResult.stream == null) {
				Log.e("HVM.getItems", "$itemsResult")
			} else {
				val response = unmarshallItemResponse(itemsResult.stream)
				if (itemsResult.error == null) {
					mutableItems.value = (response as ItemsSuccess).items
				} else {
					Log.w("HVM.getItems", "$itemsResult")
					Log.w("HVM.getItems", "$response")
				}
			}
		}
	}

	private suspend fun unmarshallItemResponse(stream: InputStream): ItemsResponse {
		return withContext(Dispatchers.IO) {
			ItemsResponse.unmarshal(stream)
		}
	}

	inner class SearchBarWatcher(
		private val preferences: SharedPreferences,
		private val cm: ConnectivityManager
	) :
		TextWatcher {
		private val handler = Handler(Looper.getMainLooper())
		private var workRunnable = Runnable {}

		override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
		}

		override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
		}

		override fun afterTextChanged(s: Editable?) {
			handler.removeCallbacks(workRunnable)
			workRunnable = Runnable {
				val host = preferences.getString("host", "bimba.apiote.xyz")!!
				val text = s.toString()
				getItems(
					cm,
					Server(
						host, preferences.getString("token", "")!!,
						preferences.getString("${host}_feeds", "")!!
					), text
				)
			}
			handler.postDelayed(
				workRunnable,
				1000
			) // todo(ux,low) make good time (probably between 500, 1000ms)
		}
	}
}