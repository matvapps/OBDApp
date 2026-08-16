package com.matvappstudio.obdapp.presentation.main

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.DragEvent
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.viewpager.widget.ViewPager.OnPageChangeListener
import com.github.florent37.viewanimator.ViewAnimator
import com.matvappstudio.convex_bottombar.SpaceOnClickListener
import com.matvappstudio.dndp.Fragment.FCollectionAdapter
import com.matvappstudio.dndp.Fragment.FPage
import com.matvappstudio.obdapp.Contract.Companion.CELL_COUNT
import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.dashboarddevices.base.DashboardPagerDevice
import com.matvappstudio.obdapp.databinding.ActivityMainBinding
import com.matvappstudio.obdapp.dragndroppager.DND.DNDItem
import com.matvappstudio.obdapp.dragndroppager.DND.DNDUtils
import com.matvappstudio.obdapp.obd.models.PID
import com.matvappstudio.obdapp.obd.models.PidObj
import com.matvappstudio.obdapp.presentation.base.BaseActivity
import com.matvappstudio.obdapp.presentation.connect.startConnectActivity
import com.matvappstudio.obdapp.presentation.diagnostic.startDiagnosticActivity
import com.matvappstudio.obdapp.presentation.dialog.AppAlertDialog
import com.matvappstudio.obdapp.presentation.dialog.ButtonStyle
import com.matvappstudio.obdapp.presentation.dialog.DialogButton
import com.matvappstudio.obdapp.presentation.main.add_device.choose_pid.ChoosePidDialog
import com.matvappstudio.obdapp.presentation.main.add_device.choose_size.ChooseSizeDialog
import com.matvappstudio.obdapp.presentation.main.add_device.choose_type.ChooseDeviceTypeDialog
import com.matvappstudio.obdapp.presentation.main.home.FragmentHome
import com.matvappstudio.obdapp.repo.prefs.PrefsRepo
import com.matvappstudio.obdapp.utils.Converter.toDNDItem
import com.matvappstudio.obdapp.utils.Converter.toDashboardDevice
import com.matvappstudio.obdapp.utils.OverScrollHelper.setUpOverScroll
import com.matvappstudio.obdapp.utils.PidUtility
import com.matvappstudio.obdapp.utils.dpToPx
import com.matvappstudio.obdapp.utils.isVisible
import com.matvappstudio.obdapp.utils.makeGone
import com.matvappstudio.obdapp.utils.makeInvisible
import com.matvappstudio.obdapp.utils.makeVisible
import com.matvappstudio.obdapp.utils.toGson
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel
import timber.log.Timber

class MainActivity : BaseActivity<ActivityMainBinding>() {

    private val viewModel: MainViewModel by viewModel()
    private var adapter: FCollectionAdapter? = null
    private var defaultPids: List<PidObj> = emptyList()
    private var pagePos: Int = 0

    private var homePids: List<String> = emptyList()
        get() {
            return defaultPids.filter {
                it.pidCode == PID.VEHICLE_SPEED.command ||
                        it.pidCode == PID.ENGINE_RPM.command ||
                        it.pidCode == PID.INTAKE_AIR_TEMP.command ||
                        it.pidCode == PID.ENGINE_COOLANT_TEMP.command ||
                        it.pidCode == PID.ENGINE_OIL_TEMP.command ||
                        it.pidCode == PID.MAF_AIR_FLOW.command
            }.map { it.pidCode }.toMutableList().apply { add(PID.VOLTAGE.command) }
        }

    override fun showBluetoothBtn() = true
    override fun withGoBack() = false
    override fun useToolbar() = true
    override fun getViewBinding() = ActivityMainBinding.inflate(layoutInflater)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        checkPermissions()
        val prefsRepo = PrefsRepo(this)

        if (prefsRepo.isShowBetaDialog)
            AppAlertDialog.Builder()
                .setTitle(getString(R.string.title_beta_version))
                .setSubtitle(getString(R.string.subtitle_this_app_in_beta_test))
                .addButton(DialogButton(getString(R.string.btn_ok), ButtonStyle.ButtonOrange))
                .addButton(
                    DialogButton(getString(R.string.btn_dont_remind), ButtonStyle.ButtonMain) {
                        prefsRepo.isShowBetaDialog = false
                    })
                .build()
                .show(supportFragmentManager)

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
        binding.apply {
            setUpBottomBar()
            setUpViewPager()
            setUpProgressBar()

            baseBinding.toolbar.btnBluetooth.setOnClickListener { startConnectActivity() }
            btnAddDevice.setOnClickListener { startAddPidFlow() }

            baseBinding.toolbar.btnMain.apply {
                setImageResource(R.drawable.ic_message_support)
                makeVisible()
                setOnClickListener {
                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                        data = Uri.parse("mailto:")
                        putExtra(Intent.EXTRA_EMAIL, arrayOf("matvappstudio@gmail.com"))
                        putExtra(Intent.EXTRA_SUBJECT, "")
                        putExtra(Intent.EXTRA_TEXT, "\n\nDevice Model: ${Build.BRAND} ${Build.MODEL}\nSystem Version: ${Build.VERSION.RELEASE}")
                    }
                    startActivity(Intent.createChooser(intent, "Send feedback"))
                }
            }
        }
        observe()
        viewModel.getPids()
        viewModel.getDevices()
    }

    private fun observe() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.dashboardDevices.collect { updateViewPager(it.map { it.toDNDItem() }) } }
                launch { viewModel.defaultPids.collect { defaultPids = it } }
                launch {
                    viewModel.obdData.collect { (pid, value) ->
                        adapter?.setValueFor(pid, value.toFloatOrNull() ?: 0f)
                    }
                }
                launch {
                    viewModel.connectionState.collect { deviceName ->
                        if (deviceName != null) {
                            baseBinding.apply {
                                setTitle(deviceName)
                                toolbar.btnBluetooth.setImageResource(R.drawable.ic_bluetooth_enabled)
                                toolbar.btnBluetooth.setOnClickListener {
                                    AppAlertDialog.Builder()
                                        .setTitle(getString(R.string.are_you_sure))
                                        .setSubtitle(getString(R.string.subtitle_close_connection))
                                        .addButton(DialogButton(getString(R.string.btn_cancel), ButtonStyle.ButtonStrokeAccent) {})
                                        .addButton(DialogButton(getString(R.string.btn_disconnect), ButtonStyle.ButtonOrange) { viewModel.disconnect() })
                                        .build().show(supportFragmentManager)
                                }
                            }
                        } else {
                            baseBinding.apply {
                                toolbar.btnBluetooth.setImageResource(R.drawable.ic_bluetooth_disabled)
                                toolbar.btnBluetooth.setOnClickListener { startConnectActivity() }
                                adapter?.resetAll()
                                setTitle("")
                            }
                        }
                    }
                }
            }
        }
    }

    private fun setUpProgressBar() {
//        val pb = CustomProgressBar(this, null)
//        pb.layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, 18.dpToPx)
//        pb.setPadding(20, 0, 20, 0)
//        binding.layoutTest.addView(pb)
//
//        val l: OnSeekBarChangeListener = object : OnSeekBarChangeListener {
//            override fun onStopTrackingTouch(seekBar: SeekBar) {}
//            override fun onStartTrackingTouch(seekBar: SeekBar) {}
//            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
//                val newProgress = pb.max * progress / seekBar.max
//                Timber.d("onProgressChanged $newProgress")
//                pb.progress = newProgress
//            }
//        }
//
//            val sb = SeekBar(this)
//            sb.max = 20
//            sb.setOnSeekBarChangeListener(l)
//            sb.setPadding(20, 20, 20, 0)
//            binding.layoutTest.addView(sb)

    }


    private fun getPidObjByCode(code: String) =
        defaultPids.firstOrNull { it.pidCode == code }

    private fun getPagePids(pos: Int): List<String> {
        if (pos == 0) return homePids
        Timber.d("getPagePids() -> pos = $pos, adapter.count=${adapter?.count}")
        val page = (adapter?.getItem(pos) as FPage)
        val pids = page.getItemList().filter { it.page_num == pos }.map { it.deviceId }

        val simplePids = pids.filter { !it.contains("|") }.toMutableList()
        val complexPids = pids.filter { it.contains("|") }

        complexPids.forEach { it.split("|").forEach { simplePids.add(it) } }
        Timber.d("getPagePids() -> pids=$simplePids")
        return simplePids
    }

    override fun onPause() {
        super.onPause()
        viewModel.setVisiblePids(emptyList())
    }

    override fun onResume() {
        super.onResume()
        viewModel.setVisiblePids(getPagePids(binding.viewPager.currentItem))
    }



    private fun startAddPidFlow() {
        binding.apply {
            ChooseDeviceTypeDialog { deviceType ->

                val deviceId =
                    DashboardPagerDevice.getDeviceByType(this@MainActivity, deviceType).deviceId
                if (deviceId.isEmpty()) {
                    ChoosePidDialog(defaultPids, deviceType) { pid ->
                        ChooseSizeDialog(
                            deviceType,
                            pid.pidCode
                        ) { deviceType, deviceId, deviceSize ->

                            val device = DNDItem(
                                itemId = System.currentTimeMillis(),
                                PidUtility.getDeviceNameBy(this@MainActivity, deviceId),
                                deviceSize.height, deviceSize.width,
                                0,
                                0,
                                deviceType,
                                viewPager.currentItem,
                                deviceId,
                                PidUtility.getDeviceDimenBy(this@MainActivity, deviceId)
                            ).toDashboardDevice()

                            viewModel.addDevice(device)

                        }.showWithDelay(supportFragmentManager, 250)

                    }.showWithDelay(supportFragmentManager, 250)
                } else {
                    ChooseSizeDialog(
                        deviceType,
                        deviceId
                    ) { type, deviceID, deviceSize ->

                        val device = DNDItem(
                            itemId = System.currentTimeMillis(),
                            "",
                            deviceSize.height, deviceSize.width,
                            0,
                            0,
                            type,
                            viewPager.currentItem,
                            deviceID,
                            ""
                        ).toDashboardDevice()

                        viewModel.addDevice(device)

                    }.showWithDelay(supportFragmentManager, 250)
                }

            }.showWithDelay(supportFragmentManager, 100)
        }
    }


    private fun updateViewPager(items: List<DNDItem>) {
        Timber.d("updateViewPager() -> items = ${items.map { "type = ${it.deviceType}, id = ${it.deviceId}" }}")
        binding.apply {
            val currentItem = binding.viewPager.currentItem
            adapter?.headerFragment = FragmentHome()
            adapter?.updateItemList(items)
            binding.viewPager.adapter = adapter
            binding.indicator.setViewPager(binding.viewPager)
            binding.viewPager.currentItem = currentItem
        }

    }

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

                    viewModel.setVisiblePids(getPagePids(position))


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


            viewPager.measure(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )

            viewPager.setUpOverScroll()

            viewPager.post {
                val height = viewPager.height
                val width = viewPager.width



                Timber.d("height = $height, width = $width")

                val multiplier = (width.toFloat() - 20.dpToPx) / height.toFloat()

                adapter = FCollectionAdapter(
                    supportFragmentManager,
                    (CELL_COUNT / multiplier).toInt(), CELL_COUNT,
                    emptyList(),
                    DNDUtils.defaultAutoSwipe(viewPager),
                    pageCount = 5
                )


                var dndItem: DNDItem? = null

                deleteView.setOnDragListener { v, event ->
                    if (event.action == DragEvent.ACTION_DRAG_ENTERED) {
                        deleteView.alpha = 1.0f
                    } else if (event.action == DragEvent.ACTION_DROP) {
                        dndItem?.toDashboardDevice()?.let {
                            viewModel.deleteDevice(it)
                        }
                        bottomBarContainer.makeVisible()
                        deleteView.makeGone()
                    } else if (event.action == DragEvent.ACTION_DRAG_EXITED) {
                        deleteView.alpha = 0.2f
                    }
                    true
                }

                adapter?.setOnDragListener { item, event ->
                    dndItem = item
                    if (event.action == DragEvent.ACTION_DRAG_STARTED) {
                        bottomBarContainer.makeInvisible()
                        deleteView.makeVisible()
                        deleteView.alpha = 0.2f
                    } else if (event.action == DragEvent.ACTION_DRAG_ENTERED) {

                    } else if (event.action == DragEvent.ACTION_DROP) {
                        bottomBarContainer.makeVisible()
                        deleteView.makeGone()
                    } else if (event.action == DragEvent.ACTION_DRAG_EXITED) {

                    }

                }

                adapter?.deleteView = binding.deleteView

                adapter?.setOnChangeLocationListener { view ->
                    adapter?.item_list?.firstOrNull { it.itemId == view.itemId }?.let {
                        Timber.d(it.toDashboardDevice().toGson())
                        viewModel.updateDevice(it.toDashboardDevice())
                    }
                }

                adapter?.setEditable(true)

                adapter?.headerFragment = FragmentHome()
                viewPager.adapter = adapter

                handler.postDelayed({
                    indicator.setViewPager(viewPager)
                    observe()
                }, 1000)

            }


        }
    }

    private fun setUpBottomBar() {
        binding.apply {
            spaceNavigationView.initWithSaveInstanceState(Bundle.EMPTY)
//            spaceNavigationView.addSpaceItem(SpaceItem("", R.drawable.ic_dd_properties))
//            spaceNavigationView.addSpaceItem(SpaceItem("", R.drawable.ic_dd_diagnostics))
//            spaceNavigationView.addSpaceItem(SpaceItem("", R.drawable.ic_dd_car))
//            spaceNavigationView.addSpaceItem(SpaceItem("", R.drawable.ic_dd_profile))

            spaceNavigationView.setSpaceOnClickListener(object : SpaceOnClickListener {
                override fun onCentreButtonClick() {
                    if (viewModel.isConnected()) {
                        startDiagnosticActivity()
                    } else {
                        AppAlertDialog.Builder()
                            .setTitle(getString(R.string.you_are_not_connected))
                            .setSubtitle(getString(R.string.subtitle_u_need_to_connect))
                            .addButton(
                                DialogButton(
                                    getString(R.string.btn_cancel),
                                    ButtonStyle.ButtonStrokeAccent
                                ) {}
                            )
                            .addButton(
                                DialogButton(
                                    getString(R.string.btn_connect),
                                    ButtonStyle.ButtonMain
                                ) {
                                    startConnectActivity()
                                }
                            )
                            .build().show(supportFragmentManager)
                    }
                }

                override fun onItemClick(itemIndex: Int, itemName: String?) {
                    Toast.makeText(
                        this@MainActivity,
                        getString(R.string.this_feature_currently_not_ready), Toast.LENGTH_SHORT
                    ).show()
                }

                override fun onItemReselected(itemIndex: Int, itemName: String?) {

                }

            })
        }
    }
}
