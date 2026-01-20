package com.example.invictus_shubham

import android.app.Application
import android.util.Log
import android.os.StrictMode
import com.example.invictus_shubham.data.local.LegacyDataMigrator
import com.example.invictus_shubham.di.MigrationEntryPoint
import dagger.hilt.android.HiltAndroidApp
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@HiltAndroidApp
class App : Application() {
    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            StrictMode.setThreadPolicy(
                StrictMode.ThreadPolicy.Builder()
                    .detectAll()
                    .penaltyLog()
                    .build()
            )
            StrictMode.setVmPolicy(
                StrictMode.VmPolicy.Builder()
                    .detectAll()
                    .penaltyLog()
                    .build()
            )
        }
        val entryPoint = EntryPointAccessors.fromApplication(this, MigrationEntryPoint::class.java)
        val migrator = LegacyDataMigrator()
        CoroutineScope(Dispatchers.IO).launch {
            runCatching {
                migrator.migrate(this@App, entryPoint.database(), entryPoint.sessionManager())
            }.onFailure {
                Log.e("App", "legacy migration failed", it)
            }
        }
    }
}
