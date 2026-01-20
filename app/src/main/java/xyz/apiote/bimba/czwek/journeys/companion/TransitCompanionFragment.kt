// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.journeys.companion

import android.location.Location
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import xyz.apiote.bimba.czwek.R
import xyz.apiote.bimba.czwek.data.traffic.Place
import xyz.apiote.bimba.czwek.repo.StopTime

class TransitCompanionFragment(
	val origin: Place,
	val intermediateStops: List<StopTime>,
	val destination: Place
) : Fragment(), CompanionFragment {

	companion object {
		fun newInstance(origin: Place, intermediateStops: List<StopTime>, destination: Place) =
			TransitCompanionFragment(origin, intermediateStops, destination)
	}

	private val viewModel: TransitCompanionViewModel by viewModels()

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)

		// TODO: Use the ViewModel
	}

	override fun onCreateView(
		inflater: LayoutInflater, container: ViewGroup?,
		savedInstanceState: Bundle?
	): View {
		return inflater.inflate(R.layout.fragment_transit_companion, container, false)
	}

	override fun onLocationChanged(location: Location) {
		TODO("Not yet implemented")
	}
}