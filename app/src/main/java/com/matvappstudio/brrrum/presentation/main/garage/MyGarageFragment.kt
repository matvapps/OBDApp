package com.matvappstudio.brrrum.presentation.main.garage

import android.graphics.Color
import android.os.Build
import androidx.core.os.bundleOf
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.data.db.app.entities.CarEntity
import com.matvappstudio.brrrum.databinding.FragmentMyGarageBinding
import com.matvappstudio.brrrum.presentation.base.BaseFragment
import com.matvappstudio.brrrum.presentation.base.startActivityWithFragment
import com.matvappstudio.brrrum.presentation.main.garage.adapter.MyGarageAdapter
import com.matvappstudio.brrrum.presentation.main.garage.add_car.AddCarFragment
import com.matvappstudio.brrrum.presentation.main.garage.add_car.AddCarFragment.Companion.ARG_CAR_ENTITY
import com.matvappstudio.brrrum.presentation.main.garage.history.HistoryFragment
import com.matvappstudio.brrrum.utils.preventMultiTap
import com.matvappstudio.brrrum.utils.view.BaseDeleteTouchHelper
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class MyGarageFragment : BaseFragment<FragmentMyGarageBinding>() {
    
    private val viewModel: MyGarageViewModel by viewModel()
    private lateinit var adapter: MyGarageAdapter
    private var carEntity: CarEntity? = null

    override fun isScrollable() = true
    override fun getViewBinding() = FragmentMyGarageBinding.inflate(layoutInflater)

    override fun setUp() {


        binding.apply {
            adapter = MyGarageAdapter(requireContext(), mutableListOf())
            BaseDeleteTouchHelper
                .Builder(recyclerCars)
                .showDemoSwipe(true)
                .exceptFirstPosition(true)
                .addLeftAction(R.drawable.fab_edit, Color.TRANSPARENT) { position ->
                    val itemIndex = position - adapter.preCount
                    val item = adapter.getItems()?.getOrNull(itemIndex)
                    item?.let { car ->
                        startActivityWithFragment(
                            AddCarFragment::class.java,
                            title = getString(R.string.update_car_profile),
                            bundle = bundleOf(ARG_CAR_ENTITY to car)
                        )
                    }
                }
                .addLeftAction(R.drawable.fab_history, Color.TRANSPARENT) { position ->
                    val itemIndex = position - adapter.preCount
                    val item = adapter.getItems()?.getOrNull(itemIndex)
                    item?.let { car ->
                        startActivityWithFragment(
                            HistoryFragment::class.java,
                            title = getString(R.string.title_history),
                            bundle = bundleOf(HistoryFragment.ARG_CAR_ENTITY to car)
                        )
                    }
                }
                .addLeftAction(R.drawable.ic_delete_red, Color.TRANSPARENT) { position ->
                    val itemIndex = position - adapter.preCount
                    val item = adapter.getItems()?.getOrNull(itemIndex)
                    item?.let { car ->
                        adapter.removeObject(itemIndex)
                        viewModel.deleteCar(car)
                    }
                }

                .build()

            adapter.onCarClick = { viewModel.selectCar(it.id) }
            adapter.onCarEdit = {
                startActivityWithFragment(
                    AddCarFragment::class.java,
                    title = getString(R.string.update_car_profile),
                    bundle = bundleOf(ARG_CAR_ENTITY to it)
                )
            }
            adapter.onCarHistory = { car ->
                startActivityWithFragment(
                    HistoryFragment::class.java,
                    title = getString(R.string.title_history),
                    bundle = bundleOf(HistoryFragment.ARG_CAR_ENTITY to car)
                )
            }

            recyclerCars.adapter = adapter
            recyclerCars.layoutManager = LinearLayoutManager(requireContext())

            btnAddCar.setOnClickListener {
                it.preventMultiTap {
                    startActivityWithFragment(AddCarFragment::class.java, getString(R.string.add_car))
                }
            }

            observe()
        }

        val carEntity = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arguments?.getParcelable(ARG_CAR_ENTITY, CarEntity::class.java)
        } else {
            @Suppress("DEPRECATION")
            arguments?.getParcelable(ARG_CAR_ENTITY)
        }

        carEntity?.let {
            startActivityWithFragment(
                AddCarFragment::class.java,
                title = getString(R.string.update_car_profile),
                bundle = bundleOf(ARG_CAR_ENTITY to carEntity)
            )
        }

    }

    private fun observe() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                combine(viewModel.cars, viewModel.selectedCarId) { cars, id -> cars to id }
                    .collect { (cars, id) ->
                        adapter.setItems(cars.toMutableList())
                        adapter.setSelectedItems(cars.filter { it.id == id })
//                        binding.emptyView.makeVisibleOrGone(cars.isEmpty())
                    }
            }
        }
    }
}

