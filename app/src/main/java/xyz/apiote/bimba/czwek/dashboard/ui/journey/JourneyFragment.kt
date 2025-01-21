// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.dashboard.ui.journey

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.RectF
import android.graphics.drawable.LayerDrawable
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.Spanned
import android.text.TextWatcher
import android.text.style.ImageSpan
import android.util.Log
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.MotionEvent.ACTION_UP
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.chip.ChipDrawable
import com.google.android.material.textfield.TextInputEditText
import xyz.apiote.bimba.czwek.R
import xyz.apiote.bimba.czwek.dashboard.DashboardViewModel
import xyz.apiote.bimba.czwek.dashboard.MainActivity
import xyz.apiote.bimba.czwek.databinding.FragmentJourneyBinding
import xyz.apiote.bimba.czwek.dpToPixelI
import xyz.apiote.bimba.czwek.journeys.JourneysActivity
import xyz.apiote.bimba.czwek.repo.Place
import xyz.apiote.bimba.czwek.search.ResultsActivity

class JourneyFragment : Fragment(), LocationListener {
	companion object {
		const val PLACE_KEY = "PLACE"
	}

	private var _binding: FragmentJourneyBinding? = null
	private val binding get() = _binding!!

	private lateinit var dashboard: MainActivity
	private var hereChipRequester: String? = null
	private var searchRequester: String? = null

	private val activityLauncher =
		registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
			val place = if (Build.VERSION.SDK_INT > Build.VERSION_CODES.TIRAMISU) {
				it.data?.extras?.getParcelable(PLACE_KEY, Place::class.java)
			} else {
				@Suppress("DEPRECATION")
				it.data?.extras?.getParcelable(PLACE_KEY)
			}
			place?.let {
				dashboard.viewModel.set(searchRequester!!, it)
			}
		}

	override fun onCreateView(
		inflater: LayoutInflater,
		container: ViewGroup?,
		savedInstanceState: Bundle?
	): View {
		val journeyViewModel =
			ViewModelProvider(this)[JourneyViewModel::class.java]

		// TODO separate layout: two columns for horizontal

		_binding = FragmentJourneyBinding.inflate(inflater, container, false)
		val root: View = binding.root

		dashboard.viewModel.textInputs[DashboardViewModel.ORIGIN_KEY] = binding.origin
		dashboard.viewModel.textInputs[DashboardViewModel.DEST_KEY] = binding.destination

		ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, windowInsets ->
			val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
			binding.originInput.updatePadding(left = insets.left, right = insets.right)
			binding.originInput.updateLayoutParams<ViewGroup.MarginLayoutParams> {
				topMargin = insets.top + dpToPixelI(16f)
				windowInsets.displayCutout?.safeInsetLeft?.let {
					leftMargin = it + dpToPixelI(16f)
				}
				windowInsets.displayCutout?.safeInsetRight?.let {
					rightMargin = it + dpToPixelI(16f)
				}
			}
			binding.originSuggestions.updatePadding(left = insets.left, right = insets.right)
			binding.originSuggestions.updateLayoutParams<ViewGroup.MarginLayoutParams> {
				windowInsets.displayCutout?.safeInsetLeft?.let {
					leftMargin = it + dpToPixelI(16f)
				}
				windowInsets.displayCutout?.safeInsetRight?.let {
					rightMargin = it + dpToPixelI(16f)
				}
			}
			binding.destinationInput.updatePadding(left = insets.left, right = insets.right)
			binding.destinationInput.updateLayoutParams<ViewGroup.MarginLayoutParams> {
				windowInsets.displayCutout?.safeInsetLeft?.let {
					leftMargin = it + dpToPixelI(16f)
				}
				windowInsets.displayCutout?.safeInsetRight?.let {
					rightMargin = it + dpToPixelI(16f)
				}
			}
			binding.destinationSuggestions.updatePadding(left = insets.left, right = insets.right)
			binding.destinationSuggestions.updateLayoutParams<ViewGroup.MarginLayoutParams> {
				windowInsets.displayCutout?.safeInsetLeft?.let {
					leftMargin = it + dpToPixelI(16f)
				}
				windowInsets.displayCutout?.safeInsetRight?.let {
					rightMargin = it + dpToPixelI(16f)
				}
			}
			windowInsets
		}

		dashboard = activity as MainActivity

		dashboard.hideBadge()
		chipifyOrigin(dashboard.viewModel.data[DashboardViewModel.ORIGIN_KEY]!!.value)
		chipifyDestination(dashboard.viewModel.data[DashboardViewModel.DEST_KEY]!!.value)

		binding.originChipHere.setOnClickListener {
			setHere(DashboardViewModel.ORIGIN_KEY)
		}

		binding.destinationChipHere.setOnClickListener {
			setHere(DashboardViewModel.DEST_KEY)
		}

		binding.goButton.isEnabled =
			dashboard.viewModel.data[DashboardViewModel.ORIGIN_KEY]!!.value != null && dashboard.viewModel.data[DashboardViewModel.DEST_KEY]!!.value != null

		binding.goButton.setOnClickListener {
			val intent = JourneysActivity.getIntent(
				requireContext(),
				dashboard.viewModel.data[DashboardViewModel.ORIGIN_KEY]!!.value!!,
				dashboard.viewModel.data[DashboardViewModel.DEST_KEY]!!.value!!,
			)
			startActivity(intent)
		}

		dashboard.viewModel.data[DashboardViewModel.ORIGIN_KEY]!!.observe(viewLifecycleOwner) {
			chipifyOrigin(it)
		}

		dashboard.viewModel.data[DashboardViewModel.DEST_KEY]!!.observe(viewLifecycleOwner) {
			chipifyDestination(it)
		}

		binding.origin.setOnKeyListener { v, keyCode, event ->
			when (keyCode) {
				KeyEvent.KEYCODE_ENTER -> {
					if (event.action == KeyEvent.ACTION_UP) {
						searchText(DashboardViewModel.ORIGIN_KEY)
						true
					} else {
						false
					}
				}

				else -> false
			}
		}

		binding.destination.setOnKeyListener { v, keyCode, event ->
			when (keyCode) {
				KeyEvent.KEYCODE_ENTER -> {
					if (event.action == KeyEvent.ACTION_UP) {
						searchText(DashboardViewModel.DEST_KEY)
						true
					} else {
						false
					}
				}

				else -> false
			}
		}

		binding.origin.addTextChangedListener(object : TextWatcher {
			override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

			override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

			override fun afterTextChanged(s: Editable?) {
				if (s.isNullOrBlank()) {
					dashboard.viewModel.spans[DashboardViewModel.ORIGIN_KEY] = ""
					binding.goButton.isEnabled = false
					return
				}
				binding.goButton.isEnabled =
					s.toString().replace(dashboard.viewModel.spans[DashboardViewModel.ORIGIN_KEY]!!, "") == "" && isDestinationClean()

				// todo if searchText looks like coordinates or a plus code (short, long, compound) -> suggest it
			}
		})

		binding.destination.addTextChangedListener(object : TextWatcher {
			override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

			override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

			override fun afterTextChanged(s: Editable?) {
				if (s.isNullOrBlank()) {
					dashboard.viewModel.spans[DashboardViewModel.DEST_KEY] = ""
					binding.goButton.isEnabled = false
					return
				}
				binding.goButton.isEnabled =
					s.toString().replace(dashboard.viewModel.spans[DashboardViewModel.DEST_KEY]!!, "") == "" && isOriginClean()

				// todo if searchText looks like coordinates or a plus code (short, long, compound) -> suggest it
			}
		})

		return root
	}

	fun searchText(source: String) {
		// TODO or coordinates intent
		searchRequester = source
		activityLauncher.launch(
			ResultsActivity.getIntent(
				requireContext(),
				ResultsActivity.Mode.MODE_SEARCH,
				dashboard.viewModel.textInputs[source]!!.text.toString().replace(dashboard.viewModel.spans[source]!!, ""),
				true
			)
		)
	}

	private fun isOriginClean(): Boolean = binding.origin.text.toString().let {
		it.replace(dashboard.viewModel.spans[DashboardViewModel.ORIGIN_KEY]!!, "") == "" && it != ""
	}

	private fun isDestinationClean(): Boolean = binding.destination.text.toString().let {
		it.replace(dashboard.viewModel.spans[DashboardViewModel.DEST_KEY]!!, "") == "" && it != ""
	}

	private fun chipifyOrigin(place: Place?) {
		val source = DashboardViewModel.ORIGIN_KEY
		val otherSource = DashboardViewModel.otherSource(source)
		if (place != null) {
			chipify(place, dashboard.viewModel.textInputs[source]!!)
			dashboard.viewModel.spans[source] = place.shortString()
			if (dashboard.viewModel.data[otherSource]!!.value != null && isDestinationClean()) {
				binding.goButton.isEnabled = true
			}
		}
	}

	private fun chipifyDestination(place: Place?) {
		val source = DashboardViewModel.DEST_KEY
		val otherSource = DashboardViewModel.otherSource(source)
		if (place != null) {
			chipify(place, dashboard.viewModel.textInputs[source]!!)
			dashboard.viewModel.spans[source] = place.shortString()
			if (dashboard.viewModel.data[otherSource]!!.value != null && isOriginClean()) {
				binding.goButton.isEnabled = true
			}
		}
	}

	private fun chipify(place: Place, textView: TextInputEditText) {
		val text = place.shortString()
		textView.setText(text)
		var chip: ChipDrawable? = ChipDrawable.createFromResource(requireContext(), R.xml.journey_chip)
		chip!!.text = text
		val ld = LayerDrawable(arrayOf(chip)).apply {
			setLayerInset(0, dpToPixelI(4f), 0, dpToPixelI(4f), 0)
			setBounds(0, 0, chip.intrinsicWidth, chip.intrinsicHeight)
		}
		val span = ImageSpan(ld)
		textView.text?.setSpan(span, 0, text.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
		@SuppressLint("ClickableViewAccessibility")
		textView.setOnTouchListener { v, e ->
			v.performClick()
			if (chip != null) {
				val chipContentRect = RectF()
				val chipCloseRect = RectF()
				chip!!.getChipTouchBounds(chipContentRect)
				chip!!.getCloseIconTouchBounds(chipCloseRect)
				if (e.x > textView.totalPaddingLeft && e.x < textView.totalPaddingLeft + chipContentRect.right
					&& e.y > textView.totalPaddingTop && e.y < textView.totalPaddingTop + chipContentRect.bottom
				) {
					if (e.action == ACTION_UP) {
						// TODO popup
						Log.i("Touch", "content")
					}
					true
				} else if (e.x > textView.totalPaddingLeft + chipContentRect.right && e.x < textView.totalPaddingLeft + chipCloseRect.right
					&& e.y > textView.totalPaddingTop && e.y < textView.totalPaddingTop + chipCloseRect.bottom
				) {
					if (e.action == ACTION_UP) {
						textView.setText("")
						chip = null
					}
					true
				} else {
					false
				}
			} else {
				false
			}
		}
	}

	private fun setHere(source: String) {
		hereChipRequester = source
		if (dashboard.onGpsClicked(this)) {
			try {
				val locationManager =
					requireContext().getSystemService(Context.LOCATION_SERVICE) as LocationManager
				locationManager.requestLocationUpdates(
					LocationManager.GPS_PROVIDER, 1000 * 60 * 10, 100f, this
				)
				locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
					?.let { onLocationChanged(it) }
			} catch (_: SecurityException) {
				Log.wtf(
					"locate",
					"this shouldn’t happen because we don’t run this without location permission"
				)
			}
		}
	}

	override fun onDestroyView() {
		super.onDestroyView()
		_binding = null
	}

	override fun onLocationChanged(location: Location) {
		hereChipRequester?.let { dashboard.viewModel.set(it, Place(location.latitude, location.longitude)) }
		hereChipRequester = null
	}
}