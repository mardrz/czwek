// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.journeys.companion

import androidx.lifecycle.ViewModel
import xyz.apiote.bimba.czwek.repo.Leg
import xyz.apiote.bimba.czwek.repo.StopTime

class TransitCompanionViewModel : ViewModel() {
	lateinit var leg: Leg

	lateinit var currentStop: StopTime
	var currentStopIndex: Int? = null

	var hasNextLeg = false
}