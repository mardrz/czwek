// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.journeys.companion

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Parcelable
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.location.LocationListenerCompat
import androidx.fragment.app.Fragment
import xyz.apiote.bimba.czwek.R
import xyz.apiote.bimba.czwek.repo.Journey
import kotlin.math.min

class CompanionActivity : AppCompatActivity(), LocationListenerCompat {
	companion object {
		const val LEG_INDEX = "leg_index"
		const val STEP_INDEX = "step_index"
		const val JOURNEY = "journey"

		fun getIntent(context: Context, journey: Journey): Intent {
			return Intent(context, CompanionActivity::class.java).apply {
				putExtra(JOURNEY, journey as Parcelable)
			}
		}

		fun getIntent(context: Context, journey: Journey, legIndex: Int): Intent {
			return getIntent(context, journey).apply {
				putExtra(LEG_INDEX, legIndex)
			}
		}

		fun getIntent(context: Context, journey: Journey, legIndex: Int, stepIndex: Int): Intent {
			return getIntent(context, journey, legIndex).apply {
				putExtra(STEP_INDEX, stepIndex)
			}
		}
	}

	private val viewModel: CompanionViewModel by viewModels()

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		setContentView(R.layout.activity_companion)
		enableEdgeToEdge()

		viewModel.legs = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
			intent.extras!!.getParcelable(JOURNEY, Journey::class.java)!!.legs
		} else {
			@Suppress("DEPRECATION")
			intent.extras!!.getParcelable<Journey>(JOURNEY)!!.legs
		}

		viewModel.currentLeg = intent.extras!!.getInt(LEG_INDEX)
		val stepIndex = intent.extras!!.getInt(STEP_INDEX)

		supportFragmentManager.beginTransaction()
			.replace(R.id.container, makeFragment(stepIndex))
			.commitNow()


		val locationManager = getSystemService(LOCATION_SERVICE) as LocationManager
		@SuppressLint("MissingPermission")  // NOTE checked before starting activity
		locationManager.requestLocationUpdates(
			LocationManager.GPS_PROVIDER, 1000 * 10, 100f, this
		)
	}

	fun moveToNextLeg() {
		// TODO end of journey
		viewModel.currentLeg = min(viewModel.currentLeg + 1, viewModel.legs.size)
		supportFragmentManager.beginTransaction()
			.replace(R.id.container, makeFragment(0))
			.commitNow()
	}

	private fun makeFragment(stepIndex: Int): Fragment {
		viewModel.legs[viewModel.currentLeg].let { currentLeg ->
			viewModel.currentFragment = if (currentLeg.start.vehicle.Line.kind.isActive()) {
				ActiveCompanionFragment.newInstance(
					currentLeg.steps,
					stepIndex,
					viewModel.legs[viewModel.currentLeg + 1]
				)
			} else {
				TransitCompanionFragment.newInstance(
					viewModel.legs[viewModel.currentLeg]
				)
			}
			return viewModel.currentFragment as Fragment
		}
	}

	override fun onLocationChanged(location: Location) {
		viewModel.currentFragment?.onLocationChanged(location)
	}
}