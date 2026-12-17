package com.medremind.app

import android.app.Application
import com.medremind.app.data.local.MedRemindDatabase
import com.medremind.app.data.repository.LocalMedRemindRepository
import com.medremind.app.data.repository.MedRemindRepository

class MedRemindApp : Application() {
    val database by lazy { MedRemindDatabase.getDatabase(this) }
    val repository: MedRemindRepository by lazy { LocalMedRemindRepository(database.medRemindDao()) }

    override fun onCreate() {
        super.onCreate()
    }
}
