// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.data.exceptions

import xyz.apiote.bimba.czwek.R
import xyz.apiote.bimba.czwek.api.Error

class DataSourceMissingException(override val message: String?) :
	UserException(
		message,
		Error(0, R.string.missing_data_source, R.drawable.error_datasource_missing)
	)