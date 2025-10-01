package com.example.tftguide

import android.app.Application
import com.example.tftguide.state.GameStateTracker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class TftGuideApp : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    lateinit var tracker: GameStateTracker
        private set

    override fun onCreate() {
        super.onCreate()
        tracker = GameStateTracker(this, appScope)
    }
}
