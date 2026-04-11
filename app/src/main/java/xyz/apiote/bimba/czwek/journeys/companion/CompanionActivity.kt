// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.journeys.companion

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Parcelable
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.preference.PreferenceManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.channels.ClosedReceiveChannelException
import kotlinx.coroutines.launch
import xyz.apiote.bimba.czwek.Bimba.Companion.SYSTEM_FONT_KEY
import xyz.apiote.bimba.czwek.R
import xyz.apiote.bimba.czwek.repo.Journey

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
		if (!PreferenceManager.getDefaultSharedPreferences(this).getBoolean(SYSTEM_FONT_KEY, false)) {
			setTheme(R.style.Theme_Bimba_CustomFont)
		}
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
					draw()
				}
			}
		}

		viewModel.started = true

		onBackPressedDispatcher.addCallback(object: OnBackPressedCallback(true) {
			override fun handleOnBackPressed() {
				finish()
			}
		})
	}

	override fun onResume() {
		super.onResume()
		receiveUpdates()
		viewModel.currentFragment = supportFragmentManager.fragments.lastOrNull() as CompanionFragment?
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
							val (cs, csi) = if (message.leg.steps.isNotEmpty()) {
								Pair(message.leg.steps[0], 0)
							} else {
								Pair(null, null)
							}
							viewModel.currentStep = cs
							viewModel.currentStepIndex = csi
							viewModel.nextStep = null
							viewModel.crowdsourcing = false
							draw()
						}

						is StepMessage -> {
							viewModel.leg = null
							viewModel.currentStep = message.step
							viewModel.nextLeg = message.nextLeg
							viewModel.nextStep = message.nextStep
							viewModel.currentStepIndex = message.index
							viewModel.intermediateOpen = false
							viewModel.crowdsourcing = false
							draw()
						}

						is ExitMessage -> {
							finish()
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

	private fun draw() {
		runOnUiThread {
			if (viewModel.currentStep != null) {
				if (viewModel.currentFragment is ActiveCompanionFragment) {
					(viewModel.currentFragment as ActiveCompanionFragment).draw()
				} else {
					viewModel.currentFragment = ActiveCompanionFragment.newInstance()
					supportFragmentManager.beginTransaction()
						.replace(R.id.container, viewModel.currentFragment as Fragment)
						.commitNow()
				}
			} else {
				if (viewModel.currentFragment is TransitCompanionFragment) {
					(viewModel.currentFragment as TransitCompanionFragment).draw()
				} else {
					viewModel.currentFragment = TransitCompanionFragment.newInstance()
					supportFragmentManager.beginTransaction()
						.replace(R.id.container, viewModel.currentFragment as Fragment)
						.commitNow()
				}
			}
		}
	}
}
