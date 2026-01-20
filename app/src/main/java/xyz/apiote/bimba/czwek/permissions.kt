// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.app.ActivityCompat
import androidx.core.app.ActivityCompat.requestPermissions
import androidx.core.content.edit
import androidx.preference.PreferenceManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder

private const val NOTIFICATION_PERMISSION_ASKED = "notificationPermissionAsked"

fun checkNotificationPermission(context: Activity) {
	if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
		val notificationPermissionAsked =
			PreferenceManager.getDefaultSharedPreferences(context).getBoolean(
				NOTIFICATION_PERMISSION_ASKED, false
			)
		if (ActivityCompat.checkSelfPermission(
				context,
				Manifest.permission.POST_NOTIFICATIONS
			) != PackageManager.PERMISSION_GRANTED && !notificationPermissionAsked
		) {
			requestPermissions(context, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
			PreferenceManager.getDefaultSharedPreferences(context).edit {
				putBoolean(NOTIFICATION_PERMISSION_ASKED, true)
			}
		}
	}
}

fun createLocationPermissionRequest(
	context: ComponentActivity,
	callback: (Map<String, Boolean>) -> Unit
): ActivityResultLauncher<Array<String>> {
	return context.registerForActivityResult(
		ActivityResultContracts.RequestMultiplePermissions()
	) { permissions ->
		callback(permissions)
	}
}

fun showLocationPermissionDialog(context: Context, noLocationMessage: Int) {
	MaterialAlertDialogBuilder(context).setIcon(
		AppCompatResources.getDrawable(
			context,
			R.drawable.error_gps
		)
	)
		.setTitle(context.getString(R.string.no_location_access))
		.setMessage(context.getString(noLocationMessage))
		.setPositiveButton(R.string.ok) { _, _ -> }
		.show()
}