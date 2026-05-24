package com.vesta.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.vesta.app.R
import com.vesta.app.data.entity.Invoice
import com.vesta.app.ui.theme.Card as CardColor
import com.vesta.app.ui.theme.Design
import com.vesta.app.ui.theme.TextPrimary
import com.vesta.app.ui.theme.TextSecondary
import com.vesta.app.ui.util.appLocale
import com.vesta.app.ui.util.formatDueDateDisplay
import com.vesta.app.ui.util.LocalCurrencyFormat

@Composable
fun InvoiceCard(invoice: Invoice, onClick: () -> Unit) {
    val isIncome = invoice.type == "income"
    val primary = MaterialTheme.colorScheme.primary
    val money = LocalCurrencyFormat.current
    val amountStr = money.formatSigned(invoice.amount, isIncome)
    val dateStr = formatDueDateDisplay(invoice.dueDate, appLocale())
    val typeLabel = if (isIncome) {
        stringResource(R.string.type_income)
    } else {
        stringResource(R.string.type_expense)
    }
    val subtitle = "$typeLabel • $dateStr"
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Design.CardRadius),
        colors = CardDefaults.cardColors(containerColor = CardColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Design.CardContentPadding),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(IconBoxBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(money.symbol, style = MaterialTheme.typography.titleMedium, color = primary)
                }
                Spacer(modifier = Modifier.size(16.dp))
                Column {
                    Text(
                        invoice.clientName,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
            Text(
                amountStr,
                style = MaterialTheme.typography.titleMedium,
                color = if (isIncome) primary else TextPrimary
            )
        }
    }
}

private val IconBoxBg = Color.Black.copy(alpha = 0.3f)
