package com.matvappstudio.brrrum.utils

import android.view.LayoutInflater
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.viewbinding.ViewBinding
import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty


fun <T> Fragment.viewLifecycle(): ReadWriteProperty<Fragment, T> =
    object : ReadWriteProperty<Fragment, T> {

        // A backing property to hold our value
        private var binding: T? = null

        private var viewLifecycleOwner: LifecycleOwner? = null

        init {
            // Observe the View Lifecycle of the Fragment
            this@viewLifecycle
                .viewLifecycleOwnerLiveData
                .observe(this@viewLifecycle) { newLifecycleOwner ->
                    viewLifecycleOwner
                        ?.lifecycle
                        ?.removeObserver(DestroyFragmentObserver())

                    viewLifecycleOwner = newLifecycleOwner.also {
                        it.lifecycle.addObserver(DestroyFragmentObserver())
                    }
                }
        }

        inner class DestroyFragmentObserver : DefaultLifecycleObserver {
            override fun onDestroy(owner: LifecycleOwner) {
//                super.onDestroy(owner)
//                binding = null
            }

            override fun onCreate(owner: LifecycleOwner) {
                //super.onCreate(owner)
            }

            override fun onStart(owner: LifecycleOwner) {
                //super.onStart(owner)
            }

            override fun onResume(owner: LifecycleOwner) {
                //super.onResume(owner)
            }

            override fun onPause(owner: LifecycleOwner) {
                //super.onPause(owner)
            }

            override fun onStop(owner: LifecycleOwner) {
                //super.onStop(owner)
            }
        }

        override fun getValue(
            thisRef: Fragment,
            property: KProperty<*>
        ): T {
            // Return the backing property if it's set
            return this.binding!!
        }

        override fun setValue(
            thisRef: Fragment,
            property: KProperty<*>,
            value: T
        ) {
            // Set the backing property
            this.binding = value
        }
    }

inline fun <T : ViewBinding> AppCompatActivity.viewBinding(
    crossinline bindingInflater: (LayoutInflater) -> T
) =
    lazy(LazyThreadSafetyMode.NONE) {
        bindingInflater.invoke(layoutInflater)
    }