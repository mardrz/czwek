// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.journeys.companion

import android.content.res.Configuration.UI_MODE_NIGHT_MASK
import android.content.res.Configuration.UI_MODE_NIGHT_YES
import android.graphics.Bitmap
import android.graphics.Paint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.graphics.drawable.toBitmap
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.google.android.material.card.MaterialCardView
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.TilesOverlay
import org.osmdroid.views.overlay.gestures.RotationGestureOverlay
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay
import xyz.apiote.bimba.czwek.R
import xyz.apiote.bimba.czwek.data.traffic.Step
import xyz.apiote.bimba.czwek.dpToPixelI
import xyz.apiote.bimba.czwek.formatTimeHM
import xyz.apiote.bimba.czwek.repo.Leg
import java.math.BigDecimal
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min


// TODO check if steps include boarding the vehicle at platform
class ActiveCompanionFragment(val steps: List<Step>, val stepIndex: Int, val nextLeg: Leg?) :
	Fragment() {
	lateinit var rootView: View

	companion object {
		fun newInstance(steps: List<Step>, stepIndex: Int, nextLeg: Leg?) =
			ActiveCompanionFragment(steps, stepIndex, nextLeg)
	}

	private val viewModel: ActiveCompanionViewModel by viewModels()

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)

		viewModel.steps = this.steps
		viewModel.stepIndex = this.stepIndex
		viewModel.nextLeg = this.nextLeg
	}

	override fun onCreateView(
		inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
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
		rootView.findViewById<MapView>(R.id.map).let { map ->
			map.setTileSource(TileSourceFactory.MAPNIK)
			if ((resources.configuration.uiMode and UI_MODE_NIGHT_MASK) == UI_MODE_NIGHT_YES) {
				map.overlayManager.tilesOverlay.setColorFilter(TilesOverlay.INVERT_COLORS)
			}
			map.zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
			map.maxZoomLevel = 21.5
			map.minZoomLevel = 5.5
			map.setMultiTouchControls(true)
			map.overlays.add(RotationGestureOverlay(map).apply { isEnabled = true })
			val locationOverlay = MyLocationNewOverlay(GpsMyLocationProvider(context), map)
			context?.let {
				// TODO centre
				locationOverlay.setDirectionIcon(
					AppCompatResources.getDrawable(it, R.drawable.navigation_arrow)?.mutate()
						?.toBitmap(dpToPixelI(36f), dpToPixelI(36f), Bitmap.Config.ARGB_8888)
				)
				locationOverlay.setDirectionAnchor(.5f, .5f)
				locationOverlay.setPersonIcon(
					AppCompatResources.getDrawable(it, R.drawable.navigation_circle)?.mutate()
						?.toBitmap(dpToPixelI(24f), dpToPixelI(24f), Bitmap.Config.ARGB_8888)
				)
				locationOverlay.setPersonAnchor(.5f, .5f)
			}
			// TODO polyline
		}

		val currentStep = viewModel.steps[viewModel.stepIndex]
		viewModel.steps.getOrNull(viewModel.stepIndex)?.streetName.let { nextStreetName ->
			val (icon, text) = when (currentStep.direction) {
				Step.Direction.DEPART -> Pair(R.drawable.ac, R.string.step_depart)
				Step.Direction.HARD_LEFT -> {
					if (nextStreetName != null && currentStep.streetName != nextStreetName) {
						Pair(R.drawable.ac, R.string.step_hard_left_onto)
					} else {
						Pair(R.drawable.ac, R.string.step_hard_left)
					}
				}

				Step.Direction.LEFT -> {
					if (nextStreetName != null && currentStep.streetName != nextStreetName) {
						Pair(R.drawable.ac, R.string.step_left_onto)
					} else {
						Pair(R.drawable.ac, R.string.step_left)
					}
				}

				Step.Direction.SLIGHTLY_LEFT -> {
					if (nextStreetName != null && currentStep.streetName != nextStreetName) {
						Pair(R.drawable.ac, R.string.step_slightly_left_onto)
					} else {
						Pair(R.drawable.ac, R.string.step_slightly_left)
					}
				}

				Step.Direction.CONTINUE -> {
					if (nextStreetName != null && currentStep.streetName != nextStreetName) {
						Pair(R.drawable.ac, R.string.step_continue_onto)
					} else {
						Pair(R.drawable.ac, R.string.step_continue)
					}
				}

				Step.Direction.SLIGHTLY_RIGHT -> {
					if (nextStreetName != null && currentStep.streetName != nextStreetName) {
						Pair(R.drawable.ac, R.string.step_slightly_right_onto)
					} else {
						Pair(R.drawable.ac, R.string.step_slightly_right)
					}
				}

				Step.Direction.RIGHT -> {
					if (nextStreetName != null && currentStep.streetName != nextStreetName) {
						Pair(R.drawable.ac, R.string.step_right_onto)
					} else {
						Pair(R.drawable.ac, R.string.step_right)
					}
				}

				Step.Direction.HARD_RIGHT -> {
					if (nextStreetName != null && currentStep.streetName != nextStreetName) {
						Pair(R.drawable.ac, R.string.step_hard_right_onto)
					} else {
						Pair(R.drawable.ac, R.string.step_hard_right)
					}
				}

				Step.Direction.CIRCLE_CLOCKWISE -> {
					if (nextStreetName != null && currentStep.streetName != nextStreetName) {
						Pair(R.drawable.ac, R.string.step_circle_clockwise_onto)
					} else {
						Pair(R.drawable.ac, R.string.step_circle_clockwise)
					}
				}

				Step.Direction.CIRCLE_COUNTERCLOCKWISE -> {
					if (nextStreetName != null && currentStep.streetName != nextStreetName) {
						Pair(R.drawable.ac, R.string.step_circle_counterclockwise_onto)
					} else {
						Pair(R.drawable.ac, R.string.step_circle_counterclockwise)
					}
				}

				Step.Direction.STAIRS -> {
					if (currentStep.toLevel - currentStep.fromLevel > BigDecimal(0)) {
						Pair(R.drawable.stairs_up_illustrative, R.string.step_stairs_up)
					} else {
						Pair(R.drawable.stairs_down_illustrative, R.string.step_stairs_down)
					}
				}

				Step.Direction.ELEVATOR -> {
					if (currentStep.toLevel - currentStep.fromLevel > BigDecimal(0)) {
						Pair(R.drawable.lift_up_illustrative, R.string.step_lift_up)
					} else {
						Pair(R.drawable.lift_down_illustrative, R.string.step_lift_down)
					}
				}

				Step.Direction.UTURN_LEFT -> Pair(R.drawable.ac, R.string.step_uturn_left)
				Step.Direction.UTURN_RIGHT -> Pair(R.drawable.ac, R.string.step_uturn_right)
			}
			rootView.findViewById<ImageView>(R.id.icon).setImageResource(icon)
			rootView.findViewById<TextView>(R.id.content).text = getString(
				text,
				currentStep.distance,
				nextStreetName,
				abs(currentStep.toLevel.toInt() - currentStep.fromLevel.toInt())
			)

			rootView.findViewById<MaterialCardView>(R.id.next_leg).apply {
				if (viewModel.nextLeg == null) {
					visibility = View.GONE
				} else {
					setBackgroundColor(viewModel.nextLeg!!.start.vehicle.Line.colour.toInt())
				}
			}

			viewModel.nextLeg?.let { nextLeg ->
				rootView.findViewById<TextView>(R.id.next_leg_stop).apply {
					this.text = nextLeg.origin.getName()
					setTextColor(nextLeg.start.vehicle.Line.textColour(nextLeg.start.vehicle.Line.colour))
				}
				rootView.findViewById<TextView>(R.id.next_leg_platform).apply {
					if (nextLeg.start.platform != null) {
						this.text = getString(
							R.string.platform, nextLeg.start.platform
						)
					} else {
						visibility = View.INVISIBLE
					}

					setTextColor(nextLeg.start.vehicle.Line.textColour(nextLeg.start.vehicle.Line.colour))
				}
				rootView.findViewById<TextView>(R.id.next_leg_time).apply {
					this.text = nextLeg.start.departureTime!!.formatTimeHM()
					setTextColor(nextLeg.start.vehicle.Line.textColour(nextLeg.start.vehicle.Line.colour))
				}
				rootView.findViewById<TextView>(R.id.next_leg_time).apply {
					if (nextLeg.start.scheduledDeparture != null) {
						this.text = nextLeg.start.scheduledDeparture.formatTimeHM()
						setTextColor(nextLeg.start.vehicle.Line.textColour(nextLeg.start.vehicle.Line.colour))
						paintFlags = paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
					} else {
						visibility = View.GONE
					}
				}
				rootView.findViewById<TextView>(R.id.next_leg_line).apply {
					this.text = nextLeg.start.vehicle.Line.name
					setTextColor(nextLeg.start.vehicle.Line.textColour(nextLeg.start.vehicle.Line.colour))
				}
				rootView.findViewById<TextView>(R.id.next_leg_headsign).apply {
					this.text = getString(R.string.line_headsign, nextLeg.start.vehicle.Headsign)
					setTextColor(nextLeg.start.vehicle.Line.textColour(nextLeg.start.vehicle.Line.colour))
					contentDescription = getString(
						R.string.line_headsign_content_description, nextLeg.start.vehicle.Headsign
					)
				}
			}
		}
	}
}