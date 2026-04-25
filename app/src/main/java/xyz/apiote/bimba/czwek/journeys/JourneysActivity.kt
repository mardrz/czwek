// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.journeys

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.content.res.Configuration.UI_MODE_NIGHT_MASK
import android.content.res.Configuration.UI_MODE_NIGHT_UNDEFINED
import android.content.res.Configuration.UI_MODE_NIGHT_YES
import android.graphics.DashPathEffect
import android.graphics.Paint.Cap
import android.graphics.Paint.Join
import android.os.Build
import android.os.Bundle
import android.os.Parcelable
import android.view.View
import android.view.ViewGroup
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.content.res.AppCompatResources
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.doOnPreDraw
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import androidx.lifecycle.ViewModelProvider
import androidx.preference.PreferenceManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.sidesheet.SideSheetBehavior
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import org.osmdroid.views.overlay.TilesOverlay
import org.osmdroid.views.overlay.gestures.RotationGestureOverlay
import xyz.apiote.bimba.czwek.Bimba.Companion.SYSTEM_FONT_KEY
import xyz.apiote.bimba.czwek.R
import xyz.apiote.bimba.czwek.checkNotificationPermission
import xyz.apiote.bimba.czwek.createLocationPermissionRequest
import xyz.apiote.bimba.czwek.dashboard.ui.map.MapFragment.Companion.MAP_MODE_DARK
import xyz.apiote.bimba.czwek.dashboard.ui.map.MapFragment.Companion.MAP_MODE_DEFAULT
import xyz.apiote.bimba.czwek.dashboard.ui.map.MapFragment.Companion.MAP_MODE_KEY
import xyz.apiote.bimba.czwek.data.traffic.Place
import xyz.apiote.bimba.czwek.databinding.ActivityJourneysBinding
import xyz.apiote.bimba.czwek.dpToPixelI
import xyz.apiote.bimba.czwek.journeys.companion.CompanionActivity
import xyz.apiote.bimba.czwek.repo.Colour
import xyz.apiote.bimba.czwek.repo.Journey
import xyz.apiote.bimba.czwek.repo.JourneyParams
import xyz.apiote.bimba.czwek.repo.Position
import xyz.apiote.bimba.czwek.showLocationPermissionDialog
import kotlin.math.max
import kotlin.math.min


class JourneysActivity : AppCompatActivity() {
	private lateinit var binding: ActivityJourneysBinding
	private lateinit var journeysViewModel: JourneysViewModel
	private lateinit var locationPermissionRequest: ActivityResultLauncher<Array<String>>
	private var locationPermissionDialogShown = false
	private var companionJourney: Journey? = null

	companion object {
		private const val ORIGIN_PARAM = "origin"
		private const val DESTINATION_PARAM = "destination"
		private const val PARAMS_PARAM = "params"

		private val PERMISSIONS_TO_REQUEST = arrayOf(
			Manifest.permission.ACCESS_FINE_LOCATION,
			Manifest.permission.ACCESS_COARSE_LOCATION
		)

		fun getIntent(
			context: Context, origin: Place, destination: Place, params: JourneyParams
		) = Intent(context, JourneysActivity::class.java).apply {
			putExtra(ORIGIN_PARAM, origin as Parcelable)
			putExtra(DESTINATION_PARAM, destination as Parcelable)
			putExtra(PARAMS_PARAM, params)
		}
	}

	private fun getOrigin(): Place = if (Build.VERSION.SDK_INT > Build.VERSION_CODES.TIRAMISU) {
		intent.getParcelableExtra(ORIGIN_PARAM, Place::class.java)
	} else {
		@Suppress("DEPRECATION") intent.getParcelableExtra(ORIGIN_PARAM)
	} ?: throw Exception("Origin not given")

	private fun getDestination(): Place = if (Build.VERSION.SDK_INT > Build.VERSION_CODES.TIRAMISU) {
		intent.getParcelableExtra(DESTINATION_PARAM, Place::class.java)
	} else {
		@Suppress("DEPRECATION") intent.getParcelableExtra(DESTINATION_PARAM)
	} ?: throw Exception("Destination not given")

	private fun getJourneyParams(): JourneyParams =
		if (Build.VERSION.SDK_INT > Build.VERSION_CODES.TIRAMISU) {
			intent.getParcelableExtra(PARAMS_PARAM, JourneyParams::class.java)
		} else {
			@Suppress("DEPRECATION") intent.getParcelableExtra(PARAMS_PARAM)
		} ?: throw Exception("Params not given")

	override fun onCreate(savedInstanceState: Bundle?) {
		if (!PreferenceManager.getDefaultSharedPreferences(this).getBoolean(SYSTEM_FONT_KEY, false)) {
			setTheme(R.style.Theme_Bimba_CustomFont)
		}
		enableEdgeToEdge()
		super.onCreate(savedInstanceState)
		binding = ActivityJourneysBinding.inflate(layoutInflater)
		setContentView(binding.root)
		journeysViewModel = ViewModelProvider(this)[JourneysViewModel::class.java]

		locationPermissionRequest = createLocationPermissionRequest(this) { permissions ->
			when {
				PERMISSIONS_TO_REQUEST.all { permissions[it] == true } -> {
					startActivity(CompanionActivity.getIntent(this, companionJourney!!).apply {
						putExtra(CompanionActivity.SOURCE, CompanionActivity.SOURCE_SEARCH)
					})
				}

				else -> {
					if (locationPermissionDialogShown) {
						return@createLocationPermissionRequest
					}
					showLocationPermissionDialog(this, R.string.no_location_message_journey)
					locationPermissionDialogShown = true
				}
			}
		}

		checkNotificationPermission(this)

		ViewCompat.setOnApplyWindowInsetsListener(binding.journeys) { v, windowInsets ->
			val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
			val l = windowInsets.displayCutout?.safeInsetLeft?.takeIf { it > 0 } ?: insets.left
			v.updatePadding(bottom = insets.bottom + dpToPixelI(16f), left = l)
			v.updateLayoutParams<ViewGroup.MarginLayoutParams> {
				if (resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
					topMargin = insets.top + dpToPixelI(16f)
				}
			}
			WindowInsetsCompat.CONSUMED
		}

		val mapMode = PreferenceManager.getDefaultSharedPreferences(this)
				.getString(MAP_MODE_KEY, MAP_MODE_DEFAULT) ?: MAP_MODE_DEFAULT

		binding.map.setTileSource(TileSourceFactory.MAPNIK)
		if (((((resources?.configuration?.uiMode ?: UI_MODE_NIGHT_UNDEFINED)
					and UI_MODE_NIGHT_MASK) == UI_MODE_NIGHT_YES
					) && mapMode == MAP_MODE_DEFAULT) || mapMode == MAP_MODE_DARK
		) {
			binding.map.overlayManager.tilesOverlay.setColorFilter(TilesOverlay.INVERT_COLORS)
		}
		binding.map.zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
		binding.map.maxZoomLevel = 21.5
		binding.map.minZoomLevel = 5.5
		binding.map.setMultiTouchControls(true)
		binding.map.overlays.add(RotationGestureOverlay(binding.map).apply { isEnabled = true })

		binding.journeys.layoutManager = LinearLayoutManager(this)

		val origin = getOrigin()
		val destination = getDestination()
		val params = getJourneyParams()

		journeysViewModel.journeys.observe(this) { journeys ->
			binding.loading.loading.visibility = View.GONE
			if (journeys.isEmpty()) {
				binding.emptyText.visibility = View.VISIBLE
				binding.emptyImage.visibility = View.VISIBLE
			} else {
				showMarkers(origin.getPosition(), destination.getPosition())

				binding.journeys.visibility = View.VISIBLE

				binding.journeys.adapter = JourneysAdapter(layoutInflater, this, journeys, ::showRouteOnMap)
				showRouteOnMap(journeys[0], false)
				(binding.journeys.adapter as JourneysAdapter).openCard = 0
				binding.journeys.adapter?.notifyItemChanged(0)
			}
		}
		journeysViewModel.getJourneys(this, origin, destination, params)

		val ssb = binding.journeysSideSheet?.let {
			SideSheetBehavior.from<ConstraintLayout>(it)
		}
		ssb?.expand()
	}

	private fun showMarkers(origin: Position, destination: Position) {
		val originMarker = Marker(binding.map).apply {
			position = GeoPoint(origin.positionLatitude, origin.positionLongitude)
			setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
			icon = AppCompatResources.getDrawable(
				this@JourneysActivity, R.drawable.pin
			)
			setOnMarkerClickListener { _, _ ->
				true
			}
		}
		binding.map.overlays.add(originMarker)

		val destinationMarker = Marker(binding.map).apply {
			position = GeoPoint(destination.positionLatitude, destination.positionLongitude)
			setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
			icon = AppCompatResources.getDrawable(
				this@JourneysActivity, R.drawable.pin
			)
			setOnMarkerClickListener { _, _ ->
				true
			}
		}
		binding.map.overlays.add(destinationMarker)
	}

	private fun showRouteOnMap(journey: Journey, hide: Boolean) {
		val origin = getOrigin()
		val destination = getDestination()
		binding.map.overlays.removeAll { true }

		if (hide) {
			showMarkers(origin.getPosition(), destination.getPosition())
			binding.map.invalidate()
		} else {

			showMarkers(journey.legs[0].origin.getPosition(), journey.legs[0].origin.getPosition())
			showMarkers(
				journey.legs.last().destination.getPosition(),
				journey.legs.last().destination.getPosition()
			)

			journey.legs.forEachIndexed { _, leg ->
				val shapePoints = leg.shape.map {
					GeoPoint(it.positionLatitude, it.positionLongitude)
				}
				val contrastShape = Polyline()
				val contrastPaint = contrastShape.outlinePaint
				contrastPaint.strokeCap = Cap.ROUND
				contrastPaint.strokeJoin = Join.ROUND
				contrastPaint.color =
					Colour.getThemeColour(com.google.android.material.R.attr.colorOnBackground, this)
				contrastPaint.strokeWidth *= 1.5f
				contrastShape.setPoints(shapePoints)
				binding.map.overlays.add(contrastShape)

				val shape = Polyline()
				val paint = shape.outlinePaint
				paint.color = leg.start.vehicle.Line.colour.toInt()
				paint.strokeCap = Cap.ROUND
				paint.strokeJoin = Join.ROUND
				if (leg.start.vehicle.Line.kind.isActive()) {
					paint.pathEffect = DashPathEffect(floatArrayOf(10f, 25f), 0f)
					paint.color = Colour.getThemeColour(
						com.google.android.material.R.attr.colorSurfaceContainer, this
					)
				}
				shape.setPoints(shapePoints)
				binding.map.overlays.add(shape)
			}
			binding.map.invalidate()
			zoomMap(
				dpToPixelI(100f),
				BoundingBox(
					max(
						journey.legs[0].origin.getLatitude(),
						journey.legs.last().destination.getLatitude()
					),
					max(
						journey.legs[0].origin.getLongitude(),
						journey.legs.last().destination.getLongitude()
					),
					min(
						journey.legs[0].origin.getLatitude(),
						journey.legs.last().destination.getLatitude()
					),
					min(
						journey.legs[0].origin.getLongitude(),
						journey.legs.last().destination.getLongitude()
					),
				)
			)
		}
	}

	override fun onResume() {
		super.onResume()
		binding.map.doOnPreDraw {
			zoomMap(dpToPixelI(100f))
			val origin = getOrigin()
			val destination = getDestination()
			showMarkers(origin.getPosition(), destination.getPosition())
			binding.map.invalidate()
		}
	}

	private fun zoomMap(margin: Int = 0, box: BoundingBox? = null) {
		val origin = getOrigin()
		val destination = getDestination()
		val bb = box ?: BoundingBox(
			max(origin.getLatitude(), destination.getLatitude()),
			max(origin.getLongitude(), destination.getLongitude()),
			min(origin.getLatitude(), destination.getLatitude()),
			min(origin.getLongitude(), destination.getLongitude()),
		)
		binding.map.zoomToBoundingBox(bb, false, margin)
	}

	fun onCompanionClick(journey: Journey) {
		companionJourney = journey
		locationPermissionRequest.launch(PERMISSIONS_TO_REQUEST)
	}
}