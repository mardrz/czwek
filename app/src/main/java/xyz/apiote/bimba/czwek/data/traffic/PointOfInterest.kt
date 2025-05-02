// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.data.traffic

import android.content.Context
import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import xyz.apiote.bimba.czwek.repo.Position
import xyz.apiote.bimba.czwek.repo.Queryable
import xyz.apiote.bimba.czwek.repo.Stop

@Parcelize
data class PointOfInterest(
	val poiName: String,
	val poiDescription: String,
	val position: Position,
) :
	Place, Queryable, Parcelable {
	override fun getName() = poiName

	override fun getDescription(context: Context, decoration: Stop.LineDecoration) = poiDescription

	override fun getLatitude() = position.latitude

	override fun getLongitude() = position.longitude

	override fun getJourneyID() = "${position.latitude},${position.longitude},0"

	override fun location(): Position? = position
}