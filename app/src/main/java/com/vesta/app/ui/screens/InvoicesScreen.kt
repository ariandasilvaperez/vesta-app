package com.vesta.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.vesta.app.R
import com.vesta.app.data.entity.Invoice
import com.vesta.app.ui.components.InvoiceCard
import com.vesta.app.ui.theme.Card as CardColor
import com.vesta.app.ui.theme.Design
import com.vesta.app.ui.theme.TextPrimary
import com.vesta.app.ui.theme.TextSecondary
import kotlinx.coroutines.flow.StateFlow

// Listado completo de facturas con búsqueda por texto (filtra en el ViewModel).
@Composable
fun InvoicesScreen(
    searchQuery: StateFlow<String>,
    invoices: StateFlow<List<Invoice>>,
    onSearchChange: (String) -> Unit,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onInvoiceClick: (Long) -> Unit
) {
    val query by searchQuery.collectAsState()
    val list by invoices.collectAsState()
    val primary = MaterialTheme.colorScheme.primary
    Column(modifier = Modifier.fillMaxSize()) {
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
                    tint = TextPrimary
                )
            }
            Text(
                stringResource(R.string.invoices),
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
            IconButton(onClick = onAdd) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = stringResource(R.string.add),
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
        // Campo redondeado tipo píldora; colores de Card para que encaje con el tema oscuro.
        OutlinedTextField(
            value = query,
            onValueChange = onSearchChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Design.ScreenPadding, vertical = 8.dp),
            placeholder = { Text(stringResource(R.string.search_placeholder), color = TextSecondary) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = primary) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = primary,
                unfocusedBorderColor = CardColor,
                focusedContainerColor = CardColor,
                unfocusedContainerColor = CardColor,
                cursorColor = primary,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            ),
            shape = RoundedCornerShape(999.dp)
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = Design.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(list) { invoice ->
                InvoiceCard(invoice = invoice, onClick = { onInvoiceClick(invoice.id) })
            }
            if (list.isEmpty()) {
                item {
                    Text(
                        if (query.isNotBlank()) {
                            stringResource(R.string.no_invoices_match)
                        } else {
                            stringResource(R.string.no_invoices_yet)
                        },
                        color = TextSecondary,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                }
            }
        }
    }
}
