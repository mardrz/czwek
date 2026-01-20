// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.data.traffic

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import xyz.apiote.bimba.czwek.repo.Position
import xyz.apiote.bimba.czwek.units.DistanceUnit
import java.math.BigDecimal

@Parcelize
data class Step(
	val direction: Direction,
	val distance: DistanceUnit,
	val fromLevel: BigDecimal,
	val toLevel: BigDecimal,
	val streetName: String,
	val shape: List<Position>
) : Parcelable {
	enum class Direction {
		DEPART, HARD_LEFT, LEFT, SLIGHTLY_LEFT, CONTINUE, SLIGHTLY_RIGHT, RIGHT, HARD_RIGHT,
		CIRCLE_CLOCKWISE, CIRCLE_COUNTERCLOCKWISE, STAIRS, ELEVATOR, UTURN_LEFT, UTURN_RIGHT;

		companion object {
			fun of(transitousDirection: xyz.apiote.bimba.czwek.api.transitous.model.Direction): Direction {
				return when (transitousDirection) {
					xyz.apiote.bimba.czwek.api.transitous.model.Direction.DEPART -> DEPART
					xyz.apiote.bimba.czwek.api.transitous.model.Direction.HARD_LEFT -> HARD_LEFT
					xyz.apiote.bimba.czwek.api.transitous.model.Direction.LEFT -> LEFT
					xyz.apiote.bimba.czwek.api.transitous.model.Direction.SLIGHTLY_LEFT -> SLIGHTLY_LEFT
					xyz.apiote.bimba.czwek.api.transitous.model.Direction.CONTINUE -> CONTINUE
					xyz.apiote.bimba.czwek.api.transitous.model.Direction.SLIGHTLY_RIGHT -> SLIGHTLY_RIGHT
					xyz.apiote.bimba.czwek.api.transitous.model.Direction.RIGHT -> RIGHT
					xyz.apiote.bimba.czwek.api.transitous.model.Direction.HARD_RIGHT -> HARD_RIGHT
					xyz.apiote.bimba.czwek.api.transitous.model.Direction.CIRCLE_CLOCKWISE -> CIRCLE_CLOCKWISE
					xyz.apiote.bimba.czwek.api.transitous.model.Direction.CIRCLE_COUNTERCLOCKWISE -> CIRCLE_COUNTERCLOCKWISE
					xyz.apiote.bimba.czwek.api.transitous.model.Direction.STAIRS -> STAIRS
					xyz.apiote.bimba.czwek.api.transitous.model.Direction.ELEVATOR -> ELEVATOR
					xyz.apiote.bimba.czwek.api.transitous.model.Direction.UTURN_LEFT -> UTURN_LEFT
					xyz.apiote.bimba.czwek.api.transitous.model.Direction.UTURN_RIGHT -> UTURN_RIGHT
				}
			}
		}
	}
}