// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.onboarding

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import kotlinx.coroutines.runBlocking
import xyz.apiote.bimba.czwek.repo.migrateDB
import xyz.apiote.bimba.czwek.ui.dashboard.NewDashboardActivity

class FirstRunActivity : AppCompatActivity() {
	override fun onCreate(savedInstanceState: Bundle?) {
		installSplashScreen()
		super.onCreate(savedInstanceState)

		runBlocking {
			migrateDB(this@FirstRunActivity)
		}

		startActivity(Intent(this, NewDashboardActivity::class.java))
		finish()
	}
}