package com.example.carrentapp.presentation.common

import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers
import io.reactivex.rxjava3.core.Scheduler
import io.reactivex.rxjava3.schedulers.Schedulers
import javax.inject.Inject

interface AppSchedulers {
    val io: Scheduler
    val main: Scheduler
}

class DefaultAppSchedulers @Inject constructor() : AppSchedulers {
    override val io: Scheduler = Schedulers.io()
    override val main: Scheduler = AndroidSchedulers.mainThread()
}
