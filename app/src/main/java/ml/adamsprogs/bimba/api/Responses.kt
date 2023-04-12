package ml.adamsprogs.bimba.api

import xyz.apiote.fruchtfleisch.Reader
import java.io.InputStream

interface DeparturesResponse {
	companion object {
		fun printable(it: String) = it.map {
			when (Character.getType(it).toByte()) {
				Character.CONTROL, Character.FORMAT, Character.PRIVATE_USE,
				Character.SURROGATE, Character.UNASSIGNED, Character.OTHER_SYMBOL
				-> "\\u%04x".format(it.code)
				else -> it.toString()
			}
		}.joinToString("")

		fun unmarshall(stream: InputStream): DeparturesResponse {
			val reader = Reader(stream)
			when (reader.readUInt()) {
				0UL -> {
					TODO("error response")
				}
				1UL -> {
					return DeparturesSuccess.unmarshall(stream)
				}
				else -> {
					TODO("throw unknown tag")
				}
			}
		}
	}
}

data class DeparturesSuccess(
	val alerts: List<Alert>,
	val departures: List<Departure>,
	val stop: Stop
) : DeparturesResponse {
	companion object {
		fun unmarshall(stream: InputStream): DeparturesSuccess {
			val alerts = mutableListOf<Alert>()
			val departures = mutableListOf<Departure>()

			val reader = Reader(stream)
			val alertsNum = reader.readUInt()
			for (i in 0UL until alertsNum) {
				val alert = Alert.unmarshall(stream)
				alerts.add(alert)
			}
			val departuresNum = reader.readUInt()
			for (i in 0UL until departuresNum) {
				val departure = Departure.unmarshall(stream)
				departures.add(departure)
			}

			return DeparturesSuccess(alerts, departures, Stop.unmarshall(stream))
		}
	}
}

interface ItemsResponse {
	companion object {
		fun unmarshall(stream: InputStream): ItemsResponse {
			val reader = Reader(stream)
			when (reader.readUInt()) {
				0UL -> {
					TODO("error response")
				}
				1UL -> {
					return ItemsSuccess.unmarshall(stream)
				}
				else -> {
					TODO("throw unknown tag")
				}
			}
		}
	}
}

data class ItemsSuccess(val items: List<Item>) : ItemsResponse {
	companion object {
		fun unmarshall(stream: InputStream): ItemsSuccess {
			val items = mutableListOf<Item>()
			val reader = Reader(stream)
			val itemsNum = reader.readUInt()
			for (i in 0UL until itemsNum) {
				when (reader.readUInt()) {
					0UL -> {
						items.add(Stop.unmarshall(stream))
					}
					1UL -> {
						items.add(Line.unmarshall(stream))
					}
					else -> {
						TODO("throw unknown tag")
					}
				}
			}
			return ItemsSuccess(items)
		}
	}
}

data class Error(val message: String) : ItemsResponse, DeparturesResponse {

}