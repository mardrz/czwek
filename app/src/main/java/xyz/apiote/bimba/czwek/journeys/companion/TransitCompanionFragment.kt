// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.journeys.companion

import android.graphics.Paint
import android.location.Location
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.google.android.material.button.MaterialButton
import com.google.android.material.button.MaterialButtonGroup
import com.google.android.material.card.MaterialCardView
import xyz.apiote.bimba.czwek.R
import xyz.apiote.bimba.czwek.formatTimeHM
import xyz.apiote.bimba.czwek.isTimeSame
import xyz.apiote.bimba.czwek.repo.Leg
import xyz.apiote.bimba.czwek.repo.StopTime
import java.time.Duration
import java.time.ZonedDateTime

class TransitCompanionFragment(val leg: Leg) : Fragment(), CompanionFragment {
	lateinit var rootView: View
	lateinit var linePlate: MaterialCardView
	lateinit var lineIcon: ImageView
	lateinit var line: TextView
	lateinit var headsign: TextView

	lateinit var thisStop: TextView
	lateinit var intermediateStopsLabel: TextView
	lateinit var intermediateStopsHeader: TextView
	lateinit var intermediateStopsButton: MaterialButton
	lateinit var alightLabel: TextView
	lateinit var scheduleTime: TextView
	lateinit var finalStop: TextView

	lateinit var nextButton: MaterialButton
	lateinit var previousButton: MaterialButton
	lateinit var skipButton: MaterialButton

	var currentStop: StopTime? = null
	var currentStopIndex: Int? = null

	companion object {
		fun newInstance(leg: Leg) =
			TransitCompanionFragment(leg)
	}

	private val viewModel: TransitCompanionViewModel by viewModels()

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)

		viewModel.leg = this.leg

		selectCurrentStop()
	}

	override fun onCreateView(
		inflater: LayoutInflater, container: ViewGroup?,
		savedInstanceState: Bundle?
	): View {
		rootView = inflater.inflate(R.layout.fragment_transit_companion, container, false)
		findViews()
		fillView()
		primeButtons()

		ViewCompat.setOnApplyWindowInsetsListener(rootView) { _, windowInsets ->
			val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
			rootView.findViewById<MaterialCardView>(R.id.line_plate)
				.updateLayoutParams<ViewGroup.MarginLayoutParams> {
					topMargin += insets.top
				}
			rootView.findViewById<MaterialButtonGroup>(R.id.nav_buttons)
				.updateLayoutParams<ViewGroup.MarginLayoutParams> {
					bottomMargin += insets.bottom
				}
			windowInsets
		}

		return rootView
	}

	private fun findViews() {
		linePlate = rootView.findViewById<MaterialCardView>(R.id.line_plate)
		lineIcon = rootView.findViewById<ImageView>(R.id.line_icon)
		line = rootView.findViewById<TextView>(R.id.line)
		headsign = rootView.findViewById<TextView>(R.id.departure_headsign)

		thisStop = rootView.findViewById<TextView>(R.id.this_stop)
		intermediateStopsLabel = rootView.findViewById<TextView>(R.id.intermediate_stops_number_label)
		intermediateStopsHeader = rootView.findViewById<TextView>(R.id.intermediate_stops_number)
		intermediateStopsButton = rootView.findViewById<MaterialButton>(R.id.stops_expand)
		alightLabel = rootView.findViewById<TextView>(R.id.final_stop_label)
		scheduleTime = rootView.findViewById<TextView>(R.id.schedule_time)
		finalStop = rootView.findViewById<TextView>(R.id.final_stop)

		nextButton = rootView.findViewById<MaterialButton>(R.id.next)
		previousButton = rootView.findViewById<MaterialButton>(R.id.previous)
		skipButton = rootView.findViewById<MaterialButton>(R.id.skip)
	}

	private fun fillView() {
		val lineColour = leg.start.vehicle.Line.colour.toInt()
		val textColour = leg.start.vehicle.Line.textColour(leg.start.vehicle.Line.colour).toInt()
		context?.let { context ->
			rootView.setBackgroundColor(lineColour)

			linePlate.setBackgroundColor(lineColour)
			lineIcon.setImageDrawable(leg.start.vehicle.Line.icon(context))
			line.apply {
				text = leg.start.vehicle.Line.name
				setTextColor(textColour)
			}
			headsign.apply {
				text = getString(R.string.line_headsign, leg.start.vehicle.Headsign)
				setTextColor(textColour)
			}

			thisStop.apply {
				text = currentStop!!.place.getName()
				setTextColor(textColour)
			}

			when (leg.intermediateStops.size + 2 - currentStopIndex!!) {
				in 1..2 -> {
					intermediateStopsLabel.visibility = View.GONE
					intermediateStopsHeader.visibility = View.GONE
					intermediateStopsButton.visibility = View.GONE
				}

				3 -> {
					intermediateStopsButton.visibility = View.GONE
					intermediateStopsHeader.text = leg.intermediateStops.last().place.getName()
				}

				in 4..Int.MAX_VALUE -> {
					intermediateStopsHeader.text = context.resources.getQuantityString(
						R.plurals.number_stops,
						leg.intermediateStops.size,
						leg.intermediateStops.size
					)
					// TODO button
				}
			}
			intermediateStopsLabel.setTextColor(textColour)
			intermediateStopsHeader.setTextColor(textColour)
			intermediateStopsButton.apply {
				// TODO strokeColor = ColorStateList
				// TODO iconTint = ColorStateList
			}

			alightLabel.apply {
				text =
					getString(R.string.alight_at_destination_at, leg.end.arrivalTime!!.formatTimeHM())
				setTextColor(textColour)
			}
			if (!(leg.end.scheduledArrival?.isTimeSame(leg.end.arrivalTime!!) ?: true)) {
				scheduleTime.apply {
					text = leg.end.scheduledArrival.formatTimeHM()
					setTextColor(textColour)
					alpha = .66f
					paintFlags = paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
				}
			}
			finalStop.apply {
				text = leg.destination.getName()
				setTextColor(textColour)
			}
		}
	}

	private fun primeButtons() {
		nextButton.apply {
			setOnClickListener {
				// TODO move to next stop
			}
			// TODO strokeColor = ColorStateList
			// TODO iconTint = ColorStateList
		}
		previousButton.apply {
			setOnClickListener {
				// TODO move to previous stop
			}
			// TODO strokeColor = ColorStateList
			// TODO iconTint = ColorStateList
		}
		skipButton.apply {
			setOnClickListener {
				(activity as CompanionActivity).moveToNextLeg()
			}
			// TODO strokeColor = ColorStateList
			// TODO iconTint = ColorStateList
		}
	}

	private fun selectCurrentStop() {
		val now = ZonedDateTime.now()
		val start = StopTime(leg.origin, leg.start)
		val end = StopTime(leg.destination, leg.end)

		var previousStopIndex: Int? = null
		val stops = listOf(start) + leg.intermediateStops + listOf(end)
		stops.forEachIndexed { i, stopTime ->
			if (now.isBefore(stopTime.event.arrivalTime ?: stopTime.event.departureTime)) {
				previousStopIndex = i - 1
				return@forEachIndexed
			}
		}

		val previousStop = if (previousStopIndex!! >= 0) {
			stops[previousStopIndex]
		} else {
			null
		}
		val nextStop = if (previousStopIndex + 1 <= stops.lastIndex) {
			stops[previousStopIndex]
		} else {
			null
		}

		if (previousStop == null) {
			currentStop = nextStop
			currentStopIndex = previousStopIndex + 1
			return
		}
		if (nextStop == null) {
			currentStop = previousStop
			currentStopIndex = previousStopIndex
			return
		}
		val stopsDelta =
			Duration.between(previousStop.event.departureTime, nextStop.event.arrivalTime)
		val timeFromPreviousStop = Duration.between(previousStop.event.departureTime, now)
		// TODO what should be the part driven — threshold to move to next step
		if (stopsDelta.dividedBy(timeFromPreviousStop) < 3) {
			currentStop = nextStop
			currentStopIndex = previousStopIndex + 1
		} else {
			currentStop = previousStop
			currentStopIndex = previousStopIndex
		}
	}

	override fun onLocationChanged(location: Location) {
		// TODO send to crowdsourcing if enabled
	}
}