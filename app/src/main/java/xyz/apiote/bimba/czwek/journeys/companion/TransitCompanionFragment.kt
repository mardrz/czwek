// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.journeys.companion

import android.annotation.SuppressLint
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.Paint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updateLayoutParams
import androidx.fragment.app.Fragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.channels.ClosedReceiveChannelException
import kotlinx.coroutines.launch
import xyz.apiote.bimba.czwek.R
import xyz.apiote.bimba.czwek.dpToPixelI
import xyz.apiote.bimba.czwek.formatTimeHM
import xyz.apiote.bimba.czwek.isTimeSame

class TransitCompanionFragment() : Fragment(), CompanionFragment {
	private lateinit var inflater: LayoutInflater

	private lateinit var companionActivity: CompanionActivity
	private lateinit var viewModel: CompanionViewModel

	private var crowdsourcingJob: Job? = null

	private lateinit var rootView: View
	private lateinit var linePlate: MaterialCardView
	private lateinit var lineIcon: ImageView
	private lateinit var line: TextView
	private lateinit var headsign: TextView
	private lateinit var rtIcon: ImageView
	private lateinit var crowdsourcingIcon: ImageView

	private lateinit var thisStopLabel: TextView
	private lateinit var thisStop: TextView
	private lateinit var intermediateStopsLabel: TextView
	private lateinit var intermediateStopsHeader: TextView
	private lateinit var intermediateStopsButton: MaterialButton
	private lateinit var intermediateStops: LinearLayout
	private lateinit var intermediateStopsScroll: ScrollView
	private lateinit var alightLabel: TextView
	private lateinit var scheduleTime: TextView
	private lateinit var finalStop: TextView

	private lateinit var nextButton: MaterialButton
	private lateinit var previousButton: MaterialButton
	private lateinit var skipButton: MaterialButton

	companion object {
		fun newInstance() = TransitCompanionFragment()
	}

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)

		companionActivity = activity as CompanionActivity
		viewModel = companionActivity.viewModel
	}

	override fun onCreateView(
		inflater: LayoutInflater, container: ViewGroup?,
		savedInstanceState: Bundle?
	): View {
		rootView = inflater.inflate(R.layout.fragment_transit_companion, container, false)
		this.inflater = inflater
		findViews()
		draw()
		primeNavButtons()

		// TODO test with 3-button nav
		ViewCompat.setOnApplyWindowInsetsListener(rootView) { _, windowInsets ->
			val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
			linePlate.updateLayoutParams<ViewGroup.MarginLayoutParams> {
				topMargin = insets.top + dpToPixelI(8f)
				leftMargin = insets.left + dpToPixelI(16f)
			}
			if (resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
				thisStopLabel.updateLayoutParams<ViewGroup.MarginLayoutParams> {
					topMargin = insets.top + dpToPixelI(8f)
				}
			}
			thisStop.updateLayoutParams<ViewGroup.MarginLayoutParams> {
				rightMargin = insets.right + dpToPixelI(16f)
			}
			intermediateStopsLabel.updateLayoutParams<ViewGroup.MarginLayoutParams> {
				windowInsets.displayCutout?.safeInsetLeft?.let {
					leftMargin = it + insets.left + dpToPixelI(16f)
				}
			}
			intermediateStopsHeader.updateLayoutParams<ViewGroup.MarginLayoutParams> {
				windowInsets.displayCutout?.safeInsetLeft?.let {
					leftMargin = it + insets.left + dpToPixelI(16f)
				}
			}
			intermediateStops.updateLayoutParams<ViewGroup.MarginLayoutParams> {
				windowInsets.displayCutout?.safeInsetLeft?.let {
					leftMargin = it + insets.left + dpToPixelI(16f)
				}
			}
			alightLabel.updateLayoutParams<ViewGroup.MarginLayoutParams> {
				leftMargin = insets.left + dpToPixelI(16f)
			}
			finalStop.updateLayoutParams<ViewGroup.MarginLayoutParams> {
				leftMargin = insets.left + dpToPixelI(16f)
				rightMargin = insets.right + dpToPixelI(16f)
				bottomMargin = insets.bottom + dpToPixelI(32f)
			}
			windowInsets
		}

		WindowInsetsControllerCompat(
			requireActivity().window,
			requireActivity().window.decorView
		).isAppearanceLightStatusBars =
			(viewModel.leg!!.start.vehicle.Line.textColour(viewModel.leg!!.start.vehicle.Line.colour) and 0x111111 == 0x0)

		return rootView
	}

	override fun onResume() {
		super.onResume()
		setCrowdsourcingIcon(viewModel.crowdsourcing)
		crowdsourcingJob = MainScope().launch {
			while (true) {
				try {
					val message = JourneyService.crowdsourcingEnabledMessages.receive()
					activity?.runOnUiThread {
						viewModel.crowdsourcing = message
						setCrowdsourcingIcon(message)
					}
				} catch (_: ClosedReceiveChannelException) {
					break
				}
			}
		}
	}

	override fun onPause() {
		super.onPause()
		crowdsourcingJob?.cancel()
	}

	private fun setCrowdsourcingIcon(enabled: Boolean) {
		val textColour = viewModel.leg!!.let { leg ->
			leg.start.vehicle.Line.textColour(leg.start.vehicle.Line.colour)
		}
		if (enabled) {
			crowdsourcingIcon.apply {
				setImageResource(R.drawable.il_position_send)
				this.imageTintList = ColorStateList.valueOf(textColour)
				// TODO content description
			}
		} else {
			crowdsourcingIcon.apply{
				setImageResource(R.drawable.il_position_send_off)
				this.imageTintList = ColorStateList.valueOf(textColour)
				// TODO content description
			}
		}
	}

	private fun findViews() {
		linePlate = rootView.findViewById(R.id.line_plate)
		lineIcon = rootView.findViewById(R.id.line_icon)
		line = rootView.findViewById(R.id.line)
		headsign = rootView.findViewById(R.id.departure_headsign)
		rtIcon = rootView.findViewById(R.id.rt_icon)
		crowdsourcingIcon = rootView.findViewById(R.id.crowdsourcing_icon)

		thisStopLabel = rootView.findViewById(R.id.this_stop_label)
		thisStop = rootView.findViewById(R.id.this_stop)
		intermediateStopsLabel = rootView.findViewById(R.id.intermediate_stops_number_label)
		intermediateStopsHeader = rootView.findViewById(R.id.intermediate_stops_number)
		intermediateStopsButton = rootView.findViewById(R.id.stops_expand)
		intermediateStops = rootView.findViewById(R.id.intermediate_stops)
		intermediateStopsScroll = rootView.findViewById(R.id.intermediate_stops_scroll)
		alightLabel = rootView.findViewById(R.id.final_stop_label)
		scheduleTime = rootView.findViewById(R.id.schedule_time)
		finalStop = rootView.findViewById(R.id.final_stop)

		nextButton = rootView.findViewById(R.id.next)
		previousButton = rootView.findViewById(R.id.previous)
		skipButton = rootView.findViewById(R.id.skip)
	}

	override fun draw() {
		val leg = viewModel.leg!!
		val stop = leg.getStopAt(viewModel.currentStop)!!
		val lineColour = leg.start.vehicle.Line.colour.toInt()
		val textColour = leg.start.vehicle.Line.textColour(leg.start.vehicle.Line.colour)

		previousButton.isEnabled = viewModel.currentStop != 0
		nextButton.isEnabled =
			!(viewModel.leg!!.getStopAt(viewModel.currentStop + 1) == null && viewModel.nextLeg == null)

		context?.let { context ->
			rootView.setBackgroundColor(lineColour)

			linePlate.setCardBackgroundColor(lineColour)
			lineIcon.setImageDrawable(leg.start.vehicle.Line.icon(context))
			line.apply {
				text = leg.start.vehicle.Line.name
				setTextColor(textColour)
			}
			headsign.apply {
				text = getString(R.string.line_headsign, leg.start.vehicle.Headsign)
				setTextColor(textColour)
			}
			rtIcon.apply {
				this.imageTintList = ColorStateList.valueOf(textColour)
				visibility = if (leg.end.isRealtime) {
					View.VISIBLE
				} else {
					View.INVISIBLE
				}
			}

			thisStopLabel.apply {
				setTextColor(textColour)
			}

			thisStop.apply {
				text = stop.place.getName()
				setTextColor(textColour)
			}

			when (leg.intermediateStops.size + 2 - viewModel.currentStop) {
				in 1..2 -> {
					intermediateStopsLabel.visibility = View.GONE
					intermediateStopsHeader.visibility = View.GONE
					intermediateStopsButton.visibility = View.GONE
					intermediateStopsScroll.visibility = View.GONE
				}

				3 -> {
					intermediateStopsLabel.visibility = View.VISIBLE
					intermediateStopsLabel.text = getString(
						R.string.then_at,
						leg.intermediateStops.last().event.arrivalTime!!.formatTimeHM()
					)
					intermediateStopsHeader.visibility = View.VISIBLE
					intermediateStopsButton.visibility = View.GONE
					intermediateStopsScroll.visibility = View.GONE
					intermediateStopsHeader.text = leg.intermediateStops.last().place.getName()
				}

				in 4..Int.MAX_VALUE -> {
					intermediateStopsLabel.visibility = View.VISIBLE
					intermediateStopsLabel.text = getString(R.string.then)
					intermediateStopsHeader.visibility = View.VISIBLE
					intermediateStopsButton.visibility = View.VISIBLE
					val remainingStopNumber = leg.intermediateStops.size - viewModel.currentStop
					intermediateStopsHeader.text = context.resources.getQuantityString(
						R.plurals.number_stops,
						remainingStopNumber,
						remainingStopNumber
					)
					intermediateStops.removeAllViews()
					leg.intermediateStops.takeLast(leg.intermediateStops.size - viewModel.currentStop)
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
					if (viewModel.intermediateOpen) {
						intermediateStopsScroll.visibility = View.VISIBLE
						intermediateStopsButton.rotation = 180f
					}

					val f = {
						val isVisible = intermediateStopsScroll.visibility
						intermediateStopsScroll.visibility =
							if (isVisible == View.GONE) View.VISIBLE else View.GONE
						intermediateStopsButton.rotation += 180
						viewModel.intermediateOpen = !viewModel.intermediateOpen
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
						leg.end.arrivalTime!!.formatTimeHM()
					)
				setTextColor(textColour)
			}
			if (!(leg.end.scheduledArrival?.isTimeSame(leg.end.arrivalTime!!) ?: true)
			) {
				scheduleTime.apply {
					text = leg.end.scheduledArrival.formatTimeHM()
					setTextColor(textColour)
					alpha = .62f
					paintFlags = paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
				}
			} else {
				scheduleTime.visibility = View.GONE
			}
			finalStop.apply {
				text = leg.destination.getName()
				setTextColor(textColour)
			}
		}
	}

	private fun primeNavButtons() {
		val textColour =
			viewModel.leg!!.start.vehicle.Line.textColour(viewModel.leg!!.start.vehicle.Line.colour)
		val colourStateList = ColorStateList(
			arrayOf(
				intArrayOf(android.R.attr.state_enabled),
				intArrayOf(-android.R.attr.state_enabled),
			),
			intArrayOf(textColour, textColour or ((.62 * 255f).toInt().shl(24)))
		)

		nextButton.apply {
			setOnClickListener {
				MainScope().launch {
					JourneyService.requests.send(+1)
				}
			}
			strokeColor = colourStateList
			iconTint = colourStateList
		}
		previousButton.apply {
			isEnabled = viewModel.currentStop != 0
			setOnClickListener {
				MainScope().launch {
					JourneyService.requests.send(-1)
				}
			}
			strokeColor = colourStateList
			iconTint = colourStateList
		}
		skipButton.apply {
			visibility = if (viewModel.nextLeg != null) {
				View.VISIBLE
			} else {
				View.GONE
			}
			setOnClickListener {
				MainScope().launch {
					JourneyService.requests.send(+2)
				}
			}
			strokeColor = colourStateList
			iconTint = colourStateList
		}

		previousButton.isEnabled = viewModel.currentStop != 0
		nextButton.isEnabled =
			!(viewModel.leg!!.getStopAt(viewModel.currentStop + 1) == null && viewModel.nextLeg == null)
	}
}