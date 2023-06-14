package xyz.apiote.bimba.czwek.repo

import android.content.Context
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import xyz.apiote.bimba.czwek.api.LineV1

data class Line(
	val name: String,
	val colour: Colour,
	val type: LineType,
	val headsignsThere: List<String>,
	val headsignsBack: List<String>,
	val graphThere: LineGraph,
	val graphBack: LineGraph
) : Queryable, LineAbstract {

	constructor(line: LineV1) : this(
		line.name,
		Colour(line.colour),
		LineType.of(line.type),
		line.headsignsThere,
		line.headsignsBack,
		LineGraph(line.graphThere),
		LineGraph(line.graphBack)
	)

	fun icon(context: Context, scale: Float = 1f): Drawable {
		return BitmapDrawable(context.resources, super.icon(context, type, colour, scale))
	}
}