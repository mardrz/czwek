// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.search.ui.results

import android.content.Context
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.launch
import xyz.apiote.bimba.czwek.data.traffic.TrafficRepository
import xyz.apiote.bimba.czwek.repo.Position
import xyz.apiote.bimba.czwek.repo.Queryable

class ResultsViewModel : ViewModel() {

	private val mutableResults = MutableLiveData<List<Queryable>>()
	val results: LiveData<List<Queryable>> = mutableResults

	var finishedSearching: Boolean = false
		private set

	private var errors: List<Throwable> = emptyList()

	fun consumeErrors(): List<Throwable> {
		val error = this.errors
		this.errors = emptyList()
		return error
	}

	fun query(q: String, context: Context) {
		finishedSearching = false
		viewModelScope.launch(Dispatchers.IO) {
			TrafficRepository()
				.queryQueryables(q, context)
				.catch {
					Log.e("Results", "queryQueryables threw $it")
					errors = errors.plus(it)
				}
				.onCompletion { finishedSearching = true }
				.collect { flowResult ->
					mutableResults.value =
						(mutableResults.value ?: emptyList()).plus(flowResult)//.sortedBy {  }
				}
		}
	}

	fun geocode(q: String, context: Context) {
		finishedSearching = false
		val repository = TrafficRepository()
		viewModelScope.launch(Dispatchers.IO) {
			val places = repository.queryPlaces(q, context)
			val stops = repository.queryQueryables(q, context)
			listOf(places, stops)
				.merge()
				.catch {
					Log.e("Results", "geocoding threw $it")
					errors = errors.plus(it)
				}
				.onCompletion { finishedSearching = true }
				.collect {
					mutableResults.value = (mutableResults.value ?: emptyList()).plus(it)//.sortedBy {  }
				}
		}
	}

	fun locate(p: Position, context: Context) {
		finishedSearching = false
		viewModelScope.launch(Dispatchers.IO) {
			TrafficRepository()
				.locateQueryables(p, context)
				.catch {
					Log.e("Results", "locateQueryables threw $it")
					errors = errors.plus(it)
				}
				.onCompletion { finishedSearching = true }
				.collect { flowResult ->
					mutableResults.value =
						(mutableResults.value ?: emptyList()).plus(flowResult)//.sortedBy {  }
				}
		}
	}
}