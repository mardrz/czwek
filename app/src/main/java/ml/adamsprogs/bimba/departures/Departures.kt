package ml.adamsprogs.bimba.departures

import android.annotation.SuppressLint
import android.content.Context
import android.content.DialogInterface
import android.content.res.Configuration.*
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import ml.adamsprogs.bimba.R
import ml.adamsprogs.bimba.api.Departure
import ml.adamsprogs.bimba.api.Vehicle
import ml.adamsprogs.bimba.dpToPixelI
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.TilesOverlay
import org.osmdroid.views.overlay.gestures.RotationGestureOverlay
import java.util.*
import kotlin.collections.HashMap


class BimbaDepartureViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
	val root: View = itemView.findViewById(R.id.departure)
	val lineIcon: ImageView = itemView.findViewById(R.id.line_icon)
	val departureTime: TextView = itemView.findViewById(R.id.departure_time)
	val lineName: TextView = itemView.findViewById(R.id.departure_line)
	val headsign: TextView = itemView.findViewById(R.id.departure_headsign)

	companion object {
		@SuppressLint("SetTextI18n")
		fun bind(
			departure: Departure,
			holder: BimbaDepartureViewHolder?,
			context: Context?,
			onClickListener: (Departure) -> Unit
		) {
			holder?.root?.setOnClickListener {
				onClickListener(departure)
			}
			holder?.lineIcon?.setImageBitmap(departure.line.icon(context!!))
			holder?.lineName?.text = departure.line.name
			holder?.headsign?.text = "» ${departure.headsign}"  // todo >> is not a11y
			val now = Calendar.getInstance()
			val departureTime = Calendar.getInstance().apply {
				set(Calendar.HOUR_OF_DAY, departure.time.Hour.toInt())
				set(Calendar.MINUTE, departure.time.Minute.toInt())
				set(Calendar.SECOND, departure.time.Second.toInt())
				// todo zone
				roll(Calendar.DAY_OF_MONTH, departure.time.DayOffset.toInt())
			}
			var duration = departureTime.timeInMillis - now.timeInMillis
			val hours = duration / (60 * 60 * 1000)
			duration %= (60 * 60 * 1000)
			val minutes = duration / (60 * 1000)
			duration %= (60 * 1000)
			holder?.departureTime?.text = when (departure.status.toInt()) { // todo(i18n) plurals
				0 -> {
					"in " +
									if (hours > 0) {
										"$hours h "
									} else {
										""
									} + "$minutes min"
				}
				1 -> "momentarily"
				2 -> "now"
				3 -> "departed"
				else -> ""
			}
		}
	}
}

class BimbaDeparturesAdapter(
	private val inflater: LayoutInflater,
	private val context: Context?,
	private var departures: List<Departure>,
	private val onClickListener: ((Departure) -> Unit)
) :
	RecyclerView.Adapter<BimbaDepartureViewHolder>() {

	private var departuresPositions: MutableMap<String, Int> = HashMap()

	init {
		departures = departures.map { // fixme (!!) does szczanieckiej not populate departure.vehicle.(line,headsign)?
			Departure(
				it.ID, it.line, it.headsign, it.time, it.status, it.isRealtime,
				it.stopOrder, Vehicle(
					it.vehicle.ID,
					it.vehicle.Position,
					it.vehicle.Capabilities,
					it.vehicle.Speed,
					it.line,
					it.headsign,
					it.vehicle.CongestionLevel,
					it.vehicle.OccupancyStatus
				),
				it.boarding)
		}
		departures.forEachIndexed { i, departure ->
			departuresPositions[departure.ID] = i
		}
	}

	override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BimbaDepartureViewHolder {
		val rowView = inflater.inflate(R.layout.departure, parent, false)
		return BimbaDepartureViewHolder(rowView)
	}

	override fun onBindViewHolder(holder: BimbaDepartureViewHolder, position: Int) {
		BimbaDepartureViewHolder.bind(departures[position], holder, context, onClickListener)
	}

	override fun getItemCount(): Int = departures.size

	fun get(ID: String): Departure? {
		val position = departuresPositions[ID]
		return if (position == null) {
			null
		} else {
			departures[position]
		}
	}

	fun update(items: List<Departure>) {
		val newPositions: MutableMap<String, Int> = HashMap()
		items.forEachIndexed { i, departure ->
			newPositions[departure.ID] = i
		}
//		// fixme jumps
//		departures.minus(items.toSet()).forEach {
//			notifyItemRemoved(departuresPositions[it.ID]!!)
//		}
//		items.minus(departures.toSet()).forEach {
//			notifyItemInserted(newPositions[it.ID]!!)
//		}
//		items.intersect(departures.toSet()).forEach {
//			notifyItemChanged(newPositions[it.ID]!!)
//		}
		departures = items.map { // fixme (!!)
			Departure(
				it.ID, it.line, it.headsign, it.time, it.status, it.isRealtime,
				it.stopOrder, Vehicle(
					it.vehicle.ID,
					it.vehicle.Position,
					it.vehicle.Capabilities,
					it.vehicle.Speed,
					it.line,
					it.headsign,
					it.vehicle.CongestionLevel,
					it.vehicle.OccupancyStatus
				),
				it.boarding)
		}
		departuresPositions = newPositions
		notifyDataSetChanged()
	}
}

class ModalBottomSheet(private var departure: Departure) : BottomSheetDialogFragment() {
	companion object {
		const val TAG = "ModalBottomSheet"
	}

	private var cancelCallback: (() -> Unit)? = null

	fun setOnCancel(callback: () -> Unit) {
		cancelCallback = callback
	}

	override fun onCancel(dialog: DialogInterface) {
		super.onCancel(dialog)
		cancelCallback?.let { it() }
	}

	fun departureID(): String {
		return departure.ID
	}

	fun update(departure: Departure) {
		this.departure = departure
		this.view?.let { setContent(it) }
	}

	private fun setContent(view: View) {
		var timeText = "at ${departure.time.Hour.toString().padStart(2, '0')}:${
			departure.time.Minute.toString().padStart(2, '0')
		}"
		if (departure.isRealtime) {
			timeText += ":${departure.time.Second.toString().padStart(2, '0')}"
		}
		view.apply {
			findViewById<TextView>(R.id.time).text = timeText

			findViewById<ImageView>(R.id.rt_icon).apply {
				visibility = if (departure.isRealtime) {
					View.VISIBLE
				} else {
					View.GONE
				}
			}
			findViewById<ImageView>(R.id.wheelchair_icon).apply {
				visibility = if (departure.vehicle.let {
						it.getCapability(Vehicle.Capability.LOW_FLOOR) || it.getCapability(Vehicle.Capability.LOW_ENTRY) || it.getCapability(
							Vehicle.Capability.RAMP
						)
					}) {
					View.VISIBLE
				} else {
					View.GONE
				}
			}

			findViewById<TextView>(R.id.line).apply {
				contentDescription = "${departure.line.name} towards ${departure.headsign}"
				text = "${departure.line.name} » ${departure.headsign}"
			}

			findViewById<TextView>(R.id.boarding_text).apply {
				text = if (departure.boarding.and(0b1010u) != (0b0).toUByte()) {
					"on demand"
				} else if (departure.boarding.and(0b0101u) != (0b0).toUByte()) {
					"no boarding"
				} else {
					"can board"
				}
			}
			findViewById<TextView>(R.id.speed_text).apply {
				// todo units
				val speed = departure.vehicle.Speed * 1.703
				text = "%.3f Vl".format(speed)
			}
			findViewById<TextView>(R.id.congestion_text).apply {
				text = when (departure.vehicle.CongestionLevel.toUInt()) {
					0u -> "unknown"
					1u -> "smooth traffic"
					2u -> "stop and go"
					3u -> "congestion"
					4u -> "severe jams"
					else -> TODO("throw invalid congestion")
				}
			}
			findViewById<TextView>(R.id.occupancy_text).apply {
				text = when (departure.vehicle.OccupancyStatus.toUInt()) {
					0u -> "unknown"
					1u -> "empty"
					2u -> "many seats"
					3u -> "few seats"
					4u -> "standing only"
					5u -> "crowded"
					6u -> "full"
					7u -> "won’t accept passengers"  // todo shorten
					else -> TODO("throw invalid congestion")
				}
			}

			findViewById<ImageView>(R.id.ac).visibility =
				if (departure.vehicle.getCapability(Vehicle.Capability.AC)) {
					View.VISIBLE
				} else {
					View.GONE
				}
			findViewById<ImageView>(R.id.bike).visibility =
				if (departure.vehicle.getCapability(Vehicle.Capability.BIKE)) {
					View.VISIBLE
				} else {
					View.GONE
				}
			findViewById<ImageView>(R.id.voice).visibility =
				if (departure.vehicle.getCapability(Vehicle.Capability.VOICE)) {
					View.VISIBLE
				} else {
					View.GONE
				}
			findViewById<ImageView>(R.id.ticket).visibility =
				if (departure.vehicle.let {
						it.getCapability(Vehicle.Capability.TICKET_DRIVER) || it.getCapability(Vehicle.Capability.TICKET_MACHINE)
					}) {
					View.VISIBLE
				} else {
					View.GONE
				}
			findViewById<ImageView>(R.id.usb).visibility =
				if (departure.vehicle.getCapability(Vehicle.Capability.USB_CHARGING)) {
					View.VISIBLE
				} else {
					View.GONE
				}
			findViewById<MapView>(R.id.map).let { map ->
				if (departure.vehicle.Position.isZero()) {
					map.visibility = View.GONE
					return@let
				}
				map.controller.apply {
					setZoom(19.0f.toDouble())
					setCenter(
						GeoPoint(
							departure.vehicle.location().latitude,
							departure.vehicle.location().longitude
						)
					)
				}

				map.overlays.removeAll { marker ->
					marker is Marker
				}
				val marker = Marker(map).apply {
					position =
						GeoPoint(departure.vehicle.location().latitude, departure.vehicle.location().longitude)
					setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
					icon = context?.let { ctx -> departure.vehicle.icon(ctx, 2f) } // fixme colour?
					setOnClickListener {}
				}
				map.overlays.add(marker)
				map.invalidate()
			}
		}
	}

	@SuppressLint("ClickableViewAccessibility")
	override fun onCreateView(
		inflater: LayoutInflater,
		container: ViewGroup?,
		savedInstanceState: Bundle?
	): View {
		val content = inflater.inflate(R.layout.departure_bottom_sheet, container, false)

		content.apply {
			findViewById<MapView>(R.id.map).let { map ->
				map.setTileSource(TileSourceFactory.MAPNIK)
				if (((context?.resources?.configuration?.uiMode ?: UI_MODE_NIGHT_UNDEFINED)
									and UI_MODE_NIGHT_MASK) == UI_MODE_NIGHT_YES
				) {
					map.overlayManager.tilesOverlay.setColorFilter(TilesOverlay.INVERT_COLORS)
				}
				map.zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
				map.setOnTouchListener { _, _ ->  true}
				map.setMultiTouchControls(true)
				map.overlays.add(RotationGestureOverlay(map).apply { isEnabled = true })
			}

			setContent(this)

			(dialog as BottomSheetDialog).behavior.peekHeight = dpToPixelI(180f)

			return content
		}
	}
}