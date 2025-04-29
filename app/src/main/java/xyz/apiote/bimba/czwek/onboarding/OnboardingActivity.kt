// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.onboarding

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.view.KeyEvent
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.content.edit
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.core.widget.addTextChangedListener
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import net.openid.appauth.AuthState
import net.openid.appauth.AuthorizationException
import net.openid.appauth.AuthorizationRequest
import net.openid.appauth.AuthorizationResponse
import net.openid.appauth.AuthorizationService
import net.openid.appauth.AuthorizationServiceConfiguration
import net.openid.appauth.AuthorizationServiceConfiguration.RetrieveConfigurationCallback
import net.openid.appauth.ClientSecretPost
import net.openid.appauth.RegistrationRequest
import net.openid.appauth.RegistrationResponse
import net.openid.appauth.ResponseTypeValues
import net.openid.appauth.TokenResponse
import org.acra.ktx.sendWithAcra
import xyz.apiote.bimba.czwek.R
import xyz.apiote.bimba.czwek.api.Server
import xyz.apiote.bimba.czwek.databinding.ActivityOnboardingBinding
import xyz.apiote.bimba.czwek.repo.OfflineRepository
import xyz.apiote.bimba.czwek.repo.User
import xyz.apiote.bimba.czwek.settings.feeds.FeedChooserActivity
import java.security.MessageDigest
import kotlin.math.max


class OnboardingActivity : AppCompatActivity() {
	private var _binding: ActivityOnboardingBinding? = null
	private val binding get() = _binding!!
	private lateinit var preferences: SharedPreferences
	private lateinit var authState: AuthState
	private lateinit var clientSecret: String
	private lateinit var server: Server
	private var authError: Exception? = null
	private lateinit var user: User

	private val authLauncher =
		registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
			val resp = AuthorizationResponse.fromIntent(it.data!!)
			val ex = AuthorizationException.fromIntent(it.data)
			onAuthorization(resp, ex)
		}

	override fun onCreate(savedInstanceState: Bundle?) {
		// TODO move logic to login fragment
		// TODO if user is anonymous -> show login fragment, else -> show account fragment
		// TODO rename to AccountActivity
		// TODO horizontal
		enableEdgeToEdge()
		super.onCreate(savedInstanceState)
		_binding = ActivityOnboardingBinding.inflate(layoutInflater)
		setContentView(binding.root)

		ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, windowInsets ->
			val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
			val l = max(windowInsets.displayCutout?.safeInsetLeft ?: 0, insets.left)
			val r = max(windowInsets.displayCutout?.safeInsetRight ?: 0, insets.right)
			val t = max(windowInsets.displayCutout?.safeInsetTop ?: 0, insets.top)
			val b = max(windowInsets.displayCutout?.safeInsetBottom ?: 0, insets.bottom)
			v.updatePadding(left = l, right = r, top = t, bottom = b)
			windowInsets
		}

		preferences = getSharedPreferences(PREFERENCES_NAME, MODE_PRIVATE)

		preferences.edit(true) {
			putBoolean(IN_FEEDS_TRANSACTION, true)
		}

		binding.server.editText!!.addTextChangedListener { editable ->
			binding.accountButton.isEnabled = !editable.isNullOrBlank()
			binding.anonymousButton.isEnabled = !editable.isNullOrBlank()
			binding.continueButton.isEnabled = !editable.isNullOrBlank()
		}

		binding.defaultServerSwitch.setOnCheckedChangeListener { _, checked ->
			binding.server.visibility = if (checked) {
				binding.accountButton.isEnabled = true
				binding.anonymousButton.isEnabled = true
				binding.continueButton.isEnabled = true
				View.GONE
			} else {
				View.VISIBLE
			}
		}

		binding.reportButton.setOnClickListener {
			authError?.sendWithAcra() // TODO or silently
		}

		server = Server.get(this)
		binding.server.editText!!.setText(server.host)
		Log.i("Onboarding", "server: ${server.host} != default: ${Server.DEFAULT}")
		binding.defaultServerSwitch.isChecked = server.host == Server.DEFAULT

		binding.accountButton.setOnClickListener {
			startAuth()
		}

		binding.server.editText!!.setOnKeyListener { _, keyCode, event ->
			if (keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_UP && binding.continueButton.isVisible) {
				doContinue()
				true
			} else {
				false
			}
		}

		binding.continueButton.setOnClickListener {
			doContinue()
		}

		binding.anonymousButton.setOnClickListener {
			user = User(null, null)
			moveOn()
		}

		if (OfflineRepository(this).getSuperUser()) {
			binding.continueButton.visibility = View.GONE
			binding.anonymousButton.visibility = View.VISIBLE
			binding.accountButton.visibility = View.VISIBLE
		}
	}

	@OptIn(ExperimentalStdlibApi::class)
	private fun doContinue() {
		val md = MessageDigest.getInstance("SHA-256")
		md.update(binding.server.editText!!.text.toString().encodeToByteArray())
		val hex = md.digest().toHexString()
		if (hex == "0621b618c336648cd99dcf85bec68b61741c8679a27ef13eef7f91cc24e2eb80") {
			binding.continueButton.visibility = View.GONE
			binding.anonymousButton.visibility = View.VISIBLE
			binding.accountButton.visibility = View.VISIBLE
			binding.server.editText!!.setText(server.host)
			OfflineRepository(this).saveSuperUser(true)
		} else {
			user = User(null, null)
			moveOn()
		}
	}

	private fun setServer(hostname: String) {
		server.host = hostname
		server.save(this)
	}

	private fun startAuth() {
		setServer(
			if (binding.defaultServerSwitch.isChecked) {
				Server.DEFAULT
			} else {
				binding.server.editText!!.text.toString()
			}
		)

		binding.errorText.visibility = View.GONE
		binding.reportButton.visibility = View.GONE

		MainScope().launch {
			server.getTraffic(this@OnboardingActivity, true)

			AuthorizationServiceConfiguration.fetchFromIssuer(
				server.traffic!!.authEndpoint.toUri(),
				RetrieveConfigurationCallback { serviceConfiguration, ex ->
					onRetrieveConfiguration(serviceConfiguration, ex)
				}
			)
		}
	}

	private fun moveOn() {
		user.save(this)

		var move = true

		if (server.traffic!!.servers.all { it.seatsRequired.indexOf(user.seat.toString()) == -1 }) {
			MaterialAlertDialogBuilder(this).setIcon(
				AppCompatResources.getDrawable(
					this,
					R.drawable.error_gps
				)
			)
				.setTitle(getString(R.string.forbidden))
				.setMessage(getString(R.string.forbidden_server_message))
				.setPositiveButton(R.string.ok) { _, _ -> }
				.setNegativeButton(R.string.cancel) { _, _ -> move = false }
				.show()
		}

		binding.server.editText?.text?.toString()?.let { serverAddress -> setServer(serverAddress) }
		if (move) {
			if (FirstRunActivity.getFirstRun(this)) {
				startActivity(Intent(this, FeedChooserActivity::class.java))
			}
			finish()
		}
	}

	private fun onAuthError(exception: Exception) {
		binding.errorText.visibility = View.VISIBLE
		binding.reportButton.visibility = View.VISIBLE
		authError = exception
	}

	private fun onRetrieveConfiguration(
		config: AuthorizationServiceConfiguration?,
		exception: AuthorizationException?
	) {
		if (exception != null) {
			Log.e("OIDC", "failed to fetch configuration")
			onAuthError(exception)
			return
		}
		authState = AuthState(config!!)

		val registrationRequest = RegistrationRequest.Builder(
			config,
			listOf(CALLBACK)
		)
			.setAdditionalParameters(
				mapOf(
					CLIENT_NAME_KEY to CLIENT_NAME
				)
			)
			.build()

		val service = AuthorizationService(this)
		service.performRegistrationRequest(
			registrationRequest
		) { response, ex ->
			onPerformRegistration(response, ex)
		}
	}

	fun onPerformRegistration(response: RegistrationResponse?, ex: AuthorizationException?) {
		if (ex != null) {
			Log.e("OIDC", "failed to register client")
			onAuthError(ex)
			return
		}
		authState.update(response)
		clientSecret = response!!.clientSecret!!

		val authRequest = AuthorizationRequest.Builder(
			authState.authorizationServiceConfiguration!!,
			response.clientId,
			ResponseTypeValues.CODE,
			CALLBACK
		)
			.setScope(SCOPES)
			.build()

		val authIntent = AuthorizationService(this).getAuthorizationRequestIntent(authRequest)
		authLauncher.launch(authIntent)
	}

	fun onAuthorization(resp: AuthorizationResponse?, ex: AuthorizationException?) {
		authState.update(resp, ex)
		if (resp != null) {
			AuthorizationService(this).performTokenRequest(
				resp.createTokenExchangeRequest(),
				ClientSecretPost(clientSecret)
			) { tokenResponse, tokenException ->
				onTokenRequest(tokenResponse, tokenException)
			}
		} else {
			Log.e("OIDC", "auth failed: ${ex!!.message}")
			onAuthError(ex)
		}
	}

	fun onTokenRequest(tokenResponse: TokenResponse?, tokenException: AuthorizationException?) {
		authState.update(tokenResponse, tokenException)
		if (tokenResponse != null) {
			user = User(authState, tokenResponse.idToken)
			moveOn()
		} else {
			Log.e("OIDC", "token exchange failed: ${tokenException!!.message}")
			onAuthError(tokenException)
		}
	}

	companion object {
		const val PREFERENCES_NAME = "shp"
		const val IN_FEEDS_TRANSACTION = "inFeedsTransaction"
		val CALLBACK = "bimba://callback".toUri()
		const val SCOPES = "openid offline_access email profile"
		const val CLIENT_NAME = "Bimba app (czwek)"
		const val CLIENT_NAME_KEY = "client_name"
	}
}