// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.journeys.companion

import androidx.lifecycle.ViewModel
import xyz.apiote.bimba.czwek.repo.Leg

class CompanionViewModel : ViewModel() {
	lateinit var legs: List<Leg>
	var currentLeg: Int = 0

	var currentFragment: CompanionFragment? = null

	var legStartAnnounced: Boolean = false
}