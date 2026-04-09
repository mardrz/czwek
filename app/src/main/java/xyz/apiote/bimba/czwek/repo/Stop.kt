// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.repo

import android.content.Context
import android.graphics.drawable.Drawable
import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import xyz.apiote.bimba.czwek.api.transitous.model.Match
import xyz.apiote.bimba.czwek.api.transitous.model.Place
import xyz.apiote.bimba.czwek.data.ResultFlowItem
import java.time.ZoneId


@Parcelize
data class Stop(
	val code: String,
	val stopName: String,
	val nodeName: String,
	val feedID: String?,
	val stopPosition: Position,
	val description: String?,
	val level: String?,
	val tz: ZoneId,
) : Queryable, Locatable, StopAbstract, Parcelable, xyz.apiote.bimba.czwek.data.traffic.Place,
	ResultFlowItem {
	companion object {
		fun distanceComparator(centre: Position) =
			Comparator<Stop> { o1, o2 ->
				Position.comparator(centre).compare(o1?.location(), o2?.location())
			}
	}

	override fun icon(context: Context, scale: Float, darkness: Boolean): Drawable {
		return super.icon(context, nodeName, scale, darkness)
	}

	override fun id(): String = code

	override fun location(): Position = stopPosition

	constructor(s: Match) : this(
		s.id,
		s.name,
		s.areas.sortedBy { it.adminLevel }.map { it.name }.distinct().joinToString() + s.name,
		"transitous",
		Position(s.lat.toDouble(), s.lon.toDouble(), s.level),
		s.areas.sortedBy { it.adminLevel }.map { it.name }.distinct().joinToString(),
		s.level?.toPlainString(),
		s.tz?.let { ZoneId.of(it) } ?: ZoneId.systemDefault(),
	)

	constructor(s: Place) : this(
		s.stopId ?: "",
		s.name,
		s.name,
		"transitous",
		Position(s.lat.toDouble(), s.lon.toDouble(), s.level),
		s.description,
		s.level.toPlainString(),
		s.tz?.let { ZoneId.of(it) } ?: ZoneId.systemDefault(),
	)

	override fun toString(): String {
		return "$stopName ($code) $stopPosition"
	}

	override fun getName() = stopName

	override fun getLatitude() = location().positionLatitude

	override fun getLongitude() = location().positionLongitude

	override fun getJourneyID() = code

	override fun getShortName() = stopName

	override fun getPosition() = stopPosition

	override fun getTimezone() = tz

}

