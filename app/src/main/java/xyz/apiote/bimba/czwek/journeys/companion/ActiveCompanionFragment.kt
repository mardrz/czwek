// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.journeys.companion

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import xyz.apiote.bimba.czwek.R
import xyz.apiote.bimba.czwek.data.traffic.Step
import kotlin.math.max
import kotlin.math.min


// TODO check if steps include boarding the vehicle at platform
class ActiveCompanionFragment(val steps: List<Step>, val stepIndex: Int) : Fragment() {
	lateinit var rootView: View

	companion object {
		fun newInstance(steps: List<Step>, stepIndex: Int) = ActiveCompanionFragment(steps, stepIndex)
	}

	private val viewModel: ActiveCompanionViewModel by viewModels()

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)

		viewModel.steps = this.steps
		viewModel.stepIndex = this.stepIndex
	}

	override fun onCreateView(
		inflater: LayoutInflater, container: ViewGroup?,
		savedInstanceState: Bundle?
	): View {
		rootView = inflater.inflate(R.layout.fragment_active_companion, container, false)
		fillView()
		primeButtons()
		return rootView
	}

	private fun primeButtons() {
		rootView.findViewById<Button>(R.id.next).setOnClickListener {
			if (viewModel.stepIndex + 1 == viewModel.steps.size) {
				(activity as CompanionActivity).moveToNextLeg()
			} else {
				viewModel.stepIndex = min(viewModel.stepIndex + 1, viewModel.steps.size)
				fillView()
			}
		}

		rootView.findViewById<Button>(R.id.previous).setOnClickListener {
			viewModel.stepIndex = max(viewModel.stepIndex - 1, 0)
			fillView()
		}
	}

	private fun fillView() {
		val currentStep = viewModel.steps[viewModel.stepIndex]
		rootView.findViewById<TextView>(R.id.street_name).text = currentStep.streetName
		val (icon, text) = when (currentStep.direction) {
			Step.Direction.DEPART -> Pair(R.drawable.ac, R.string.step_depart)
			Step.Direction.HARD_LEFT -> Pair(R.drawable.ac, R.string.step_hard_left)
			Step.Direction.LEFT -> Pair(R.drawable.ac, R.string.step_left)
			Step.Direction.SLIGHTLY_LEFT -> Pair(R.drawable.ac, R.string.step_slightly_left)
			Step.Direction.CONTINUE -> Pair(R.drawable.ac, R.string.step_continue)
			Step.Direction.SLIGHTLY_RIGHT -> Pair(R.drawable.ac, R.string.step_slightly_right)
			Step.Direction.RIGHT -> Pair(R.drawable.ac, R.string.step_right)
			Step.Direction.HARD_RIGHT -> Pair(R.drawable.ac, R.string.step_hard_right)
			Step.Direction.CIRCLE_CLOCKWISE -> Pair(R.drawable.ac, R.string.step_circle_clockwise)
			Step.Direction.CIRCLE_COUNTERCLOCKWISE -> Pair(
				R.drawable.ac,
				R.string.step_circle_counterclockwise
			)

			Step.Direction.STAIRS -> Pair(R.drawable.ac, R.string.step_stairs) // TODO down, up
			Step.Direction.ELEVATOR -> Pair(R.drawable.ac, R.string.step_lift) // TODO down, up
			Step.Direction.UTURN_LEFT -> Pair(R.drawable.ac, R.string.step_uturn_left)
			Step.Direction.UTURN_RIGHT -> Pair(R.drawable.ac, R.string.step_uturn_right)
		}
		rootView.findViewById<ImageView>(R.id.icon).setImageResource(icon)
		rootView.findViewById<TextView>(R.id.content).text =
			getString(text, currentStep.distance, currentStep.fromLevel, currentStep.toLevel)
	}

}