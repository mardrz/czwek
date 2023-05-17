package xyz.apiote.bimba.czwek.dashboard.ui.home

import android.content.Context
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
import xyz.apiote.bimba.czwek.api.ErrorResponse
import xyz.apiote.bimba.czwek.api.QueryableV1
import xyz.apiote.bimba.czwek.api.QueryablesResponse
import xyz.apiote.bimba.czwek.api.QueryablesResponseDev
import xyz.apiote.bimba.czwek.api.QueryablesResponseV1
import xyz.apiote.bimba.czwek.api.Server
import xyz.apiote.bimba.czwek.api.queryQueryables

class HomeViewModel : ViewModel() {
	private val mutableQueryables = MutableLiveData<List<QueryableV1>>()
	val queryables: LiveData<List<QueryableV1>> = mutableQueryables

	fun getQueryables(cm: ConnectivityManager, server: Server, query: String) {
		viewModelScope.launch {
			val result = queryQueryables(cm, server, query, limit = 12)
			if (result.error != null) {
				// xxx intentionally no error showing in suggestions
				if (result.stream != null) {
					val response = withContext(Dispatchers.IO) {ErrorResponse.unmarshal(result.stream)}
					Log.e("Suggestion", "${result.error.statusCode}, ${response.message}")
				} else {
					Log.e("Suggestion", "${result.error.statusCode}")
				}
			} else {
				mutableQueryables.value =
					when (val response = withContext(Dispatchers.IO) {QueryablesResponse.unmarshal(result.stream!!)}) {
						is QueryablesResponseDev -> response.queryables
						is QueryablesResponseV1 -> response.queryables
						else -> null
					}
			}
		}
	}

	inner class SearchBarWatcher(
		private val context: Context,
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
				val text = s.toString()
				getQueryables(
					cm,
					Server.get(context), text
				)
			}
			handler.postDelayed(
				workRunnable,
				750
			) // todo(ux,low) make good time (probably between 500, 1000ms)
		}
	}
}