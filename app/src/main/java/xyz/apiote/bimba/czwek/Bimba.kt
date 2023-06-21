package xyz.apiote.bimba.czwek

import org.osmdroid.config.Configuration
import java.io.File

/* todo
 api.AlertV1 enums (Structs.kt)
 repo.Alert enums (Departure.kt)
 ErrorResponseError
 repo.Vehicle enums (Vehicle.kt)
*/
class Bimba : android.app.Application() {
	override fun onCreate() {
		super.onCreate()
		Configuration.getInstance()
			.let { config ->
				config.load(
					applicationContext,
					applicationContext.getSharedPreferences("shp", MODE_PRIVATE)
				)
				config.osmdroidBasePath = File(applicationContext.cacheDir.absolutePath, "osmdroid")

				config.osmdroidTileCache = File(config.osmdroidBasePath.absolutePath, "tile")
			}
	}
}