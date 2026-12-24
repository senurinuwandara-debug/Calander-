package com.example

import android.app.Application
import com.example.data.local.MathraDatabase
import com.example.data.local.SettingsStore
import com.example.data.repository.MathraRepository
import com.example.system.NotificationHelper
import com.example.system.SyncWorker

class MathraApplication : Application() {

    lateinit var repository: MathraRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val db = MathraDatabase.getInstance(this)
        val settings = SettingsStore(this)
        repository = MathraRepository(this, db.mathraDao(), settings)
        NotificationHelper.createChannels(this)
        SyncWorker.schedulePeriodic(this)
    }
}
