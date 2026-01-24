// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.data.traffic

import android.content.Context
import android.os.Parcelable
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.SpannedString
import android.util.Log
import kotlinx.parcelize.Parcelize
import xyz.apiote.bimba.czwek.R
import xyz.apiote.bimba.czwek.applyArgsToSpan
import xyz.apiote.bimba.czwek.repo.Position
import xyz.apiote.bimba.czwek.units.DistanceUnit
import xyz.apiote.bimba.czwek.units.UnitSystem
import java.math.BigDecimal
import kotlin.math.abs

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
		WAIT,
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

	fun snapPosition(freePosition: Position): Pair<Position?, Boolean> {
		// TODO threshold
		var minDistance = 50f
		var minDistanceIndex = -1
		var minDistanceAbsolute = Float.MAX_VALUE
		var minDistanceAbsoluteIndex = -1
		shape.forEachIndexed { i, shapePoint ->
			val d = shapePoint.distanceTo(freePosition)
			if (d <= minDistance) {
				minDistance = d
				minDistanceIndex = i
				minDistanceAbsolute = d
				minDistanceAbsoluteIndex = i
			}
			if (d < minDistanceAbsolute) {
				minDistanceAbsolute = d
				minDistanceAbsoluteIndex = i
			}
		}

		return if (minDistanceIndex == -1) {
			if (minDistanceAbsoluteIndex == shape.lastIndex) {
				Pair(shape[minDistanceAbsoluteIndex], true)
			} else {
				Pair(null, false)
			}
		} else {
			Pair(shape[minDistanceIndex], minDistanceIndex == shape.lastIndex)
		}
	}

	fun getStepTextDescription(context: Context, nextStep: Step?): List<Spannable> {
		val texts = mutableListOf<Spannable>()

		val distanceString = UnitSystem.getSelected(context).let { us ->
			us.distanceUnit(distance).contentDescription(context, us.base)
		} // TODO ?: unknown distance

		val (_, text) = selectIconAndText(this, nextStep?.streetName, null)
		val spannedText =
			SpannableStringBuilder(context.getText(text) as SpannedString).applyArgsToSpan(
				distanceString,
				nextStep?.streetName ?: "",
				"${abs(toLevel.toInt() - fromLevel.toInt())}"
			)

		texts.add(spannedText)
		return texts
	}

	fun getStepText(context: Context, nextStep: Step?, safeFont: Boolean = false): List<Spannable> {
		val texts = mutableListOf<Spannable>()

		val distanceString =
			UnitSystem.getSelected(context).toString(context, distance, safeFont) // TODO ?: unknown distance

		val (_, text) = selectIconAndText(this, nextStep?.streetName, null)
		val spannedText =
			SpannableStringBuilder(context.getText(text) as SpannedString).applyArgsToSpan(
				distanceString,
				nextStep?.streetName ?: "",
				"${abs(toLevel.toInt() - fromLevel.toInt())}"
			)

		texts.add(spannedText)
		return texts
	}

	fun selectIconAndText(
		currentStep: Step,
		nextStreetName: String?,
		time: String?
	): Pair<Int, Int> {
		return when (currentStep.direction) {
			Direction.WAIT -> {
				if (time != null) {
					Pair(R.drawable.il_wait_at_stop, R.string.step_wait)
				} else {
					Pair(R.drawable.il_wait_at_stop, R.string.step_wait_no_time)
				}
			}

			Direction.DEPART -> Pair(R.drawable.ac, R.string.step_depart)
			Direction.HARD_LEFT -> {
				if (!nextStreetName.isNullOrBlank() && currentStep.streetName != nextStreetName) {
					Pair(R.drawable.ac, R.string.step_hard_left_onto)
				} else {
					Pair(R.drawable.ac, R.string.step_hard_left)
				}
			}

			Direction.LEFT -> {
				if (!nextStreetName.isNullOrBlank() && currentStep.streetName != nextStreetName) {
					Pair(R.drawable.il_left, R.string.step_left_onto)
				} else {
					Pair(R.drawable.il_left, R.string.step_left)
				}
			}

			Direction.SLIGHTLY_LEFT -> {
				if (!nextStreetName.isNullOrBlank() && currentStep.streetName != nextStreetName) {
					Pair(R.drawable.ac, R.string.step_slightly_left_onto)
				} else {
					Pair(R.drawable.ac, R.string.step_slightly_left)
				}
			}

			Direction.CONTINUE -> {
				if (!nextStreetName.isNullOrBlank() && currentStep.streetName != nextStreetName) {
					Pair(R.drawable.il_continue, R.string.step_continue_onto)
				} else {
					Pair(R.drawable.il_continue, R.string.step_continue)
				}
			}

			Direction.SLIGHTLY_RIGHT -> {
				if (!nextStreetName.isNullOrBlank() && currentStep.streetName != nextStreetName) {
					Pair(R.drawable.ac, R.string.step_slightly_right_onto)
				} else {
					Pair(R.drawable.ac, R.string.step_slightly_right)
				}
			}

			Direction.RIGHT -> {
				if (!nextStreetName.isNullOrBlank() && currentStep.streetName != nextStreetName) {
					Pair(R.drawable.il_right, R.string.step_right_onto)
				} else {
					Pair(R.drawable.il_right, R.string.step_right)
				}
			}

			Direction.HARD_RIGHT -> {
				if (!nextStreetName.isNullOrBlank() && currentStep.streetName != nextStreetName) {
					Pair(R.drawable.ac, R.string.step_hard_right_onto)
				} else {
					Pair(R.drawable.ac, R.string.step_hard_right)
				}
			}

			Direction.CIRCLE_CLOCKWISE -> {
				if (!nextStreetName.isNullOrBlank() && currentStep.streetName != nextStreetName) {
					Pair(R.drawable.ac, R.string.step_circle_clockwise_onto)
				} else {
					Pair(R.drawable.ac, R.string.step_circle_clockwise)
				}
			}

			Direction.CIRCLE_COUNTERCLOCKWISE -> {
				if (!nextStreetName.isNullOrBlank() && currentStep.streetName != nextStreetName) {
					Pair(R.drawable.ac, R.string.step_circle_counterclockwise_onto)
				} else {
					Pair(R.drawable.ac, R.string.step_circle_counterclockwise)
				}
			}

			Direction.STAIRS -> {
				Log.i("Companion", "${currentStep.fromLevel} -> ${currentStep.toLevel}; $currentStep")
				if (currentStep.toLevel - currentStep.fromLevel > BigDecimal(0)) {
					Pair(R.drawable.il_stairs_up, R.string.step_stairs_up)
				} else if (currentStep.toLevel - currentStep.fromLevel < BigDecimal(0)) {
					Pair(R.drawable.il_stairs_down, R.string.step_stairs_down)
				} else {
					// TODO ? neutral icon of stairs
					Pair(R.drawable.il_stairs, R.string.step_stairs)
				}
			}

			Direction.ELEVATOR -> {
				if (currentStep.toLevel - currentStep.fromLevel > BigDecimal(0)) {
					Pair(R.drawable.il_lift_up, R.string.step_lift_up)
				} else if (currentStep.toLevel - currentStep.fromLevel < BigDecimal(0)) {
					Pair(R.drawable.il_lift_down, R.string.step_lift_down)
				} else {
					Pair(R.drawable.il_lift, R.string.step_lift)
				}
			}

			Direction.UTURN_LEFT -> Pair(R.drawable.il_u_left, R.string.step_uturn_left)
			Direction.UTURN_RIGHT -> Pair(R.drawable.il_u_right, R.string.step_uturn_right)
		}
	}
}