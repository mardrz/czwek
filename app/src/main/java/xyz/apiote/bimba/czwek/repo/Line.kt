// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.repo

import android.content.Context
import android.graphics.drawable.Drawable
import androidx.core.graphics.drawable.toDrawable
import xyz.apiote.bimba.czwek.data.ResultFlowItem

data class Line(
	val id: String,
	val name: String,
	val colour: Colour,
	val type: LineType,
	val feedID: String,
	val headsigns: List<List<String>>,
	val graphs: List<LineGraph>,
) : Queryable, LineAbstract, ResultFlowItem {
	fun icon(context: Context, scale: Float = 1f): Drawable {
		return super.icon(context, type, colour, scale).toDrawable(context.resources)
	}

	override fun location(): Position? {
		return null
	}
}