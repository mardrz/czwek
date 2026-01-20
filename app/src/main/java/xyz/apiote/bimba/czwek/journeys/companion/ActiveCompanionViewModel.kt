package xyz.apiote.bimba.czwek.journeys.companion

import androidx.lifecycle.ViewModel
import xyz.apiote.bimba.czwek.api.transitous.model.StepInstruction
import xyz.apiote.bimba.czwek.repo.Leg

class ActiveCompanionViewModel : ViewModel() {
	lateinit var steps: List<StepInstruction>
	var currentStep: Int = 0
}