// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.dashboard.ui.journey

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class JourneyViewModel : ViewModel() {

	private val _text = MutableLiveData<String>().apply {
		value = "This is voyage Fragment"
	}
	val text: LiveData<String> = _text

}
