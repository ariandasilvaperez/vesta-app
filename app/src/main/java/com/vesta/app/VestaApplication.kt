package com.vesta.app

import android.app.Application
import android.util.Log
import com.vesta.app.data.database.AppDatabase
import com.vesta.app.data.sample.SampleDataSeeder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class VestaApplication : Application() {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            applicationScope.launch(Dispatchers.IO) {
                try {
                    val db = AppDatabase.getInstance(this@VestaApplication)
                    SampleDataSeeder.seedIfEmpty(
                        db.invoiceDao(),
                        db.invoiceProductDao()
                    )
                } catch (e: Exception) {
                    Log.e(TAG, "Sample data seed failed", e)
                }
            }
        }
    }

    private companion object {
        private const val TAG = "VestaApplication"
    }
}
