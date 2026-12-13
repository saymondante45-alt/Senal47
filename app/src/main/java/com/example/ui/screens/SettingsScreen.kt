package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.StationPreferences
import com.example.ui.theme.CrtBorder
import com.example.ui.theme.CrtSurface
import com.example.ui.theme.CrtVoidBlack
import com.example.ui.theme.PhosphorGreen
import com.example.ui.theme.SignalCrimson
import com.example.ui.theme.StaticMuted
import com.example.ui.theme.StaticWhite
import com.example.ui.theme.VhsAmber

@Composable
fun SettingsScreen(
    preferences: StationPreferences,
    onSoundChange: (Boolean) -> Unit,
    onScanlinesChange: (Boolean) -> Unit,
    onThreatFlashChange: (Boolean) -> Unit,
    onTestEasAlarm: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CrtVoidBlack),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "CALIBRACIÓN DE CABINA",
                style = MaterialTheme.typography.headlineLarge,
                color = PhosphorGreen
            )
            Text(
                text = "Configura el sintetizador de audio analógico y los filtros del tubo de rayos catódicos.",
                style = MaterialTheme.typography.bodySmall,
                color = StaticMuted
            )

            SettingToggleRow(
                title = "Audio Analógico Sintetizado",
                description = "Zumbido eléctrico de 60 Hz, estática al cambiar de canal y tonos de emergencia.",
                checked = preferences.soundEnabled,
                onCheckedChange = onSoundChange,
                testTag = "setting_sound_switch"
            )

            SettingToggleRow(
                title = "Líneas de Escaneo CRT",
                description = "Renderiza el barrido horizontal de fósforo sobre las transmisiones.",
                checked = preferences.scanlinesEnabled,
                onCheckedChange = onScanlinesChange,
                testTag = "setting_scanlines_switch"
            )

            SettingToggleRow(
                title = "Alerta Carmesí de Brecha",
                description = "Ilumina los bordes del monitor en rojo cuando una entidad te observa.",
                checked = preferences.highThreatFlash,
                onCheckedChange = onThreatFlashChange,
                testTag = "setting_flash_switch"
            )

            Button(
                onClick = onTestEasAlarm,
                enabled = preferences.soundEnabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("test_eas_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VhsAmber,
                    contentColor = CrtVoidBlack
                )
            ) {
                Icon(Icons.Default.GraphicEq, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("PROBAR TONO DE EMERGENCIA (EAS)", style = MaterialTheme.typography.labelLarge)
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CrtSurface),
                border = BorderStroke(1.dp, CrtBorder)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "ESTACIÓN REPETIDORA 47",
                        style = MaterialTheme.typography.labelMedium,
                        color = SignalCrimson
                    )
                    Text(
                        text = "Firmware v1.94-B // Todas las transmisiones quedan grabadas en cinta magnética.",
                        style = MaterialTheme.typography.bodySmall,
                        color = StaticMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CrtSurface),
        border = BorderStroke(1.dp, CrtBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = StaticWhite
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = StaticMuted
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.testTag(testTag),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = CrtVoidBlack,
                    checkedTrackColor = PhosphorGreen
                )
            )
        }
    }
}
