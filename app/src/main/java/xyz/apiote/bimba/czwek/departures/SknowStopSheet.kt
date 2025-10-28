// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.departures

import android.os.Bundle
import android.util.Log
import android.util.Log.v
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.channels.SendChannel
import kotlinx.coroutines.launch
import xyz.apiote.bimba.czwek.R
import xyz.apiote.bimba.czwek.data.sknow.InfrastructureDistortion
import xyz.apiote.bimba.czwek.data.sknow.InfrastructureDistortionID
import xyz.apiote.bimba.czwek.data.sknow.Stop
import xyz.apiote.bimba.czwek.data.sknow.StopResponse
import xyz.apiote.bimba.czwek.data.sknow.StopUpdate
import java.time.ZonedDateTime

class SknowStopSheet(
	val stops: ReceiveChannel<StopResponse>,
	val updates: SendChannel<StopUpdate>
) :
	BottomSheetDialogFragment() {
	private var stop: Stop? = null
	private var stopUpdate: StopUpdate = StopUpdate.empty()

	private var resetButton: MaterialButton? = null
	private var applyButton: MaterialButton? = null

	private var buttonWastebasketFull: MaterialButton? = null
	private var buttonWastebasketBroken: MaterialButton? = null

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)

		MainScope().launch {
			receiveUpdates()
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
				applyStopToView()
			}
			applyButton = findViewById<MaterialButton>(R.id.button_save)
			applyButton?.isEnabled = false
			applyButton?.setOnClickListener {
				MainScope().launch {
					stopUpdate = stopUpdate.copy(skidderID = "TODO", t = ZonedDateTime.now())
					updates.send(stopUpdate)
					stopUpdate = StopUpdate.empty()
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
		}
		// TODO on button clicks
		return content
	}

	private fun onInfraClick(value: Boolean, kind: InfrastructureDistortionID) {
		applyButton?.isEnabled = true
		val infra = stopUpdate.infrastructure.toMutableList()
		infra.apply {
			removeIf { it.kind == kind }
			add(InfrastructureDistortion(value, kind))
			stopUpdate = stopUpdate.copy(infrastructure = infra)
		}

	}

	override fun onResume() {
		super.onResume()
		applyStopToView()
	}

	private fun applyStopToView() {
		buttonWastebasketFull?.isChecked =
			if (stop?.infrastructure?.contains(InfrastructureDistortionID.BIN_FULL) ?: false) {
				true
			} else {
				false
			}
	}

	private suspend fun receiveUpdates() {
		for (stop in stops) {
			Log.i("sknow", "received: ${stop}")
			when (stop) {
				is Stop -> {
					this.stop = stop
					applyStopToView()
				}
				// TODO error, success
			}
		}
	}
}