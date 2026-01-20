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
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.channels.ClosedReceiveChannelException
import kotlinx.coroutines.launch
import xyz.apiote.bimba.czwek.R
import xyz.apiote.bimba.czwek.repo.Journey

// TODO on rotate phone, select correct leg: TEST
// TODO clear viewModel in onBack ?
class CompanionActivity : AppCompatActivity() {
	val viewModel: CompanionViewModel by viewModels()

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
			viewModel.currentStop = intent.extras!!.getInt(STEP_INDEX)
			val source = intent.extras!!.getString(SOURCE)

			when (source) {
				SOURCE_SEARCH -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
					startForegroundService(JourneyService.getIntent(this, viewModel.journey))
				} else {
					startService(JourneyService.getIntent(this, viewModel.journey))
				}

				SOURCE_NOTIFICATION -> {
					// TODO blank screen
					supportFragmentManager.beginTransaction()
						.replace(R.id.container, makeFragment())
						.commitNow()
				}
			}
		}

		viewModel.started = true

		MainScope().launch {
			while (true) {
				try {
					when (val message = JourneyService.updates.receive()) {
						is LegMessage -> {
							if (viewModel.leg != null && message.leg.start.id == viewModel.leg!!.start.id) {
								viewModel.currentStop = message.currentStop
								viewModel.currentFragment?.draw()
							} else {
								viewModel.leg = message.leg
								viewModel.currentStop = message.currentStop
								viewModel.nextLeg = message.nextLeg
								viewModel.currentStep = null
								viewModel.nextStep = null
								viewModel.currentStepIndex = null
								runOnUiThread {
									supportFragmentManager.beginTransaction()
										.replace(R.id.container, makeFragment())
										.commitNow()
								}
							}
						}

						is StepMessage -> {
							val previousCurrentLeg = viewModel.leg
							viewModel.leg = null
							viewModel.currentStep = message.step
							viewModel.nextLeg = message.nextLeg
							viewModel.nextStep = message.nextStep
							viewModel.currentStepIndex = message.index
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

		MainScope().launch {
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
			return viewModel.currentFragment as Fragment
		}

		if (viewModel.leg != null) {
			viewModel.currentFragment = TransitCompanionFragment.newInstance()
			return viewModel.currentFragment as Fragment
		}

		TODO("current leg or step must not be null")
	}
}