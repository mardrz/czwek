package xyz.apiote.bimba.czwek.repo

import xyz.apiote.bimba.czwek.api.StopStub

data class StopStub(val name: String, val code: String, val zone: String, val onDemand: Boolean) {
	constructor(stopStub: StopStub) : this(
		stopStub.name,
		stopStub.code,
		stopStub.zone,
		stopStub.onDemand
	)
}