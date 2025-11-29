package com.example.automaticfeeder

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.automaticfeeder.databinding.ItemCellBinding

class ItemAdapter(
    private val taskItems: List<Item>,
    private val clickListener: ItemClickListener,
    private var taskViewModel: ItemViewModel
): RecyclerView.Adapter<ItemViewHolder>()
{
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val from = LayoutInflater.from(parent.context)
        val binding = ItemCellBinding.inflate(from, parent, false)
        return ItemViewHolder(parent.context, binding, clickListener, taskViewModel)
    }

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        holder.bindTaskItem(taskItems[position])
    }

    override fun getItemCount(): Int = taskItems.size
}