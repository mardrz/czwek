package ml.adamsprogs.bimba.feeds

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.ConnectivityManager
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.core.content.edit
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ml.adamsprogs.bimba.R
import ml.adamsprogs.bimba.api.FeedsResponse
import ml.adamsprogs.bimba.api.FeedsSuccess
import ml.adamsprogs.bimba.api.Server
import ml.adamsprogs.bimba.api.getFeeds
import ml.adamsprogs.bimba.dashboard.MainActivity
import ml.adamsprogs.bimba.databinding.ActivityFeedChooserBinding
import java.io.InputStream

// todo split into server+token -> dialog if token not given and (rate limited or access denied), [3.1] check .well-known -> feeds choosing


class FeedChooserActivity : AppCompatActivity() {
	private var _binding: ActivityFeedChooserBinding? = null
	private val binding get() = _binding!!

	private lateinit var adapter: BimbaFeedInfoAdapter
	private lateinit var preferences: SharedPreferences

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		_binding = ActivityFeedChooserBinding.inflate(layoutInflater)
		setContentView(binding.root)

		preferences = getSharedPreferences("shp", MODE_PRIVATE)

		setUpRecycler()

		binding.button.setOnClickListener {
			getServer(
				binding.serverField.editText!!.text.toString(),
				binding.tokenField.editText!!.text.toString()
			)
		}

		binding.serverField.editText!!.apply {
			setText(preferences.getString("host", "bimba.apiote.xyz"))
			addTextChangedListener { editable ->
				binding.button.apply {
					text = context.getString(R.string.cont)
					isEnabled = !editable.isNullOrBlank()
					setOnClickListener {
						getServer(
							editable!!.toString(),
							binding.tokenField.editText!!.text.toString()
						)
					}
				}
			}
		}
	}

	private fun setUpRecycler() {
		binding.resultsRecycler.layoutManager = LinearLayoutManager(this)
		adapter = BimbaFeedInfoAdapter(layoutInflater, listOf(), this) {
			Log.v("FeedInfo", "clicked: $it")
			// todo show bottom sheet with attribution and info
		}
		binding.resultsRecycler.adapter = adapter
	}

	private fun getServer(host: String, token: String) {
		assert(binding.serverField.editText!!.text.isNotEmpty())

		preferences.edit(true) {
			putString("server", host)
			putString("token", token)
		}

		binding.progress.visibility = View.VISIBLE
		binding.resultsRecycler.visibility = View.GONE
		binding.feedInfo.visibility = View.GONE

		MainScope().launch {
			val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
			val feedsResult = getFeeds(cm, Server(host, token, ""))
			val response = if (feedsResult.stream != null) {
				unmarshallFeedsResponse(feedsResult.stream)
			} else {
				null
			}
			if (feedsResult.error != null) {
				binding.feedInfo.text = getString(feedsResult.error.stringResource)
				Log.w("FeedChooser", "$feedsResult")
				Log.w("FeedChooser", "$response")
			} else {
				updateItems(response as FeedsSuccess)  // todo(error-handling) handle parsing error (not bimba server, wrong API version)
				binding.button.apply {
					text = context.getString(R.string.save)
					setOnClickListener {
						moveOn()
					}
				}
			}
		}
	}

	private fun moveOn() {
		val intent = Intent(this, MainActivity::class.java)
		startActivity(intent)
		val wasFirstRun = preferences.getBoolean("firstRun", true)
		preferences.edit(true) {
			putBoolean("firstRun", false)
			putString("server", binding.serverField.editText!!.text.toString())
			putString("token", binding.tokenField.editText!!.text.toString())
		}
		if (wasFirstRun) {
			finish()
		}
	}

	private suspend fun unmarshallFeedsResponse(stream: InputStream): FeedsResponse {
		return withContext(Dispatchers.IO) {
			FeedsResponse.unmarshal(stream)
		}
	}

	private fun updateItems(response: FeedsSuccess) {
		binding.progress.visibility = View.GONE
		binding.resultsRecycler.visibility = View.VISIBLE
		binding.feedInfo.visibility = View.VISIBLE
		binding.feedInfo.text = // todo(ui) remove after splitting
			if (response.rateLimited) {
				getString(R.string.server_info_rate_limited, response.adminContact)
			} else {
				getString(R.string.server_info_not_rate_limited, response.adminContact)
			}

		adapter.update(response.feeds)
	}
}