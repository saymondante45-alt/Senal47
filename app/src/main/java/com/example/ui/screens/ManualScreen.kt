package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.model.AnomalyKind
import com.example.ui.theme.CrtBorder
import com.example.ui.theme.CrtSurface
import com.example.ui.theme.CrtSurfaceElevated
import com.example.ui.theme.CrtVoidBlack
import com.example.ui.theme.PhosphorGreen
import com.example.ui.theme.SignalCrimson
import com.example.ui.theme.StaticMuted
import com.example.ui.theme.StaticWhite
import com.example.ui.theme.VhsAmber

@Composable
fun ManualScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CrtVoidBlack),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "MANUAL DEL OPERADOR // 1994",
                style = MaterialTheme.typography.headlineLarge,
                color = PhosphorGreen
            )
            Text(
                text = "Documento confidencial de la Red de Emergencia Civil. Memoriza los protocolos antes de iniciar la guardia.",
                style = MaterialTheme.typography.bodySmall,
                color = StaticMuted
            )

            ProtocolCard(
                icon = Icons.Default.Tune,
                title = "1. Calibración de Tracking VHS",
                body = "La señal deriva lentamente. Antes de purgar cualquier cámara, desliza el control TRACKING hasta que el indicador marque SEÑAL SINTONIZADA en verde.",
                accent = VhsAmber
            )

            ProtocolCard(
                icon = Icons.Default.Shield,
                title = "2. Purgar Anomalías Estándar",
                body = "Alterna entre CH-01 y CH-04. Si ves una alteración, selecciona su categoría exacta y pulsa PURGAR ANOMALÍA. Las purgas falsas dañan la estabilidad.",
                accent = PhosphorGreen
            )

            ProtocolCard(
                icon = Icons.Default.RemoveRedEye,
                title = "3. Protocolo: Mirada Directa",
                body = "Si un rostro pálido aparece pegado al cristal del monitor y el porcentaje de BRECHA comienza a subir, NO INTENTES PURGARLO. Pulsa CORTAR EMISIÓN o DESMAGNETIZAR CRT de inmediato.",
                accent = SignalCrimson
            )

            ProtocolCard(
                icon = Icons.Default.Bolt,
                title = "4. Investigación de Cintas",
                body = "En la pestaña Cintas VHS puedes reproducir cintas recuperadas, localizar interferencias magnéticas y calibrar el tracking para desclasificar transcripciones ocultas.",
                accent = VhsAmber
            )

            Text(
                text = "CATÁLOGO DE ANOMALÍAS REGISTRADAS",
                style = MaterialTheme.typography.labelLarge,
                color = StaticMuted
            )

            AnomalyKind.entries.forEach { kind ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CrtSurfaceElevated),
                    border = BorderStroke(
                        1.dp,
                        if (kind.isDirectBreach) SignalCrimson else CrtBorder
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${kind.label.uppercase()} [${kind.shortCode}]",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (kind.isDirectBreach) SignalCrimson else PhosphorGreen
                        )
                        Text(
                            text = kind.manualHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = StaticWhite
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProtocolCard(
    icon: ImageVector,
    title: String,
    body: String,
    accent: androidx.compose.ui.graphics.Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CrtSurface),
        border = BorderStroke(1.dp, CrtBorder)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(icon, contentDescription = null, tint = accent)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = accent
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodySmall,
                    color = StaticWhite
                )
            }
        }
    }
}
