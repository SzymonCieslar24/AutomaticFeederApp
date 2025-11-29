package com.example.automaticfeeder

import android.content.Context
import android.graphics.Paint
import android.os.Build
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.example.automaticfeeder.databinding.ItemCellBinding
import java.time.format.DateTimeFormatter

class ItemViewHolder(
    private val context: Context,
    private val binding: ItemCellBinding,
    private val clickListener: ItemClickListener,
    private var taskViewModel: ItemViewModel
): RecyclerView.ViewHolder(binding.root)
{
    private val timeFormat = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        DateTimeFormatter.ofPattern("HH:mm")
    } else {
        TODO("VERSION.SDK_INT < O")
    }

    fun bindTaskItem(taskItem: Item)
    {
        binding.timeText.text = taskItem.time
        binding.quantityText.text = taskItem.amount.toString()
        binding.timeSwitch.isChecked = taskItem.isOn

        //binding.completeButton.setImageResource(taskItem.imageResource())
        //binding.completeButton.setColorFilter(taskItem.imageColor(context))

        binding.timeSwitch.setOnClickListener{
            clickListener.completeTaskItem(taskItem)
        }
        binding.itemContainer.setOnClickListener{
            clickListener.editTaskItem(taskItem)
        }
        binding.timeSwitch.setOnCheckedChangeListener { buttonView, isChecked ->
            taskItem.isOn = isChecked
            taskViewModel.updateTaskItem(taskItem)
        }

        binding.deleteBtn.setOnClickListener {
            val builder = AlertDialog.Builder(context)
            builder.setTitle("Confirm")
            builder.setMessage("Are you sure you want to delete this feed time?")

            builder.setPositiveButton("Yes") { _, _ ->
                // Usuń przedmiot po potwierdzeniu
                taskViewModel.deleteTaskItem(taskItem)
            }

            builder.setNegativeButton("No") { _, _ ->
                // Anuluj operację usuwania
            }

            val dialog = builder.create()
            dialog.show()
        }

        if(taskItem.dueTime() != null)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                binding.timeText.text = timeFormat.format(taskItem.dueTime())
            }
        else
            binding.timeSwitch.text = ""
    }
}