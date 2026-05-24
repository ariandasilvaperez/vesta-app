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
import androidx.compose.material3.SnackbarHost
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.vesta.app.BuildConfig
import com.vesta.app.data.model.DisplayCurrency
import com.vesta.app.data.util.CurrencyConverter
import com.vesta.app.ui.components.UnderlineField
import com.vesta.app.ui.components.VestaSnackbar
import com.vesta.app.ui.theme.BrandColorPresets
import com.vesta.app.ui.theme.Card as CardColor
import com.vesta.app.ui.theme.Design
import com.vesta.app.ui.theme.TextPrimary
import com.vesta.app.ui.theme.TextSecondary
import com.vesta.app.ui.theme.colorFromArgb
import com.vesta.app.ui.viewmodel.SettingsUiState
import com.vesta.app.ui.util.LocalCurrencyFormat
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    state: StateFlow<SettingsUiState>,
    onMonthlyGoalChange: (String) -> Unit,
    onBrandArgbChange: (Int) -> Unit,
    onDisplayCurrencyChange: (DisplayCurrency) -> Unit,
    onRecentCountChange: (String) -> Unit,
    onBack: () -> Unit,
    onSaveRequest: suspend () -> Boolean,
    onReload: suspend () -> Unit,
    onBrandArgbApplied: (Int) -> Unit,
    onCurrencyApplied: (DisplayCurrency) -> Unit
) {
    val s by state.collectAsState()
    val money = LocalCurrencyFormat.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val primary = MaterialTheme.colorScheme.primary
    val onPrimary = MaterialTheme.colorScheme.onPrimary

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
        snackbarHost = { SnackbarHost(snackbarHostState) { data -> VestaSnackbar(data) } }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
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
                        contentDescription = "Back",
                        tint = TextPrimary.copy(alpha = 0.8f)
                    )
                }
                Text(
                    "Settings",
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
                    label = "Monthly goal (${money.symbol})",
                    value = s.monthlyGoalText,
                    onValueChange = onMonthlyGoalChange,
                    placeholder = "3000",
                    keyboardType = KeyboardType.Decimal
                )

                SectionLabel("Currency")
                Text(
                    "Amounts are stored in euro and converted when you choose US dollar (1 € ≈ ${CurrencyConverter.EUR_TO_USD} $).",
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
                            label = { Text("${currency.symbol} ${currency.label}") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = primary.copy(alpha = 0.25f),
                                selectedLabelColor = TextPrimary
                            )
                        )
                    }
                }

                SectionLabel("Brand color")
                Text(
                    "Accent for buttons and highlights app-wide.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary.copy(alpha = 0.7f)
                )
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
                    label = "Recent invoices count",
                    value = s.recentCountText,
                    onValueChange = onRecentCountChange,
                    placeholder = "5",
                    keyboardType = KeyboardType.Number
                )

                SectionLabel("About")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(Design.CardRadius),
                    colors = CardDefaults.cardColors(containerColor = CardColor)
                ) {
                    Column(modifier = Modifier.padding(Design.CardContentPadding)) {
                        Text(
                            "Vesta",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Version ${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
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
                            if (onSaveRequest()) {
                                onBrandArgbApplied(appliedArgb)
                                onCurrencyApplied(appliedCurrency)
                                onReload()
                                snackbarHostState.showSnackbar(
                                    message = "Settings saved",
                                    duration = SnackbarDuration.Short
                                )
                            } else {
                                snackbarHostState.showSnackbar(
                                    message = "Check monthly goal (> 0) and recent count (1–20).",
                                    duration = SnackbarDuration.Short
                                )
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
                    Text("Save settings", style = MaterialTheme.typography.titleLarge)
                }
            }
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