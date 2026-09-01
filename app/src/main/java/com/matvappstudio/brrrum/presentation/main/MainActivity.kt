package com.matvappstudio.brrrum.presentation.main

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.DragEvent
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.DecelerateInterpolator
import androidx.core.app.ActivityCompat
import androidx.core.graphics.toColorInt
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.viewpager.widget.ViewPager.OnPageChangeListener
import com.github.florent37.viewanimator.ViewAnimator
import com.matvappstudio.brrrum.Contract.Companion.CELL_COUNT
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.dashboarddevices.base.DashboardPagerDevice
import com.matvappstudio.brrrum.dashboarddevices.base.DeviceType
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.databinding.ActivityMainBinding
import com.matvappstudio.brrrum.dragndroppager.DNDItem
import com.matvappstudio.brrrum.dragndroppager.DNDUtils
import com.matvappstudio.brrrum.dragndroppager.fragment.FCollectionAdapter
import com.matvappstudio.brrrum.obd.ObdService
import com.matvappstudio.brrrum.obd.models.PidObj
import com.matvappstudio.brrrum.presentation.aiagent.AiAgentFragment
import com.matvappstudio.brrrum.presentation.base.BaseActivity
import com.matvappstudio.brrrum.presentation.base.startActivityWithFragment
import com.matvappstudio.brrrum.presentation.connect.startConnectActivity
import com.matvappstudio.brrrum.presentation.diagnostic.fault_list.FaultListFragment
import com.matvappstudio.brrrum.presentation.dialog.AppAlertDialog
import com.matvappstudio.brrrum.presentation.dialog.ButtonStyle
import com.matvappstudio.brrrum.presentation.dialog.DialogButton
import com.matvappstudio.brrrum.presentation.main.add_device.choose_pid.ChoosePidDialog
import com.matvappstudio.brrrum.presentation.main.add_device.choose_size.ChooseSizeDialog
import com.matvappstudio.brrrum.presentation.main.add_device.choose_type.ChooseDeviceTypeDialog
import com.matvappstudio.brrrum.presentation.main.charts.ChartLiveFragment
import com.matvappstudio.brrrum.presentation.main.garage.MyGarageFragment
import com.matvappstudio.brrrum.presentation.main.home.FragmentHome
import com.matvappstudio.brrrum.presentation.main.settings.SettingsFragment
import com.matvappstudio.brrrum.utils.Converter.toDashboardDevice
import com.matvappstudio.brrrum.utils.Converter.toDndItem
import com.matvappstudio.brrrum.utils.OverScrollHelper.setUpOverScroll
import com.matvappstudio.brrrum.utils.PidUtility
import com.matvappstudio.brrrum.utils.dpToPx
import com.matvappstudio.brrrum.utils.isVisible
import com.matvappstudio.brrrum.utils.makeGone
import com.matvappstudio.brrrum.utils.makeInvisible
import com.matvappstudio.brrrum.utils.makeVisible
import com.matvappstudio.brrrum.utils.preventMultiTap
import com.matvappstudio.convex_bottombar.SpaceItem
import com.matvappstudio.convex_bottombar.SpaceOnClickListener
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel
import timber.log.Timber

class MainActivity : BaseActivity<ActivityMainBinding>(), ChoosePidDialog.ChoosePidDialogCallback {

    private val viewModel: MainViewModel by viewModel()
    private val prefsRepo: PrefsRepo by inject()
    private var adapter: FCollectionAdapter? = null
    private var defaultPids: List<PidObj> = emptyList()
    private var pagePos: Int = 0
    private var homeFragment: FragmentHome? = null

    private var homePids: List<String> = emptyList()
        get() {
            return defaultPids.filter {
                it.pidCode == "010D" || // VEHICLE_SPEED
                        it.pidCode == "010C" || // ENGINE_RPM
                        it.pidCode == "010F" || // INTAKE_AIR_TEMP
                        it.pidCode == "0105" || // ENGINE_COOLANT_TEMP
                        it.pidCode == "015C" || // ENGINE_OIL_TEMP
                        it.pidCode == "0110"    // MAF_AIR_FLOW
            }.map { it.pidCode }.toMutableList().apply { add("ATRV") } // VOLTAGE
        }

    override fun showActionBtn() = true
    override fun withGoBack() = false
    override fun useToolbar() = true
    override fun getViewBinding() = ActivityMainBinding.inflate(layoutInflater)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        checkPermissions()

//        if (prefsRepo.isShowBetaDialog)
//            AppAlertDialog.Builder()
//                .setTitle(getString(R.string.title_beta_version))
//                .setSubtitle(getString(R.string.subtitle_this_app_in_beta_test))
//                .addButton(DialogButton(getString(R.string.btn_ok), ButtonStyle.ButtonOrange))
//                .addButton(
//                    DialogButton(getString(R.string.btn_dont_remind), ButtonStyle.ButtonMain) {
//                        prefsRepo.isShowBetaDialog = false
//                    })
//                .build()
//                .show(supportFragmentManager)
    }

    private fun checkPermissions() {
        val permissions = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            permissions.add(Manifest.permission.BLUETOOTH_SCAN)
            permissions.add(Manifest.permission.BLUETOOTH_CONNECT)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        permissions.add(Manifest.permission.ACCESS_FINE_LOCATION)
        
        val toRequest = permissions.filter { 
            ActivityCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED 
        }
        if (toRequest.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, toRequest.toTypedArray(), 101)
        }
    }

    override fun setUp() {
        startEntryAnimation()
        lifecycleScope.launch {
            // 1. Починаємо фонове завантаження даних
            viewModel.getPids()
            viewModel.getDevices()

            // 2. Ініціалізуємо компоненти
            setUpBottomBar()
            setUpViewPager()

            binding.apply {
                btnAction.setOnClickListener { startConnectActivity() }
                btnAddDevice.setOnClickListener {
                    it.preventMultiTap { startAddPidFlow() }
                }
            }

            // 3. Починаємо спостереження
            observe()
            observeDiagnostic()
        }
    }



    private fun observeDiagnostic() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                combine(
                    ObdService.connectionFlow,
                    ObdService.currentFaults
                ) { connection, faults ->
                    if (connection == null) 0
                    else faults.size
                }.collect { count ->
                    if (count > 0) {
                        showDiagnosticBadge(count)
                    } else {
                        binding.spaceNavigationView.hideBadgeAtIndex(1)
                    }
                }
            }
        }
    }

    private fun observe() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.dashboardDevices.collect { devices ->
                        withContext(Dispatchers.Default) {
                            val isMetric = prefsRepo.isMetric
                            viewModel.obdReader.isMetric = isMetric
                            val dndItems = devices.map { it.toDndItem(isMetric) }

                            val adapterList = adapter?.item_list ?: emptyList()
                            val isSame = dndItems.size == adapterList.size &&
                                    dndItems.all { newItem ->
                                        adapterList.any { oldItem ->
                                            oldItem.itemId == newItem.itemId &&
                                                    oldItem.x == newItem.x &&
                                                    oldItem.y == newItem.y &&
                                                    oldItem.page_num == newItem.page_num &&
                                                    oldItem.cell_width_ratio == newItem.cell_width_ratio &&
                                                    oldItem.cell_height_ratio == newItem.cell_height_ratio &&
                                                    oldItem.deviceId == newItem.deviceId &&
                                                    oldItem.title == newItem.title &&
                                                    oldItem.unit == newItem.unit
                                        }
                                    }

                            if (!isSame || adapter == null) {
                                withContext(Dispatchers.Main) {
                                    updateViewPager(dndItems)
                                }
                            }
                        }
                    }
                }
                launch { viewModel.defaultPids.collect { 
                        defaultPids = it
                    viewModel.setStaticPids(homePids)
                    syncVisiblePids()
                } }
                launch {
                    viewModel.obdData.collect { (pid, value) ->
                        adapter?.setValueFor(pid, value)
                    }
                }
                launch {
                    viewModel.connectionState.collect { deviceName ->
                        if (deviceName != null) {
                            if (defaultPids.isNotEmpty()) {
                                viewModel.setStaticPids(homePids)
                                syncVisiblePids()
                            }

                            baseBinding.apply {
                                setTitle(deviceName)
                                toolbar.btnAction.setImageResource(R.drawable.ic_adapter_connected)
                                toolbar.btnAction.setOnClickListener {
                                    it.preventMultiTap {
                                        AppAlertDialog.Builder()
                                            .setTitle(getString(R.string.are_you_sure))
                                            .setSubtitle(getString(R.string.subtitle_close_connection))
                                            .addButton(DialogButton(getString(R.string.btn_cancel), ButtonStyle.ButtonStrokeAccent) {})
                                            .addButton(DialogButton(getString(R.string.btn_disconnect), ButtonStyle.ButtonOrange) { viewModel.disconnect() })
                                            .build().show(supportFragmentManager)
                                    }
                                }
                            }
//                            binding.spaceNavigationView.changeCenterButtonBackground(R.drawable.bg_fab_search_gradient)
                        } else {
                            baseBinding.apply {
                                toolbar.btnAction.setImageResource(R.drawable.ic_adapter_disconnected)
                                toolbar.btnAction.setOnClickListener { startConnectActivity() }
                                adapter?.resetAll()
                                setTitle("")
                            }
//                            binding.spaceNavigationView.changeCenterButtonBackground(R.drawable.bg_fab_search_gradient_disabled)
                        }
                    }
                }
                launch {
                    prefsRepo.optimizePerformanceFlow.collect {
                        syncVisiblePids()
                    }
                }
            }
        }
    }

    private fun getPagePids(pos: Int): List<String> {
        val isOptimize = prefsRepo.isOptimizePerformance
        
        val pidsToCollect = if (isOptimize) {
            if (pos == 0) homePids else {
                adapter?.item_list?.filter { it.page_num == pos }?.map { it.deviceId } ?: emptyList()
            }
        } else {
            val allPagesPids = adapter?.item_list?.map { it.deviceId }?.toMutableList() ?: mutableListOf()
            allPagesPids.addAll(homePids)
            allPagesPids
        }

        val simplePids = pidsToCollect.filter { !it.contains("|") }.toMutableList()
        val complexPids = pidsToCollect.filter { it.contains("|") }

        complexPids.forEach { it.split("|").forEach { simplePids.add(it) } }
        
        val filtered = simplePids.distinct()
        Timber.d("getPagePids() -> pos = $pos, optimize=$isOptimize, pids=${filtered.size}")
        return filtered
    }

    override fun onPause() {
        super.onPause()
        viewModel.setVisiblePids(emptyList())
    }

    override fun onResume() {
        super.onResume()
        val isMetric = prefsRepo.isMetric
        viewModel.obdReader.isMetric = isMetric
        viewModel.getDevices()
        viewModel.setVisiblePids(getPagePids(binding.viewPager.currentItem))
    }

    private fun startAddPidFlow() {
        binding.apply {
            ChooseDeviceTypeDialog { deviceType ->

                val deviceId =
                    DashboardPagerDevice.getDeviceByType(this@MainActivity, deviceType).deviceId
                
                if (deviceType == DeviceType.MONITOR_STATUS) {
                    ChooseSizeDialog(deviceType, "0101") { type, deviceID, deviceSize ->
                        val spot = adapter?.findFirstFreeSpot(viewPager.currentItem, deviceSize.width, deviceSize.height)
                        val device = DNDItem(
                            itemId = System.currentTimeMillis(),
                            title = PidUtility.getDeviceNameBy(this@MainActivity, deviceID),
                            cell_height_ratio = deviceSize.height,
                            cell_width_ratio = deviceSize.width,
                            x = spot?.first ?: 0, y = spot?.second ?: 0,
                            deviceType = type,
                            page_num = viewPager.currentItem,
                            deviceId = deviceID,
                            unit = ""
                        ).toDashboardDevice()
                        viewModel.addDevice(device)
                    }.showWithDelay(supportFragmentManager, 250)
                } else if (deviceType == DeviceType.MULTI_PID) {
                    ChoosePidDialog(defaultPids, deviceType, isMultiSelect = true) { selectedPids ->
                        val combinedId = selectedPids.joinToString("|") { it.pidCode }
                        ChooseSizeDialog(deviceType, combinedId) { type, deviceID, deviceSize ->
                            val spot = adapter?.findFirstFreeSpot(viewPager.currentItem, deviceSize.width, deviceSize.height)
                            val device = DNDItem(
                                itemId = System.currentTimeMillis(),
                                title = getString(R.string.title_pid_monitor),
                                cell_height_ratio = deviceSize.height,
                                cell_width_ratio = deviceSize.width,
                                x = spot?.first ?: 0, y = spot?.second ?: 0,
                                deviceType = type,
                                page_num = viewPager.currentItem,
                                deviceId = deviceID,
                                unit = ""
                            ).toDashboardDevice()
                            viewModel.addDevice(device)
                        }.showWithDelay(supportFragmentManager, 250)
                    }.showWithDelay(supportFragmentManager, 250)
                } else if (deviceId.isEmpty()) {
                    ChoosePidDialog(defaultPids, deviceType) { pid ->
                        ChooseSizeDialog(
                            deviceType,
                            pid.first().pidCode
                        ) { deviceType, deviceId, deviceSize ->
                            val isMetric = prefsRepo.isMetric
                            val spot = adapter?.findFirstFreeSpot(viewPager.currentItem, deviceSize.width, deviceSize.height)
                            val device = DNDItem(
                                itemId = System.currentTimeMillis(),
                                PidUtility.getDeviceNameBy(this@MainActivity, deviceId),
                                deviceSize.height, deviceSize.width,
                                spot?.first ?: 0,
                                spot?.second ?: 0,
                                deviceType,
                                viewPager.currentItem,
                                deviceId,
                                PidUtility.getDeviceDimenBy(this@MainActivity, deviceId, isMetric)
                            ).toDashboardDevice()

                            viewModel.addDevice(device)

                        }.showWithDelay(supportFragmentManager, 250)

                    }.showWithDelay(supportFragmentManager, 250)
                } else {
                    ChooseSizeDialog(
                        deviceType,
                        deviceId
                    ) { type, deviceID, deviceSize ->
                        val isMetric = prefsRepo.isMetric
                        val spot = adapter?.findFirstFreeSpot(viewPager.currentItem, deviceSize.width, deviceSize.height)
                        val device = DNDItem(
                            itemId = System.currentTimeMillis(),
                            PidUtility.getDeviceNameBy(this@MainActivity, deviceID),
                            deviceSize.height, deviceSize.width,
                            spot?.first ?: 0,
                            spot?.second ?: 0,
                            type,
                            viewPager.currentItem,
                            deviceID,
                            PidUtility.getDeviceDimenBy(this@MainActivity, deviceID, isMetric)
                        ).toDashboardDevice()

                        viewModel.addDevice(device)

                    }.showWithDelay(supportFragmentManager, 250)
                }

            }.showWithDelay(supportFragmentManager, 100)
        }
    }


    private var pendingItems: List<DNDItem>? = null

    private fun syncVisiblePids(pos: Int = binding.viewPager.currentItem) {
        lifecycleScope.launch(Dispatchers.Default) {
            val pids = getPagePids(pos)
            viewModel.setVisiblePids(pids)
        }
    }

    private fun updateViewPager(items: List<DNDItem>) {
        Timber.d("updateViewPager() -> items = ${items.size}")
        binding.apply {
            val currentItem = viewPager.currentItem
            if (homeFragment == null) homeFragment = FragmentHome()
            
            if (adapter == null) {
                pendingItems = items
                return
            }
            
            adapter?.headerFragment = homeFragment
            adapter?.updateItemList(items)

            if (viewPager.adapter == null) {
                viewPager.adapter = adapter
                indicator.setViewPager(viewPager)
            }
            viewPager.currentItem = currentItem
            
            // Update visible PIDs when items change (e.g. new PID added to current page)
            syncVisiblePids()
        }
    }

    override fun getSupportedPids(): List<String> = viewModel.obdReader.getSupportedPidCommands()
    override fun isObdConnected(): Boolean = viewModel.isConnected()

    private fun setUpViewPager() {
        binding.apply {
            btnAddDevice.makeGone()

            viewPager.addOnPageChangeListener(object : OnPageChangeListener {
                override fun onPageScrolled(
                    position: Int,
                    positionOffset: Float,
                    positionOffsetPixels: Int
                ) {
                }

                override fun onPageSelected(position: Int) {
                    pagePos = position
                    
                    syncVisiblePids(position)

                    if (position == 0) {
                        ViewAnimator
                            .animate(btnAddDevice)
                            .translationY(0f, 90f.dpToPx)
                            .alpha(1f, 0f)
                            .duration(350)
                            .onStop { btnAddDevice.makeGone() }
                            .interpolator(AccelerateDecelerateInterpolator())
                            .start()
                    } else if (!btnAddDevice.isVisible()) {
                        ViewAnimator
                            .animate(btnAddDevice)
                            .onStart { btnAddDevice.makeVisible() }
                            .translationY(90f.dpToPx, 0f)
                            .alpha(0f, 1f)
                            .duration(350)
                            .interpolator(AccelerateDecelerateInterpolator())
                            .start()
                    }


                }

                override fun onPageScrollStateChanged(state: Int) {}
            })
            viewPager.offscreenPageLimit = 5
            viewPager.setUpOverScroll()

            // Safety net listener for drag start/end
            viewPager.setOnDragListener { _, event ->
                when (event.action) {
                    DragEvent.ACTION_DRAG_STARTED -> {
                        spaceNavigationView.makeInvisible()
                        deleteView.makeVisible()
                        deleteView.alpha = 0.2f
                    }
                    DragEvent.ACTION_DRAG_ENDED -> {
                        spaceNavigationView.makeVisible()
                        deleteView.makeGone()
                    }
                }
                false // We don't want to consume other events
            }

            viewPager.post {
                val height = viewPager.height
                val width = viewPager.width

                lifecycleScope.launch {
                    val newAdapter = withContext(Dispatchers.Default) {
                        Timber.d("height = $height, width = $width")
                        val multiplier = (width.toFloat() - 16.dpToPx) / height.toFloat()
                        val rowCount = if (multiplier > 0) (CELL_COUNT / multiplier).toInt().coerceAtLeast(1) else 1

                        FCollectionAdapter(
                            supportFragmentManager,
                            rowCount, CELL_COUNT,
                            pendingItems ?: emptyList(),
                            DNDUtils.defaultAutoSwipe(viewPager),
                            pageCount = 5
                        )
                    }

                    adapter = newAdapter

                    var dndItem: DNDItem? = null

                    deleteView.setOnDragListener { v, event ->
                        if (event.action == DragEvent.ACTION_DRAG_ENTERED) {
                            deleteView.alpha = 1.0f
                        } else if (event.action == DragEvent.ACTION_DROP) {
                            dndItem?.toDashboardDevice()?.let {
                                viewModel.deleteDevice(it)
                            }
                            spaceNavigationView.makeVisible()
                            deleteView.makeGone()
                        } else if (event.action == DragEvent.ACTION_DRAG_EXITED) {
                            deleteView.alpha = 0.2f
                        }
                        true
                    }

                    adapter?.setOnDragListener { item, event ->
                        dndItem = item
                        if (event.action == DragEvent.ACTION_DRAG_STARTED) {
                            Timber.d("ACTION_DRAG_STARTED")
                            spaceNavigationView.makeInvisible()
                            deleteView.makeVisible()
                            deleteView.alpha = 0.2f
                        } else if (event.action == DragEvent.ACTION_DRAG_ENTERED) {
                            Timber.d("ACTION_DRAG_ENTERED")
                        } else if (event.action == DragEvent.ACTION_DROP) {
                            Timber.d("ACTION_DROP")
                            spaceNavigationView.makeVisible()
                            deleteView.makeGone()
                        } else if (event.action == DragEvent.ACTION_DRAG_EXITED) {
                            Timber.d("ACTION_DRAG_EXITED")
                        }

                    }

                    adapter?.deleteView = binding.deleteView

                    adapter?.setOnChangeLocationListener { view ->
                        adapter?.item_list?.firstOrNull { it.itemId == view.itemId }?.let {
                            it.validateProperties()
                            viewModel.updateDevice(it.toDashboardDevice())
                        }
                    }

                    adapter?.setEditable(true)

                    adapter?.headerFragment = FragmentHome()
                    viewPager.adapter = adapter

                    handler.postDelayed({
                        indicator.setViewPager(viewPager)
                    }, 1000)
                }
            }


        }
    }

    private fun startEntryAnimation() {
        baseBinding.root.alpha = 0f
        baseBinding.root.scaleX = 8f
        baseBinding.root.scaleY = 8f

        ViewAnimator.animate(baseBinding.root)
            .scale(8f, 1f)
            .alpha(0f, 1f)
            .duration(800)
            .interpolator(DecelerateInterpolator())
            .start()
    }

    private fun showDiagnosticBadge(errorCount: Int) {
        binding.spaceNavigationView.showBadgeAtIndex(1, errorCount, "#FF0000".toColorInt())
    }
    private fun setUpBottomBar() {
        binding.apply {
            spaceNavigationView.initWithSaveInstanceState(Bundle.EMPTY)

            spaceNavigationView.addSpaceItem(SpaceItem(R.drawable.ic_chart))
            spaceNavigationView.addSpaceItem(SpaceItem(R.drawable.ic_engine_base))
            spaceNavigationView.addSpaceItem(SpaceItem(R.drawable.ic_garage))
            spaceNavigationView.addSpaceItem(SpaceItem(R.drawable.ic_settings))

            spaceNavigationView.setSpaceOnClickListener(object : SpaceOnClickListener {
                override fun onCentreButtonClick() {
                    startActivityWithFragment(AiAgentFragment::class.java, getString(R.string.title_ai_agent))
                }

                override fun onItemClick(itemIndex: Int, itemName: String?) {
                    handleMenuItemClick(itemIndex)
                }

                override fun onItemReselected(itemIndex: Int, itemName: String?) {
                    handleMenuItemClick(itemIndex)
                }
            })
        }
    }

    private fun handleMenuItemClick(itemIndex: Int) {
        when (itemIndex) {
            0 -> startActivityWithFragment(ChartLiveFragment::class.java, getString(R.string.title_live))
            1 -> startActivityWithFragment(FaultListFragment::class.java,getString(R.string.title_faults))
            2 -> startActivityWithFragment(MyGarageFragment::class.java, getString(R.string.title_my_garage))
            3 -> startActivityWithFragment(SettingsFragment::class.java, getString(R.string.title_settings))
        }
    }
}
