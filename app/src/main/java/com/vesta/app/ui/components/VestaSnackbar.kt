package com.vesta.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.vesta.app.ui.theme.SnackbarBorder
import com.vesta.app.ui.theme.SnackbarSurface
import com.vesta.app.ui.theme.TextPrimary
import kotlinx.coroutines.delay

// Duración fija: el snackbar de Material a veces se queda demasiado tiempo en pantalla.
private const val SNACKBAR_VISIBLE_MS = 2_000L

// Host centrado en pantalla (no abajo como el Snackbar por defecto).
@Composable
fun VestaSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        SnackbarHost(hostState = hostState) { data ->
            VestaSnackbar(data)
        }
    }
}

// Toast tipo píldora con borde; LaunchedEffect lo cierra solo a los 2 s.
@Composable
fun VestaSnackbar(
    snackbarData: SnackbarData,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(snackbarData) {
        delay(SNACKBAR_VISIBLE_MS)
        snackbarData.dismiss()
    }
    val primary = MaterialTheme.colorScheme.primary
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(9999.dp))
            .background(SnackbarSurface)
            .border(1.dp, SnackbarBorder, RoundedCornerShape(9999.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(primary.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = primary
                )
            }
            Spacer(modifier = Modifier.size(12.dp))
            Text(
                text = snackbarData.visuals.message,
                color = TextPrimary,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
