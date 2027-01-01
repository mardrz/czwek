// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared.journey

import xyz.apiote.bimba.czwek.shared.step
import xyz.apiote.bimba.czwek.shared.text.TextArgument
import kotlin.test.Test
import kotlin.test.assertEquals

class WalkStepTest {
	@Test
	fun namesTheNextStreetWhenItChanges() {
		val step = step(0.0, 1.0, StepDirection.LEFT, "Długa")
		val text = step.instruction(step(1.0, 2.0, street = "Krótka"))
		assertEquals("step_left_onto", text.key)
		assertEquals(TextArgument.Distance(111.0), text.arguments[0])
		assertEquals(TextArgument.Text("Krótka"), text.arguments[1])
	}

	@Test
	fun doesNotRepeatTheSameOrAMissingStreet() {
		val step = step(0.0, 1.0, StepDirection.LEFT, "Długa")
		assertEquals("step_left", step.instruction(step(1.0, 2.0, street = "Długa")).key)
		assertEquals("step_left", step.instruction(step(1.0, 2.0)).key)
		assertEquals("step_left", step.instruction(null).key)
	}

	@Test
	fun tellsTheWayBetweenLevels() {
		val stairs = step(0.0, 0.1, StepDirection.STAIRS)
		assertEquals("step_stairs_up", stairs.copy(toLevel = 2.0).instruction(null).key)
		assertEquals("step_stairs", stairs.instruction(step(0.1, 1.0, street = "Długa")).key)
		val lift = step(0.0, 0.0, StepDirection.ELEVATOR).copy(fromLevel = 1.0, toLevel = -0.5).instruction(null)
		assertEquals("step_lift_down", lift.key)
		assertEquals(TextArgument.Number(1.5, 1), lift.arguments[2])
	}
}
