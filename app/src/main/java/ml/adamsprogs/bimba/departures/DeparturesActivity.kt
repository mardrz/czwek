package ml.adamsprogs.bimba.departures

import android.content.Context
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.core.view.WindowCompat
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ml.adamsprogs.bimba.api.*
import ml.adamsprogs.bimba.databinding.ActivityDeparturesBinding
import java.io.InputStream

class DeparturesActivity : AppCompatActivity() {
	private var _binding: ActivityDeparturesBinding? = null
	private val binding get() = _binding!!

	private lateinit var preferences: SharedPreferences

	private lateinit var adapter: BimbaDeparturesAdapter

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		_binding = ActivityDeparturesBinding.inflate(layoutInflater)
		setContentView(binding.root)

//		setSupportActionBar(binding.departuresAppBar)
//		supportActionBar?.title = "Półwiejska"
		binding.collapsingLayout.title = intent?.extras?.getString("name")
		binding.departuresRecycler.layoutManager = LinearLayoutManager(this)
		adapter = BimbaDeparturesAdapter(layoutInflater, this, listOf()) {
			Log.v("Departure", "clicked: $it")
			// todo show bottom sheet
		}
		binding.departuresRecycler.adapter = adapter
		WindowCompat.setDecorFitsSystemWindows(window, false)

		preferences = getSharedPreferences("shp", MODE_PRIVATE)

		// todo check every 30s

		MainScope().launch {
			intent?.extras?.getString("code")?.let {
				val departuresStream = getDepartures(
					Server(
						host, preferences.getString("token", "")!!,
						preferences.getString("${host}_feeds", "")!!
					), it, null
				)
				if (departuresStream == null) {
					// todo show empty state
					Toast.makeText(
						this@DeparturesActivity as Context,
						"Couldn't get response",
						Toast.LENGTH_SHORT
					).show()
				} else {
					updateItems(unmarshallDepartureResponse(departuresStream))
				}
			}
		}
	}

	private suspend fun unmarshallDepartureResponse(stream: InputStream): DeparturesSuccess {
		return withContext(Dispatchers.IO) {
			when (val response = DeparturesResponse.unmarshall(stream)) {
				is DeparturesSuccess -> {
					return@withContext response
				}
				else -> {
					TODO("Error response")
				}
			}
		}
	}

	private fun updateItems(response: DeparturesSuccess) {
		binding.departuresProgress.visibility = View.GONE
		binding.departuresRecycler.visibility = View.VISIBLE
		adapter.update(response.departures)
		// todo alerts
		// todo stop info
	}
}