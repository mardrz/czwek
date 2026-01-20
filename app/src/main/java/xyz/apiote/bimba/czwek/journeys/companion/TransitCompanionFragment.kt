package xyz.apiote.bimba.czwek.journeys.companion

import androidx.fragment.app.viewModels
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import xyz.apiote.bimba.czwek.R

class TransitCompanionFragment : Fragment() {

	companion object {
		fun newInstance() = TransitCompanionFragment()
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
}