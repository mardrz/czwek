// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.dashboard.ui.home

import android.os.Bundle
import android.os.CountDownTimer
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.search.SearchView.TransitionState
import xyz.apiote.bimba.czwek.dashboard.MainActivity
import xyz.apiote.bimba.czwek.databinding.FragmentHomeBinding
import xyz.apiote.bimba.czwek.dpToPixelI
import xyz.apiote.bimba.czwek.search.BimbaResultsAdapter
import xyz.apiote.bimba.czwek.units.Millisecond
import xyz.apiote.bimba.czwek.units.Second

class HomeFragment : Fragment() {
	private var _binding: FragmentHomeBinding? = null
	private val binding get() = _binding!!

	private lateinit var adapter: BimbaResultsAdapter
	private lateinit var favouritesAdapter: BimbaFavouritesAdapter
	private lateinit var viewModel: HomeViewModel

	private val countdown =
		object : CountDownTimer(Millisecond(Second(60)).millis, Millisecond(Second(10)).millis) {
			override fun onTick(millisUntilFinished: Long) {
			}

			override fun onFinish() {
				refreshDepartures()
			}
		}

	override fun onCreateView(
		inflater: LayoutInflater,
		container: ViewGroup?,
		savedInstanceState: Bundle?
	): View {
		_binding = FragmentHomeBinding.inflate(inflater, container, false)

		viewModel =
			ViewModelProvider(this)[HomeViewModel::class.java]
		viewModel.queryables.observe(viewLifecycleOwner) {
			adapter.feedsSettings = viewModel.feedsSettings
			adapter.feeds = viewModel.feeds
			adapter.update(it)
		}
		viewModel.favourites.observe(viewLifecycleOwner) {
			favouritesAdapter.updateFavourites(it)
		}
		viewModel.departures.observe(viewLifecycleOwner) {
			favouritesAdapter.updateDepartures(it)
		}

		countdown.start()

		binding.searchView.setupWithSearchBar(binding.searchBar)

		val onBackPressedCallback = object :
			OnBackPressedCallback(binding.searchView.currentTransitionState == TransitionState.SHOWN) {
			override fun handleOnBackPressed() {
				binding.searchBar.collapse(binding.searchView)
			}
		}
		activity?.onBackPressedDispatcher?.addCallback(onBackPressedCallback)
		binding.searchView.addTransitionListener { _, _, newState ->
			onBackPressedCallback.isEnabled = when (newState) {
				TransitionState.SHOWN -> true
				TransitionState.HIDDEN -> false
				else -> false
			}
			if (newState === TransitionState.HIDING) {
				adapter.update(listOf())
			}
		}

		binding.searchBar.setNavigationOnClickListener {
			(context as MainActivity).onNavigationClicked()
		}
		binding.suggestionsRecycler.layoutManager = LinearLayoutManager(activity)
		adapter = BimbaResultsAdapter(layoutInflater, activity, listOf())
		binding.suggestionsRecycler.adapter = adapter

		binding.searchView.editText.addTextChangedListener(
			viewModel.SearchBarWatcher(requireContext())
		)
		binding.searchView.editText.setOnKeyListener { v, keyCode, event ->
			when (keyCode) {
				KeyEvent.KEYCODE_ENTER -> {
					if (event.action == KeyEvent.ACTION_UP) {
						(context as MainActivity).onSearchClicked((v as TextView).text)
						true
					} else {
						false
					}
				}

				else -> false
			}
		}

		binding.floatingActionButton.setOnClickListener {
			(context as MainActivity).onGpsClicked(this)
		}

		ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, windowInsets ->
			val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
			binding.floatingActionButton.updateLayoutParams<ViewGroup.MarginLayoutParams> {
				rightMargin = insets.right + dpToPixelI(16f)
			}
			binding.searchBar.updateLayoutParams<ViewGroup.MarginLayoutParams> {
				rightMargin = insets.right + dpToPixelI(8f)
				leftMargin = insets.left + dpToPixelI(8f)
				topMargin = insets.top + dpToPixelI(8f)
			}
			binding.suggestionsRecycler.updatePadding(left = insets.left, right = insets.right)
			windowInsets.displayCutout?.safeInsetLeft?.let {
				binding.suggestionsRecycler.updateLayoutParams<ViewGroup.MarginLayoutParams> {
					leftMargin = it
				}
			}
			windowInsets
		}

		binding.favourites.layoutManager = LinearLayoutManager(context)
		favouritesAdapter = BimbaFavouritesAdapter(listOf(), listOf(), layoutInflater, requireContext())
		binding.favourites.adapter = favouritesAdapter

		viewModel.getFavourites(requireContext())

		return binding.root
	}

	fun refreshDepartures() {
		viewModel.getDepartures(requireContext())
		countdown.start()
	}

	override fun onResume() {
		super.onResume()
		viewModel.getFavourites(requireContext())
	}

	override fun onDestroyView() {
		super.onDestroyView()
		_binding = null
		countdown.cancel()
	}
}
