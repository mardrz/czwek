package xyz.apiote.bimba.czwek.journeys.companion

import androidx.lifecycle.ViewModel
import xyz.apiote.bimba.czwek.repo.Leg

class CompanionViewModel : ViewModel() {
	lateinit var legs: List<Leg>
	var currentLeg: Int = 0
}