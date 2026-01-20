// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.journeys.companion

import android.content.res.Configuration
import android.content.res.Configuration.UI_MODE_NIGHT_MASK
import android.content.res.Configuration.UI_MODE_NIGHT_YES
import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.Paint.Cap
import android.graphics.Paint.Join
import android.graphics.Path
import android.graphics.PathDashPathEffect
import android.location.Location
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Spannable
import android.text.SpannedString
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.graphics.drawable.toBitmap
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.doOnPreDraw
import androidx.core.view.updateLayoutParams
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.button.MaterialButtonGroup
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import org.osmdroid.views.overlay.TilesOverlay
import org.osmdroid.views.overlay.gestures.RotationGestureOverlay
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay
import xyz.apiote.bimba.czwek.R
import xyz.apiote.bimba.czwek.applyArgsToSpan
import xyz.apiote.bimba.czwek.data.exceptions.BimbaException
import xyz.apiote.bimba.czwek.data.sources.Transitous
import xyz.apiote.bimba.czwek.data.traffic.Step
import xyz.apiote.bimba.czwek.dpToPixelI
import xyz.apiote.bimba.czwek.formatTimeHM
import xyz.apiote.bimba.czwek.isTimeSame
import xyz.apiote.bimba.czwek.repo.Colour
import xyz.apiote.bimba.czwek.repo.Leg
import xyz.apiote.bimba.czwek.repo.Position
import xyz.apiote.bimba.czwek.repo.Stop
import xyz.apiote.bimba.czwek.units.Second
import xyz.apiote.bimba.czwek.units.UnitSystem
import java.math.BigDecimal
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min


class ActiveCompanionFragment() : Fragment(), CompanionFragment {
	private lateinit var viewModel: ActiveCompanionViewModel
	private var steps: List<Step>? = null
	private var stepIndex: Int? = null
	private var nextLeg: Leg? = null

	private lateinit var companionActivity: CompanionActivity

	private lateinit var rootView: View

	private lateinit var nextLegLabel: TextView

	private lateinit var map: MapView
	private lateinit var previousButton: Button
	private lateinit var nextButton: Button

	private lateinit var locationOverlay: MyLocationNewOverlay

	private val countdown =
		object : CountDownTimer(Second(30).milliseconds(), Second(15).milliseconds()) {
			override fun onTick(millisUntilFinished: Long) {}

			override fun onFinish() {
				updateNextLeg()
			}
		}


	constructor(steps: List<Step>, stepIndex: Int, nextLeg: Leg?) : this() {
		this.steps = steps
		this.stepIndex = stepIndex
		this.nextLeg = nextLeg
	}

	companion object {
		fun newInstance(steps: List<Step>, stepIndex: Int, nextLeg: Leg?) =
			ActiveCompanionFragment(steps, stepIndex, nextLeg)
	}

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)

		companionActivity = activity as CompanionActivity
		viewModel = ViewModelProvider(this)[ActiveCompanionViewModel::class.java]
		if (viewModel.steps == null) {
			viewModel.steps = this.steps!!
			viewModel.stepIndex = this.stepIndex!!
			viewModel.nextLeg = nextLeg

		}
		if (!companionActivity.viewModel.legStartAnnounced) {
			announceStart()
		}

		WindowInsetsControllerCompat(
			requireActivity().window,
			requireActivity().window.decorView
		).isAppearanceLightStatusBars =
			(resources.configuration.uiMode and UI_MODE_NIGHT_MASK) != UI_MODE_NIGHT_YES
	}

	override fun onCreateView(
		inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
	): View {
		rootView = inflater.inflate(R.layout.fragment_active_companion, container, false)
		findViews()
		prepareMap()
		fillView()
		primeButtons()

		ViewCompat.setOnApplyWindowInsetsListener(rootView) { _, windowInsets ->
			val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
			if (resources.configuration.orientation == Configuration.ORIENTATION_PORTRAIT) {
				rootView.findViewById<MaterialCardView>(R.id.next_leg)
					.updateLayoutParams<ViewGroup.MarginLayoutParams> {
						topMargin = insets.top + dpToPixelI(16f)
					}
				rootView.findViewById<MaterialButtonGroup>(R.id.nav_buttons)
					.updateLayoutParams<ViewGroup.MarginLayoutParams> {
						bottomMargin = insets.bottom + dpToPixelI(32f)
					}
			} else {
				rootView.findViewById<MaterialCardView>(R.id.directions)
					.updateLayoutParams<ViewGroup.MarginLayoutParams> {
						topMargin = insets.top + dpToPixelI(8f)
						rightMargin = insets.right + dpToPixelI(8f)
						leftMargin = insets.left + dpToPixelI(8f)
					}
				rootView.findViewById<MaterialButtonGroup>(R.id.nav_buttons)
					.updateLayoutParams<ViewGroup.MarginLayoutParams> {
						bottomMargin = insets.bottom + dpToPixelI(16f)
					}
			}
			windowInsets
		}
		return rootView
	}

	override fun onResume() {
		super.onResume()
		locationOverlay.enableMyLocation()
		countdown.start()
	}

	override fun onPause() {
		super.onPause()
		locationOverlay.disableMyLocation()
		countdown.cancel()
	}

	private fun findViews() {
		nextLegLabel = rootView.findViewById(R.id.next_leg_label)
		map = rootView.findViewById(R.id.map)
		previousButton = rootView.findViewById(R.id.previous)
		nextButton = rootView.findViewById(R.id.next)
	}

	private fun updateNextLeg() {
		countdown.start()

		if (context != null && viewModel.nextLeg != null) {
			MainScope().launch(Dispatchers.IO) {
				val flowResult =
					Transitous().getTrip(requireContext(), viewModel.nextLeg!!.start.id).firstOrNull()
						?: return@launch

				if (flowResult is BimbaException) {
					// TODO
					return@launch
				}

				val origin = viewModel.nextLeg!!.origin as Stop
				val destination = viewModel.nextLeg!!.destination as Stop
				viewModel.nextLeg = (flowResult as Leg).between(origin.id(), destination.id())
				activity?.runOnUiThread {
					fillView()
				}
			}
		}
	}

	private fun selectIconAndText(currentStep: Step, nextStreetName: String?): Pair<Int, Int> {
		return when (currentStep.direction) {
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
					Pair(R.drawable.il_left, R.string.step_left_onto)
				} else {
					Pair(R.drawable.il_left, R.string.step_left)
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
					Pair(R.drawable.il_continue, R.string.step_continue_onto)
				} else {
					Pair(R.drawable.il_continue, R.string.step_continue)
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
					Pair(R.drawable.il_right, R.string.step_right_onto)
				} else {
					Pair(R.drawable.il_right, R.string.step_right)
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
				Log.i("Companion", "${currentStep.fromLevel} -> ${currentStep.toLevel}; $currentStep")
				if (currentStep.toLevel - currentStep.fromLevel > BigDecimal(0)) {
					Pair(R.drawable.il_stairs_up, R.string.step_stairs_up)
				} else if (currentStep.toLevel - currentStep.fromLevel < BigDecimal(0)) {
					Pair(R.drawable.il_stairs_down, R.string.step_stairs_down)
				} else {
					// TODO ? neutral icon of stairs
					Pair(R.drawable.il_stairs, R.string.step_stairs)
				}
			}

			Step.Direction.ELEVATOR -> {
				if (currentStep.toLevel - currentStep.fromLevel > BigDecimal(0)) {
					Pair(R.drawable.il_lift_up, R.string.step_lift_up)
				} else if (currentStep.toLevel - currentStep.fromLevel < BigDecimal(0)) {
					Pair(R.drawable.il_lift_down, R.string.step_lift_down)
				} else {
					Pair(R.drawable.il_lift, R.string.step_lift)
				}
			}

			Step.Direction.UTURN_LEFT -> Pair(R.drawable.il_u_left, R.string.step_uturn_left)
			Step.Direction.UTURN_RIGHT -> Pair(R.drawable.il_u_right, R.string.step_uturn_right)
		}
	}

	private fun primeButtons() {
		nextButton.apply {
			if (viewModel.stepIndex == viewModel.steps!!.lastIndex && viewModel.nextLeg == null) {
				isEnabled = false
			}
			setOnClickListener {
				if (viewModel.stepIndex == viewModel.steps!!.lastIndex) {
					(activity as CompanionActivity).moveToNextLeg()
				} else {
					moveStep(+1)
					fillView()
				}
			}
		}

		previousButton.apply {
			if (viewModel.stepIndex == 0) {
				isEnabled = false
			}
			setOnClickListener {
				moveStep(-1)
				fillView()
			}
		}

		rootView.findViewById<Button>(R.id.skip).setOnClickListener {
			(activity as CompanionActivity).moveToNextLeg()
		}
	}

	private fun getStepText(): List<Spannable> {
		val texts = mutableListOf<Spannable>()

		val currentStep = viewModel.steps!![viewModel.stepIndex]
		val distance = context?.let { context ->
			UnitSystem.getSelected(context).let { us ->
				us.distanceUnit(currentStep.distance).contentDescription(context, us.base)
			}
		} // TODO ?: unknown distance
		viewModel.steps!!.getOrNull(viewModel.stepIndex)?.streetName?.let { nextStreetName ->
			val (_, text) = selectIconAndText(currentStep, nextStreetName)
			val spannedText = (getText(text) as SpannedString).applyArgsToSpan(
				distance!!,
				nextStreetName,
				"${abs(currentStep.toLevel.toInt() - currentStep.fromLevel.toInt())}"
			)
			texts.add(spannedText)
		}
		return texts
	}

	private fun moveStep(delta: Int) {
		viewModel.stepIndex = min(max(viewModel.stepIndex + delta, 0), viewModel.steps!!.size)

		previousButton.isEnabled = viewModel.stepIndex != 0
		nextButton.isEnabled =
			!(viewModel.stepIndex == viewModel.steps!!.lastIndex && viewModel.nextLeg == null)

		// TODO if announce steps
		val texts = getStepText()
		Log.i("Companion", "announce: ‘${texts}’")
		companionActivity.announce(texts, 0)
	}

	private fun fillView() {
		showShape()

		map.doOnPreDraw {
			centreMap(true)
		}

		val currentStep = viewModel.steps!![viewModel.stepIndex]
		val distance = context?.let { context ->
			UnitSystem.getSelected(context).let { us ->
				Pair(
					us.toString(context, currentStep.distance),
					us.distanceUnit(currentStep.distance).contentDescription(context, us.base)
				)
			}
		}


		viewModel.steps!!.getOrNull(viewModel.stepIndex)?.streetName.let { nextStreetName ->
			val (icon, text) = selectIconAndText(currentStep, nextStreetName)
			rootView.findViewById<ImageView>(R.id.icon).setImageResource(icon)
			rootView.findViewById<TextView>(R.id.content).apply {
				this.text = getString(
					text,
					distance?.first,
					nextStreetName,
					abs(currentStep.toLevel.toInt() - currentStep.fromLevel.toInt())
				)
				contentDescription = getString(
					text,
					distance?.second, nextStreetName,
					abs(currentStep.toLevel.toInt() - currentStep.fromLevel.toInt())
				)
			}

			rootView.findViewById<MaterialCardView>(R.id.next_leg).apply {
				if (viewModel.nextLeg == null) {
					visibility = View.GONE
				} else {
					setCardBackgroundColor(viewModel.nextLeg!!.start.vehicle.Line.colour.toInt())
				}
			}

			viewModel.nextLeg?.let { nextLeg ->
				val lineTextColour =
					nextLeg.start.vehicle.Line.textColour(nextLeg.start.vehicle.Line.colour)
				nextLegLabel.setTextColor(lineTextColour)
				rootView.findViewById<TextView>(R.id.next_leg_stop).apply {
					this.text = nextLeg.origin.getName()
					setTextColor(lineTextColour)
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
				rootView.findViewById<TextView>(R.id.next_leg_time_schedule).apply {
					if (nextLeg.start.scheduledDeparture != null && !nextLeg.start.scheduledDeparture.isTimeSame(
							nextLeg.start.departureTime!!
						)
					) {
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

	private fun prepareMap() {
		map.setTileSource(TileSourceFactory.MAPNIK)
		if ((resources.configuration.uiMode and UI_MODE_NIGHT_MASK) == UI_MODE_NIGHT_YES) {
			map.overlayManager.tilesOverlay.setColorFilter(TilesOverlay.INVERT_COLORS)
		}
		map.zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
		map.maxZoomLevel = 21.5
		map.minZoomLevel = 5.5
		map.setMultiTouchControls(true)
		map.overlays.add(RotationGestureOverlay(map).apply { isEnabled = true })
		locationOverlay = MyLocationNewOverlay(GpsMyLocationProvider(context), map)
		// locationOverlay.enableFollowLocation()
		context?.let {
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
		map.overlays.add(locationOverlay)

		map.doOnPreDraw {
			centreMap(false)
		}
	}

	private fun announceStart() {
		companionActivity.viewModel.legStartAnnounced = true
		val texts = listOf(viewModel.nextLeg?.let { nextLeg ->
			if (nextLeg.start.platform != null) {
				(getText(R.string.companion_next_leg_platform) as SpannedString).applyArgsToSpan(
					nextLeg.origin.getName(),
					nextLeg.start.platform,
					nextLeg.start.vehicle.Line.name,
					nextLeg.start.vehicle.Headsign
				)
			} else {
				(getText(R.string.companion_next_leg_no_platform) as SpannedString).applyArgsToSpan(
					nextLeg.origin.getName(),
					nextLeg.start.vehicle.Line.name,
					nextLeg.start.vehicle.Headsign
				)
			}
		}).mapNotNull { it } + getStepText()
		companionActivity.announce(texts, 0)
	}

	private fun centreMap(animated: Boolean) {
		val shape = viewModel.steps!![viewModel.stepIndex].shape
		val n = shape.maxBy { it.positionLatitude }.positionLatitude
		val e = shape.maxBy { it.positionLongitude }.positionLongitude
		val s = shape.minBy { it.positionLatitude }.positionLatitude
		val w = shape.minBy { it.positionLongitude }.positionLongitude
		map.zoomToBoundingBox(
			BoundingBox(
				n, e, s, w
			), animated, dpToPixelI(16f)
		)
	}

	private fun showShape() {
		context?.let { context ->
			map.overlays.remove(viewModel.currentShape)
			map.overlays.remove(viewModel.currentShapeContrast)

			val shapePoints = viewModel.steps!![viewModel.stepIndex].shape.map {
				GeoPoint(it.positionLatitude, it.positionLongitude)
			}
			viewModel.currentShapeContrast = Polyline()
			val contrastPaint = viewModel.currentShapeContrast!!.outlinePaint
			contrastPaint.strokeCap = Cap.ROUND
			contrastPaint.strokeJoin = Join.ROUND
			contrastPaint.color =
				Colour.getThemeColour(com.google.android.material.R.attr.colorOnBackground, context)
			contrastPaint.strokeWidth *= 1.5f
			viewModel.currentShapeContrast!!.setPoints(shapePoints)
			map.overlays.add(viewModel.currentShapeContrast)

			val arrow = Path().apply {
				fillType = Path.FillType.EVEN_ODD
				moveTo(0f, -5f)
				lineTo(0f, 5f)
				lineTo(20f, 0f)
				close()
			}

			viewModel.currentShape = Polyline()
			val paint = viewModel.currentShape!!.outlinePaint
			paint.strokeCap = Cap.ROUND
			paint.strokeJoin = Join.ROUND
			paint.pathEffect = PathDashPathEffect(arrow, 40f, 0f, PathDashPathEffect.Style.ROTATE)
			paint.color = Colour.getThemeColour(
				com.google.android.material.R.attr.colorSurfaceContainer, context
			)
			viewModel.currentShape!!.setPoints(shapePoints)
			map.overlays.add(viewModel.currentShape)
		}

		if (viewModel.currentPoint != null) {
			map.overlays.remove(viewModel.currentPoint)
			map.overlays.add(viewModel.currentPoint)
			map.invalidate()
		}
	}

	override fun onLocationChanged(location: Location) {
		// TODO threshold
		val threshold = 10
		val here = Position(location)
		val shape = viewModel.steps!![viewModel.stepIndex].shape
		var minDistance = Float.MAX_VALUE
		var minDistanceIndex = -1
		shape.forEachIndexed { i, shapePoint ->
			val d = shapePoint.distanceTo(here)
			if (d < minDistance) {
				minDistance = d
				minDistanceIndex = i
			}
		}
		if (minDistance <= threshold && minDistanceIndex == shape.lastIndex) {
			if (viewModel.stepIndex == viewModel.steps!!.lastIndex) {
				companionActivity.moveToNextLeg()
			} else {
				moveStep(+1)
			}
		} else {
			context?.let { context ->
				viewModel.currentPoint = Marker(map).apply {
					icon = AppCompatResources.getDrawable(context, R.drawable.ui_circle)
					id = "shapePoint"
					setAnchor(.5f, .5f)
					position =
						GeoPoint(
							shape[minDistanceIndex].positionLatitude,
							shape[minDistanceIndex].positionLongitude
						)
					setOnMarkerClickListener { _, _ -> true }
				}

				map.overlays.remove(viewModel.currentPoint)
				map.overlays.add(viewModel.currentPoint)
				map.invalidate()
			}
		}
	}
}