package com.example.carrentapp.presentation.common

import android.os.SystemClock
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppLock @Inject constructor() : DefaultLifecycleObserver {

    @Volatile
    var isUnlocked: Boolean = false
        private set

    private var stoppedAt: Long = 0L

    fun unlock() {
        isUnlocked = true
    }

    fun lock() {
        isUnlocked = false
    }

    override fun onStop(owner: LifecycleOwner) {
        stoppedAt = SystemClock.elapsedRealtime()
    }

    override fun onStart(owner: LifecycleOwner) {
        if (stoppedAt != 0L && SystemClock.elapsedRealtime() - stoppedAt > RELOCK_AFTER_MS) {
            isUnlocked = false
        }
        stoppedAt = 0L
    }

    companion object {
        const val RELOCK_AFTER_MS = 60_000L
    }
}
