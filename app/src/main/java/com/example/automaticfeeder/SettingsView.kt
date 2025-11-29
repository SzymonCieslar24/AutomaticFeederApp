package com.example.automaticfeeder

import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.example.automaticfeeder.databinding.SettingsViewBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class SettingsView(private val activity: MainActivity, private val gattCallback: GattCallback) : BottomSheetDialogFragment()
{
    private lateinit var binding: SettingsViewBinding

    private val handler = Handler()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (!activity.bluetoothAdapter.isEnabled) {
            binding.bluetooth.text = "Bluetooth: Off"
        }
        else {
            binding.bluetooth.text = "Bluetooth: On"
            binding.bluetoothBtn.isEnabled = false
        }
        binding.bluetoothBtn.setOnClickListener {
            activity.promptEnableBluetooth()
            binding.bluetooth.text = "Bluetooth: On"
            binding.bluetoothBtn.isEnabled = false
        }
        if (activity.isConnected) {
            binding.connection.text = "Connected with feeder : Yes"
            binding.connectionBtn.isEnabled = false
        }
        else {
            binding.connection.text = "Connected with feeder : No"
            binding.levelBtn.isEnabled = false
        }
        binding.connectionBtn.setOnClickListener {
            activity.runBleScan()
            handler.postDelayed({
                if (activity.isConnected) {
                    binding.connection.text = "Connected with feeder : Yes"
                    binding.connectionBtn.isEnabled = false
                }
                else {
                    binding.connection.text = "Connected with feeder : No"
                }
            }, 2000)
        }

        gattCallback.readFoodLevel()
        if(activity.testString == "0")
            binding.foodLevel.text = "Food level in the feeder: High"
        else
            binding.foodLevel.text = "Food level in the feeder: Low"
        binding.levelBtn.setOnClickListener {
            gattCallback.readFoodLevel()
            Log.d("Test",activity.testString)
            if(activity.testString == "0")
                binding.foodLevel.text = "Food level in the feeder: High"
            else
                binding.foodLevel.text = "Food level in the feeder: Low"
        }
        binding.synchroDate.text = activity.lastSynchronized
        binding.closeBtn.setOnClickListener {
            dismiss()
        }

    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = SettingsViewBinding.inflate(inflater, container, false)
        return binding.root
    }

}