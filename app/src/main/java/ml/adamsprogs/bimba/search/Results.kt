package ml.adamsprogs.bimba.search

import android.annotation.SuppressLint
import android.content.Context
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
				is Stop -> bindStop(item, holder, context)
				is Line -> bindLine(item, holder, context)
				else -> throw NotImplementedError("Shouldn't happen")
			}
			holder?.root?.setOnClickListener {
				onClickListener(item)
			}
		}

		private fun bindStop(stop: Stop, holder: BimbaViewHolder?, context: Context?) {
			holder?.icon?.apply {
				setImageDrawable(stop.icon(context!!))
				contentDescription = context.getString(R.string.stop_content_description)
			}
			holder?.title?.text = context?.getString(R.string.stop_title, stop.name, stop.code)
			context?.let {
				stop.changeOptions(it).let { changeOptions ->
					holder?.description?.apply {
						text = changeOptions.first
						contentDescription = changeOptions.second
					}
				}
			}
		}

		private fun bindLine(line: Line, holder: BimbaViewHolder?, context: Context?) {
			holder?.icon?.apply {
				setImageBitmap(line.icon(context!!))
				contentDescription = line.type.name
				colorFilter = null
			}
			holder?.title?.text = line.name
			holder?.description?.text = context?.getString(
				R.string.line_headsigns,
				line.headsignsThere.joinToString { it },
				line.headsignsBack.joinToString { it })
			holder?.description?.contentDescription = context?.getString(
				R.string.line_headsigns_content_description,
				line.headsignsThere.joinToString { it },
				line.headsignsBack.joinToString { it })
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

	@SuppressLint("NotifyDataSetChanged") // todo [3.1] DiffUtil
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