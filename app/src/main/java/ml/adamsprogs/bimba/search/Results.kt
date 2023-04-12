package ml.adamsprogs.bimba.search

import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.mancj.materialsearchbar.adapter.SuggestionsAdapter
import ml.adamsprogs.bimba.R
import ml.adamsprogs.bimba.api.Item
import ml.adamsprogs.bimba.api.Line
import ml.adamsprogs.bimba.api.Stop

class BimbaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
	val root: View = itemView.findViewById(R.id.suggestion)
	val icon: ImageView = itemView.findViewById(R.id.suggestion_image)
	val title: TextView = itemView.findViewById(R.id.suggestion_title)
	val description: TextView = itemView.findViewById(R.id.suggestion_description)

	companion object {
		fun bind(
			item: Item,
			holder: BimbaViewHolder?,
			context: Context?,
			onClickListener: (Item) -> Unit
		) {
			when (item) {
				is Stop -> bindStop(item, holder)
				is Line -> bindLine(item, holder, context)
				else -> throw NotImplementedError("Shouldn't happen")
			}
			holder?.root?.setOnClickListener {
				onClickListener(item)
			}
		}

		@SuppressLint("SetTextI18n")
		fun bindStop(stop: Stop, holder: BimbaViewHolder?) {
			holder?.icon?.setImageResource(R.drawable.ic_stop_black_24dp) // todo(ui,dark) stop icon // todo dark theme colour
			holder?.title?.text = "${stop.name} [${stop.code}]"
			holder?.description?.text =
				stop.changeOptions.groupBy { it.line }
					.map { Pair(it.key, it.value.joinToString { co -> co.headsign }) }
					.joinToString { "${it.first} » ${it.second}" }
		}

		@SuppressLint("SetTextI18n")
		fun bindLine(line: Line, holder: BimbaViewHolder?, context: Context?) {
			val icon = line.icon(context!!)
			holder?.icon?.apply {
				setImageBitmap(icon)
				colorFilter = null
				Log.v("Colour", "${line.name}: ${line.colour}, ${line.colour.toInt().toString(16)}")
				Log.v("Colour", "${line.name}: ${line.textColour()}, ${line.textColour().toString(16)}")
			}
			holder?.title?.text = line.name
			holder?.description?.text =
				"${line.headsignsThere.joinToString { it }} «» ${line.headsignsBack.joinToString { it }}"
		}
	}
}

interface Adapter {
	fun createViewHolder(
		inflater: LayoutInflater,
		layout: Int,
		parent: ViewGroup
	): BimbaViewHolder {
		val rowView = inflater.inflate(layout, parent, false)
		return BimbaViewHolder(rowView)
	}

	fun bindSuggestionHolder(
		item: Item,
		holder: BimbaViewHolder?,
		context: Context?,
		onClickListener: (Item) -> Unit
	) {
		BimbaViewHolder.bind(item, holder, context, onClickListener)
	}
}

class BimbaResultsAdapter(
	private val inflater: LayoutInflater,
	private val context: Context?,
	private var items: List<Item>,
	private val onClickListener: ((Item) -> Unit)
) :
	RecyclerView.Adapter<BimbaViewHolder>(), Adapter {
	override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BimbaViewHolder {
		return createViewHolder(inflater, R.layout.result, parent)
	}

	override fun onBindViewHolder(holder: BimbaViewHolder, position: Int) {
		bindSuggestionHolder(items[position], holder, context, onClickListener)
	}

	override fun getItemCount(): Int = items.size

	fun update(items: List<Item>) {
		this.items = items
		notifyDataSetChanged()
	}
}

class BimbaSuggestionsAdapter(
	inflater: LayoutInflater,
	private val context: Context?,
	private val onClickListener: ((Item) -> Unit)
) :
	SuggestionsAdapter<Item, BimbaViewHolder>(inflater), Adapter {
	override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BimbaViewHolder {
		return createViewHolder(layoutInflater, R.layout.suggestion, parent)
	}

	override fun getSingleViewHeight(): Int = 72

	override fun onBindSuggestionHolder(item: Item, holder: BimbaViewHolder?, pos: Int) {
		bindSuggestionHolder(item, holder, context, onClickListener)
	}
}