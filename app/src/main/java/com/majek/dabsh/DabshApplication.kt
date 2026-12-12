package com.majek.dabsh

import android.app.Application

/**
 * Only job: install the crash log before anything else can fail.
 */
class DabshApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        CrashLog.install(this)
    }
}
