package com.example.automaticfeeder

import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothProfile
import android.util.Log
import android.widget.Toast
import java.time.LocalTime
import java.util.UUID

open class GattCallback(private val activity: MainActivity) : BluetoothGattCallback()  {
    private val GATT_MAX_MTU_SIZE = 517
    private var characteristicNotifi: BluetoothGattCharacteristic? = null
    private val OBSTACLE_CHARACTERISTIC_UUID= UUID.fromString("00002a58-0000-1000-8000-00805f9b34fb")
    private val CHARACTERISTIC_UUID= UUID.fromString("00002a57-0000-1000-8000-00805f9b34fb")
    private val SERVICE_UUID= UUID.fromString("0000180a-0000-1000-8000-00805f9b34fb")

    private fun BluetoothGattCharacteristic.isReadable(): Boolean =
        containsProperty(BluetoothGattCharacteristic.PROPERTY_READ)

    private fun BluetoothGattCharacteristic.isWritable(): Boolean =
        containsProperty(BluetoothGattCharacteristic.PROPERTY_WRITE)

    private fun BluetoothGattCharacteristic.isWritableWithoutResponse(): Boolean =
        containsProperty(BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE)

    private fun BluetoothGattCharacteristic.containsProperty(property: Int): Boolean {
        return properties and property != 0
    }

    fun feedNow(payload: String) {
        val yourCharacteristic: BluetoothGattCharacteristic? = activity.bluetoothGatt?.getService(SERVICE_UUID)
            ?.getCharacteristic(CHARACTERISTIC_UUID)
        yourCharacteristic?.let { characteristic ->
            Log.i("PAYLOAD", payload)
            activity.gattCallback.writeCharacteristic(characteristic, payload)
        } ?: Toast.makeText(activity,"Bluetooth not connected!",Toast.LENGTH_SHORT).show()
    }

    private fun writeCharacteristic(characteristic: BluetoothGattCharacteristic, payload: String) {
        val writeType = when {
            characteristic.isWritable() -> BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
            characteristic.isWritableWithoutResponse() -> {
                BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE
            }
            else -> error("Characteristic ${characteristic.uuid} cannot be written to")
        }

        activity.bluetoothGatt?.let { gatt ->
            characteristic.writeType = writeType
            characteristic.setValue(payload)
            gatt.writeCharacteristic(characteristic)
        } ?: error("Not connected to a BLE device!")
    }

    fun readFoodLevel() {
        val yourCharacteristic: BluetoothGattCharacteristic? = activity.bluetoothGatt?.getService(SERVICE_UUID)
            ?.getCharacteristic(OBSTACLE_CHARACTERISTIC_UUID)
        if (yourCharacteristic?.isReadable() == true) {
            activity.bluetoothGatt?.readCharacteristic(yourCharacteristic)
        }
    }

    override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
        val deviceAddress = gatt.device.address
        if (status == BluetoothGatt.GATT_SUCCESS) {
            if (newState == BluetoothProfile.STATE_CONNECTED) {
                Log.w("BluetoothGattCallback", "Successfully connected to $deviceAddress")
                activity.isConnected = true
                activity.bluetoothGatt = gatt
                gatt.discoverServices()
                gatt.requestMtu(GATT_MAX_MTU_SIZE)
            } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                Log.w("BluetoothGattCallback", "Successfully disconnected from $deviceAddress")
                activity.isConnected = false
                activity.bluetoothGatt = null
                gatt.close()
            }
        } else {
            Log.w("BluetoothGattCallback", "Error $status encountered for $deviceAddress! Disconnecting...")
            activity.isConnected = false
            activity.bluetoothGatt = null
            gatt.close()
        }
    }

    override fun onServicesDiscovered(gatt: BluetoothGatt?, status: Int) {
        super.onServicesDiscovered(gatt, status)
        characteristicNotifi =
            gatt?.getService(SERVICE_UUID)?.getCharacteristic(OBSTACLE_CHARACTERISTIC_UUID)
        characteristicNotifi?.let {
            gatt?.setCharacteristicNotification(it, true)
            val descriptor = it.getDescriptor(UUID.fromString("00002902-0000-1000-8000-00805f9b34fb"))
            descriptor.value = BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
            gatt?.writeDescriptor(descriptor)
        }
    }

    override fun onMtuChanged(gatt: BluetoothGatt, mtu: Int, status: Int) {
        if (status == BluetoothGatt.GATT_SUCCESS) {
            Log.w("BluetoothGattCallback", "ATT MTU changed to $mtu, success: true")
            // Tutaj możesz kontynuować z operacjami, które wymagają większego MTU
        } else {
            Log.e("BluetoothGattCallback", "ATT MTU change failed, status: $status")
            // Obsłuż przypadki, gdy zmiana MTU nie powiedzie się
        }
    }

    override fun onCharacteristicChanged(
        gatt: BluetoothGatt,
        characteristic: BluetoothGattCharacteristic,
        value: ByteArray
    ) {
        super.onCharacteristicChanged(gatt, characteristic, value)
        if (characteristic == characteristicNotifi) {
            activity.testString = String(characteristic.value)
        }
    }

    override fun onCharacteristicWrite(
        gatt: BluetoothGatt?,
        characteristic: BluetoothGattCharacteristic?,
        status: Int
    ) {
        if (status == BluetoothGatt.GATT_SUCCESS) {
            // Zapisano dane pomyślnie
            Log.d("BLE", "Zapisano dane pomyślnie.")
        } else {
            // Błąd podczas zapisu
            Log.e("BLE", "Błąd podczas zapisu danych: $status")
        }
    }

    override fun onCharacteristicRead(
        gatt: BluetoothGatt,
        characteristic: BluetoothGattCharacteristic,
        status: Int
    ) {
        with(characteristic) {
            when (status) {
                BluetoothGatt.GATT_SUCCESS -> {
                    Log.i("BluetoothGattCallback", "Read characteristic $uuid:\n${value}")
                    activity.testString = String(characteristic.value)
                }
                BluetoothGatt.GATT_READ_NOT_PERMITTED -> {
                    Log.e("BluetoothGattCallback", "Read not permitted for $uuid!")
                }
                else -> {
                    Log.e("BluetoothGattCallback", "Characteristic read failed for $uuid, error: $status")
                }
            }
        }
    }
}