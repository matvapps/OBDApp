package com.matvappstudio.brrrum.presentation.main.garage.adapter

import android.view.View
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.data.db.app.entities.CarEntity
import com.matvappstudio.brrrum.databinding.ItemCarBinding
import com.matvappstudio.brrrum.utils.adapter.SRAdapter
import com.matvappstudio.brrrum.utils.makeVisibleOrGone
import com.matvappstudio.brrrum.utils.makeVisibleOrInvisible

class CarViewHolder(view: View, adapter: SRAdapter<CarEntity>) : SRAdapter.SRViewHolder<CarEntity>(view, adapter) {
    private val binding = ItemCarBinding.bind(view)

    private val colorToDrawable = mapOf(
        0 to R.drawable.car_mustang_red,
        1 to R.drawable.car_mustang_teal,
        2 to R.drawable.car_mustang_orange,
        3 to R.drawable.car_mustang_blue,
        4 to R.drawable.car_mustang_yellow,
        5 to R.drawable.car_mustang_violet
    )

    override fun bindHolder(item: CarEntity) {
        val isSelected = adapter.isSelected(item)

        binding.apply {
            root.setBackgroundResource(if (isSelected) R.drawable.bg_item_with_stroke else R.drawable.bg_item_with_stroke_inactive)
            txtvCarName.text = item.name
            txtvEngineInfo.text = item.engineInfo
            txtvVin.text = item.vin

            val drawableRes = colorToDrawable[item.carColor] ?: R.drawable.car_mustang_red
            imgCar.setImageResource(drawableRes)
            imgCar.clearColorFilter()

            btnEdit.setOnClickListener {
                (adapter as? MyGarageAdapter)?.onCarEdit?.invoke(item)
            }

            btnHistory.setOnClickListener {
                (adapter as? MyGarageAdapter)?.onCarHistory?.invoke(item)
            }

            txtvCarPro.makeVisibleOrInvisible(item.isProfessionalMode)
            btnEdit.makeVisibleOrGone(item.isBaseCar())
            btnHistory.makeVisibleOrGone(item.isBaseCar())

            itemView.setOnClickListener {
                adapter.selectItem(item)
                (adapter as? MyGarageAdapter)?.onCarClick?.invoke(item)
            }
        }
    }
}