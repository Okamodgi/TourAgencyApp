// adapter/TravelAgencyAdapter.kt
package pnzgu.rmp.travelagencyapp.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import pnzgu.rmp.travelagencyapp.R
import pnzgu.rmp.travelagencyapp.model.TravelAgency

class TravelAgencyAdapter(
    private val onItemClick: (Long) -> Unit
) : RecyclerView.Adapter<TravelAgencyAdapter.TravelAgencyViewHolder>() {

    private var agencies = emptyList<TravelAgency>()
    private var selectedAgencies = mutableSetOf<Long>()
    private var selectionMode = false

    inner class TravelAgencyViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.tvAgencyName)
        val country: TextView = view.findViewById(R.id.tvCountry)
        val yearFounded: TextView = view.findViewById(R.id.tvYearFounded)
        val rating: TextView = view.findViewById(R.id.tvRating)
        val ageCategory: TextView = view.findViewById(R.id.tvCategory)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TravelAgencyViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_travel_agency, parent, false)
        return TravelAgencyViewHolder(view)
    }

    override fun onBindViewHolder(holder: TravelAgencyViewHolder, position: Int) {
        val agency = agencies[position]

        holder.name.text = agency.name
        holder.country.text = holder.itemView.context.getString(R.string.country_format, agency.country)
        holder.yearFounded.text = holder.itemView.context.getString(R.string.year_founded_format, agency.yearFounded)
        holder.rating.text = holder.itemView.context.getString(R.string.rating_format, agency.rating)
        holder.ageCategory.text = agency.category

        // Подсветка рейтинга
        val ratingColor = when {
            agency.rating >= 4.5 -> R.color.gold
            agency.rating >= 4.0 -> R.color.green
            agency.rating >= 3.0 -> R.color.orange
            else -> R.color.red
        }
        holder.rating.setTextColor(ContextCompat.getColor(holder.itemView.context, ratingColor))

        // Выделение выбранных элементов
        holder.itemView.setBackgroundColor(
            if (selectedAgencies.contains(agency.id)) {
                ContextCompat.getColor(holder.itemView.context, R.color.light_gray)
            } else {
                android.graphics.Color.TRANSPARENT
            }
        )

        holder.itemView.setOnClickListener {
            if (selectionMode) {
                toggleSelection(agency)
            } else {
                onItemClick(agency.id)
            }
        }

        holder.itemView.setOnLongClickListener {
            if (!selectionMode) {
                selectionMode = true
                selectedAgencies.add(agency.id)
                notifyItemChanged(position)
            }
            true
        }
    }

    override fun getItemCount(): Int = agencies.size

    fun toggleSelection(agency: TravelAgency) {
        val pos = agencies.indexOfFirst { it.id == agency.id }
        if (pos == -1) return

        if (selectedAgencies.contains(agency.id)) {
            selectedAgencies.remove(agency.id)
        } else {
            selectedAgencies.add(agency.id)
        }

        if (selectedAgencies.isEmpty()) selectionMode = false
        notifyItemChanged(pos)
    }

    fun getSelectedAgencies(): List<TravelAgency> {
        return agencies.filter { selectedAgencies.contains(it.id) }
    }

    @SuppressLint("NotifyDataSetChanged")
    fun clearSelection() {
        selectedAgencies.clear()
        selectionMode = false
        notifyDataSetChanged()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setList(list: List<TravelAgency>) {
        agencies = list
        notifyDataSetChanged()
    }
}