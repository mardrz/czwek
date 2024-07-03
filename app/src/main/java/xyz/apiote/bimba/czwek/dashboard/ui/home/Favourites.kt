// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.dashboard.ui.home

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import xyz.apiote.bimba.czwek.R
import xyz.apiote.bimba.czwek.departures.DeparturesActivity
import xyz.apiote.bimba.czwek.repo.Departure
import xyz.apiote.bimba.czwek.repo.Favourite
import java.util.Collections
import java.util.Optional

// TODO diffUtil
class BimbaFavouritesAdapter(
	private var favourites: List<Favourite>,
	private var departures: List<Optional<Departure>?>,
	private val inflater: LayoutInflater,
	private val context: Context
) :
	RecyclerView.Adapter<FavouriteViewHolder>() {
	override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FavouriteViewHolder {
		val rowView = inflater.inflate(R.layout.favourite, parent, false)
		return FavouriteViewHolder(rowView)
	}

	override fun getItemCount() = favourites.size

	override fun onBindViewHolder(holder: FavouriteViewHolder, position: Int) {
		FavouriteViewHolder.bind(favourites[position], holder, context, departures.getOrNull(position))
	}

	fun updateFavourites(favourites: List<Favourite>) {
		this.favourites = favourites
		departures = favourites.map { Optional.empty() }
		notifyDataSetChanged()
	}

	fun updateDepartures(departures: List<Departure?>) {
		this.departures = departures.map { Optional.ofNullable(it) }
		notifyDataSetChanged()
	}

	fun swap(from: Int, to: Int): List<Favourite> {
		Collections.swap(favourites, from, to)
		Collections.swap(departures, from, to)
		favourites = favourites.mapIndexed { i, it ->
			it.copy(sequence = i)
		}
		notifyItemMoved(from, to)
		return favourites
	}

	fun delete(position: Int): Pair<List<Favourite>, Favourite> {
		val removedFavourite = favourites[position]
		favourites = favourites.filterIndexed { i, _ ->
			i != position
		}.mapIndexed { i, it ->
			it.copy(sequence = i)
		}
		notifyItemRemoved(position)
		return Pair(favourites, removedFavourite)
	}

	fun insert(removedFavourite: Favourite): List<Favourite> {
		favourites = favourites.toMutableList().apply {
			add(removedFavourite.sequence!!, removedFavourite)
		}.mapIndexed { i, it ->
			it.copy(sequence = i)
		}
		return favourites
	}
}

class FavouriteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
	val root: View = itemView.findViewById(R.id.favourite)
	val feedName: TextView = itemView.findViewById(R.id.feed_name)
	val lineIcon: ImageView = itemView.findViewById(R.id.line_icon)
	val departureTime: TextView = itemView.findViewById(R.id.departure_time)
	val departureTimeFull: TextView = itemView.findViewById(R.id.departure_full_time)
	val lineName: TextView = itemView.findViewById(R.id.departure_line)
	val headsign: TextView = itemView.findViewById(R.id.departure_headsign)
	val stopHeadline: TextView = itemView.findViewById(R.id.stop_name)

	companion object {
		fun bind(
			favourite: Favourite,
			holder: FavouriteViewHolder,
			context: Context,
			departure: Optional<Departure>?
		) {
			if (departure == null) {
				holder.feedName.text = favourite.feedName
				holder.stopHeadline.text = favourite.stopName
				holder.lineIcon.setImageDrawable(null)
				holder.lineName.text = context.getString(R.string.no_next_departures)
				holder.departureTime.text = ""
				holder.departureTimeFull.text = ""
				holder.headsign.text = ""
			} else if (departure.isEmpty) {
				holder.feedName.text = favourite.feedName
				holder.stopHeadline.text = favourite.stopName
				holder.lineIcon.setImageDrawable(null)
				holder.lineName.text = context.getString(R.string.loading)
				holder.departureTime.text = ""
				holder.departureTimeFull.text = ""
				holder.headsign.text = ""
			} else {
				val vehicle = departure.get().vehicle
				holder.feedName.text = favourite.feedName
				holder.stopHeadline.text = favourite.stopName
				holder.lineIcon.setImageDrawable(vehicle.Line.icon(context))
				holder.lineIcon.contentDescription = vehicle.Line.kind.name
				holder.lineName.text = vehicle.Line.name
				holder.departureTime.text = departure.get().statusText(context, false)
				holder.departureTimeFull.text = departure.get().timeString(context)
				holder.headsign.text =
					context.getString(R.string.departure_headsign, vehicle.Headsign)
				holder.headsign.contentDescription =
					context.getString(
						R.string.departure_headsign_content_description,
						vehicle.Headsign
					)
			}

			holder.root.setOnClickListener {
				val intent = Intent(context, DeparturesActivity::class.java).apply {
					putExtra("code", favourite.stopCode)
					putExtra("name", favourite.stopName)
					putExtra("feedID", favourite.feedID)
					putExtra("linesFilter", favourite.lines.toTypedArray())
				}
				context.startActivity(intent)
			}
		}
	}
}