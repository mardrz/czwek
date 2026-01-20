// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.journeys.companion

import android.annotation.SuppressLint
import android.content.res.ColorStateList
import android.graphics.Paint
import android.location.Location
import android.os.Bundle
import android.os.CountDownTimer
import android.text.SpannableString
import android.text.SpannedString
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updateLayoutParams
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.button.MaterialButton
import com.google.android.material.button.MaterialButtonGroup
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import xyz.apiote.bimba.czwek.R
import xyz.apiote.bimba.czwek.applyArgsToSpan
import xyz.apiote.bimba.czwek.data.exceptions.BimbaException
import xyz.apiote.bimba.czwek.data.sources.Transitous
import xyz.apiote.bimba.czwek.dpToPixelI
import xyz.apiote.bimba.czwek.formatTimeHM
import xyz.apiote.bimba.czwek.isTimeSame
import xyz.apiote.bimba.czwek.repo.Leg
import xyz.apiote.bimba.czwek.repo.Stop
import xyz.apiote.bimba.czwek.repo.StopTime
import xyz.apiote.bimba.czwek.units.Second
import java.time.Duration
import java.time.ZonedDateTime
import kotlin.math.max
import kotlin.math.min

class TransitCompanionFragment() : Fragment(), CompanionFragment {
	private lateinit var viewModel: TransitCompanionViewModel
	private var leg: Leg? = null
	private var hasNextLeg = false

	private lateinit var inflater: LayoutInflater

	private lateinit var companionActivity: CompanionActivity

	private lateinit var rootView: View
	private lateinit var linePlate: MaterialCardView
	private lateinit var lineIcon: ImageView
	private lateinit var line: TextView
	private lateinit var headsign: TextView

	private lateinit var thisStopLabel: TextView
	private lateinit var thisStop: TextView
	private lateinit var intermediateStopsLabel: TextView
	private lateinit var intermediateStopsHeader: TextView
	private lateinit var intermediateStopsButton: MaterialButton
	private lateinit var intermediateStops: LinearLayout
	private lateinit var alightLabel: TextView
	private lateinit var scheduleTime: TextView
	private lateinit var finalStop: TextView

	private lateinit var nextButton: MaterialButton
	private lateinit var previousButton: MaterialButton
	private lateinit var skipButton: MaterialButton

	private val countdown =
		object : CountDownTimer(Second(30).milliseconds(), Second(15).milliseconds()) {
			override fun onTick(millisUntilFinished: Long) {}

			override fun onFinish() {
				selectCurrentStop()
				updateLeg()
				fillView()
			}
		}

	constructor(leg: Leg, hasNextLeg: Boolean) : this() {
		this.leg = leg
		this.hasNextLeg = hasNextLeg
	}

	companion object {
		fun newInstance(leg: Leg, hasNextLeg: Boolean) =
			TransitCompanionFragment(leg, hasNextLeg)
	}

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)

		companionActivity = activity as CompanionActivity

		viewModel = ViewModelProvider(this)[TransitCompanionViewModel::class.java]
		this.leg?.let { leg ->
			viewModel.leg = leg
			viewModel.hasNextLeg = hasNextLeg
		}

		selectCurrentStop()

		if (!companionActivity.viewModel.legStartAnnounced) {
			announceStart()
		}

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
					topMargin = insets.top + dpToPixelI(16f)
				}
			rootView.findViewById<MaterialButtonGroup>(R.id.nav_buttons)
				.updateLayoutParams<ViewGroup.MarginLayoutParams> {
					bottomMargin = insets.bottom + dpToPixelI(32f)
				}
			windowInsets
		}

		WindowInsetsControllerCompat(
			requireActivity().window,
			requireActivity().window.decorView
		).isAppearanceLightStatusBars =
			(viewModel.leg.start.vehicle.Line.textColour(viewModel.leg.start.vehicle.Line.colour) and 0x111111 == 0x0)

		return rootView
	}

	override fun onResume() {
		super.onResume()

		countdown.start()
	}

	override fun onPause() {
		super.onPause()

		countdown.cancel()
	}

	private fun announceStart() {
		val texts = listOf(
			(getText(R.string.companion_transit_start) as SpannedString).applyArgsToSpan(
				viewModel.leg.start.vehicle.Line.name,
				viewModel.leg.origin.getName(),
				viewModel.leg.start.vehicle.Headsign,
				"${viewModel.leg.intermediateStops.size}",
				viewModel.leg.destination.getName()
			)
		)

		companionActivity.announce(texts, 0)
	}

	private fun updateLeg() {
		countdown.start()

		MainScope().launch(Dispatchers.IO) {
			val flowResult =
				Transitous().getTrip(requireContext(), viewModel.leg.start.id).firstOrNull()
					?: return@launch

			if (flowResult is BimbaException) {
				// TODO
				return@launch
			}

			val origin = viewModel.leg.origin as Stop
			val destination = viewModel.leg.destination as Stop
			viewModel.leg = (flowResult as Leg).between(origin.id(), destination.id())
		}
	}

	private fun moveStop(delta: Int) {
		viewModel.currentStopIndex =
			min(max(viewModel.currentStopIndex!! + delta, 0), viewModel.leg.intermediateStops.size + 2)

		Log.i("Companion", "current: ${viewModel.currentStopIndex!!}, last: ${viewModel.leg.intermediateStops.lastIndex}")
		if (viewModel.currentStopIndex!! - 1 > viewModel.leg.intermediateStops.lastIndex + 1) {
			companionActivity.moveToNextLeg()
			return
		}

		viewModel.currentStop = when (viewModel.currentStopIndex) {
			0 -> StopTime(viewModel.leg.origin, viewModel.leg.start)

			viewModel.leg.intermediateStops.lastIndex + 2 -> StopTime(
				viewModel.leg.destination,
				viewModel.leg.end
			)

			else -> viewModel.leg.intermediateStops[viewModel.currentStopIndex!! - 1]
		}
		viewModel.currentStop

		// TODO if button is not enabled -> alpha lower
		previousButton.isEnabled = viewModel.currentStopIndex != 0
		nextButton.isEnabled =
			viewModel.currentStopIndex != viewModel.leg.intermediateStops.lastIndex + 2 || viewModel.hasNextLeg

		// TODO https://developer.android.com/about/versions/14/features/grammatical-inflection
		// TODO if announce every stop or (stop is penultimate and announce penultimate stop)
		val texts = mutableListOf(
			(getText(R.string.approaching_stop) as SpannedString).applyArgsToSpan(
				viewModel.currentStop.place.getName()
			)
		)
		val importance = when (viewModel.currentStopIndex) {
			viewModel.leg.intermediateStops.lastIndex + 1 -> {
				texts.add(SpannableString(getString(R.string.this_will_be_penultimate_stop)))
				1
			}

			viewModel.leg.intermediateStops.lastIndex + 2 -> {
				texts.add(SpannableString(getString(R.string.alight_at_this_stop)))
				2
			}

			else -> 0
		}
		companionActivity.announce(texts, importance)
	}

	private fun findViews() {
		linePlate = rootView.findViewById(R.id.line_plate)
		lineIcon = rootView.findViewById(R.id.line_icon)
		line = rootView.findViewById(R.id.line)
		headsign = rootView.findViewById(R.id.departure_headsign)

		thisStopLabel = rootView.findViewById(R.id.this_stop_label)
		thisStop = rootView.findViewById(R.id.this_stop)
		intermediateStopsLabel = rootView.findViewById(R.id.intermediate_stops_number_label)
		intermediateStopsHeader = rootView.findViewById(R.id.intermediate_stops_number)
		intermediateStopsButton = rootView.findViewById(R.id.stops_expand)
		intermediateStops = rootView.findViewById(R.id.intermediate_stops)
		alightLabel = rootView.findViewById(R.id.final_stop_label)
		scheduleTime = rootView.findViewById(R.id.schedule_time)
		finalStop = rootView.findViewById(R.id.final_stop)

		nextButton = rootView.findViewById(R.id.next)
		previousButton = rootView.findViewById(R.id.previous)
		skipButton = rootView.findViewById(R.id.skip)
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
				text = getString(R.string.line_headsign, viewModel.leg.start.vehicle.Headsign)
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
					intermediateStops.visibility = View.GONE
				}

				3 -> {
					intermediateStopsLabel.visibility = View.VISIBLE
					intermediateStopsHeader.visibility = View.VISIBLE
					intermediateStopsButton.visibility = View.GONE
					intermediateStops.visibility = View.GONE
					intermediateStopsHeader.text = viewModel.leg.intermediateStops.last().place.getName()
				}

				in 4..Int.MAX_VALUE -> {
					intermediateStopsLabel.visibility = View.VISIBLE
					intermediateStopsHeader.visibility = View.VISIBLE
					intermediateStopsButton.visibility = View.VISIBLE
					val remainingStopNumber =
						viewModel.leg.intermediateStops.size - viewModel.currentStopIndex!!
					intermediateStopsHeader.text = context.resources.getQuantityString(
						R.plurals.number_stops,
						remainingStopNumber,
						remainingStopNumber
					)
					intermediateStops.removeAllViews()
					viewModel.leg.intermediateStops.takeLast(viewModel.leg.intermediateStops.size - viewModel.currentStopIndex!!)
						.forEach { stopTime ->
							@SuppressLint("InflateParams")
							val intermediateRow = inflater.inflate(R.layout.intermediate_row, null, false)

							val arrival = intermediateRow.findViewById<TextView>(R.id.arrival_time)
							stopTime.event.arrivalTime?.let {
								arrival.apply {
									text = it.formatTimeHM()
									visibility = View.VISIBLE
									setTextColor(textColour)
								}
							} ?: {
								arrival.visibility = View.GONE
							}
							val departure = intermediateRow.findViewById<TextView>(R.id.departure_time)
							if (stopTime.event.departureTime == null || stopTime.event.departureTime == stopTime.event.arrivalTime) {
								departure.visibility = View.GONE
							} else {
								departure.apply {
									setTextColor(textColour)
									visibility = View.VISIBLE
									text =
										stopTime.event.departureTime.formatTimeHM()
								}
							}
							val stopName = intermediateRow.findViewById<TextView>(R.id.stop)
							stopName.apply {
								text = stopTime.place.getName()
								setTextColor(textColour)
							}

							val icon = intermediateRow.findViewById<ImageView>(R.id.stop_icon)
							icon.visibility = View.GONE
							val iconBg = intermediateRow.findViewById<ImageView>(R.id.stop_icon_bg)
							iconBg.visibility = View.GONE

							intermediateStops.addView(intermediateRow)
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
			visibility = if (viewModel.hasNextLeg) {
				View.VISIBLE
			} else {
				View.GONE
			}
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
			if (previousStopIndex == null && now.isBefore(
					stopTime.event.arrivalTime ?: stopTime.event.departureTime
				)
			) {
				previousStopIndex = i - 1
				return@forEachIndexed
			}
		}

		if (previousStopIndex == null) {
			companionActivity.moveToNextLeg()
			return
		}

		val previousStop = if (previousStopIndex >= 0) {
			stops[previousStopIndex]
		} else {
			null
		}
		val nextStop = if (previousStopIndex + 1 <= stops.lastIndex) {
			stops[previousStopIndex + 1]
		} else {
			null
		}

		// TODO only if new current is further along than old current?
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