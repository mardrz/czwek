// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.journeys.companion

import android.content.res.ColorStateList
import android.graphics.Paint
import android.location.Location
import android.os.Bundle
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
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
import java.time.ZonedDateTime
import kotlin.math.max
import kotlin.math.min

class TransitCompanionFragment() : Fragment(), CompanionFragment {
	private val viewModel: TransitCompanionViewModel by viewModels()

	lateinit var inflater: LayoutInflater

	val companionActivity = activity as CompanionActivity

	lateinit var rootView: View
	lateinit var linePlate: MaterialCardView
	lateinit var lineIcon: ImageView
	lateinit var line: TextView
	lateinit var headsign: TextView

	lateinit var thisStopLabel: TextView
	lateinit var thisStop: TextView
	lateinit var intermediateStopsLabel: TextView
	lateinit var intermediateStopsHeader: TextView
	lateinit var intermediateStopsButton: MaterialButton
	lateinit var intermediateStops: LinearLayout
	lateinit var alightLabel: TextView
	lateinit var scheduleTime: TextView
	lateinit var finalStop: TextView

	lateinit var nextButton: MaterialButton
	lateinit var previousButton: MaterialButton
	lateinit var skipButton: MaterialButton

	constructor(leg: Leg) : this() {
		viewModel.leg = leg

		selectCurrentStop()
	}

	companion object {
		fun newInstance(leg: Leg) =
			TransitCompanionFragment(leg)
	}

	override fun onCreateView(
		inflater: LayoutInflater, container: ViewGroup?,
		savedInstanceState: Bundle?
	): View {
		rootView = inflater.inflate(R.layout.fragment_transit_companion, container, false)
		this.inflater = inflater
		findViews()
		fillView()
		primeNavButtons()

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

	private fun moveStop(delta: Int) {
		viewModel.currentStopIndex =
			min(max(viewModel.currentStopIndex!! + delta, 0), viewModel.leg.intermediateStops.size + 2)
		viewModel.currentStop = when (viewModel.currentStopIndex) {
			0 -> StopTime(viewModel.leg.origin, viewModel.leg.start)
			viewModel.leg.intermediateStops.lastIndex + 2 -> StopTime(
				viewModel.leg.destination,
				viewModel.leg.end
			)

			else -> viewModel.leg.intermediateStops[viewModel.currentStopIndex!! - 1]
		}
		viewModel.currentStop

		previousButton.isEnabled = viewModel.currentStopIndex != 0
		nextButton.isEnabled =
			!(viewModel.currentStopIndex == viewModel.leg.intermediateStops.lastIndex + 2 /* TODO && viewModel.nextLeg == null*/)

		// TODO https://developer.android.com/about/versions/14/features/grammatical-inflection
		// TODO if announce every stop or (stop is penultimate and announce penultimate stop)
		val texts = mutableListOf(
			getString(
				R.string.approaching_stop,
				viewModel.currentStop.place.getName()
			)
		)
		val importance = when (viewModel.currentStopIndex) {
			viewModel.leg.intermediateStops.lastIndex + 1 -> {
				texts.add(
					getString(R.string.this_will_be_penultimate_stop)
				)
				1
			}

			viewModel.leg.intermediateStops.lastIndex + 2 -> {
				texts.add(
					getString(R.string.alight_at_this_stop)
				)
				2
			}

			else -> 0
		}
		companionActivity.announce(texts, importance)
	}

	private fun findViews() {
		linePlate = rootView.findViewById<MaterialCardView>(R.id.line_plate)
		lineIcon = rootView.findViewById<ImageView>(R.id.line_icon)
		line = rootView.findViewById<TextView>(R.id.line)
		headsign = rootView.findViewById<TextView>(R.id.departure_headsign)

		thisStopLabel = rootView.findViewById<TextView>(R.id.this_stop_label)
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
		val lineColour = viewModel.leg.start.vehicle.Line.colour.toInt()
		val textColour =
			viewModel.leg.start.vehicle.Line.textColour(viewModel.leg.start.vehicle.Line.colour)
		context?.let { context ->
			rootView.setBackgroundColor(lineColour)

			linePlate.setCardBackgroundColor(lineColour)
			lineIcon.setImageDrawable(viewModel.leg.start.vehicle.Line.icon(context))
			line.apply {
				text = viewModel.leg.start.vehicle.Line.name
				setTextColor(textColour)
			}
			headsign.apply {
				text = getString(R.string.line_headsign, leg.start.vehicle.Headsign)
				setTextColor(textColour)
			}

			thisStopLabel.apply {
				setTextColor(textColour)
			}

			thisStop.apply {
				text = viewModel.currentStop.place.getName()
				setTextColor(textColour)
			}

			when (viewModel.leg.intermediateStops.size + 2 - viewModel.currentStopIndex!!) {
				in 1..2 -> {
					intermediateStopsLabel.visibility = View.GONE
					intermediateStopsHeader.visibility = View.GONE
					intermediateStopsButton.visibility = View.GONE
				}

				3 -> {
					intermediateStopsLabel.visibility = View.VISIBLE
					intermediateStopsHeader.visibility = View.VISIBLE
					intermediateStopsButton.visibility = View.GONE
					intermediateStopsHeader.text = viewModel.leg.intermediateStops.last().place.getName()
				}

				in 4..Int.MAX_VALUE -> {
					intermediateStopsLabel.visibility = View.VISIBLE
					intermediateStopsHeader.visibility = View.VISIBLE
					intermediateStopsButton.visibility = View.VISIBLE
					intermediateStopsHeader.text = context.resources.getQuantityString(
						R.plurals.number_stops,
						viewModel.leg.intermediateStops.size,
						viewModel.leg.intermediateStops.size
					)
					viewModel.leg.intermediateStops.takeLast(viewModel.leg.intermediateStops.size - viewModel.currentStopIndex!!)
						.forEach { stopTime ->
							val intermediateRow = inflater.inflate(R.layout.intermediate_row, null, false)

							val arrival = intermediateRow.findViewById<TextView>(R.id.arrival_time)
							stopTime.event.arrivalTime?.let {
								arrival.text = it.formatTimeHM()
								arrival.visibility = View.VISIBLE
							} ?: {
								arrival.visibility = View.GONE
							}
							val departure = intermediateRow.findViewById<TextView>(R.id.departure_time)
							if (stopTime.event.departureTime == null || stopTime.event.departureTime == stopTime.event.arrivalTime) {
								departure.visibility = View.GONE
							} else {
								departure.visibility = View.VISIBLE
								departure.text =
									stopTime.event.departureTime.formatTimeHM()
							}
							val stopName = intermediateRow.findViewById<TextView>(R.id.stop)
							stopName.text = stopTime.place.getName()

							val icon = intermediateRow.findViewById<ImageView>(R.id.stop_icon)
							icon.visibility = View.GONE

							intermediateStops.addView(intermediateRow)
							intermediateStops.visibility = View.GONE
						}
					val f = {
						val isVisible = intermediateStops.visibility
						intermediateStops.visibility =
							if (isVisible == View.GONE) View.VISIBLE else View.GONE
						intermediateStopsButton.rotation += 180
					}
					intermediateStopsHeader.setOnClickListener { f() }
					intermediateStopsButton.setOnClickListener { f() }
				}
			}
			intermediateStopsLabel.setTextColor(textColour)
			intermediateStopsHeader.setTextColor(textColour)
			intermediateStopsButton.apply {
				strokeColor = ColorStateList.valueOf(textColour)
				iconTint = ColorStateList.valueOf(textColour)
			}

			alightLabel.apply {
				text =
					getString(
						R.string.alight_at_destination_at,
						viewModel.leg.end.arrivalTime!!.formatTimeHM()
					)
				setTextColor(textColour)
			}
			if (!(viewModel.leg.end.scheduledArrival?.isTimeSame(viewModel.leg.end.arrivalTime!!)
					?: true)
			) {
				scheduleTime.apply {
					text = viewModel.leg.end.scheduledArrival!!.formatTimeHM()
					setTextColor(textColour)
					alpha = .66f
					paintFlags = paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
				}
			} else {
				scheduleTime.visibility = View.GONE
			}
			finalStop.apply {
				text = viewModel.leg.destination.getName()
				setTextColor(textColour)
			}
		}
	}

	private fun primeNavButtons() {
		val textColour =
			viewModel.leg.start.vehicle.Line.textColour(viewModel.leg.start.vehicle.Line.colour)
		nextButton.apply {
			setOnClickListener {
				moveStop(+1)
				fillView()
				// TODO pause checking current stop?
			}
			strokeColor = ColorStateList.valueOf(textColour)
			iconTint = ColorStateList.valueOf(textColour)
		}
		previousButton.apply {
			setOnClickListener {
				moveStop(-1)
				fillView()
				// TODO pause checking current stop?
			}
			strokeColor = ColorStateList.valueOf(textColour)
			iconTint = ColorStateList.valueOf(textColour)
		}
		skipButton.apply {
			setOnClickListener {
				companionActivity.moveToNextLeg()
			}
			strokeColor = ColorStateList.valueOf(textColour)
			iconTint = ColorStateList.valueOf(textColour)
		}
	}

	private fun selectCurrentStop() {
		val now = ZonedDateTime.now()
		val start = StopTime(viewModel.leg.origin, viewModel.leg.start)
		val end = StopTime(viewModel.leg.destination, viewModel.leg.end)

		var previousStopIndex: Int? = null
		val stops = listOf(start) + viewModel.leg.intermediateStops + listOf(end)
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
			viewModel.currentStop = nextStop!!
			viewModel.currentStopIndex = previousStopIndex + 1
			return
		}
		if (nextStop == null) {
			viewModel.currentStop = previousStop
			viewModel.currentStopIndex = previousStopIndex
			return
		}
		val stopsDelta =
			Duration.between(previousStop.event.departureTime, nextStop.event.arrivalTime)
		val timeFromPreviousStop = Duration.between(previousStop.event.departureTime, now)
		// TODO what should be the part driven — threshold to move to next step
		if (stopsDelta.dividedBy(timeFromPreviousStop) < 3) {
			viewModel.currentStop = nextStop
			viewModel.currentStopIndex = previousStopIndex + 1
		} else {
			viewModel.currentStop = previousStop
			viewModel.currentStopIndex = previousStopIndex
		}
	}

	override fun onLocationChanged(location: Location) {
		// TODO send to crowdsourcing if enabled && if time is probably within trip && (if sensible shape -> GPS on shape)
	}
}