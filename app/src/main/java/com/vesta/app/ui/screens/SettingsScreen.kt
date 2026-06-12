package com.vesta.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.vesta.app.BuildConfig
import com.vesta.app.R
import com.vesta.app.data.model.AppLanguage
import com.vesta.app.data.model.DisplayCurrency
import com.vesta.app.data.util.CurrencyConverter
import com.vesta.app.ui.components.UnderlineField
import com.vesta.app.ui.components.VestaSnackbarHost
import com.vesta.app.ui.theme.BrandColorPresets
import com.vesta.app.ui.theme.Card as CardColor
import com.vesta.app.ui.theme.Design
import com.vesta.app.ui.theme.TextPrimary
import com.vesta.app.ui.theme.TextSecondary
import com.vesta.app.ui.theme.colorFromArgb
import com.vesta.app.ui.util.LocalCurrencyFormat
import com.vesta.app.ui.viewmodel.SaveSettingsResult
import com.vesta.app.ui.viewmodel.SettingsSavedOutcome
import com.vesta.app.ui.viewmodel.SettingsUiState
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// Preferencias: objetivo mensual, idioma, moneda de visualización, color de marca y nº en dashboard.
// Al guardar puede hacer falta recrear el locale (lo gestiona MainActivity vía onSettingsSaved).
@Composable
fun SettingsScreen(
    state: StateFlow<SettingsUiState>,
    onMonthlyGoalChange: (String) -> Unit,
    onBrandArgbChange: (Int) -> Unit,
    onDisplayCurrencyChange: (DisplayCurrency) -> Unit,
    onAppLanguageChange: (AppLanguage) -> Unit,
    onRecentCountChange: (String) -> Unit,
    onBack: () -> Unit,
    onSaveRequest: suspend () -> SaveSettingsResult,
    onSettingsSaved: suspend (SettingsSavedOutcome) -> Unit
) {
    val s by state.collectAsState()
    val money = LocalCurrencyFormat.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val primary = MaterialTheme.colorScheme.primary
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    val settingsValidationMsg = stringResource(R.string.settings_validation_error)
    val saveErrorMsg = stringResource(R.string.save_error)

    if (!s.loaded) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator(color = primary)
        }
        return
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Design.ScreenPadding),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back),
                        tint = TextPrimary.copy(alpha = 0.8f)
                    )
                }
                Text(
                    stringResource(R.string.settings),
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.size(24.dp))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Design.ScreenPadding),
                verticalArrangement = Arrangement.spacedBy(32.dp)
            ) {
                UnderlineField(
                    label = stringResource(R.string.monthly_goal_label, money.symbol),
                    value = s.monthlyGoalText,
                    onValueChange = onMonthlyGoalChange,
                    placeholder = stringResource(R.string.monthly_goal_placeholder),
                    keyboardType = KeyboardType.Decimal
                )

                SectionLabel(stringResource(R.string.section_language))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AppLanguage.entries.forEach { language ->
                        FilterChip(
                            selected = s.appLanguage == language,
                            onClick = { onAppLanguageChange(language) },
                            label = { Text(stringResource(language.labelResId)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = primary.copy(alpha = 0.25f),
                                selectedLabelColor = TextPrimary
                            )
                        )
                    }
                }

                SectionLabel(stringResource(R.string.section_currency))
                Text(
                    stringResource(R.string.currency_help, CurrencyConverter.EUR_TO_USD.toString()),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary.copy(alpha = 0.7f)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DisplayCurrency.entries.forEach { currency ->
                        FilterChip(
                            selected = s.displayCurrency == currency,
                            onClick = { onDisplayCurrencyChange(currency) },
                            label = {
                                Text("${currency.symbol} ${stringResource(currency.labelResId)}")
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = primary.copy(alpha = 0.25f),
                                selectedLabelColor = TextPrimary
                            )
                        )
                    }
                }

                SectionLabel(stringResource(R.string.section_brand_color))
                Text(
                    stringResource(R.string.brand_color_help),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary.copy(alpha = 0.7f)
                )
                // Paleta en filas de 4 círculos; Spacer rellena si la última fila va incompleta.
                BrandColorPresets.argbs.toList().chunked(4).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        row.forEach { argb ->
                            val selected = argb == s.brandArgb
                            val fill = colorFromArgb(argb)
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(fill)
                                    .then(
                                        if (selected) {
                                            Modifier.border(2.dp, TextPrimary.copy(alpha = 0.95f), CircleShape)
                                        } else {
                                            Modifier.border(
                                                width = 1.dp,
                                                color = TextSecondary.copy(alpha = 0.35f),
                                                shape = CircleShape
                                            )
                                        }
                                    )
                                    .clickable { onBrandArgbChange(argb) }
                            )
                        }
                        repeat(4 - row.size) {
                            Spacer(modifier = Modifier.size(44.dp))
                        }
                    }
                }

                UnderlineField(
                    label = stringResource(R.string.recent_invoices_count),
                    value = s.recentCountText,
                    onValueChange = onRecentCountChange,
                    placeholder = stringResource(R.string.recent_count_placeholder),
                    keyboardType = KeyboardType.Number
                )

                SectionLabel(stringResource(R.string.section_about))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(Design.CardRadius),
                    colors = CardDefaults.cardColors(containerColor = CardColor)
                ) {
                    Column(modifier = Modifier.padding(Design.CardContentPadding)) {
                        Text(
                            stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineSmall,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            stringResource(R.string.about_tagline),
                            style = MaterialTheme.typography.titleMedium,
                            color = primary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            stringResource(R.string.about_description),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Text(
                            stringResource(R.string.version_format, BuildConfig.VERSION_NAME),
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            stringResource(
                                R.string.about_footer,
                                java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary.copy(alpha = 0.65f)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Design.ScreenPadding)
                    .padding(top = 24.dp, bottom = 16.dp)
            ) {
                Button(
                    onClick = {
                        scope.launch {
                            val appliedArgb = s.brandArgb
                            val appliedCurrency = s.displayCurrency
                            when (val result = onSaveRequest()) {
                                is SaveSettingsResult.Ok -> {
                                    onSettingsSaved(
                                        SettingsSavedOutcome(
                                            brandArgb = appliedArgb,
                                            displayCurrency = appliedCurrency,
                                            appLanguage = s.appLanguage,
                                            languageChanged = result.languageChanged
                                        )
                                    )
                                }
                                SaveSettingsResult.Invalid -> {
                                    snackbarHostState.showSnackbar(
                                        message = settingsValidationMsg,
                                        duration = SnackbarDuration.Short
                                    )
                                }
                                SaveSettingsResult.PersistenceFailed -> {
                                    snackbarHostState.showSnackbar(
                                        message = saveErrorMsg,
                                        duration = SnackbarDuration.Short
                                    )
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = primary,
                        contentColor = onPrimary
                    ),
                    contentPadding = PaddingValues(vertical = 20.dp),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 0.dp,
                        pressedElevation = 0.dp
                    )
                ) {
                    Text(stringResource(R.string.save_settings), style = MaterialTheme.typography.titleLarge)
                }
            }
        }
            VestaSnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = TextSecondary.copy(alpha = 0.7f)
    )
}
