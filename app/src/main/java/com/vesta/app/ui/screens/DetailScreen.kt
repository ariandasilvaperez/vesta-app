package com.vesta.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.vesta.app.R
import com.vesta.app.data.entity.InvoiceProduct
import com.vesta.app.ui.components.DeleteConfirmDialog
import com.vesta.app.ui.theme.Card as CardColor
import com.vesta.app.ui.theme.Design
import com.vesta.app.ui.theme.Error
import com.vesta.app.ui.theme.TextPrimary
import com.vesta.app.ui.theme.TextSecondary
import com.vesta.app.ui.util.CurrencyFormat
import com.vesta.app.ui.util.LocalCurrencyFormat
import com.vesta.app.ui.util.appLocale
import com.vesta.app.ui.util.formatDueDateDisplay
import com.vesta.app.ui.viewmodel.DeleteInvoiceResult
import com.vesta.app.ui.viewmodel.DetailLoadState

// Detalle de una factura: importe, cliente, productos y acciones editar / borrar.
// El borrado pasa por DeleteConfirmDialog antes de llamar al ViewModel.
@Composable
fun DetailScreen(
    loadState: DetailLoadState,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: (onResult: (DeleteInvoiceResult) -> Unit) -> Unit,
    onRefresh: () -> Unit = {},
    onDeleteSuccess: () -> Unit = {},
    onDeleteFailed: () -> Unit = {}
) {
    LaunchedEffect(Unit) { onRefresh() }
    // Estado local solo para mostrar u ocultar el diálogo de confirmación.
    var showDeleteDialog by remember { mutableStateOf(false) }
    if (showDeleteDialog) {
        DeleteConfirmDialog(
            onDismissRequest = { showDeleteDialog = false },
            onConfirm = {
                onDelete { result ->
                    showDeleteDialog = false
                    when (result) {
                        DeleteInvoiceResult.Ok -> onDeleteSuccess()
                        DeleteInvoiceResult.Failed -> onDeleteFailed()
                    }
                }
            }
        )
    }

    when (loadState) {
        DetailLoadState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(Design.ScreenPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
            return
        }
        DetailLoadState.NotFound -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(Design.ScreenPadding),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    stringResource(R.string.invoice_not_found),
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onBack,
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(stringResource(R.string.back))
                }
            }
            return
        }
        is DetailLoadState.Loaded -> {
            DetailContent(
                loadState = loadState,
                onBack = onBack,
                onEdit = onEdit,
                onShowDeleteDialog = { showDeleteDialog = true }
            )
        }
    }
}

// Contenido cuando la carga ha ido bien; reutiliza el layout del importe del formulario.
@Composable
private fun DetailContent(
    loadState: DetailLoadState.Loaded,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onShowDeleteDialog: () -> Unit
) {
    val wpValue = loadState.detail
    val inVoice = wpValue.invoice
    val products = wpValue.products
    val money = LocalCurrencyFormat.current
    val dateStrShort = formatDueDateDisplay(inVoice.dueDate, appLocale())
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(Design.ScreenPadding)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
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
                stringResource(R.string.invoice_details),
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.size(24.dp))
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Design.ScreenPadding)
                .padding(top = 32.dp, bottom = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                stringResource(R.string.invoice_amount),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.height(Design.AmountLabelToNumberPadding))
            // Separamos símbolo y cifra para alinearlo visualmente con FormScreen.
            val formattedAmount = money.format(inVoice.amount)
            val amountText = formattedAmount.removePrefix(money.symbol)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    money.symbol,
                    style = MaterialTheme.typography.displayMedium,
                    color = TextPrimary.copy(alpha = 0.6f)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    amountText,
                    style = MaterialTheme.typography.displayLarge,
                    color = TextPrimary
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                stringResource(R.string.invoice_date, dateStrShort),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(modifier = Modifier.height(32.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            DetailRow(
                label = stringResource(R.string.client_merchant),
                value = inVoice.clientName,
                icon = Icons.Default.Store,
                showChevron = true
            )
            DetailCardDescription(
                label = stringResource(R.string.description_label),
                value = inVoice.description ?: stringResource(R.string.no_description)
            )
            if (products.isNotEmpty()) {
                DetailCardProducts(products = products, money = money)
            }
        }
        Spacer(modifier = Modifier.height(40.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedButton(
                onClick = onEdit,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(28.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                Icon(
                    Icons.Default.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(stringResource(R.string.edit), color = MaterialTheme.colorScheme.primary)
            }
            OutlinedButton(
                onClick = onShowDeleteDialog,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(28.dp),
                colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = Error),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp), tint = Error)
                Spacer(modifier = Modifier.size(8.dp))
                Text(stringResource(R.string.delete), color = Error)
            }
        }
    }
}

// Fila en tarjeta con icono (cliente, etc.); el chevron es decorativo de momento.
@Composable
private fun DetailRow(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    showChevron: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Design.CardRadius),
        colors = CardDefaults.cardColors(containerColor = CardColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Design.CardContentPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(Design.CardRadius))
                    .background(Color.Black.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(modifier = Modifier.size(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Text(value, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
            }
            if (showChevron) {
                Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(24.dp))
            }
        }
    }
}

@Composable
private fun DetailCardProducts(products: List<InvoiceProduct>, money: CurrencyFormat) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Design.CardRadius),
        colors = CardDefaults.cardColors(containerColor = CardColor)
    ) {
        Column(modifier = Modifier.padding(Design.CardContentPadding)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(Design.CardRadius))
                        .background(Color.Black.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Inventory2, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
                }
                Spacer(modifier = Modifier.size(16.dp))
                Text(stringResource(R.string.products), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
            Spacer(modifier = Modifier.height(12.dp))
            products.forEachIndexed { index, p ->
                if (index > 0) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = TextPrimary.copy(alpha = 0.08f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            p.name,
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextPrimary
                        )
                        Text(
                            stringResource(
                                R.string.product_qty_price,
                                formatQty(p.quantity),
                                money.format(p.unitPrice)
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Text(
                        money.format(p.lineTotal()),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }
            }
        }
    }
}

// Cantidades enteras sin decimales; si no, dos decimales y quitamos ceros de más.
private fun formatQty(q: Double): String =
    if (q % 1.0 == 0.0) q.toLong().toString() else String.format(java.util.Locale.US, "%.2f", q).trimEnd('0').trimEnd('.')

@Composable
private fun DetailCardDescription(label: String, value: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Design.CardRadius),
        colors = CardDefaults.cardColors(containerColor = CardColor)
    ) {
        Column(modifier = Modifier.padding(Design.CardContentPadding)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(Design.CardRadius))
                        .background(Color.Black.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
                }
                Spacer(modifier = Modifier.size(16.dp))
                Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                value,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                modifier = Modifier.padding(start = 56.dp)
            )
        }
    }
}
