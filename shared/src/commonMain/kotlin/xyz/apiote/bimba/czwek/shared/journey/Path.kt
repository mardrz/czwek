// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.journey

import xyz.apiote.bimba.czwek.shared.model.GeoPoint
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min

/**
 * Where a position falls on a path. [position] is null when it is too far away.
 * [isAtEnd] means that the path has been walked or ridden to its last point.
 */
data class SnappedPosition(val position: GeoPoint?, val isAtEnd: Boolean)

/** Geometry of a walking step or a leg: an ordered list of points. */
internal class Path(private val points: List<GeoPoint>) {
	/** The place on the path nearest to some position. */
	class Projection(val point: GeoPoint, val distanceMetres: Double, val alongMetres: Double)

	/** Distance from the start to every point. */
	private val along: List<Double> = points.zipWithNext { a, b -> a.distanceTo(b) }
		.runningFold(0.0) { sum, length -> sum + length }

	val lengthMetres: Double get() = along.last()

	/** The nearest place not earlier than [fromMetres], or null when the path has no points. */
	fun project(position: GeoPoint, fromMetres: Double = 0.0): Projection? {
		if (points.isEmpty()) return null
		if (points.size == 1) return Projection(points[0], points[0].distanceTo(position), 0.0)
		return points.indices.drop(1).filter { along[it] >= fromMetres }.map { i ->
			val fraction = fractionBetween(points[i - 1], points[i], position)
			val length = along[i] - along[i - 1]
			val distance = (along[i - 1] + fraction * length).coerceAtLeast(fromMetres)
			val point = pointAt(distance)
			Projection(point, point.distanceTo(position), distance)
		}.minByOrNull { it.distanceMetres }
	}

	/** The point [metres] from the start, clamped to the ends. The path must not be empty. */
	fun pointAt(metres: Double): GeoPoint {
		val next = along.indexOfFirst { it >= metres }
		if (next == -1) return points.last()
		if (next == 0) return points.first()
		val a = points[next - 1]
		val b = points[next]
		val fraction = (metres - along[next - 1]) / (along[next] - along[next - 1])
		return GeoPoint(
			a.latitude + (b.latitude - a.latitude) * fraction,
			a.longitude + (b.longitude - a.longitude) * fraction
		)
	}

	/** The part of the path between two distances from the start. */
	fun section(fromMetres: Double, toMetres: Double): List<GeoPoint> =
		(listOf(pointAt(fromMetres)) +
				points.filterIndexed { i, _ -> along[i] > fromMetres && along[i] < toMetres } +
				pointAt(toMetres)).distinctConsecutive()

	/**
	 * Snaps [position] if it is within [SNAP_LIMIT_METRES]. The end counts as reached only near the
	 * last point, and for short paths only in their second half. Otherwise several short steps
	 * ahead would be skipped at once.
	 */
	fun snap(position: GeoPoint): SnappedPosition {
		val projection = project(position)?.takeIf { it.distanceMetres <= SNAP_LIMIT_METRES }
			?: return SnappedPosition(null, false)
		val remaining = lengthMetres - projection.alongMetres
		return SnappedPosition(projection.point, remaining <= min(END_LIMIT_METRES, lengthMetres / 2))
	}

	/** How far between [a] and [b], from 0 to 1, [position] is. Flat geometry is enough here. */
	private fun fractionBetween(a: GeoPoint, b: GeoPoint, position: GeoPoint): Double {
		val scale = cos(a.latitude * PI / 180)
		val x = (b.longitude - a.longitude) * scale
		val y = b.latitude - a.latitude
		val squared = x * x + y * y
		if (squared == 0.0) return 0.0
		val dot = (position.longitude - a.longitude) * scale * x + (position.latitude - a.latitude) * y
		return (dot / squared).coerceIn(0.0, 1.0)
	}

	companion object {
		const val SNAP_LIMIT_METRES = 50.0
		const val END_LIMIT_METRES = 15.0
	}
}

private fun <T> List<T>.distinctConsecutive(): List<T> =
	filterIndexed { i, item -> i == 0 || item != this[i - 1] }
