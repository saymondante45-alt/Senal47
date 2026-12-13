package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AVAILABLE_SHIFTS
import com.example.model.AnomalyKind
import com.example.model.ChannelId
import com.example.model.MonitorUiState
import com.example.model.ShiftConfig
import com.example.model.ShiftPhase
import com.example.model.StationPreferences
import com.example.ui.components.AnomalyFeedOverlay
import com.example.ui.components.CrtMonitorFrame
import com.example.ui.components.RecStatusBadge
import com.example.ui.theme.CrtBezelDark
import com.example.ui.theme.CrtBorder
import com.example.ui.theme.CrtSurface
import com.example.ui.theme.CrtSurfaceElevated
import com.example.ui.theme.CrtVoidBlack
import com.example.ui.theme.PhosphorGreen
import com.example.ui.theme.SignalCrimson
import com.example.ui.theme.SignalCrimsonDark
import com.example.ui.theme.StaticMuted
import com.example.ui.theme.StaticWhite
import com.example.ui.theme.VhsAmber
import kotlin.math.abs

@Composable
fun MonitorScreen(
    state: MonitorUiState,
    preferences: StationPreferences,
    onSelectShift: (ShiftConfig) -> Unit,
    onStartShift: (ShiftConfig) -> Unit,
    onAbortShift: () -> Unit,
    onSelectChannel: (ChannelId) -> Unit,
    onUpdateTracking: (Float) -> Unit,
    onSelectKind: (AnomalyKind) -> Unit,
    onPurge: () -> Unit,
    onToggleBlackout: () -> Unit,
    onDegauss: () -> Unit,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = state.phase != ShiftPhase.BRIEFING) {
        onAbortShift()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CrtVoidBlack),
        contentAlignment = Alignment.TopCenter
    ) {
        when (state.phase) {
            ShiftPhase.BRIEFING -> BriefingContent(
                selectedShift = state.selectedShift,
                preferences = preferences,
                onSelectShift = onSelectShift,
                onStartShift = onStartShift,
                onToggleMute = onToggleMute
            )

            ShiftPhase.ACTIVE -> ActiveMonitorContent(
                state = state,
                preferences = preferences,
                onAbortShift = onAbortShift,
                onSelectChannel = onSelectChannel,
                onUpdateTracking = onUpdateTracking,
                onSelectKind = onSelectKind,
                onPurge = onPurge,
                onToggleBlackout = onToggleBlackout,
                onDegauss = onDegauss,
                onToggleMute = onToggleMute
            )

            ShiftPhase.VICTORY, ShiftPhase.GAME_OVER -> ShiftOutcomeContent(
                state = state,
                preferences = preferences,
                onRetry = { onStartShift(state.selectedShift) },
                onBackToBriefing = onAbortShift
            )
        }
    }
}

@Composable
private fun BriefingContent(
    selectedShift: ShiftConfig,
    preferences: StationPreferences,
    onSelectShift: (ShiftConfig) -> Unit,
    onStartShift: (ShiftConfig) -> Unit,
    onToggleMute: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    Column(
        modifier = Modifier
            .widthIn(max = 620.dp)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "SEÑAL 47 // CABINA",
                    style = MaterialTheme.typography.displayLarge,
                    color = PhosphorGreen
                )
                Text(
                    text = stringResource(R.string.station_subtitle),
                    style = MaterialTheme.typography.labelMedium,
                    color = StaticMuted
                )
            }
            IconButton(
                onClick = onToggleMute,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("mute_toggle_button")
            ) {
                Icon(
                    imageVector = if (preferences.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                    contentDescription = stringResource(R.string.cd_mute_toggle),
                    tint = if (preferences.soundEnabled) PhosphorGreen else StaticMuted
                )
            }
        }

        // Hero CRT Preview Card
        CrtMonitorFrame(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 10f),
            scanlineAlpha = if (preferences.scanlinesEnabled) 0.24f else 0.04f,
            staticIntensity = 0.22f
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_tape_entity),
                contentDescription = stringResource(R.string.cd_crt_feed),
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.75f),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
            ) {
                RecStatusBadge(
                    label = "REC ● PORTADORA 47.0 MHz",
                    isAlert = true,
                    modifier = Modifier.align(Alignment.TopStart)
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .background(Color.Black.copy(alpha = 0.78f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "AVISO AL OPERADOR DE MEDIANOCHE",
                        style = MaterialTheme.typography.labelMedium,
                        color = VhsAmber
                    )
                    Text(
                        text = "Sobrevive de 00:00 a 06:00. Si un rostro aparece frente al cristal, CORTA EMISIÓN o DESMAGNETIZA de inmediato.",
                        style = MaterialTheme.typography.bodySmall,
                        color = StaticWhite
                    )
                }
            }
        }

        // Shift Selector Cards
        Text(
            text = "SELECCIONAR GUARDIA NOCTURNA",
            style = MaterialTheme.typography.labelLarge,
            color = StaticMuted
        )

        AVAILABLE_SHIFTS.forEach { shift ->
            val isSelected = shift.id == selectedShift.id
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectShift(shift)
                    }
                    .testTag("shift_card_${shift.id}"),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) CrtSurfaceElevated else CrtSurface
                ),
                border = BorderStroke(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) PhosphorGreen else CrtBorder
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = shift.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = if (isSelected) PhosphorGreen else StaticWhite
                        )
                        Text(
                            text = shift.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = StaticMuted
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = shift.dateLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = VhsAmber
                    )
                }
            }
        }

        Button(
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onStartShift(selectedShift)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("start_shift_button"),
            colors = ButtonDefaults.buttonColors(
                containerColor = SignalCrimson,
                contentColor = StaticWhite
            ),
            shape = RoundedCornerShape(6.dp)
        ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.start_shift),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun ActiveMonitorContent(
    state: MonitorUiState,
    preferences: StationPreferences,
    onAbortShift: () -> Unit,
    onSelectChannel: (ChannelId) -> Unit,
    onUpdateTracking: (Float) -> Unit,
    onSelectKind: (AnomalyKind) -> Unit,
    onPurge: () -> Unit,
    onToggleBlackout: () -> Unit,
    onDegauss: () -> Unit,
    onToggleMute: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val trackingDiff = abs(state.trackingSlider - state.targetTracking)
    val isTrackingLocked = trackingDiff <= 0.35f
    val activeAnomalyOnChannel = state.anomalies.find { it.channel == state.selectedChannel }
    val threatPulse = if (preferences.highThreatFlash) (state.breachRisk / 100f) else 0f

    Column(
        modifier = Modifier
            .widthIn(max = 640.dp)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Top Telemetry HUD
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CrtBezelDark, RoundedCornerShape(6.dp))
                .border(1.dp, CrtBorder, RoundedCornerShape(6.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = state.clockDisplay,
                    style = MaterialTheme.typography.headlineLarge,
                    color = PhosphorGreen
                )
                Text(
                    text = "OBJETIVO 06:00",
                    style = MaterialTheme.typography.labelSmall,
                    color = StaticMuted
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "SEÑAL ${state.stability.toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (state.stability > 35f) PhosphorGreen else SignalCrimson
                    )
                    Text(
                        text = "BRECHA ${state.breachRisk.toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (state.breachRisk > 15f) SignalCrimson else StaticMuted
                    )
                }
                LinearProgressIndicator(
                    progress = { (state.stability / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = if (state.stability > 35f) PhosphorGreen else SignalCrimson,
                    trackColor = CrtSurfaceElevated
                )
                if (state.breachRisk > 2f) {
                    LinearProgressIndicator(
                        progress = { (state.breachRisk / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = SignalCrimson,
                        trackColor = SignalCrimsonDark
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onToggleMute,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = if (preferences.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                        contentDescription = stringResource(R.string.cd_mute_toggle),
                        tint = StaticWhite
                    )
                }
                IconButton(
                    onClick = onAbortShift,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("abort_shift_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Abandonar turno",
                        tint = StaticMuted
                    )
                }
            }
        }

        // Main CRT Feed Window
        CrtMonitorFrame(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f),
            scanlineAlpha = if (preferences.scanlinesEnabled) 0.24f else 0.04f,
            staticIntensity = (if (state.staticBurstTicks > 0) 0.72f else 0.14f) + (state.breachRisk / 220f),
            trackingOffset = trackingDiff,
            isBlackout = state.isBlackout,
            threatPulse = threatPulse
        ) {
            val contrastFilter = ColorMatrix().apply {
                setToSaturation(if (state.selectedChannel == ChannelId.CH_04) 0.25f else 0.65f)
            }
            Image(
                painter = painterResource(id = state.selectedChannel.feedRes),
                contentDescription = "${stringResource(R.string.cd_crt_feed)} ${state.selectedChannel.code}",
                modifier = Modifier
                    .fillMaxSize()
                    .alpha((1f - trackingDiff * 0.48f).coerceIn(0.35f, 1f)),
                contentScale = ContentScale.Crop,
                colorFilter = ColorFilter.colorMatrix(contrastFilter)
            )

            AnomalyFeedOverlay(
                anomalyKind = activeAnomalyOnChannel?.kind,
                severity = activeAnomalyOnChannel?.severity ?: 0f,
                channelSeed = state.selectedChannel.ordinal
            )

            // On-screen display overlays
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp)
            ) {
                RecStatusBadge(
                    label = "REC ● ${state.selectedChannel.code} ${state.selectedChannel.title}",
                    isAlert = activeAnomalyOnChannel?.kind?.isDirectBreach == true,
                    modifier = Modifier.align(Alignment.TopStart)
                )

                Text(
                    text = "${state.selectedShift.dateLabel}  ${state.clockDisplay}",
                    style = MaterialTheme.typography.labelSmall,
                    color = StaticWhite,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .background(Color.Black.copy(alpha = 0.65f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )

                Text(
                    text = state.selectedChannel.locationDesc,
                    style = MaterialTheme.typography.bodySmall,
                    color = StaticWhite.copy(alpha = 0.85f),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                )

                if (state.whisperBanner != null) {
                    Text(
                        text = state.whisperBanner,
                        style = MaterialTheme.typography.headlineMedium,
                        color = SignalCrimson,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .background(Color.Black.copy(alpha = 0.85f), RoundedCornerShape(4.dp))
                            .border(1.dp, SignalCrimson, RoundedCornerShape(4.dp))
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Channel Selector Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ChannelId.entries.forEach { channel ->
                val isSelected = channel == state.selectedChannel
                val severeAnomaly = state.anomalies.any { it.channel == channel && it.severity > 0.75f }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isSelected) CrtSurfaceElevated else CrtSurface)
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = when {
                                isSelected -> PhosphorGreen
                                severeAnomaly -> SignalCrimson
                                else -> CrtBorder
                            },
                            shape = RoundedCornerShape(6.dp)
                        )
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectChannel(channel)
                        }
                        .testTag("channel_btn_${channel.code}")
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (severeAnomaly) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(SignalCrimson)
                                )
                            }
                            Text(
                                text = channel.code,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) PhosphorGreen else StaticWhite
                            )
                        }
                        Text(
                            text = channel.title,
                            style = MaterialTheme.typography.bodySmall,
                            color = StaticMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // VHS Tracking Calibration Control
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(CrtSurface, RoundedCornerShape(6.dp))
                .border(1.dp, CrtBorder, RoundedCornerShape(6.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.tracking_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = StaticWhite
                )
                Text(
                    text = if (isTrackingLocked) "SEÑAL SINTONIZADA" else "TRACKING DESAJUSTADO",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isTrackingLocked) PhosphorGreen else VhsAmber
                )
            }
            Slider(
                value = state.trackingSlider,
                onValueChange = onUpdateTracking,
                valueRange = -1f..1f,
                modifier = Modifier.testTag("tracking_slider"),
                colors = SliderDefaults.colors(
                    thumbColor = if (isTrackingLocked) PhosphorGreen else VhsAmber,
                    activeTrackColor = if (isTrackingLocked) PhosphorGreen else VhsAmber,
                    inactiveTrackColor = CrtBorder
                )
            )
        }

        // Purge & Anomaly Classification Controls
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(CrtSurface, RoundedCornerShape(6.dp))
                .border(1.dp, CrtBorder, RoundedCornerShape(6.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "CLASIFICAR Y PURGAR ANOMALÍA",
                style = MaterialTheme.typography.labelMedium,
                color = StaticMuted
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(AnomalyKind.INTRUSO, AnomalyKind.DISTORSION, AnomalyKind.OBJETO_ALTERADO).forEach { kind ->
                    val selected = state.selectedKindToPurge == kind
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectKind(kind) },
                        label = {
                            Text(
                                text = kind.label,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("kind_chip_${kind.shortCode}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PhosphorGreen.copy(alpha = 0.18f),
                            selectedLabelColor = PhosphorGreen
                        )
                    )
                }
            }

            Button(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onPurge()
                },
                enabled = !state.isBlackout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("purge_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PhosphorGreen,
                    contentColor = CrtVoidBlack
                ),
                shape = RoundedCornerShape(6.dp)
            ) {
                Icon(Icons.Default.Shield, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.purge_signal),
                    style = MaterialTheme.typography.labelLarge
                )
            }

            // Emergency Breach Countermeasures
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onToggleBlackout()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("blackout_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (state.isBlackout) VhsAmber else SignalCrimson,
                        contentColor = if (state.isBlackout) CrtVoidBlack else StaticWhite
                    ),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(Icons.Default.PowerSettingsNew, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (state.isBlackout) "RESTAURAR" else "CORTAR EMISIÓN",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onDegauss()
                    },
                    enabled = state.degaussCooldownTicks == 0,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("degauss_button"),
                    border = BorderStroke(
                        1.dp,
                        if (state.degaussCooldownTicks == 0) VhsAmber else CrtBorder
                    ),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(
                        Icons.Default.Bolt,
                        contentDescription = null,
                        tint = if (state.degaussCooldownTicks == 0) VhsAmber else StaticMuted,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (state.degaussCooldownTicks == 0) "DESMAGNETIZAR" else "CARGA ${(state.degaussCooldownTicks / 4) + 1}s",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (state.degaussCooldownTicks == 0) VhsAmber else StaticMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Station Live Telemetry Log
        AnimatedVisibility(visible = state.logs.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CrtBezelDark, RoundedCornerShape(6.dp))
                    .border(1.dp, CrtBorder, RoundedCornerShape(6.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "BITÁCORA DE ESTACIÓN",
                    style = MaterialTheme.typography.labelSmall,
                    color = StaticMuted
                )
                state.logs.take(3).forEach { entry ->
                    Text(
                        text = "[${entry.clock}] ${entry.message}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (entry.isAlert) SignalCrimson else PhosphorGreen.copy(alpha = 0.85f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ShiftOutcomeContent(
    state: MonitorUiState,
    preferences: StationPreferences,
    onRetry: () -> Unit,
    onBackToBriefing: () -> Unit
) {
    val isVictory = state.phase == ShiftPhase.VICTORY
    Column(
        modifier = Modifier
            .widthIn(max = 560.dp)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(12.dp))
        Icon(
            imageVector = if (isVictory) Icons.Default.Shield else Icons.Default.Warning,
            contentDescription = null,
            tint = if (isVictory) PhosphorGreen else SignalCrimson,
            modifier = Modifier.size(56.dp)
        )

        Text(
            text = if (isVictory) "06:00 AM — TURNO COMPLETADO" else "SEÑAL PERDIDA // BRECHA TOTAL",
            style = MaterialTheme.typography.displayLarge,
            color = if (isVictory) PhosphorGreen else SignalCrimson
        )

        CrtMonitorFrame(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f),
            scanlineAlpha = if (preferences.scanlinesEnabled) 0.24f else 0.05f,
            staticIntensity = if (isVictory) 0.08f else 0.55f,
            threatPulse = if (isVictory) 0f else 0.85f
        ) {
            Image(
                painter = painterResource(
                    id = if (isVictory) R.drawable.img_cam_antenna else R.drawable.img_tape_entity
                ),
                contentDescription = stringResource(R.string.cd_crt_feed),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CrtSurface),
            border = BorderStroke(1.dp, if (isVictory) PhosphorGreen else SignalCrimson)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (isVictory) {
                        "La portadora permaneció estable hasta el amanecer. Tu reporte ha sido archivado en la cinta maestra."
                    } else {
                        state.gameOverReason
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = StaticWhite
                )
                Text(
                    text = "Anomalías purgadas: ${state.purgedCount}  |  Falsas alarmas: ${state.falsePurgeCount}",
                    style = MaterialTheme.typography.bodySmall,
                    color = VhsAmber,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Button(
            onClick = onRetry,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("retry_shift_button"),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isVictory) PhosphorGreen else SignalCrimson,
                contentColor = if (isVictory) CrtVoidBlack else StaticWhite
            )
        ) {
            Icon(Icons.Default.Refresh, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("REPETIR GUARDIA", style = MaterialTheme.typography.labelLarge)
        }

        OutlinedButton(
            onClick = onBackToBriefing,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("back_briefing_button"),
            border = BorderStroke(1.dp, CrtBorder)
        ) {
            Text("VOLVER A SELECCIÓN DE TURNO", color = StaticWhite)
        }
    }
}
