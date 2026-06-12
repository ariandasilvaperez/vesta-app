package com.vesta.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.vesta.app.R
import com.vesta.app.data.validation.InvoiceValidator
import com.vesta.app.data.validation.ProductValidator
import com.vesta.app.ui.components.UnderlineField
import com.vesta.app.ui.components.VestaSnackbarHost
import com.vesta.app.ui.theme.Design
import com.vesta.app.ui.theme.TextPrimary
import com.vesta.app.ui.theme.TextSecondary
import com.vesta.app.ui.util.LocalCurrencyFormat
import com.vesta.app.ui.viewmodel.FormLoadState
import com.vesta.app.ui.viewmodel.FormState
import com.vesta.app.ui.viewmodel.ProductLineState
import com.vesta.app.ui.viewmodel.SaveInvoiceResult
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// Alta y edición de factura. Misma pantalla; isEdit cambia textos y el mensaje de éxito.
// Los cambios de campos van al ViewModel por callbacks (patrón unidireccional).
@Composable
fun FormScreen(
    state: StateFlow<FormState>,
    isEdit: Boolean,
    loadState: FormLoadState = FormLoadState.Ready,
    onAmountChange: (String) -> Unit,
    onClientNameChange: (String) -> Unit,
    onDueDateChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onAddProductLine: () -> Unit,
    onRemoveProductLine: (Int) -> Unit,
    onProductNameChange: (Int, String) -> Unit,
    onProductQuantityChange: (Int, String) -> Unit,
    onProductUnitPriceChange: (Int, String) -> Unit,
    onBack: () -> Unit,
    onSaveRequest: suspend () -> SaveInvoiceResult,
    onSaveSuccess: (message: String) -> Unit
) {
    val s by state.collectAsState()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val primary = MaterialTheme.colorScheme.primary
    val money = LocalCurrencyFormat.current
    val validationErrorMsg = stringResource(R.string.form_validation_error)
    val saveErrorMsg = stringResource(R.string.save_error)
    val notFoundMsg = stringResource(R.string.invoice_not_found)
    val savedSuccessMsg = stringResource(
        if (isEdit) R.string.invoice_updated_success else R.string.invoice_saved_success
    )

    // En edición puede tardar en cargar la factura desde Room.
    when (loadState) {
        FormLoadState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = primary)
            }
            return
        }
        FormLoadState.NotFound -> {
            NotFoundContent(message = notFoundMsg, onBack = onBack)
            return
        }
        FormLoadState.Ready -> Unit
    }

    // Insets a cero: el scroll lo gestiona la Column, no el sistema de barras.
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
                    if (isEdit) stringResource(R.string.edit_invoice) else stringResource(R.string.new_invoice),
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        money.symbol,
                        style = MaterialTheme.typography.displayMedium,
                        color = TextPrimary.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    // Importe grande sin caja visible: indicadores transparentes, solo el número.
                    OutlinedTextField(
                        value = s.amount,
                        onValueChange = onAmountChange,
                        modifier = Modifier.fillMaxWidth(0.5f),
                        placeholder = {
                            Text(
                                stringResource(R.string.amount_placeholder),
                                style = MaterialTheme.typography.displayLarge,
                                color = TextPrimary.copy(alpha = 0.2f)
                            )
                        },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.displayLarge.copy(color = TextPrimary),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType = KeyboardType.Decimal
                        ),
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            cursorColor = primary
                        )
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Design.ScreenPadding),
                verticalArrangement = Arrangement.spacedBy(32.dp)
            ) {
                // Campos con estilo "línea inferior" (UnderlineField), coherente con Ajustes.
                UnderlineField(
                    label = stringResource(R.string.client_name),
                    value = s.clientName,
                    onValueChange = onClientNameChange,
                    placeholder = stringResource(R.string.client_name_placeholder),
                    maxLength = InvoiceValidator.MAX_CLIENT_NAME_LENGTH
                )
                UnderlineField(
                    label = stringResource(R.string.due_date),
                    value = s.dueDate,
                    onValueChange = onDueDateChange,
                    placeholder = stringResource(R.string.date_placeholder),
                    maxLength = 10
                )
                UnderlineField(
                    label = stringResource(R.string.description),
                    value = s.description,
                    onValueChange = onDescriptionChange,
                    placeholder = stringResource(R.string.description_placeholder),
                    minLines = 2,
                    maxLength = InvoiceValidator.MAX_DESCRIPTION_LENGTH
                )

                Text(
                    stringResource(R.string.products_optional),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary.copy(alpha = 0.7f)
                )
                Text(
                    stringResource(R.string.products_help),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary.copy(alpha = 0.85f)
                )
                Column(verticalArrangement = Arrangement.spacedBy(32.dp)) {
                    s.products.forEachIndexed { index, line ->
                        ProductLineEditor(
                            index = index,
                            line = line,
                            onNameChange = { onProductNameChange(index, it) },
                            onQuantityChange = { onProductQuantityChange(index, it) },
                            onUnitPriceChange = { onProductUnitPriceChange(index, it) },
                            onRemove = { onRemoveProductLine(index) }
                        )
                    }
                }
                OutlinedButton(
                    onClick = onAddProductLine,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = primary)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(stringResource(R.string.add_product_line), style = MaterialTheme.typography.titleSmall)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Design.ScreenPadding)
                    .padding(top = 40.dp, bottom = 16.dp)
            ) {
                Button(
                    onClick = {
                        scope.launch {
                            when (onSaveRequest()) {
                                SaveInvoiceResult.Ok -> onSaveSuccess(savedSuccessMsg)
                                SaveInvoiceResult.ValidationFailed -> {
                                    snackbarHostState.showSnackbar(
                                        message = validationErrorMsg,
                                        duration = SnackbarDuration.Short
                                    )
                                }
                                SaveInvoiceResult.PersistenceFailed -> {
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
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 20.dp),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 0.dp,
                        pressedElevation = 0.dp
                    )
                ) {
                    Text(
                        if (isEdit) stringResource(R.string.update_invoice) else stringResource(R.string.save_invoice),
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 128.dp, height = 6.dp)
                        .background(
                            TextPrimary.copy(alpha = 0.1f),
                            RoundedCornerShape(3.dp)
                        )
                )
            }
        }
            // Snackbar propio centrado (validación / error al guardar).
            VestaSnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun NotFoundContent(message: String, onBack: () -> Unit) {
    val primary = MaterialTheme.colorScheme.primary
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(Design.ScreenPadding),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(message, style = MaterialTheme.typography.bodyLarge, color = TextSecondary)
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onBack,
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(containerColor = primary)
        ) {
            Text(stringResource(R.string.back))
        }
    }
}

// Bloque de una línea de producto (nombre, cantidad, precio); se repite con forEachIndexed.
@Composable
private fun ProductLineEditor(
    index: Int,
    line: ProductLineState,
    onNameChange: (String) -> Unit,
    onQuantityChange: (String) -> Unit,
    onUnitPriceChange: (String) -> Unit,
    onRemove: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(32.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                stringResource(R.string.product_line_title, index + 1),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary.copy(alpha = 0.7f)
            )
            IconButton(onClick = onRemove) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = stringResource(R.string.remove_line),
                    tint = TextPrimary.copy(alpha = 0.8f)
                )
            }
        }
        UnderlineField(
            label = stringResource(R.string.product_name),
            value = line.name,
            onValueChange = onNameChange,
            placeholder = stringResource(R.string.product_name_placeholder),
            maxLength = ProductValidator.MAX_NAME_LENGTH
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            UnderlineField(
                label = stringResource(R.string.qty),
                value = line.quantity,
                onValueChange = onQuantityChange,
                placeholder = stringResource(R.string.qty_placeholder),
                keyboardType = KeyboardType.Decimal,
                modifier = Modifier.weight(1f)
            )
            UnderlineField(
                label = stringResource(R.string.unit_price),
                value = line.unitPrice,
                onValueChange = onUnitPriceChange,
                placeholder = stringResource(R.string.amount_placeholder),
                keyboardType = KeyboardType.Decimal,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
