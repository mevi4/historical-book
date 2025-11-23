package com.example.historicalbook.ui.events.adapter

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.historicalbook.data.model.HistoricalEvent
import com.example.historicalbook.databinding.ItemEventBinding

class EventsAdapter : ListAdapter<HistoricalEvent, EventsAdapter.EventViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        Log.d("EventsAdapter", "Creating ViewHolder")
        val binding = ItemEventBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return EventViewHolder(binding)
    }

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        val event = getItem(position)
        Log.d("EventsAdapter", "Displaying event $position: ${event.year} - ${event.category}")
        holder.bind(event)
    }

    override fun getItemCount(): Int {
        val count = super.getItemCount()
        Log.d("EventsAdapter", "Total events in adapter: $count")
        return count
    }

    class EventViewHolder(
        private val binding: ItemEventBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(event: HistoricalEvent) {
            Log.d("EventsAdapter", "Binding data: ${event.year}")

            binding.tvYear.text = event.year
            binding.tvCategory.text = event.category
            binding.tvDescription.text = event.description

            if (!event.funFact.isNullOrEmpty()) {
                binding.funFactLayout.visibility = View.VISIBLE
                binding.tvFunFact.text = event.funFact
                Log.d("EventsAdapter", "Source displayed: ${event.funFact.take(20)}...")
            } else {
                binding.funFactLayout.visibility = View.GONE
                Log.d("EventsAdapter", "Source hidden")
            }
        }
    }

    object DiffCallback : DiffUtil.ItemCallback<HistoricalEvent>() {
        override fun areItemsTheSame(oldItem: HistoricalEvent, newItem: HistoricalEvent): Boolean {
            return oldItem.year == newItem.year && oldItem.description == newItem.description
        }

        override fun areContentsTheSame(oldItem: HistoricalEvent, newItem: HistoricalEvent): Boolean {
            return oldItem == newItem
        }
    }
}