package xyz.apiote.bimba.czwek.journeys.companion

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import xyz.apiote.bimba.czwek.R
import kotlin.math.min

class CompanionActivity : AppCompatActivity() {
	private val viewModel: CompanionViewModel by viewModels()

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		setContentView(R.layout.activity_companion)
		if (savedInstanceState == null) {
			supportFragmentManager.beginTransaction()
				.replace(R.id.container, ActiveCompanionFragment.newInstance())
				.commitNow()
		}
	}

	fun moveToNextLeg() {
		viewModel.currentLeg = min(viewModel.currentLeg + 1, viewModel.legs.size)
		supportFragmentManager.beginTransaction()
			.replace(R.id.container, makeFragment())
			.commitNow()
	}

	private fun makeFragment(): Fragment {
		// TODO pass steps to fragment
		return if (viewModel.legs[viewModel.currentLeg].start.vehicle.Line.kind.isActive()) {
			ActiveCompanionFragment.newInstance()
		} else {
			TransitCompanionFragment.newInstance()
		}
	}

}