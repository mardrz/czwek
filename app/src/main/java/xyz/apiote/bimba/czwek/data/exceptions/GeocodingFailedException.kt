// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.data.exceptions

import xyz.apiote.bimba.czwek.R
import xyz.apiote.bimba.czwek.api.Error

class GeocodingFailedException() :
	TransientException("city not found", Error(0, R.string.error_geocoding, R.drawable.geocoding))