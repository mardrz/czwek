// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.favourites

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import xyz.apiote.bimba.czwek.shared.model.Departure
import xyz.apiote.bimba.czwek.shared.search.DepartureFilter

/** A saved stop. Empty [lineNames] or [platforms] mean all of them. */
@Serializable
data class Favourite(
	val stopId: String,
	val stopName: String,
	val lineNames: List<String>,
	val platforms: List<String>,
	val isExactStop: Boolean
) {
	val filter: DepartureFilter
		get() = DepartureFilter(lineNames, platforms)

	/** The departure for this favourite's card: the first that matches, runs and can be boarded. */
	fun nextDeparture(departures: List<Departure>, nowMilliseconds: Long): Departure? =
		filter.apply(departures)
			.filter { !it.isCancelled && !it.isTerminusArrival && it.time.epochMilliseconds >= nowMilliseconds }
			.minByOrNull { it.time.epochMilliseconds }
}

/** Keeps one text between launches, for example in a file. Implementations must not throw. */
interface TextStorage {
	/** The saved text, or null when nothing was saved yet. */
	fun read(): String?

	/** Replaces the saved text at once, never partially, and returns whether that worked. */
	fun write(text: String): Boolean
}

/**
 * The ordered list of favourites. Every change is saved at once; when that fails, the change is
 * undone and the function returns false. Use it from one thread only.
 */
class FavouritesStore(private val storage: TextStorage) {
	@Serializable
	private data class Contents(val version: Int, val favourites: List<Favourite>)

	private val json = Json { ignoreUnknownKeys = true }

	/** Favourites in the user's order. */
	var favourites: List<Favourite> = emptyList()
		private set

	/**
	 * Whether the saved data could not be read. All changes are refused then, so that it does not get
	 * overwritten, until [discardDamagedData].
	 */
	var isDamaged: Boolean = false
		private set

	init {
		storage.read()?.let { text ->
			try {
				favourites = json.decodeFromString<Contents>(text).favourites
			} catch (_: IllegalArgumentException) {
				isDamaged = true
			}
		}
	}

	fun favourite(stopId: String): Favourite? = favourites.firstOrNull { it.stopId == stopId }

	/** Adds [favourite] at the end, or updates the one for the same stop in its place. */
	fun save(favourite: Favourite): Boolean {
		val index = favourites.indexOfFirst { it.stopId == favourite.stopId }
		return replace(
			if (index == -1) favourites + favourite
			else favourites.toMutableList().apply { set(index, favourite) }
		)
	}

	fun remove(stopId: String): Boolean = replace(favourites.filter { it.stopId != stopId })

	/** Puts a removed favourite back at its old [index]. */
	fun restore(favourite: Favourite, index: Int): Boolean {
		val others = favourites.filter { it.stopId != favourite.stopId }
		return replace(others.toMutableList().apply { add(index.coerceIn(0, size), favourite) })
	}

	/** Moves the favourite at [fromIndex] so that it ends up at [toIndex]. */
	fun move(fromIndex: Int, toIndex: Int): Boolean {
		if (fromIndex !in favourites.indices || toIndex !in favourites.indices) return false
		return replace(favourites.toMutableList().apply { add(toIndex, removeAt(fromIndex)) })
	}

	/** Gives up on unreadable data and starts with an empty list. */
	fun discardDamagedData(): Boolean {
		if (!isDamaged) return true
		isDamaged = !write(emptyList())
		return !isDamaged
	}

	private fun replace(new: List<Favourite>): Boolean {
		if (isDamaged) return false
		if (new == favourites) return true
		if (!write(new)) return false
		favourites = new
		return true
	}

	private fun write(favourites: List<Favourite>): Boolean =
		storage.write(json.encodeToString(Contents(1, favourites)))
}
