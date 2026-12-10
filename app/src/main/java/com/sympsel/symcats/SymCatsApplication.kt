package com.sympsel.symcats

import android.app.Application
import com.sympsel.symcats.data.local.SessionManager
import com.sympsel.symcats.data.remote.ApiClient

class SymCatsApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        ApiClient.initialize(SessionManager(this))
    }
}
