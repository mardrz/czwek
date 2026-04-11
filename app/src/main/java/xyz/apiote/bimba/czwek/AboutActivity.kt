// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.preference.PreferenceManager
import xyz.apiote.bimba.czwek.Bimba.Companion.SYSTEM_FONT_KEY
import xyz.apiote.bimba.czwek.databinding.ActivityAboutBinding
import kotlin.math.max


class AboutActivity : AppCompatActivity() {
	private var _binding: ActivityAboutBinding? = null
	private val binding get() = _binding!!
	override fun onCreate(savedInstanceState: Bundle?) {
		if (!PreferenceManager.getDefaultSharedPreferences(this).getBoolean(SYSTEM_FONT_KEY, false)) {
			setTheme(R.style.Theme_Bimba_CustomFont)
		}
		enableEdgeToEdge()
		super.onCreate(savedInstanceState)
		_binding = ActivityAboutBinding.inflate(layoutInflater)
		setContentView(binding.root)

		ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, windowInsets ->
			val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
			val l = max(windowInsets.displayCutout?.safeInsetLeft ?: 0, insets.left)
			val r = max(windowInsets.displayCutout?.safeInsetRight ?: 0, insets.right)
			val t = max(windowInsets.displayCutout?.safeInsetTop ?: 0, insets.top)
			v.updatePadding(left = l, right = r, top = t)
			windowInsets
		}

		binding.mastodon.setOnClickListener {
			startActivity(Intent(Intent.ACTION_VIEW, "https://floss.social/@bimba".toUri()))
		}
		binding.website.setOnClickListener {
			startActivity(Intent(Intent.ACTION_VIEW, "https://bimba.app".toUri()))
		}
		binding.code.setOnClickListener {
			startActivity(Intent(Intent.ACTION_VIEW, "https://git.apiote.xyz/Bimba.git".toUri()))
		}
		binding.email.setOnClickListener {
			val intent = Intent(Intent.ACTION_SENDTO).apply {
				setData("mailto:questions@bimba.app".toUri())
			}
			try {
				startActivity(intent)
			} catch (_: ActivityNotFoundException) {
				Toast.makeText(this, getString(R.string.no_email_app), Toast.LENGTH_SHORT).show()
			}
		}
		binding.translate.setOnClickListener {
			startActivity(
				Intent(
					Intent.ACTION_VIEW,
					"https://hosted.weblate.org/projects/bimba/".toUri()
				)
			)
		}
		binding.matrix.setOnClickListener {
			startActivity(
				Intent(
					Intent.ACTION_VIEW,
					"https://matrix.to/#/#marblearch:apiote.xyz".toUri()
				)
			)
		}
	}
}
