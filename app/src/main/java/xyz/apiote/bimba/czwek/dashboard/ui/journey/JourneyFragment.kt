// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.dashboard.ui.journey

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import xyz.apiote.bimba.czwek.databinding.FragmentJourneyBinding
import xyz.apiote.bimba.czwek.journeys.JourneysActivity
import xyz.apiote.bimba.czwek.repo.ChangeOption
import xyz.apiote.bimba.czwek.repo.Place
import xyz.apiote.bimba.czwek.repo.Position
import xyz.apiote.bimba.czwek.repo.Stop

class JourneyFragment : Fragment() {

	private var _binding: FragmentJourneyBinding? = null
	private val binding get() = _binding!!

	override fun onCreateView(
		inflater: LayoutInflater,
		container: ViewGroup?,
		savedInstanceState: Bundle?
	): View {
		val journeyViewModel =
			ViewModelProvider(this)[JourneyViewModel::class.java]

		_binding = FragmentJourneyBinding.inflate(inflater, container, false)
		val root: View = binding.root

		val intent = JourneysActivity.getIntent(
			requireContext(),
			Place(
				Stop("", "", "", "", "", Position(0.0, 0.0), emptyList<ChangeOption>(), ""),
				52.402815,
				16.911795
			),
			Place(
				Stop("", "", "", "", "", Position(0.0, 0.0), emptyList<ChangeOption>(), ""),
				52.445433,
				17.079231
			)
		)
		startActivity(intent)

		return root
	}

	override fun onDestroyView() {
		super.onDestroyView()
		_binding = null
	}
}