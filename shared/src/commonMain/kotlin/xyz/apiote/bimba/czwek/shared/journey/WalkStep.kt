// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.journey

import kotlinx.serialization.Serializable
import xyz.apiote.bimba.czwek.shared.model.GeoPoint
import xyz.apiote.bimba.czwek.shared.text.LocalisedText
import xyz.apiote.bimba.czwek.shared.text.TextArgument
import kotlin.math.abs

/** What to do in a walking step. */
enum class StepDirection(internal val textKey: String, internal val canNameStreet: Boolean) {
	DEPART("step_depart", false),
	HARD_LEFT("step_hard_left", true),
	LEFT("step_left", true),
	SLIGHTLY_LEFT("step_slightly_left", true),
	CONTINUE("step_continue", true),
	SLIGHTLY_RIGHT("step_slightly_right", true),
	RIGHT("step_right", true),
	HARD_RIGHT("step_hard_right", true),
	CIRCLE_CLOCKWISE("step_circle_clockwise", true),
	CIRCLE_COUNTERCLOCKWISE("step_circle_counterclockwise", true),
	STAIRS("step_stairs", false),
	ELEVATOR("step_lift", false),
	UTURN_LEFT("step_uturn_left", false),
	UTURN_RIGHT("step_uturn_right", false)
}

/** One instruction of a walk. Levels can be fractional, such as 0.5 for a mezzanine. */
@Serializable
data class WalkStep(
	val direction: StepDirection,
	val distanceMetres: Double,
	val streetName: String,
	val fromLevel: Double,
	val toLevel: Double,
	val shape: List<GeoPoint>
) {
	val levelChange: Double
		get() = toLevel - fromLevel

	/** Snaps a position to this step's shape. */
	fun snap(position: GeoPoint): SnappedPosition = Path(shape).snap(position)

	/**
	 * The instruction, naming the street of [nextStep] when it differs from this one's.
	 * Arguments: distance, name of the next street, number of levels.
	 */
	fun instruction(nextStep: WalkStep?): LocalisedText {
		val nextStreet = nextStep?.streetName.orEmpty()
		val suffix = when {
			direction.canNameStreet && nextStreet.isNotBlank() && nextStreet != streetName -> "_onto"
			direction != StepDirection.STAIRS && direction != StepDirection.ELEVATOR -> ""
			levelChange > 0 -> "_up"
			levelChange < 0 -> "_down"
			else -> ""
		}
		return LocalisedText.of(
			direction.textKey + suffix,
			TextArgument.Distance(distanceMetres),
			TextArgument.Text(nextStreet),
			TextArgument.Number(abs(levelChange), 1)
		)
	}
}
