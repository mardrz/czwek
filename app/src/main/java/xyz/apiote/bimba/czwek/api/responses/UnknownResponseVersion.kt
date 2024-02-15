package xyz.apiote.bimba.czwek.api.responses

class UnknownResponseVersion(resource: String, version: ULong) :
	Exception("Unknown resource $resource in version $version")

