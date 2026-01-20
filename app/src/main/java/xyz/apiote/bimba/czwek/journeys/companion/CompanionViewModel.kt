// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.journeys.companion

import androidx.lifecycle.ViewModel
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import xyz.apiote.bimba.czwek.data.traffic.Step
import xyz.apiote.bimba.czwek.repo.Journey
import xyz.apiote.bimba.czwek.repo.Leg
import xyz.apiote.bimba.czwek.repo.Position

class CompanionViewModel : ViewModel() {
	var started = false
	var intermediateOpen = false

	lateinit var journey: Journey
	var leg: Leg? = null
	var currentStop: Int = 0
	var currentStep: Step? = null
	var nextLeg: Leg? = null
	var nextStep: Step? = null

	var currentShape: Polyline? = null
	var currentShapeContrast: Polyline? = null
	var nextShape: Polyline? = null
	var nextShapeContrast: Polyline? = null
	var currentPoint: Marker? = null
	var currentStepIndex: Int? = null

	var snapPosition: Position? = null

	var currentFragment: CompanionFragment? = null

}