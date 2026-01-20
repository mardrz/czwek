// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.journeys.companion

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Parcelable
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.channels.ClosedReceiveChannelException
import kotlinx.coroutines.launch
import xyz.apiote.bimba.czwek.R
import xyz.apiote.bimba.czwek.repo.Journey
import java.time.ZonedDateTime

// TODO on rotate phone, select correct leg: TEST
class CompanionActivity : AppCompatActivity() {
	val viewModel: CompanionViewModel by viewModels()
	private var legsJob: Job? = null
	private var positionsJob: Job? = null

	companion object {
		const val LEG_INDEX = "leg_index"
		const val STEP_INDEX = "step_index"
		const val JOURNEY = "journey"
		const val SOURCE = "source"
		const val SOURCE_SEARCH = "search"
		const val SOURCE_NOTIFICATION = "notification"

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


	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		setContentView(R.layout.activity_companion)
		enableEdgeToEdge()

		if (!viewModel.started) {
			viewModel.journey = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
				intent.extras!!.getParcelable(JOURNEY, Journey::class.java)!!
			} else {
				@Suppress("DEPRECATION")
				intent.extras!!.getParcelable(JOURNEY)!!
			}

			viewModel.leg = viewModel.journey.legs[intent.extras!!.getInt(LEG_INDEX)]
			if (viewModel.leg!!.isTransit()) {
				viewModel.currentStep = if (viewModel.leg!!.steps.isNotEmpty()) {
					viewModel.leg!!.steps.first()
				} else {
					null
				}
				viewModel.currentStop = intent.extras!!.getInt(STEP_INDEX)
			} else {
				viewModel.nextLeg = viewModel.journey.legs.getOrNull(intent.extras!!.getInt(LEG_INDEX) + 1)
				viewModel.currentStep = viewModel.leg!!.steps[intent.extras!!.getInt(STEP_INDEX)]
				viewModel.currentStepIndex = intent.extras!!.getInt(STEP_INDEX)
				viewModel.nextStep = viewModel.leg!!.steps.getOrNull(intent.extras!!.getInt(STEP_INDEX) + 1)
			}
			val source = intent.extras!!.getString(SOURCE)

			when (source) {
				SOURCE_SEARCH -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
					startForegroundService(JourneyService.getIntent(this, viewModel.journey))
				} else {
					startService(JourneyService.getIntent(this, viewModel.journey))
				}

				SOURCE_NOTIFICATION -> {
					supportFragmentManager.beginTransaction()
						.replace(R.id.container, makeFragment())
						.commitNow()
				}
			}
		}

		viewModel.started = true
	}

	override fun onResume() {
		super.onResume()
		receiveUpdates()
	}

	override fun onPause() {
		super.onPause()

		legsJob?.cancel()
		positionsJob?.cancel()
	}

	private fun receiveUpdates() {
		legsJob = MainScope().launch {
			while (true) {
				try {
					when (val message = JourneyService.updates.receive()) {
						is LegMessage -> {
							viewModel.leg = message.leg
							viewModel.currentStop = message.currentStop
							viewModel.nextLeg = message.nextLeg
							val (cs, csi) = if (ZonedDateTime.now().isBefore(message.leg.start.departureTime)) {
								Pair(message.leg.steps.getOrNull(0), 0)
							} else {
								Pair(null, null)
							}
							viewModel.currentStep = cs
							viewModel.currentStepIndex = csi
							viewModel.nextStep = null
							runOnUiThread {
								supportFragmentManager.beginTransaction()
									.replace(R.id.container, makeFragment())
									.commitNow()
							}
						}

						is StepMessage -> {
							val previousCurrentLeg = viewModel.leg
							viewModel.leg = null
							viewModel.currentStep = message.step
							viewModel.nextLeg = message.nextLeg
							viewModel.nextStep = message.nextStep
							viewModel.currentStepIndex = message.index
							viewModel.intermediateOpen = false
							runOnUiThread {
								if (previousCurrentLeg == null) {
									viewModel.currentFragment?.draw()
								} else {
									supportFragmentManager.beginTransaction()
										.replace(R.id.container, makeFragment())
										.commitNow()
								}
							}
						}

						is ExitMessage -> {
							// TODO exit
						}
					}
				} catch (_: ClosedReceiveChannelException) {
					break
				}
			}
		}

		positionsJob = MainScope().launch {
			while (true) {
				try {
					val message = JourneyService.snapPositions.receive()
					viewModel.snapPosition = message.position
					runOnUiThread {
						viewModel.currentFragment?.draw()
					}
				} catch (_: ClosedReceiveChannelException) {
					break
				}
			}
		}
	}

	private fun makeFragment(): Fragment {
		if (viewModel.currentStep != null) {
			viewModel.currentFragment = ActiveCompanionFragment.newInstance()
		}

		if (viewModel.leg != null) {
			if (viewModel.leg!!.steps.isEmpty()) {
				viewModel.currentFragment = TransitCompanionFragment.newInstance()
			} else {
				viewModel.currentFragment = ActiveCompanionFragment.newInstance()
			}
		}
		if (viewModel.currentFragment != null) {
			return viewModel.currentFragment as Fragment
		}

		throw IllegalStateException("current leg or step must not be null")
	}
}