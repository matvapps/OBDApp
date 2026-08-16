package com.matvappstudio.obdapp.presentation.base

import androidx.lifecycle.ViewModel
import io.reactivex.disposables.CompositeDisposable

abstract class BasePresenter: ViewModel() {

    protected val destroyDisposable: CompositeDisposable = CompositeDisposable()

}