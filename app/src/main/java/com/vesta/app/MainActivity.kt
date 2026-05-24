package com.vesta.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.vesta.app.data.model.DisplayCurrency
import com.vesta.app.data.repository.InvoiceRepository
import com.vesta.app.ui.navigation.VestaNavHost
import com.vesta.app.ui.theme.Background
import com.vesta.app.ui.theme.VestaTheme
import com.vesta.app.ui.util.CurrencyFormat
import com.vesta.app.ui.util.LocalCurrencyFormat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val db = (application as? VestaApplication)?.let { app ->
            com.vesta.app.data.database.AppDatabase.getInstance(app)
        } ?: com.vesta.app.data.database.AppDatabase.getInstance(this)
        val repository = InvoiceRepository(
            db.invoiceDao(),
            db.settingsDao(),
            db.invoiceProductDao()
        )
        setContent {
            var brandArgb by remember { mutableIntStateOf(InvoiceRepository.DEFAULT_BRAND_ARGB) }
            var displayCurrency by remember { mutableStateOf(DisplayCurrency.EUR) }
            LaunchedEffect(Unit) {
                brandArgb = withContext(Dispatchers.IO) { repository.getBrandArgb() }
                displayCurrency = withContext(Dispatchers.IO) { repository.getDisplayCurrency() }
            }
            val currencyFormat = remember(displayCurrency) { CurrencyFormat(displayCurrency) }
            CompositionLocalProvider(LocalCurrencyFormat provides currencyFormat) {
                VestaTheme(brandArgb = brandArgb) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = Background
                    ) {
                        VestaNavHost(
                            repository = repository,
                            onBrandArgbApplied = { brandArgb = it },
                            onCurrencyApplied = { displayCurrency = it }
                        )
                    }
                }
            }
        }
    }
}
