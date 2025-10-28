// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.departures

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.channels.SendChannel
import kotlinx.coroutines.launch
import xyz.apiote.bimba.czwek.R
import xyz.apiote.bimba.czwek.data.sknow.InfrastructureDistortion
import xyz.apiote.bimba.czwek.data.sknow.InfrastructureDistortionID
import xyz.apiote.bimba.czwek.data.sknow.StopResponse
import xyz.apiote.bimba.czwek.data.sknow.StopUpdate
import java.time.ZonedDateTime

class SknowStopSheet(
	val stops: ReceiveChannel<StopResponse>,
	val updates: SendChannel<StopUpdate>,
	val viewModel: DeparturesViewModel
) :
	BottomSheetDialogFragment() {
	private var resetButton: MaterialButton? = null
	private var applyButton: MaterialButton? = null

	private var buttonWastebasketFull: MaterialButton? = null
	private var buttonWastebasketBroken: MaterialButton? = null
	private var buttonShelterBroken: MaterialButton? = null
	private var buttonBenchBroken: MaterialButton? = null
	private var buttonTimetableBroken: MaterialButton? = null
	private var buttonTimetableMissing: MaterialButton? = null
	private var buttonRtidBroken: MaterialButton? = null

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)

		MainScope().launch {
			receiveUpdates(context)
		}
	}

	override fun onCreateView(
		inflater: LayoutInflater,
		container: ViewGroup?,
		savedInstanceState: Bundle?
	): View? {
		val content = inflater.inflate(R.layout.sheet_sknow_stop, container, false)
		content.apply {
			resetButton = findViewById<MaterialButton>(R.id.button_reset)
			resetButton?.setOnClickListener {
				Log.i("sknow", "reset: stop ${viewModel.stopResponse}")
				applyStopToView()
			}
			applyButton = findViewById<MaterialButton>(R.id.button_save)
			applyButton?.isEnabled = false
			applyButton?.setOnClickListener {
				MainScope().launch {
					viewModel.stopUpdate = viewModel.stopUpdate.copy(SkidderID = "TODO", T = ZonedDateTime.now().toEpochSecond())
					updates.send(viewModel.stopUpdate)
					viewModel.stopUpdate = StopUpdate.empty()
					applyButton?.isEnabled = false
				}
			}

			buttonWastebasketFull = findViewById<MaterialButton>(R.id.wastebasket_full)
			buttonWastebasketFull?.setOnClickListener { v ->
				onInfraClick((v as MaterialButton).isChecked, InfrastructureDistortionID.BIN_FULL)
			}
			buttonWastebasketBroken = findViewById<MaterialButton>(R.id.wastebasket_broken)
			buttonWastebasketBroken?.setOnClickListener { v ->
				onInfraClick((v as MaterialButton).isChecked, InfrastructureDistortionID.BIN_BROKEN)
			}
			buttonShelterBroken = findViewById<MaterialButton>(R.id.shelter_broken)
			buttonShelterBroken?.setOnClickListener { v ->
				onInfraClick((v as MaterialButton).isChecked, InfrastructureDistortionID.SHELTER_BROKEN)
			}
			buttonTimetableBroken = findViewById<MaterialButton>(R.id.timetable_broken)
			buttonTimetableBroken?.setOnClickListener { v ->
				onInfraClick((v as MaterialButton).isChecked, InfrastructureDistortionID.TIMETABLE_BROKEN)
			}
			buttonTimetableMissing = findViewById<MaterialButton>(R.id.timetable_missing)
			buttonTimetableMissing?.setOnClickListener { v ->
				onInfraClick((v as MaterialButton).isChecked, InfrastructureDistortionID.TIMETABLE_MISSING)
			}
			buttonRtidBroken = findViewById<MaterialButton>(R.id.rtid_broken)
			buttonRtidBroken?.setOnClickListener { v ->
				onInfraClick(
					(v as MaterialButton).isChecked,
					InfrastructureDistortionID.RTID_NOT_FUNCTIONING
				)
			}
		}
		return content
	}

	private fun onInfraClick(value: Boolean, kind: InfrastructureDistortionID) {
		applyButton?.isEnabled = true
		val infra = viewModel.stopUpdate.Infrastructure.toMutableList()
		infra.apply {
			removeIf { it.Kind == kind }
			add(InfrastructureDistortion(value, kind))
			viewModel.stopUpdate = viewModel.stopUpdate.copy(Infrastructure = infra)
		}

	}

	override fun onResume() {
		super.onResume()
		// TODO start sknow if not started
		applyStopToView()
	}

	private fun applyStopToView() {
		buttonWastebasketFull?.isChecked =
			if (viewModel.stopResponse?.Infrastructure?.contains(InfrastructureDistortionID.BIN_FULL) ?: false) {
				true
			} else {
				false
			}
		buttonWastebasketBroken?.isChecked =
			if (viewModel.stopResponse?.Infrastructure?.contains(InfrastructureDistortionID.BIN_BROKEN) ?: false) {
				true
			} else {
				false
			}
		buttonShelterBroken?.isChecked =
			if (viewModel.stopResponse?.Infrastructure?.contains(InfrastructureDistortionID.SHELTER_BROKEN)
					?: false
			) {
				true
			} else {
				false
			}
		buttonBenchBroken?.isChecked =
			if (viewModel.stopResponse?.Infrastructure?.contains(InfrastructureDistortionID.BENCH_BROKEN)
					?: false
			) {
				true
			} else {
				false
			}
		buttonTimetableBroken?.isChecked =
			if (viewModel.stopResponse?.Infrastructure?.contains(InfrastructureDistortionID.TIMETABLE_BROKEN)
					?: false
			) {
				true
			} else {
				false
			}
		buttonTimetableMissing?.isChecked =
			if (viewModel.stopResponse?.Infrastructure?.contains(InfrastructureDistortionID.TIMETABLE_MISSING)
					?: false
			) {
				true
			} else {
				false
			}
		buttonRtidBroken?.isChecked =
			if (viewModel.stopResponse?.Infrastructure?.contains(InfrastructureDistortionID.RTID_NOT_FUNCTIONING)
					?: false
			) {
				true
			} else {
				false
			}
	}

	@OptIn(DelicateCoroutinesApi::class)
	private suspend fun receiveUpdates(context: Context?) {
		for (stop in stops) {
			Log.i("sknow", "received: ${stop}")
			if (stop.ErrorMessage != "") {
				applyButton?.isEnabled = true
				Toast.makeText(
					context,
					getString(R.string.error_sending_update, stop.ErrorMessage), Toast.LENGTH_LONG
				).show()
			} else if (stop.Infrastructure.isEmpty() && stop.Works.isEmpty() && stop.Disturbance == null) {
				Toast.makeText(context, R.string.update_sent, Toast.LENGTH_LONG).show()
			} else {
				viewModel.stopResponse = stop
				// TODO add to alerts
				applyStopToView()
			}
			Log.i("sknow", "waiting for next message")
			/*
			for (response in d) {
				when (response) {
					is StopResponseMessage -> {
						Log.i("sknow", "response is Response")
						// TODO show update error
						// TODO show update success
					}

					is Stop -> {
						Log.i("sknow", "response is Stop")
						_departures.value?.let { currentDepartures ->
							currentDepartures.alerts
								.filter { it.source != AlertSource.SKNOW }
								.toMutableList()
								.add(Alert(response, context))
							_departures.value = currentDepartures
						}
					}
				}
			 */
		}
	}
}