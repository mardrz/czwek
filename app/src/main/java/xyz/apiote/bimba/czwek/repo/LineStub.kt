// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.repo

import android.content.Context
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.os.Parcelable
import android.text.SpannableStringBuilder
import android.text.Spanned
import androidx.core.graphics.drawable.toDrawable
import kotlinx.parcelize.Parcelize
import xyz.apiote.bimba.czwek.RoundedBackgroundSpan

@Parcelize
data class LineStub(
	val name: String,
	val kind: LineType,
	val colour: Colour,
	val shortName: String? = null
) : LineAbstract, Parcelable {
	fun icon(context: Context, scale: Float = 1f): Drawable {
		return bitmapIcon(context, scale).toDrawable(context.resources)
	}

	fun bitmapIcon(context: Context, scale: Float = 1f): Bitmap {
		return super.icon(context, kind, colour, scale)
	}

	fun decorate(
		str: SpannableStringBuilder,
	): SpannableStringBuilder {
		val background = RoundedBackgroundSpan(colour.toInt(), textColour(colour))
		str.setSpan(
			background,
			0, str.length,
			Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
		)

		return str
	}
}