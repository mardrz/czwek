package xyz.apiote.bimba.czwek.api

import xyz.apiote.fruchtfleisch.Reader
import java.io.InputStream

class UnknownResponseVersion(resource: String, version: ULong) :
	Exception("Unknown resource $resource in version $version")


data class ErrorResponse(val field: String, val message: String) {
	companion object {
		fun unmarshal(stream: InputStream): ErrorResponse {
			val reader = Reader(stream)
			return ErrorResponse(reader.readString(), reader.readString())
		}
	}
}