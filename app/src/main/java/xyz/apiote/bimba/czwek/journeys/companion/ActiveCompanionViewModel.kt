// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.journeys.companion

import androidx.lifecycle.ViewModel
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import xyz.apiote.bimba.czwek.data.traffic.Step
import xyz.apiote.bimba.czwek.repo.Leg

class ActiveCompanionViewModel : ViewModel() {
	var steps: List<Step>? = null
	var stepIndex: Int = 0
	var nextLeg: Leg? = null
	var currentShape: Polyline? = null
	var currentShapeContrast: Polyline? = null
	var currentPoint: Marker? = null
}