package xyz.apiote.bimba.czwek.repo

import xyz.apiote.bimba.czwek.api.LineGraph

data class LineGraph(
	val stops: List<StopStub>,
	val nextNodes: Map<Long, List<Long>>,
	val prevNodes: Map<Long, List<Long>>
) {
	constructor(lineGraph: LineGraph) : this(
		lineGraph.stops.map { StopStub(it) },
		lineGraph.nextNodes,
		lineGraph.prevNodes
	)
}