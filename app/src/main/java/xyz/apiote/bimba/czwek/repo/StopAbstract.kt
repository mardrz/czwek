// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.repo

import android.content.Context
import android.content.res.Configuration
import android.content.res.TypedArray
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.util.Log
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.graphics.ColorUtils
import androidx.core.graphics.drawable.toBitmap
import androidx.core.graphics.drawable.toDrawable
import androidx.preference.PreferenceManager
import xyz.apiote.bimba.czwek.R
import xyz.apiote.bimba.czwek.dashboard.ui.map.MapFragment.Companion.MAP_MODE_DARK
import xyz.apiote.bimba.czwek.dashboard.ui.map.MapFragment.Companion.MAP_MODE_DEFAULT
import xyz.apiote.bimba.czwek.dashboard.ui.map.MapFragment.Companion.MAP_MODE_KEY
import xyz.apiote.bimba.czwek.dashboard.ui.map.MapFragment.Companion.MAP_MODE_LIGHT
import xyz.apiote.bimba.czwek.dpToPixelI
import java.util.zip.Adler32

interface StopAbstract {
	fun icon(context: Context, nodeName: String, scale: Float, darkness: Boolean): Drawable {
		val md = Adler32().let {
			it.update(nodeName.toByteArray())
			it.value
		}
		val h = md % 359f
		val s = 1.0f
		val lightnessArray: TypedArray = context.theme.obtainStyledAttributes(
			R.style.Theme_Bimba, intArrayOf(R.attr.randomColourLightness)
		)
		val lightnessInverseArray: TypedArray = context.theme.obtainStyledAttributes(
			R.style.Theme_Bimba, intArrayOf(R.attr.randomColourLightnessInverse)
		)

		val mapMode = if(darkness) {
			PreferenceManager.getDefaultSharedPreferences(context)
				.getString(MAP_MODE_KEY, MAP_MODE_DEFAULT)
		} else {
			MAP_MODE_DEFAULT
		}

		val lightness = lightnessArray.getFloat(
			0, when (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) {
				Configuration.UI_MODE_NIGHT_YES -> 1f
				Configuration.UI_MODE_NIGHT_NO -> 0f
				Configuration.UI_MODE_NIGHT_UNDEFINED -> 0f
				else -> 0f
			}
		)
		val lightnessInverse = lightnessInverseArray.getFloat(
			0, when (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) {
				Configuration.UI_MODE_NIGHT_YES -> 1f
				Configuration.UI_MODE_NIGHT_NO -> 0f
				Configuration.UI_MODE_NIGHT_UNDEFINED -> 0f
				else -> 0f
			}
		)

		val l = when (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) {
			Configuration.UI_MODE_NIGHT_YES -> {
				if (mapMode == MAP_MODE_DEFAULT || mapMode == MAP_MODE_DARK) {
					Log.i("MAP", "night dark")
					lightness
				} else {
					Log.i("MAP", "night light")
					lightnessInverse
				}
			}

			Configuration.UI_MODE_NIGHT_NO -> {
				if (mapMode == MAP_MODE_DEFAULT || mapMode == MAP_MODE_LIGHT) {
					Log.i("MAP", "day light")
					lightness
				} else {
					Log.i("MAP", "day dark")
					lightnessInverse
				}
			}

			Configuration.UI_MODE_NIGHT_UNDEFINED -> {
				Log.i("MAP", "undefi")
				lightness
			}
			else -> {
				Log.i("MAP", "else")
				lightness
			}
		}

		Log.i("MAP", "chosen l: $l")

		lightnessArray.recycle()
		lightnessInverseArray.recycle()
		val bg = AppCompatResources.getDrawable(context, R.drawable.stop)!!.mutate().apply {
			setTint(ColorUtils.HSLToColor(floatArrayOf(h, s, l)))
		}
		return bg.toBitmap(dpToPixelI(24f / scale), dpToPixelI(24f / scale), Bitmap.Config.ARGB_8888)
			.toDrawable(context.resources)
	}
}