package com.matvappstudio.obdapp.utils

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty

//fun <T : Any> BaseVMFragment<*, *>.getNavigationResult(key: String = "result") =
//    getNavController().currentBackStackEntry?.savedStateHandle?.getLiveData<T>(key)
//
//fun <T : Any> BaseVMFragment<*, *>.setNavigationResult(result: T, key: String = "result") {
//    getNavController().previousBackStackEntry?.savedStateHandle?.set(key, result)
//}


fun Fragment.openLink(url: String) {
    val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    ContextCompat.startActivity(requireContext(), browserIntent, null)
}

//fun Fragment.call(phone: String) {
//    Permissions.check(requireContext(), Manifest.permission.CALL_PHONE, null,
//        object : PermissionHandler() {
//            override fun onGranted() {
//                val callIntent = Intent(Intent.ACTION_CALL)
//                if (!phone.contains("+"))
//                    callIntent.data = Uri.parse("tel:+$phone")
//                else
//                    callIntent.data = Uri.parse("telI will check
//I raised the gradle version, it may be necessary to raise the version of the library
//
//            override fun onDenied(context: Context?, deniedPermissions: ArrayList<String>?) {
//                super.onDenied(context, deniedPermissions)
//            }
//        })
//}

inline fun <reified T> Fragment.args(
    key: String? = null,
    defaultValue: T? = null
): ReadWriteProperty<Fragment, T> {
    return BundleExtractorDelegate { thisRef, property ->
        val bundleKey = key ?: property.name
        extractFromBundle(thisRef.arguments, bundleKey, defaultValue)
    }
}

inline fun <reified T> extractFromBundle(
    bundle: Bundle?,
    key: String? = null,
    defaultValue: T? = null
): T {

    val result = bundle?.get(key) ?: defaultValue

    if (result != null && result !is T) {
        throw ClassCastException("Property for $key has different class type")
    }

    return result as T
}

class BundleExtractorDelegate<in R, T>(private val initializer: (R, KProperty<*>) -> T) :
    ReadWriteProperty<R, T> {

    private object EMPTY

    private var value: Any? = EMPTY

    override fun setValue(thisRef: R, property: KProperty<*>, value: T) {
        this.value = value
    }

    override fun getValue(thisRef: R, property: KProperty<*>): T {
        if (value == EMPTY) {
            value = initializer(thisRef, property)
        }

        @Suppress("UNCHECKED_CAST")
        return value as T
    }
}