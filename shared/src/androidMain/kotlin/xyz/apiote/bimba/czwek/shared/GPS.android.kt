// SPDX-FileCopyrightText: Adam Evyč
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.shared

import android.Manifest
import android.content.Context
import android.content.Context.LOCATION_SERVICE
import android.content.Context.SENSOR_SERVICE
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.LocationManager
import androidx.annotation.RequiresPermission

data class AndroidLocationRequestParams(
	val context: Context,
) : LocationRequestParams()

@RequiresPermission(anyOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
actual fun requestLocation(
	onLocationChange: (lat: Double, lon: Double, bearing: Float) -> Unit,
	onSensorChange: () -> Unit,
	params: LocationRequestParams
) {
	val nativeParams = params as AndroidLocationRequestParams
	val sensorManager = nativeParams.context.getSystemService(SENSOR_SERVICE) as SensorManager
	val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
	val magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
	sensorManager.registerListener(object : SensorEventListener {
		override fun onAccuracyChanged(p0: Sensor?, p1: Int) {}

		override fun onSensorChanged(p0: SensorEvent?) {
			// TODO from ResultsActivity.kt
			onSensorChange()
		}

	}, accelerometer, SensorManager.SENSOR_DELAY_NORMAL)
	sensorManager.registerListener(object : SensorEventListener {
		override fun onAccuracyChanged(p0: Sensor?, p1: Int) {}

		override fun onSensorChanged(p0: SensorEvent?) {
			// TODO from ResultsActivity.kt
			onSensorChange()
		}

	}, magnetometer, SensorManager.SENSOR_DELAY_NORMAL)

	val locationManager = nativeParams.context.getSystemService(LOCATION_SERVICE) as LocationManager
	locationManager.requestLocationUpdates(
		LocationManager.GPS_PROVIDER, 1000 * 10, 100f
	) { location -> onLocationChange(location.latitude, location.longitude, location.bearing) }
}
