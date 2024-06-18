package xyz.apiote.bimba.czwek.units

interface TimeUnit

data class Second(val secs: Long) {
	constructor(t: Tim) : this(t.tims.toLong() * 25 / 144)
}

data class Millisecond(val millis: Long) {
	constructor(t: Tim) : this(t.tims.toLong() * 25 * 1000 / 144)
	constructor(s: Second) : this(s.secs * 1000)
}

data class Tim(val tims: Int) {
	constructor(s: Second) : this((s.secs * 144 / 25).toInt())
	constructor(m: Millisecond) : this((m.millis * 144 / 25 / 1000).toInt())
}