package com.example.automaticfeeder

import android.R
import android.app.TimePickerDialog
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.SeekBar
import android.widget.SeekBar.OnSeekBarChangeListener
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import com.example.automaticfeeder.databinding.NewItemBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import java.time.LocalTime


class NewItemSheet(var taskItem: Item?, private val gattCallback: GattCallback) : BottomSheetDialogFragment()
{
    private lateinit var binding: NewItemBinding
    private lateinit var taskViewModel: ItemViewModel
    private var dueTime: LocalTime? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val activity = requireActivity()
        if(tag == "feedNowTag")
        {
            binding.newItemTitle.text = "Feed Now"
            binding.timePickerBtn.text = taskItem?.time
            binding.timePickerBtn.isClickable = false
            binding.saveBtn.text = "Feed"
            binding.saveBtn.setOnClickListener {
                val currentTime: LocalTime = LocalTime.now()
                val payload : String =  "NOW," + taskItem?.amount.toString() + "," + currentTime.hour.toString() + ":" + currentTime.minute.toString() + ":" + currentTime.second.toString()
                gattCallback.feedNow(payload)
                dismiss()
            }
        }
        else
        {
            binding.saveBtn.setOnClickListener {
                saveAction()
            }
            binding.timePickerBtn.setOnClickListener {
                openTimePicker()
            }
        }
        if (taskItem != null && tag != "feedNowTag")
        {
            binding.newItemTitle.text = "Edit Feed Time"
            val editable = Editable.Factory.getInstance()
            binding.amountText.text = editable.newEditable(taskItem!!.amount.toString())
            binding.amountBar.progress = binding.amountText.text.toString().toInt()
            if(taskItem!!.dueTime() != null)
            {
                dueTime = taskItem!!.dueTime()!!
                updateTimeButtonText()
            }
        }
        if (taskItem == null)
        {
            binding.newItemTitle.text = "New Feed Time"
        }
        taskViewModel = ViewModelProvider(activity).get(ItemViewModel::class.java)
        binding.amountBar.setOnSeekBarChangeListener(object : OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                // Ta metoda zostanie wywołana, gdy wartość seekBar zostanie zmieniona
                // Aktualizacja wartości w TextView lub innym elemencie interfejsu użytkownika
                binding.amountText.text = progress.toString()
                if(tag == "feedNowTag"){
                    taskItem?.amount = binding.amountBar.progress
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar) {
                // Ta metoda zostanie wywołana, gdy użytkownik zacznie przesuwać suwak
            }

            override fun onStopTrackingTouch(seekBar: SeekBar) {
                // Ta metoda zostanie wywołana, gdy użytkownik zakończy przesuwanie suwaka
            }
        })
    }

    private fun openTimePicker() {
        if(dueTime == null)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                dueTime = LocalTime.now()
            }
        val listener = TimePickerDialog.OnTimeSetListener{ _, selectedHour, selectedMinute ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                dueTime = LocalTime.of(selectedHour, selectedMinute)
            }
            updateTimeButtonText()
        }
        val dialog = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            TimePickerDialog(activity, listener, dueTime!!.hour, dueTime!!.minute, true)
        } else {
            TODO("VERSION.SDK_INT < O")
        }
        dialog.setTitle("Feed Time")
        dialog.show()

    }

    private fun updateTimeButtonText() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            binding.timePickerBtn.text = String.format("%02d:%02d",dueTime!!.hour,dueTime!!.minute)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = NewItemBinding.inflate(inflater,container,false)
        return binding.root
    }


    private fun saveAction()
    {
        val time = binding.timePickerBtn.text.toString()
        val amount = binding.amountBar.progress
        //val dueTimeString = if(dueTime == null) null else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        //    Item.timeFormatter.format(dueTime)
        //} else {
        //    TODO("VERSION.SDK_INT < O")
        //}
        if(taskItem == null)
        {
            if(time == "Select Feed Time")
                Toast.makeText(activity,"Choose the feed time!", Toast.LENGTH_SHORT).show()
            else {
                val newTask = Item(time, amount, true)
                taskViewModel.addTaskItem(newTask)
                dismiss()
            }
        }
        else
        {
            taskItem!!.amount = amount

            //if (dueTimeString != null) {
            taskItem!!.time = dueTime.toString()
            //}

            taskViewModel.updateTaskItem(taskItem!!)
            dismiss()
        }
    }

}