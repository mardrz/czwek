// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.data.exceptions

import xyz.apiote.bimba.czwek.api.Error
import xyz.apiote.bimba.czwek.data.FeedInfoFlowItem
import xyz.apiote.bimba.czwek.data.ResultFlowItem

abstract class BimbaException(override val message: String?, override val cause: Error) :
	Exception(message, cause), FeedInfoFlowItem, ResultFlowItem {
	abstract fun isReportable(): Boolean

	companion object {
		fun showDialog(exceptions: List<BimbaException>) {
			TODO("Not yet implemented")
		}
	}
}