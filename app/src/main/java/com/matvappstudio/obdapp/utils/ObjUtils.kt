package com.matvappstudio.obdapp.utils

import com.google.gson.Gson

// work with Json string
fun <T> T.toGson(): String = Gson().toJson(this)

inline fun <reified T> String.fromJson(): T = Gson().fromJson(this, T::class.java)