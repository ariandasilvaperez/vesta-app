package com.vesta.app

import android.app.Application
import android.util.Log
import com.vesta.app.data.database.AppDatabase
import com.vesta.app.data.sample.SampleDataSeeder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

// Punto de entrada de la app a nivel Application.
// Aquí lanzo el seed de datos demo en background para no bloquear el arranque.
class VestaApplication : Application() {

    // scope de app: si falla el seed no tumba el resto de corrutinas
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        applicationScope.launch(Dispatchers.IO) {
            try {
                val db = AppDatabase.getInstance(this@VestaApplication)
                // datos de ejemplo solo la primera vez (BD vacía), para probar sin meter facturas a mano
                SampleDataSeeder.seedIfEmpty(
                    db.invoiceDao(),
                    db.invoiceProductDao()
                )
            } catch (e: Exception) {
                Log.e(TAG, "Sample data seed failed", e)
            }
        }
    }

    private companion object {
        private const val TAG = "VestaApplication"
    }
}
