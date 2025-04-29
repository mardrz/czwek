// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.repo

import android.content.Context
import android.util.Base64
import android.util.Log
import androidx.core.content.edit
import androidx.preference.PreferenceManager
import com.auth0.android.jwt.JWT
import com.github.jershell.kbson.KBson
import net.openid.appauth.AuthState

enum class Seat {
	PLATFORM,
	BACK,
	GARAGE;

	override fun toString(): String {
		return when(this) {
			PLATFORM -> "platform"
			BACK -> "back"
			GARAGE -> "garage"
		}
	}

	companion object {
		fun fromString(name: String?): Seat {
			return when (name) {
				"platform" -> PLATFORM
				"back" -> BACK
				"garage" -> GARAGE
				else -> throw Exception("unknown seat $name")
			}
		}
	}
}

data class User(val authState: AuthState?, val idToken: String?) {
	val displayName: String
	val seat: Seat
	val emailAddress: String?
	val emailVerified: Boolean
	val matrixID: String?
	val matrixVerified: Boolean

	init {
		if (idToken == null) {
			displayName = "passenger" // TODO translate, mind vocative
			seat = Seat.PLATFORM
			emailAddress = null
			emailVerified = false
			matrixID = null
			matrixVerified = false
		} else {
			val jwt = JWT(idToken)
			Log.i("JWT", "${jwt.claims}; ${jwt.subject}")
			seat = Seat.fromString(jwt.getClaim("seat").asString())
			displayName = "passenger"  // TODO add claim
			emailAddress = jwt.getClaim("email").asString()
			emailVerified = jwt.getClaim("email_verified").asBoolean() == true
			matrixID = jwt.getClaim("matrix_id").asString()
			matrixVerified = false // TODO add claim
		}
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