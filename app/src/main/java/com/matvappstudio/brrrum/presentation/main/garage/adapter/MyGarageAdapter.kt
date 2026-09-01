package com.matvappstudio.brrrum.presentation.main.garage.adapter

import android.content.Context
import android.util.Pair
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.data.db.app.entities.CarEntity
import com.matvappstudio.brrrum.utils.adapter.SRAdapter
import com.matvappstudio.brrrum.utils.adapter.SelectionType

class MyGarageAdapter(context: Context, items: MutableList<CarEntity>) : SRAdapter<CarEntity>(context, items) {
    var onCarClick: ((CarEntity) -> Unit)? = null
    var onCarEdit: ((CarEntity) -> Unit)? = null
    var onCarHistory: ((CarEntity) -> Unit)? = null

    override var selection = SelectionType.SINGLE

    override fun getHolderType(obj: CarEntity): Pair<Class<out SRViewHolder<CarEntity>>, Int> {
        return Pair(CarViewHolder::class.java, R.layout.item_car)
    }
}