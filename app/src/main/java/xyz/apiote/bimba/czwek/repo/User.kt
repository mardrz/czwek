// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.repo

import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import android.util.Base64
import android.util.Log
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.content.edit
import androidx.preference.PreferenceManager
import com.auth0.android.jwt.JWT
import com.github.jershell.kbson.KBson
import net.openid.appauth.AuthState
import net.openid.appauth.AuthState.AuthStateAction
import net.openid.appauth.AuthorizationException
import net.openid.appauth.AuthorizationService
import net.openid.appauth.EndSessionRequest
import xyz.apiote.bimba.czwek.R
import xyz.apiote.bimba.czwek.account.fragments.AccountFragment


enum class Seat {
	PLATFORM,
	BACK,
	WINDOW,
	FRONT,
	DRIVER,
	PILOT,
	GARAGE;

	override fun toString(): String {
		return when(this) {
			PLATFORM -> "platform"
			BACK -> "back"
			WINDOW -> "window"
			FRONT -> "front"
			DRIVER -> "driver"
			PILOT -> "pilot"
			GARAGE -> "garage"
		}
	}

	companion object {
		fun fromString(name: String?): Seat {
			return when (name) {
				"platform" -> PLATFORM
				"back" -> BACK
				"window" -> WINDOW
				"front" -> FRONT
				"driver" -> DRIVER
				"pilot" -> PILOT
				"garage" -> GARAGE
				else -> throw Exception("unknown seat $name")
			}
		}
	}
}

data class User(val authState: AuthState?, var idToken: String?) {
	val displayName: String?
	val seat: Seat
	val emailAddress: String?
	val emailVerified: Boolean
	val matrixID: String?
	val matrixVerified: Boolean

	init {
		if (idToken == null) {
			displayName = null
			seat = Seat.PLATFORM
			emailAddress = null
			emailVerified = false
			matrixID = null
			matrixVerified = false
		} else {
			val jwt = JWT(idToken!!)
			Log.i("JWT", "${jwt.claims}; ${jwt.subject}")
			seat = Seat.fromString(jwt.getClaim("seat").asString())
			displayName = jwt.getClaim("display_name").asString()
			emailAddress = jwt.getClaim("email").asString()
			emailVerified = jwt.getClaim("email_verified").asBoolean() == true
			matrixID = jwt.getClaim("matrix_id").asString()
			matrixVerified = jwt.getClaim("matrix_verified").asInt() == 1
		}
	}

	fun getDisplayName(context: Context): String {
		// TODO vocative?
		return displayName ?: context.getString(R.string.anonymous_display_name)
	}

	fun save(context: Context) {
		if (authState == null && idToken == null) {
			PreferenceManager.getDefaultSharedPreferences(context).edit {
				remove("user")
			}
			return
		}
		val data = mapOf(
			"auth_state" to authState?.jsonSerializeString(),
			"id_token" to idToken
		)
		val savedUser = Base64.encodeToString(KBson().dump(kotlinx.serialization.serializer<Map<String, String?>>(), data), Base64.DEFAULT)
		PreferenceManager.getDefaultSharedPreferences(context).edit {
			putString("user", savedUser)
		}
	}

	fun isAuthenticated(): Boolean {
		return authState?.isAuthorized == true
	}

	fun logout(context: Context): Intent {
		val endSessionRequest =
			EndSessionRequest.Builder(authState!!.authorizationServiceConfiguration!!)
				.setIdTokenHint(idToken)
				.setPostLogoutRedirectUri(AccountFragment.LOGOUT_CALLBACK)
				.build()
		User(null, null).save(context)
		return AuthorizationService(context).getEndSessionRequestIntent(endSessionRequest)
	}

	fun refreshProfile(context: Context) {
		authState?.performActionWithFreshTokens(AuthorizationService(context), object : AuthStateAction {
			override fun execute(
				accessToken: String?,
				idToken: String?,
				ex: AuthorizationException?
			) {
				if (ex != null) {
					Log.e("User", "refresh token failed: $ex")
					return
				}
				this@User.idToken = idToken
			}
		})
	}

	fun getAvatar(context: Context): Drawable {
		// TODO get from libravatar
		return when (seat) {
			Seat.PLATFORM -> AppCompatResources.getDrawable(context, R.drawable.avatar_anonymous)!!
			Seat.BACK -> AppCompatResources.getDrawable(context, R.drawable.avatar_back)!!
			Seat.WINDOW -> AppCompatResources.getDrawable(context, R.drawable.avatar_window)!!
			Seat.FRONT -> AppCompatResources.getDrawable(context, R.drawable.avatar_front)!!
			Seat.DRIVER -> AppCompatResources.getDrawable(context, R.drawable.avatar_driver)!!
			Seat.PILOT -> AppCompatResources.getDrawable(context, R.drawable.avatar_pilot)!!
			Seat.GARAGE -> AppCompatResources.getDrawable(context, R.drawable.avatar_garage)!!
		}
	}

	companion object {
		fun load(context: Context): User {
			val savedUser = PreferenceManager.getDefaultSharedPreferences(context).getString("user", null)
			if (savedUser == null) {
				return User(null, null)
			}

			val userMap = KBson().load(kotlinx.serialization.serializer<Map<String, String?>>(), Base64.decode(savedUser, Base64.DEFAULT))
			Log.i("User", "${userMap.keys}, ${userMap.values}")
			return User(AuthState.jsonDeserialize(userMap["auth_state"]!!), userMap["id_token"])
		}
	}
}