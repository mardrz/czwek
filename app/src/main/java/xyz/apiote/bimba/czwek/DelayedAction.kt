// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek

import android.os.Handler
import android.os.Looper

class DelayedAction {
	private val handler = Handler(Looper.getMainLooper())
	private var workRunnable = Runnable {}

	fun delay(f: () -> Unit) {
		handler.removeCallbacks(workRunnable)
		workRunnable = Runnable {
			f()
		}
		handler.postDelayed(workRunnable, 750)

	}
}