package xyz.apiote.bimba.czwek.repo

import xyz.apiote.bimba.czwek.api.Error

// todo that's a terrible name

class ErrorResponseError(private val code: Int, private val msg: String, val error: Error) :
	Exception() {
	override fun toString(): String {
		return "Error response with code $code: $msg"
	}
}