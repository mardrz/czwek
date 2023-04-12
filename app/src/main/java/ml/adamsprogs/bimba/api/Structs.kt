package ml.adamsprogs.bimba.api

import android.content.Context
import android.graphics.*
import android.graphics.drawable.Drawable
import android.util.Log
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.graphics.drawable.toBitmap
import ml.adamsprogs.bimba.R
import xyz.apiote.fruchtfleisch.Reader
import java.io.InputStream
import kotlin.math.abs
import kotlin.math.pow

data class Alert(
	val header: String,
	val Description: String,
	val Url: String,
	val Cause: UInt,
	val Effect: UInt
) {
	companion object {
		fun unmarshall(stream: InputStream): Alert {
			val reader = Reader(stream)
			val header = reader.readString()
			val description = reader.readString()
			val url = reader.readString()
			val cause = reader.readU32()
			val effect = reader.readU32()
			return Alert(header, description, url, cause, effect)
		}
	}
}

data class Time(
	val Hour: UInt,
	val Minute: UInt,
	val Second: UInt,
	val DayOffset: Byte,
	val Zone: String
) {
	companion object {
		fun unmarshall(stream: InputStream): Time {
			val reader = Reader(stream)
			return Time(
				reader.readUInt().toUInt(),
				reader.readUInt().toUInt(),
				reader.readUInt().toUInt(),
				reader.readI8(),
				reader.readString()
			)
		}
	}
}

data class Vehicle(
	val Position: String,
	val Capabilities: UByte,
	val Speed: Float,
	val CongestionLevel: UByte,
	val OccupancyStatus: UByte
) {
	companion object {
		fun unmarshall(stream: InputStream): Vehicle {
			val reader = Reader(stream)
			return Vehicle(
				reader.readString(),
				reader.readU8(),
				reader.readFloat32(),
				reader.readU8(),
				reader.readU8()
			)
		}
	}
}

data class Departure(
	val line: String,
	val headsign: String,
	val time: Time,
	val status: UByte,
	val isRealtime: Boolean,
	val stopOrder: String,
	val vehicle: Vehicle,
	val boarding: UByte
) {
	companion object {
		fun unmarshall(stream: InputStream): Departure {
			val reader = Reader(stream)
			val line = reader.readString()
			val headsign = reader.readString()
			val time = Time.unmarshall(stream)
			val status = reader.readU8()
			val isRealtime = reader.readBoolean()
			val stopOrder = reader.readString()
			val vehicle = Vehicle.unmarshall(stream)
			val boarding = reader.readU8()
			return Departure(line, headsign, time, status, isRealtime, stopOrder, vehicle, boarding)
		}
	}
}

interface Item

data class Stop(
	val code: String,
	val zone: String,
	val position: String,
	val changeOptions: List<ChangeOption>,
	val name: String
) : Item {
	override fun toString(): String {
		var result = "$name ($code) [$zone] $position\n"
		for (chOpt in changeOptions)
			result += "${chOpt.line} → ${chOpt.headsign}\n"
		return result
	}

	companion object {
		fun unmarshall(stream: InputStream): Stop {
			val reader = Reader(stream)
			val code = reader.readString()
			val zone = reader.readString()
			val position = reader.readString()
			val chOptionsNum = reader.readUInt()
			val changeOptions = mutableListOf<ChangeOption>()
			for (i in 0UL until chOptionsNum) {
				changeOptions.add(ChangeOption.unmarshall(stream))
			}
			val name = reader.readString()
			return Stop(
				name = name,
				code = code,
				zone = zone,
				position = position,
				changeOptions = changeOptions
			)
		}
	}
}

data class Line(
	val colour: Int,
	val type: LineType,
	val headsignsThere: List<String>,
	val headsignsBack: List<String>,
	val graphThere: LineGraph,
	val graphBack: LineGraph,
	val name: String
) : Item {
	override fun toString(): String {
		return "$name ($type) [${textColour()}/$colour]\n→ [${headsignsThere.joinToString()}]\n→ [${headsignsBack.joinToString()}]\n"
	}

	fun textColour(): Int {
		val black = relativeLuminance(0x000000) + .05
		val white = relativeLuminance(0xffffff) + .05
		val colour = relativeLuminance(this.colour) + .05
		return if (white / colour > colour / black) {
			0xffffff
		} else {
			0x000000
		}
	}

	private fun relativeLuminance(colour: Int): Double {
		val r = fromSRGB((colour / 0xffff).toDouble() / 0xff)
		val g = fromSRGB((colour / 0xff).and(0xff).toDouble() / 0xff)
		val b = fromSRGB(colour.and(0xff).toDouble() / 0xff)
		return 0.2126 * r + 0.7152 * g + 0.0722 * b
	}

	private fun fromSRGB(part: Double): Double {
		return if (part <= 0.03928) {
			part / 12.92
		} else {
			((part + 0.055) / 1.055).pow(2.4)
		}
	}

	fun icon(context: Context): Bitmap {
		val drawingBitmap = Bitmap.createBitmap(
			2400,
			2400,
			Bitmap.Config.ARGB_8888
		)
		val canvas = Canvas(drawingBitmap)
		val squirclePaint = Paint().apply {

		}
		canvas.drawPath(getSquirclePath(80, 80, 2240), Paint().apply { color = textColour() })
		canvas.drawPath(getSquirclePath(160, 160, 2080), Paint().apply { color = colour })
		val iconID = when (type) {
			LineType.BUS -> R.drawable.ic_bus_black_24dp
			LineType.TRAM -> R.drawable.ic_tram_black_24dp
			LineType.UNKNOWN -> R.drawable.ic_square_white_24dp
		}
		val icon = AppCompatResources.getDrawable(context, iconID)
			?.toBitmap(1920, 1920, Bitmap.Config.ARGB_8888)
		canvas.drawBitmap(icon!!, 240f, 240f, Paint().apply { color = textColour() })
		return drawingBitmap
	}

	private fun getSquirclePath(left: Int, top: Int, radius: Int): Path {
		val radiusToPow = (radius * radius * radius).toDouble()
		val path = Path()
		path.moveTo(-radius.toFloat(), 0f)
		for (x in -radius..radius) path.lineTo(
			x.toFloat(),
			Math.cbrt(radiusToPow - abs(x * x * x)).toFloat()
		)
		for (x in radius downTo -radius) path.lineTo(
			x.toFloat(),
			-Math.cbrt(radiusToPow - abs(x * x * x)).toFloat()
		)
		path.close()
		val matrix = Matrix()
		matrix.postTranslate((left + radius).toFloat(), (top + radius).toFloat())
		path.transform(matrix)
		return path
	}

	companion object {
		fun unmarshall(stream: InputStream): Line {
			val reader = Reader(stream)
			val textColour = reader.readInt().toInt()
			val colour = reader.readInt().toInt()
			val type = reader.readUInt()
			val headsignsThereNum = reader.readUInt()
			val headsignsThere = mutableListOf<String>()
			for (i in 0UL until headsignsThereNum) {
				headsignsThere.add(reader.readString())
			}
			val headsignsBackNum = reader.readUInt()
			val headsignsBack = mutableListOf<String>()
			for (i in 0UL until headsignsBackNum) {
				headsignsBack.add(reader.readString())
			}
			val graphThere = LineGraph.unmarshall(stream)
			val graphBack = LineGraph.unmarshall(stream)
			val name = reader.readString()
			return Line(
				name = name,
				colour = colour, type = LineType(type.toUInt()), headsignsThere = headsignsThere,
				headsignsBack = headsignsBack, graphThere = graphThere, graphBack = graphBack
			)
		}
	}
}

enum class LineType {
	TRAM, BUS, UNKNOWN
}

fun LineType(type: UInt): LineType {
	Log.d("LineType", "$type")
	return when (type) {
		0U -> LineType.valueOf("TRAM")
		3U -> LineType.valueOf("BUS")
		else -> LineType.valueOf("UNKNOWN")
	}
}

data class ChangeOption(val line: String, val headsign: String) {
	companion object {
		fun unmarshall(stream: InputStream): ChangeOption {
			val reader = Reader(stream)
			return ChangeOption(line = reader.readString(), headsign = reader.readString())
		}
	}
}

data class LineGraph(
	val stops: List<StopStub>,
	val nextNodes: Map<Long, List<Long>>,
	val prevNodes: Map<Long, List<Long>>
) {
	companion object {
		fun unmarshall(stream: InputStream): LineGraph {
			val reader = Reader(stream)
			val stopsNum = reader.readUInt()
			val stops = mutableListOf<StopStub>()
			for (i in 0UL until stopsNum) {
				stops.add(StopStub.unmarshall(stream))
			}
			val nextNodesNum = reader.readUInt()
			val nextNodes = mutableMapOf<Long, List<Long>>()
			for (i in 0UL until nextNodesNum) {
				val from = reader.readInt()
				val toNum = reader.readUInt()
				val to = mutableListOf<Long>()
				for (j in 0UL until toNum) {
					to.add(reader.readInt())
				}
				nextNodes[from] = to
			}
			val prevNodesNum = reader.readUInt()
			val prevNodes = mutableMapOf<Long, List<Long>>()
			for (i in 0UL until prevNodesNum) {
				val from = reader.readInt()
				val toNum = reader.readUInt()
				val to = mutableListOf<Long>()
				for (j in 0UL until toNum) {
					to.add(reader.readInt())
				}
				prevNodes[from] = to
			}

			return LineGraph(stops = stops, nextNodes = nextNodes, prevNodes = prevNodes)
		}
	}
}

data class StopStub(val name: String, val code: String, val zone: String, val onDemand: Boolean) {
	companion object {
		fun unmarshall(stream: InputStream): StopStub {
			val reader = Reader(stream)
			return StopStub(
				code = reader.readString(),
				name = reader.readString(),
				zone = reader.readString(),
				onDemand = reader.readBoolean()
			)
		}
	}
}