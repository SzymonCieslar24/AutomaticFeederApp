package com.example.automaticfeeder

import android.Manifest
import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothManager
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.View
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.automaticfeeder.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.LocalTime
import java.util.Date
import java.util.UUID


class MainActivity : AppCompatActivity(), ItemClickListener {
    private lateinit var binding: ActivityMainBinding

    private val taskViewModel: ItemViewModel by viewModels {
        ItemModelFactory((application as AutomaticFeederApplication).repository)
    }
    private var isExpanded = false

    var isConnected = false

    private val SHARED_PREF_NAME = "MySharedPrefs"
    private val LAST_SYNCHRONIZED_KEY = "lastSynchronized"

    var lastSynchronized : String = "Never"
    private val scanHandler = Handler()
    private val SCAN_PERIOD: Long = 2000

    private val scanRunnable = Runnable {
        stopBleScan()
    }

    private val fromBottomFabAnim: Animation by lazy {
        AnimationUtils.loadAnimation(this, R.anim.from_bottom_fab)
    }
    private val toBottomFabAnim: Animation by lazy {
        AnimationUtils.loadAnimation(this, R.anim.to_bottom_fab)
    }
    private val rotateClockWiseFabAnim: Animation by lazy {
        AnimationUtils.loadAnimation(this, R.anim.rotate_clock_wise)
    }
    private val rotateAntiClockWiseFabAnim: Animation by lazy {
        AnimationUtils.loadAnimation(this, R.anim.rotate_anti_clock_wise)
    }
    var bluetoothGatt: BluetoothGatt? = null

    private val ENABLE_BLUETOOTH_REQUEST_CODE = 1
    private var isScanning = false
    var testString = ""

    val gattCallback = object : GattCallback(this) {}

    private val bleScanner by lazy {
        bluetoothAdapter.bluetoothLeScanner
    }

    val bluetoothAdapter: BluetoothAdapter by lazy {
        val bluetoothManager = getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
        bluetoothManager.adapter
    }

    private val scanSettings = ScanSettings.Builder()
        .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
        .build()

    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            with(result.device) {
                Log.i("ScanCallback", "Found BLE device! Name: ${name ?: "Unnamed"}, address: $address")
                if(result.device.address == "F4:12:FA:6A:95:79"){
                    stopBleScan()
                    result.device.connectGatt(this@MainActivity,false, gattCallback)
                }
            }
        }
    }

    fun promptEnableBluetooth() {
        val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
        startActivityForResult(enableBtIntent, ENABLE_BLUETOOTH_REQUEST_CODE)
    }

    override fun onResume() {
        super.onResume()
        if (!hasRequiredRuntimePermissions()) {
            requestRelevantRuntimePermissions()
        }
        else if (!bluetoothAdapter.isEnabled) {
            promptEnableBluetooth()
        }
        else {
            runBleScan()
        }
    }

    fun runBleScan() {
        if(!isConnected)
            startBleScan()

        // Wprowadź opóźnienie przed sprawdzeniem flagi
        Handler().postDelayed({
            // Sprawdź flagę po zakończeniu skanowania
            if (isConnected) {
                Toast.makeText(this,"Connected with the feeder",Toast.LENGTH_SHORT).show()
            }
            else {
                Toast.makeText(this,"Cannot connect with the desired device", Toast.LENGTH_SHORT).show()
            }
        }, SCAN_PERIOD)

        val sharedPreferences = getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE)
        lastSynchronized = sharedPreferences.getString(LAST_SYNCHRONIZED_KEY, "Never") ?: "Never"
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == ENABLE_BLUETOOTH_REQUEST_CODE) {
            if (resultCode == Activity.RESULT_OK) {
                startBleScan()
            } else {

            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        shrinkFab()
        binding.expandBtn.setOnClickListener {
            if (isExpanded) {
                expandFab()
            } else {
                shrinkFab()
            }
        }
        binding.transparentBg.setOnClickListener {
            shrinkFab()
        }
        binding.addBtn.setOnClickListener {
            NewItemSheet(null, gattCallback).show(supportFragmentManager, "newTaskTag")
        }
        binding.nowBtn.setOnClickListener {
            val dateFormat = SimpleDateFormat("HH:mm")
            val currentTime = Date()
            val feedNowItem = Item(
                time = dateFormat.format(currentTime),
                amount = 1,
                isOn = true
            )
            NewItemSheet(feedNowItem, gattCallback).show(supportFragmentManager, "feedNowTag")
        }
        binding.settingsBtn.setOnClickListener {
            SettingsView(this, gattCallback).show(supportFragmentManager, "settings")
        }
        setRecyclerView()
        val nameObserver = Observer<List<Item>> { newName ->
            GlobalScope.launch(Dispatchers.Main) {
                var itemsAsString = ""
                for (item in (application as AutomaticFeederApplication).repository.getAllTaskItemsSync()) {
                    if (item.isOn)
                        itemsAsString += ("${item.time},${item.amount}\n")
                }
                if (isConnected) {
                    val currentTime: LocalTime = LocalTime.now()
                    val time : String =  currentTime.hour.toString() + ":" + currentTime.minute.toString() + ":" + currentTime.second.toString() + ",0\n"
                    gattCallback.feedNow(time + itemsAsString)
                    lastSynchronized = SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(Date())
                    val sharedPreferences = getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE)
                    sharedPreferences.edit().putString(LAST_SYNCHRONIZED_KEY, lastSynchronized).apply()
                }
            }
        }

        // Observe the LiveData, passing in this activity as the LifecycleOwner and the observer.
        taskViewModel.taskItems.observe(this, nameObserver)
    }

    private fun shrinkFab() {
        binding.expandBtn.startAnimation(rotateAntiClockWiseFabAnim)
        binding.nowBtn.startAnimation(toBottomFabAnim)
        binding.addBtn.startAnimation(toBottomFabAnim)
        binding.settingsBtn.startAnimation(toBottomFabAnim)
        binding.settingsBtn.animation.setAnimationListener(object : Animation.AnimationListener {
            override fun onAnimationStart(animation: Animation?) {
                binding.nowBtn.isEnabled = false
                binding.addBtn.isEnabled = false
                binding.settingsBtn.isEnabled = false
            }

            override fun onAnimationEnd(animation: Animation?) {
                binding.nowBtn.clearAnimation()
                binding.addBtn.clearAnimation()
                binding.settingsBtn.clearAnimation()
                binding.nowBtn.visibility = View.GONE
                binding.addBtn.visibility = View.GONE
                binding.settingsBtn.visibility = View.GONE
                binding.transparentBg.visibility = View.GONE
            }

            override fun onAnimationRepeat(animation: Animation?) {
            }
        })
        isExpanded = !isExpanded
    }

    private fun expandFab() {
        binding.expandBtn.startAnimation(rotateClockWiseFabAnim)
        binding.nowBtn.startAnimation(fromBottomFabAnim)
        binding.addBtn.startAnimation(fromBottomFabAnim)
        binding.settingsBtn.startAnimation(fromBottomFabAnim)
        binding.settingsBtn.animation.setAnimationListener(object : Animation.AnimationListener {
            override fun onAnimationStart(animation: Animation?) {
                binding.nowBtn.isEnabled = true
                binding.addBtn.isEnabled = true
                binding.settingsBtn.isEnabled = true
            }

            override fun onAnimationEnd(animation: Animation?) {
                binding.nowBtn.visibility = View.VISIBLE
                binding.addBtn.visibility = View.VISIBLE
                binding.settingsBtn.visibility = View.VISIBLE
                binding.transparentBg.visibility = View.VISIBLE
            }

            override fun onAnimationRepeat(animation: Animation?) {
            }
        })
        isExpanded = !isExpanded
    }


    private fun startBleScan() {
        if (!hasRequiredRuntimePermissions()) {
            requestRelevantRuntimePermissions()
        } else {
            if (ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.BLUETOOTH_SCAN
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
            bleScanner.startScan(null, scanSettings, scanCallback)
            isScanning = true
            scanHandler.postDelayed(scanRunnable, SCAN_PERIOD)
        }
    }

    private fun stopBleScan() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.BLUETOOTH_SCAN
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return
        }
        bleScanner.stopScan(scanCallback)
        isScanning = false
        scanHandler.removeCallbacks(scanRunnable)
    }

    private fun setRecyclerView()
    {
        val mainActivity = this
        taskViewModel.taskItems.observe(this){
            binding.timesRecycleView.apply {
                layoutManager = LinearLayoutManager(applicationContext)
                adapter = ItemAdapter(it, mainActivity, taskViewModel)
            }
        }
    }

    override fun editTaskItem(taskItem: Item)
    {
        NewItemSheet(taskItem, gattCallback).show(supportFragmentManager,"newTaskTag")
    }

    override fun completeTaskItem(taskItem: Item)
    {
        //taskViewModel.setCompleted(taskItem)
    }

    override fun deleteTaskItem(taskItem: Item)
    {
        //taskViewModel.setCompleted(taskItem)
    }

}