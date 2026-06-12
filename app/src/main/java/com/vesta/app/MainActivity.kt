package com.vesta.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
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
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.vesta.app.data.database.AppDatabase
import com.vesta.app.data.model.AppLanguage
import com.vesta.app.data.model.DisplayCurrency
import com.vesta.app.data.repository.InvoiceRepository
import com.vesta.app.ui.navigation.VestaNavHost
import com.vesta.app.ui.theme.Background
import com.vesta.app.ui.theme.VestaTheme
import com.vesta.app.ui.util.CurrencyFormat
import com.vesta.app.ui.util.LocalCurrencyFormat
import com.vesta.app.ui.util.ProvideAppLocale
import com.vesta.app.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext

// Activity única de la app — monta Compose, el repo y el tema (color de marca, idioma, moneda).
// No usamos Hilt ni nada raro: el InvoiceRepository se crea aquí a mano.
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.Theme_Vesta) // quita el splash theme antes de pintar Compose
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        hideSystemBars()
        val repository = buildRepository()
        setContent {
            // idioma síncrono al arrancar para que la primera composición ya vaya traducida
            val initialLanguage = remember {
                runBlocking(Dispatchers.IO) { repository.getAppLanguage() }
            }
            var appLanguage by remember { mutableStateOf(initialLanguage) }
            var brandArgb by remember { mutableIntStateOf(InvoiceRepository.DEFAULT_BRAND_ARGB) }
            var displayCurrency by remember { mutableStateOf(DisplayCurrency.EUR) }
            LaunchedEffect(Unit) {
                brandArgb = withContext(Dispatchers.IO) { repository.getBrandArgb() }
                displayCurrency = withContext(Dispatchers.IO) { repository.getDisplayCurrency() }
            }
            val currencyFormat = remember(displayCurrency) { CurrencyFormat(displayCurrency) }
            ProvideAppLocale(appLanguage) {
                CompositionLocalProvider(LocalCurrencyFormat provides currencyFormat) {
                    VestaTheme(brandArgb = brandArgb) {
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            color = Background
                        ) {
                            VestaNavHost(
                                repository = repository,
                                onBrandArgbApplied = { brandArgb = it },
                                onCurrencyApplied = { displayCurrency = it },
                                onLanguageApplied = { language -> appLanguage = language }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        hideSystemBars() // si el usuario sacó las barras con swipe, las ocultamos otra vez
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    private fun buildRepository(): InvoiceRepository {
        // preferimos el Application context para el singleton de Room
        val db = (application as? VestaApplication)?.let { app ->
            AppDatabase.getInstance(app)
        } ?: AppDatabase.getInstance(this)
        return InvoiceRepository(
            db.invoiceDao(),
            db.settingsDao(),
            db.invoiceProductDao()
        )
    }
}
