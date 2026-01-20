// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.journeys.companion

import androidx.lifecycle.ViewModel
import xyz.apiote.bimba.czwek.data.traffic.Step
import xyz.apiote.bimba.czwek.repo.Leg

class ActiveCompanionViewModel : ViewModel() {
	lateinit var steps: List<Step>
	var stepIndex: Int = 0
	var nextLeg: Leg? = null
}