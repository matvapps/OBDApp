package com.matvappstudio.brrrum.utils

import io.reactivex.Completable
import io.reactivex.Flowable
import io.reactivex.Maybe
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers

object RxExtensions {

    fun <T> Observable<T>.applySchedulers(): Observable<T> {
        return observeOn(AndroidSchedulers.mainThread()).subscribeOn(Schedulers.io())
    }

    fun <T> Flowable<T>.applySchedulers(): Flowable<T> {
        return observeOn(AndroidSchedulers.mainThread()).subscribeOn(Schedulers.io())
    }

    fun <T> Maybe<T>.applySchedulers(): Maybe<T> {
        return observeOn(AndroidSchedulers.mainThread()).subscribeOn(Schedulers.io())
    }

    fun <T> Single<T>.applySchedulers(): Single<T> {
        return observeOn(AndroidSchedulers.mainThread()).subscribeOn(Schedulers.io())
    }

    fun Completable.applySchedulers(): Completable {
        return observeOn(AndroidSchedulers.mainThread()).subscribeOn(Schedulers.io())
    }

}