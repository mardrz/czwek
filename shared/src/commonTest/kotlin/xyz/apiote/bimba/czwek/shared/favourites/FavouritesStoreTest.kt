// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.favourites

import xyz.apiote.bimba.czwek.shared.departure
import xyz.apiote.bimba.czwek.shared.minutes
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

private class MemoryStorage(var text: String? = null, var works: Boolean = true) : TextStorage {
	var writes = 0

	override fun read() = text

	override fun write(text: String): Boolean {
		if (works) {
			this.text = text
			writes++
		}
		return works
	}
}

class FavouritesStoreTest {
	private fun favourite(name: String, vararg lines: String) =
		Favourite("id_$name", name, lines.toList(), emptyList(), true)

	private val a = favourite("A", "1||2", "3")
	private val b = favourite("B")
	private val c = favourite("C")
	private val storage = MemoryStorage()
	private val store = FavouritesStore(storage).apply { listOf(a, b, c).forEach { save(it) } }

	private fun reloaded() = FavouritesStore(storage).favourites

	@Test
	fun startsEmpty() {
		assertTrue(FavouritesStore(MemoryStorage()).favourites.isEmpty())
	}

	@Test
	fun keepsEverythingBetweenLaunches() {
		assertEquals(listOf(a, b, c), reloaded())
	}

	@Test
	fun updatesInPlace() {
		val changed = favourite("B", "5")
		assertTrue(store.save(changed))
		assertEquals(listOf(a, changed, c), reloaded())
		assertEquals(changed, store.favourite("id_B"))
	}

	@Test
	fun removesAndRestores() {
		assertTrue(store.remove("id_B"))
		assertEquals(listOf(a, c), reloaded())
		assertNull(store.favourite("id_B"))
		assertTrue(store.restore(b, 1))
		assertEquals(listOf(a, b, c), reloaded())
		assertTrue(store.restore(b, 99))
		assertEquals(listOf(a, c, b), reloaded())
	}

	@Test
	fun moves() {
		assertTrue(store.move(0, 2))
		assertEquals(listOf(b, c, a), reloaded())
		assertFalse(store.move(0, 3))
		assertEquals(listOf(b, c, a), reloaded())
	}

	@Test
	fun movingNowhereWritesNothing() {
		val writes = storage.writes
		assertTrue(store.move(1, 1))
		assertEquals(writes, storage.writes)
		assertEquals(listOf(a, b, c), store.favourites)
	}

	@Test
	fun aFailedWriteChangesNothing() {
		storage.works = false
		assertFalse(store.remove("id_A"))
		assertEquals(listOf(a, b, c), store.favourites)
	}

	@Test
	fun neverOverwritesDamagedData() {
		val damaged = MemoryStorage("{not json")
		val store = FavouritesStore(damaged)
		assertTrue(store.isDamaged)
		assertFalse(store.save(a))
		assertEquals("{not json", damaged.text)
		assertTrue(store.discardDamagedData())
		assertTrue(store.save(a))
		assertEquals(listOf(a), FavouritesStore(damaged).favourites)
	}

	@Test
	fun selectsTheNextDeparture() {
		val departures = listOf(
			departure("3", 20), departure("3", 5), departure("3", 8).copy(isCancelled = true),
			departure("7", 9), departure("3", 15)
		)
		assertEquals("3@15", a.nextDeparture(departures, minutes(6))?.id)
		assertEquals("7@9", b.nextDeparture(departures, minutes(6))?.id)
		assertNull(a.nextDeparture(departures, minutes(21)))
	}
}
