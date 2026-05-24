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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import com.vesta.app.ui.components.UnderlineField
import com.vesta.app.ui.components.VestaSnackbar
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.vesta.app.ui.theme.Design
import com.vesta.app.ui.theme.TextPrimary
import com.vesta.app.ui.theme.TextSecondary
import com.vesta.app.ui.util.LocalCurrencyFormat
import com.vesta.app.ui.viewmodel.FormState
import com.vesta.app.ui.viewmodel.ProductLineState
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@Composable
fun FormScreen(
    state: StateFlow<FormState>,
    isEdit: Boolean,
    loadedForEdit: Boolean = true,
    onAmountChange: (String) -> Unit,
    onClientNameChange: (String) -> Unit,
    onDueDateChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onAddProductLine: () -> Unit,
    onRemoveProductLine: (Int) -> Unit,
    onProductNameChange: (Int, String) -> Unit,
    onProductQuantityChange: (Int, String) -> Unit,
    onProductUnitPriceChange: (Int, String) -> Unit,
    onBack: () -> Unit,
    onSaveRequest: suspend () -> Boolean,
    onSaveSuccess: (message: String) -> Unit
) {
    val s by state.collectAsState()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val primary = MaterialTheme.colorScheme.primary
    val money = LocalCurrencyFormat.current
    if (isEdit && !loadedForEdit) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = primary)
        }
        return@FormScreen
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
        // Header: back | title centered | spacer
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
                if (isEdit) "Edit Invoice" else "New Invoice",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.size(24.dp))
        }

        // Amount section (centered, large)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Design.ScreenPadding)
                .padding(top = 32.dp, bottom = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "INVOICE AMOUNT",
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
                OutlinedTextField(
                    value = s.amount,
                    onValueChange = onAmountChange,
                    modifier = Modifier.fillMaxWidth(0.5f),
                    placeholder = { Text("0.00", style = MaterialTheme.typography.displayLarge, color = TextPrimary.copy(alpha = 0.2f)) },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.displayLarge.copy(color = TextPrimary),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Decimal),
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

        // Form fields (underline style): Client Name, Due Date, Description
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Design.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(32.dp)
        ) {
            UnderlineField(
                label = "Client Name",
                value = s.clientName,
                onValueChange = onClientNameChange,
                placeholder = "Who is this for?"
            )
            UnderlineField(
                label = "Due Date",
                value = s.dueDate,
                onValueChange = onDueDateChange,
                placeholder = "YYYY-MM-DD"
            )
            UnderlineField(
                label = "Description",
                value = s.description,
                onValueChange = onDescriptionChange,
                placeholder = "What's the project about?",
                minLines = 2
            )

            Text(
                "PRODUCTS (OPTIONAL)",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary.copy(alpha = 0.7f)
            )
            Text(
                "If you add lines, the invoice total is the sum of quantity × unit price. Leave empty to enter a single amount above.",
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
                colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = primary)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.size(8.dp))
                Text("Add product line", style = MaterialTheme.typography.titleSmall)
            }
        }

        // Save button at bottom
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Design.ScreenPadding)
                .padding(top = 40.dp, bottom = 16.dp)
        ) {
            androidx.compose.material3.Button(
                onClick = {
                    scope.launch {
                        if (onSaveRequest()) {
                            onSaveSuccess(if (isEdit) "Invoice Updated Successfully" else "Invoice Saved Successfully")
                        } else {
                            snackbarHostState.showSnackbar(
                                message = "Check client name, due date (YYYY-MM-DD), and either a valid amount or complete product lines (name, quantity > 0, unit price).",
                                duration = SnackbarDuration.Short
                            )
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 20.dp),
                elevation = androidx.compose.material3.ButtonDefaults.buttonElevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 0.dp
                )
            ) {
                Text(
                    if (isEdit) "Update Invoice" else "Save Invoice",
                    style = MaterialTheme.typography.titleLarge
                )
            }
        }

        // Home indicator (iOS-style pill)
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
    }
}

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
                "PRODUCT ${index + 1}",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary.copy(alpha = 0.7f)
            )
            IconButton(onClick = onRemove) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Remove line",
                    tint = TextPrimary.copy(alpha = 0.8f)
                )
            }
        }
        UnderlineField(
            label = "Product name",
            value = line.name,
            onValueChange = onNameChange,
            placeholder = "e.g. Office supplies"
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            UnderlineField(
                label = "Qty",
                value = line.quantity,
                onValueChange = onQuantityChange,
                placeholder = "1",
                keyboardType = KeyboardType.Decimal,
                modifier = Modifier.weight(1f)
            )
            UnderlineField(
                label = "Unit price",
                value = line.unitPrice,
                onValueChange = onUnitPriceChange,
                placeholder = "0.00",
                keyboardType = KeyboardType.Decimal,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

