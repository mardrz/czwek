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
import android.os.Bundle
import android.os.CountDownTimer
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
import com.google.android.material.button.MaterialButtonGroup
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.MainScope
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
import xyz.apiote.bimba.czwek.data.traffic.Step
import xyz.apiote.bimba.czwek.dpToPixelI
import xyz.apiote.bimba.czwek.formatTimeHM
import xyz.apiote.bimba.czwek.isTimeSame
import xyz.apiote.bimba.czwek.repo.Colour
import xyz.apiote.bimba.czwek.units.Second
import xyz.apiote.bimba.czwek.units.UnitSystem
import java.time.Duration
import java.time.ZonedDateTime
import kotlin.math.abs

// FIXME step (other than WAIT) is not updated in landscape; TEST
// TODO if currentStep.direction == WAIT -> show vehicle on map <- convert shape+times to position from transitous; TEST
class ActiveCompanionFragment() : Fragment(), CompanionFragment {
	private lateinit var companionActivity: CompanionActivity
	private lateinit var viewModel: CompanionViewModel

	private lateinit var rootView: View

	private var directions: MaterialCardView? = null

	private lateinit var nextLeg: MaterialCardView
	private lateinit var nextLegLabel: TextView
	private lateinit var nextLegStop: TextView
	private lateinit var nextLegPlatform: TextView
	private lateinit var nextLegTime: TextView
	private lateinit var nextLegTimeScheduled: TextView
	private lateinit var nextLegLine: TextView
	private lateinit var nextLegHeadsign: TextView

	private lateinit var stepIcon: ImageView
	private lateinit var stepContent: TextView

	private lateinit var map: MapView

	private lateinit var navButtons: MaterialButtonGroup
	private lateinit var previousButton: Button
	private lateinit var nextButton: Button
	private lateinit var skipButton: Button

	private lateinit var locationOverlay: MyLocationNewOverlay

	// TODO something better
	private val countdown =
		object : CountDownTimer(Second(30).milliseconds(), Second(1).milliseconds()) {
			override fun onTick(millisUntilFinished: Long) {
				drawWaitShape()
			}

			override fun onFinish() {
				restartCountdown()
			}
		}

	companion object {
		fun newInstance() = ActiveCompanionFragment()
	}

	private fun restartCountdown() {
		countdown.start()
	}

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)

		companionActivity = activity as CompanionActivity
		viewModel = companionActivity.viewModel

		WindowInsetsControllerCompat(
			requireActivity().window,
			requireActivity().window.decorView
		).isAppearanceLightStatusBars =
			(resources.configuration.uiMode and UI_MODE_NIGHT_MASK) != UI_MODE_NIGHT_YES

		viewModel.currentShape = null
		viewModel.currentShapeContrast = null
	}

	override fun onCreateView(
		inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
	): View {
		rootView = inflater.inflate(R.layout.fragment_active_companion, container, false)
		findViews()
		prepareMap()
		draw()
		primeButtons()

		ViewCompat.setOnApplyWindowInsetsListener(rootView) { _, windowInsets ->
			val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
			if (resources.configuration.orientation == Configuration.ORIENTATION_PORTRAIT) {
				nextLeg.updateLayoutParams<ViewGroup.MarginLayoutParams> {
					topMargin = insets.top + dpToPixelI(16f)
				}
				navButtons.updateLayoutParams<ViewGroup.MarginLayoutParams> {
					bottomMargin = insets.bottom + dpToPixelI(32f)
				}
			} else {
				directions?.updateLayoutParams<ViewGroup.MarginLayoutParams> {
					topMargin = insets.top + dpToPixelI(8f)
					rightMargin = insets.right + dpToPixelI(8f)
					leftMargin = insets.left + dpToPixelI(8f)
				}
				navButtons.updateLayoutParams<ViewGroup.MarginLayoutParams> {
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
		if (viewModel.currentStep!!.direction == Step.Direction.WAIT) {
			countdown.start()
		}
	}

	override fun onPause() {
		super.onPause()
		locationOverlay.disableMyLocation()
		countdown.cancel()
	}

	private fun findViews() {
		directions = rootView.findViewById(R.id.directions)

		nextLeg = rootView.findViewById(R.id.next_leg)
		nextLegLabel = rootView.findViewById(R.id.next_leg_label)
		nextLegStop = rootView.findViewById(R.id.next_leg_stop)
		nextLegPlatform = rootView.findViewById(R.id.next_leg_platform)
		nextLegTime = rootView.findViewById(R.id.next_leg_time)
		nextLegTimeScheduled = rootView.findViewById(R.id.next_leg_time_schedule)
		nextLegLine = rootView.findViewById(R.id.next_leg_line)
		nextLegHeadsign = rootView.findViewById(R.id.next_leg_headsign)

		stepIcon = rootView.findViewById(R.id.icon)
		stepContent = rootView.findViewById(R.id.content)
		map = rootView.findViewById(R.id.map)

		navButtons = rootView.findViewById(R.id.nav_buttons)
		previousButton = rootView.findViewById(R.id.previous)
		nextButton = rootView.findViewById(R.id.next)
		skipButton = rootView.findViewById(R.id.skip)
	}

	private fun primeButtons() {
		nextButton.apply {
			if (viewModel.nextStep == null && viewModel.nextLeg == null) {
				isEnabled = false
			}
			setOnClickListener {
				if (viewModel.nextStep == null) {
					MainScope().launch {
						JourneyService.requests.send(+2)
					}
				} else {
					MainScope().launch {
						JourneyService.requests.send(+1)
					}
				}
			}
		}

		previousButton.apply {
			if (viewModel.currentStepIndex == 0) {
				isEnabled = false
			}
			setOnClickListener {
				MainScope().launch {
					JourneyService.requests.send(-1)
				}
			}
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
		}
	}

	override fun draw() {
		showShape()

		map.doOnPreDraw {
			centreMap(true)
		}

		val distance = context?.let { context ->
			viewModel.currentStep?.let { currentStep ->
				UnitSystem.getSelected(context).let { us ->
					Pair(
						us.toString(context, currentStep.distance),
						us.distanceUnit(currentStep.distance).contentDescription(context, us.base)
					)
				}
			}
		}

		previousButton.isEnabled = viewModel.currentStepIndex != 0

		viewModel.nextStep?.streetName.let { nextStreetName ->
			if (context == null) {
				return@let
			}
			val now = ZonedDateTime.now()
			val leg = if (viewModel.leg?.isTransit() == true) {
				viewModel.leg
			} else {
				viewModel.nextLeg
			}

			val (time, timeCD) = if (leg != null) {
				val t = Second(Duration.between(now, leg.start.departureTime).seconds.toDouble())
				UnitSystem.getSelected(requireContext()).let { us ->
					Pair(
						us.toString(requireContext(), t, relative = false),
						us.timeUnit(t).contentDescription(
							requireContext(),
							UnitSystem.getSelected(requireContext()).base,
							false
						)
					)
				}
			} else {
				Pair(null, null)
			}

			val (icon, text) = viewModel.currentStep!!.selectIconAndText(
				viewModel.currentStep!!,
				nextStreetName,
				time
			)

			stepIcon.setImageResource(icon)
			stepContent.apply {
				this.text = getString(
					text,
					distance?.first,
					nextStreetName,
					abs(viewModel.currentStep!!.toLevel.toInt() - viewModel.currentStep!!.fromLevel.toInt()),
					leg?.start?.vehicle?.Line?.name,
					leg?.start?.vehicle?.Headsign,
					time ?: ""
				)
				contentDescription = getString(
					text,
					distance?.second, nextStreetName,
					abs(viewModel.currentStep!!.toLevel.toInt() - viewModel.currentStep!!.fromLevel.toInt()),
					leg?.start?.vehicle?.Line?.name,
					leg?.start?.vehicle?.Headsign,
					timeCD ?: ""
				)
			}

			nextLeg.apply {
				if (leg == null) {
					visibility = View.GONE
				} else {
					setCardBackgroundColor(leg.start.vehicle.Line.colour.toInt())
				}
			}

			leg?.let { nextLeg ->
				val lineTextColour =
					nextLeg.start.vehicle.Line.textColour(nextLeg.start.vehicle.Line.colour)
				nextLegLabel.setTextColor(lineTextColour)
				nextLegStop.apply {
					this.text = nextLeg.origin.getName()
					setTextColor(lineTextColour)
				}
				nextLegPlatform.apply {
					if (nextLeg.start.platform != null) {
						this.text = getString(
							R.string.platform, nextLeg.start.platform
						)
					} else {
						visibility = View.INVISIBLE
					}

					setTextColor(nextLeg.start.vehicle.Line.textColour(nextLeg.start.vehicle.Line.colour))
				}
				nextLegTime.apply {
					this.text = nextLeg.start.departureTime!!.formatTimeHM()
					setTextColor(nextLeg.start.vehicle.Line.textColour(nextLeg.start.vehicle.Line.colour))
				}
				nextLegTimeScheduled.apply {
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
				nextLegLine.apply {
					this.text = nextLeg.start.vehicle.Line.name
					setTextColor(nextLeg.start.vehicle.Line.textColour(nextLeg.start.vehicle.Line.colour))
				}
				nextLegHeadsign.apply {
					this.text = getString(R.string.line_headsign, nextLeg.start.vehicle.Headsign)
					setTextColor(nextLeg.start.vehicle.Line.textColour(nextLeg.start.vehicle.Line.colour))
					contentDescription = getString(
						R.string.line_headsign_content_description, nextLeg.start.vehicle.Headsign
					)
				}
			}
		}
	}

	private fun drawWaitShape() {
		// Log.i("Comp/ACF/full shape", "draw wait: context: $context, leg: ${viewModel.leg}, shape: ${viewModel.leg?.fullShape}")
		if (viewModel.currentPoint != null) {
			map.overlays.remove(viewModel.currentPoint)
		}

		// TODO shape once, position update
		context?.let { context ->
			viewModel.leg?.let { leg ->
				leg.fullShape?.let { fullShape ->
					Log.i("Comp/ACF/full shape", "draw wait shape")
					map.visibility = View.VISIBLE

					viewModel.currentShape?.let { map.overlays.remove(it) }
					viewModel.currentShapeContrast?.let { map.overlays.remove(it) }

					val shapePoints = fullShape.asGeoPoints()
					viewModel.currentShapeContrast = Polyline()
					val contrastPaint = viewModel.currentShapeContrast!!.outlinePaint
					contrastPaint.strokeCap = Cap.ROUND
					contrastPaint.strokeJoin = Join.ROUND
					contrastPaint.color =
						Colour.getThemeColour(com.google.android.material.R.attr.colorOnSurface, context)
					contrastPaint.strokeWidth *= 1.5f
					viewModel.currentShapeContrast!!.setPoints(shapePoints)
					map.overlays.add(viewModel.currentShapeContrast)


					viewModel.currentShape = Polyline()
					val paint = viewModel.currentShape!!.outlinePaint
					paint.strokeCap = Cap.ROUND
					paint.strokeJoin = Join.ROUND
					paint.color = leg.start.vehicle.Line.colour.toInt()
					viewModel.currentShape!!.setPoints(shapePoints)
					map.overlays.add(viewModel.currentShape)

					fullShape.interpolate().let { position ->
						Log.i(
							"Comp/ACF/full shape",
							"draw wait shape at ${position.positionLatitude}, ${position.positionLongitude}"
						)
						viewModel.currentPoint = Marker(map).apply {
							this.position = GeoPoint(position.positionLatitude, position.positionLongitude)
							icon = leg.start.vehicle.Line.icon(context)
							id = "vehicle"
							setAnchor(.5f, .5f)
							setOnMarkerClickListener { _, _ -> true }
						}
						map.overlays.add(viewModel.currentPoint)
					}
					map.invalidate()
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

	private fun centreMap(animated: Boolean) {
		// TODO when leg.shape is Shape -> select shape and do once
		val shape = viewModel.currentStep!!.shape
		if (viewModel.currentStep!!.direction == Step.Direction.WAIT) {
			Log.i("Comp/ACF/full shape", "leg with full shape: ${viewModel.leg?.fullShape}")
			map.visibility = viewModel.leg?.fullShape?.let { shape ->
				if (shape.isNotEmpty()) {
					val n = shape.maxBy { it.positionLatitude }.positionLatitude
					val e = shape.maxBy { it.positionLongitude }.positionLongitude
					val s = shape.minBy { it.positionLatitude }.positionLatitude
					val w = shape.minBy { it.positionLongitude }.positionLongitude
					// TODO zoom to shape or position?
					map.zoomToBoundingBox(
						BoundingBox(
							n, e, s, w
						), animated, dpToPixelI(16f)
					)
					View.VISIBLE
				} else {
					View.INVISIBLE
				}
			} ?: View.INVISIBLE
		} else {
			if (shape.isNotEmpty()) {
				val n = shape.maxBy { it.positionLatitude }.positionLatitude
				val e = shape.maxBy { it.positionLongitude }.positionLongitude
				val s = shape.minBy { it.positionLatitude }.positionLatitude
				val w = shape.minBy { it.positionLongitude }.positionLongitude
				map.zoomToBoundingBox(
					BoundingBox(
						n, e, s, w
					), animated, dpToPixelI(16f)
				)
				map.visibility = View.VISIBLE
			} else {
				map.visibility = View.INVISIBLE
			}
		}
	}

	private fun showShape() {
		if (viewModel.currentPoint != null) {
			map.overlays.remove(viewModel.currentPoint)
		}

		context?.let { context ->
			if (viewModel.snapPosition != null) {
				viewModel.currentPoint = Marker(map).apply {
					icon = AppCompatResources.getDrawable(context, R.drawable.ui_circle)
					id = "shapePoint"
					setAnchor(.5f, .5f)
					position = GeoPoint(
						viewModel.snapPosition!!.positionLatitude,
						viewModel.snapPosition!!.positionLongitude
					)
					setOnMarkerClickListener { _, _ -> true }
				}
			} else {
				viewModel.currentPoint = null
			}
			viewModel.currentShape?.let { map.overlays.remove(it) }
			viewModel.currentShapeContrast?.let { map.overlays.remove(it) }
			viewModel.nextShape?.let { map.overlays.remove(it) }
			viewModel.nextShapeContrast?.let { map.overlays.remove(it) }

			val shapePoints = viewModel.currentStep?.shape?.map {
				GeoPoint(it.positionLatitude, it.positionLongitude)
			} ?: emptyList()
			viewModel.currentShapeContrast = Polyline()
			val contrastPaint = viewModel.currentShapeContrast!!.outlinePaint
			contrastPaint.strokeCap = Cap.ROUND
			contrastPaint.strokeJoin = Join.ROUND
			contrastPaint.color =
				Colour.getThemeColour(com.google.android.material.R.attr.colorOnSurface, context)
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

			val nextShapePoints = viewModel.nextStep?.shape?.map {
				GeoPoint(it.positionLatitude, it.positionLongitude)
			} ?: emptyList()
			if (nextShapePoints.isNotEmpty()) {
				viewModel.nextShapeContrast = Polyline()
				val contrastNextPaint = viewModel.nextShapeContrast!!.outlinePaint
				contrastNextPaint.strokeCap = Cap.ROUND
				contrastNextPaint.strokeJoin = Join.ROUND
				contrastNextPaint.color =
					Colour.getThemeColour(com.google.android.material.R.attr.colorOnSurface, context)
				contrastNextPaint.alpha = (255f * .62f).toInt()
				contrastNextPaint.strokeWidth *= 1.5f
				viewModel.nextShapeContrast!!.setPoints(nextShapePoints)
				map.overlays.add(viewModel.nextShapeContrast)
			}
			viewModel.nextShape = Polyline()
			val nextPaint = viewModel.nextShape!!.outlinePaint
			nextPaint.strokeCap = Cap.ROUND
			nextPaint.strokeJoin = Join.ROUND
			nextPaint.pathEffect = PathDashPathEffect(arrow, 40f, 0f, PathDashPathEffect.Style.ROTATE)
			nextPaint.color = Colour.getThemeColour(
				com.google.android.material.R.attr.colorSurfaceContainer, context
			)
			nextPaint.alpha = (255f * .62f).toInt()
			viewModel.nextShape!!.setPoints(nextShapePoints)
			map.overlays.add(viewModel.nextShape)
		}

		if (viewModel.currentPoint != null) {
			map.overlays.add(viewModel.currentPoint)
		}

		map.invalidate()
	}
}