// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek

import android.content.res.Resources
import android.text.Annotation
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.SpannedString
import android.util.DisplayMetrics
import kotlin.math.roundToInt

fun dpToPixel(dp: Float): Float {
	val metrics: DisplayMetrics = Resources.getSystem().displayMetrics
	return dp * (metrics.densityDpi / 160f)
}

fun dpToPixelI(dp: Float): Int = dpToPixel(dp).roundToInt()

fun SpannedString.applyArgsToSpan(vararg args: String): Spannable {
	val str = SpannableStringBuilder(this)
	val annotations = str.getSpans(0, str.length, Annotation::class.java)
	annotations.forEach {
		when (it.key) {
			"arg" -> {
				if (args.isEmpty()) {
					return@forEach
				}
				val argIndex = Integer.parseInt(it.value)
				str.replace(str.getSpanStart(it), str.getSpanEnd(it), args[argIndex])
			}
		}
	}
	return str
}

