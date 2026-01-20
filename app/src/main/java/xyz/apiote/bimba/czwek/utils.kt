// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek

import android.content.Context
import android.content.res.Resources
import android.text.Annotation
import android.text.SpannableStringBuilder
import android.util.DisplayMetrics
import android.util.Log
import com.ibm.icu.text.RuleBasedNumberFormat
import java.util.Locale
import kotlin.math.roundToInt


fun dpToPixel(dp: Float): Float {
	val metrics: DisplayMetrics = Resources.getSystem().displayMetrics
	return dp * (metrics.densityDpi / 160f)
}

fun dpToPixelI(dp: Float): Int = dpToPixel(dp).roundToInt()

fun SpannableStringBuilder.applyArgsToSpan(vararg args: String): SpannableStringBuilder {
	val annotations = getSpans(0, length, Annotation::class.java)
	annotations.forEach {
		when (it.key) {
			"arg" -> {
				if (args.isEmpty()) {
					return@forEach
				}
				val argIndex = Integer.parseInt(it.value)
				replace(getSpanStart(it), getSpanEnd(it), args[argIndex])
			}
		}
	}
	return this
}

// https://medium.com/@d.lopez.j/real-life-java-from-numbers-to-localized-text-ordinals-using-icu4j-f8146d64b0fd
fun SpannableStringBuilder.applyOrdinal(number: Int, context: Context): SpannableStringBuilder {
	val localeID = getSpans(0, length, Annotation::class.java).firstOrNull {
		it.key == "lang" && it.value != "stop"
	}?.value ?: return this
	val locale = Locale.forLanguageTag(localeID)

	val formatter = RuleBasedNumberFormat(locale, RuleBasedNumberFormat.SPELLOUT)
	Log.d("Ordinal", "rule set names for locale $locale [$localeID]: ${formatter.ruleSetNames}")
	val format = context.getString(R.string.icu_format_for_ordinal_stop)

	getSpans(
		0,
		length,
		Annotation::class.java
	).firstOrNull { it.key == "number" && it.value == "ordinal" }?.let { span ->
		replace(getSpanStart(span), getSpanEnd(span), formatter.format(number.toLong(), format))
	}
	return this
}