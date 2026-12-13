package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ARCHIVE_TAPES
import com.example.model.StationPreferences
import com.example.model.VhsTape
import com.example.ui.components.CrtMonitorFrame
import com.example.ui.components.RecStatusBadge
import com.example.ui.theme.CrtBorder
import com.example.ui.theme.CrtSurface
import com.example.ui.theme.CrtSurfaceElevated
import com.example.ui.theme.CrtVoidBlack
import com.example.ui.theme.PhosphorGreen
import com.example.ui.theme.SignalCrimson
import com.example.ui.theme.StaticMuted
import com.example.ui.theme.StaticWhite
import com.example.ui.theme.VhsAmber
import com.example.viewmodel.TapePlayerState
import java.util.Locale
import kotlin.math.abs

@Composable
fun TapesScreen(
    state: TapePlayerState,
    preferences: StationPreferences,
    onSelectTape: (VhsTape) -> Unit,
    onTogglePlay: () -> Unit,
    onScrub: (Int) -> Unit,
    onSetPosition: (Int) -> Unit,
    onUpdateTracking: (Float) -> Unit,
    onInspectFrame: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tape = state.selectedTape
    val inAnomalyWindow = state.positionSec in tape.anomalyTimeStart..tape.anomalyTimeEnd
    val trackingDiff = abs(state.trackingOffset - tape.targetTracking)
    val isDiscovered = tape.id in state.discoveredTapeIds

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ARCHIVO VHS // CINTAS",
                        style = MaterialTheme.typography.headlineLarge,
                        color = VhsAmber
                    )
                    Text(
                        text = "Desclasificadas: ${state.discoveredTapeIds.size} / ${ARCHIVE_TAPES.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = PhosphorGreen
                    )
                }
            }

            // Tape Cassette Selector
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(ARCHIVE_TAPES, key = { it.id }) { item ->
                    val selected = item.id == tape.id
                    val unlocked = item.id in state.discoveredTapeIds
                    Card(
                        modifier = Modifier
                            .width(190.dp)
                            .clickable { onSelectTape(item) }
                            .testTag("tape_card_${item.id}"),
                        colors = CardDefaults.cardColors(
                            containerColor = if (selected) CrtSurfaceElevated else CrtSurface
                        ),
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = when {
                                selected -> VhsAmber
                                unlocked -> PhosphorGreen
                                else -> CrtBorder
                            }
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.code,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VhsAmber
                                )
                                if (unlocked) {
                                    Icon(
                                        Icons.Default.LockOpen,
                                        contentDescription = "Cinta desclasificada",
                                        tint = PhosphorGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = StaticWhite,
                                maxLines = 2
                            )
                        }
                    }
                }
            }

            // VHS CRT Deck Player
            CrtMonitorFrame(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f),
                scanlineAlpha = if (preferences.scanlinesEnabled) 0.24f else 0.05f,
                staticIntensity = if (inAnomalyWindow) 0.34f else 0.12f,
                trackingOffset = if (inAnomalyWindow) trackingDiff else abs(state.trackingOffset) * 0.45f,
                threatPulse = if (inAnomalyWindow && trackingDiff < 0.2f) 0.5f else 0f
            ) {
                val frameRes = if (inAnomalyWindow) tape.anomalyFrameRes else tape.baseFrameRes
                Image(
                    painter = painterResource(id = frameRes),
                    contentDescription = stringResource(R.string.cd_tape_frame),
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha((1f - trackingDiff * 0.35f).coerceIn(0.45f, 1f)),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp)
                ) {
                    RecStatusBadge(
                        label = if (state.isPlaying) "PLAY ▶ ${tape.code}" else "PAUSA ❚❚ ${tape.code}",
                        isAlert = inAnomalyWindow,
                        modifier = Modifier.align(Alignment.TopStart)
                    )
                    Text(
                        text = "${formatSeconds(state.positionSec)} / ${formatSeconds(tape.durationSec)}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = StaticWhite,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                    if (inAnomalyWindow) {
                        Text(
                            text = "EMPALME MAGNÉTICO DETECTADO",
                            style = MaterialTheme.typography.labelSmall,
                            color = SignalCrimson,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .background(Color.Black.copy(alpha = 0.78f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Timeline & Transport Deck
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CrtSurface, RoundedCornerShape(8.dp))
                    .border(1.dp, CrtBorder, RoundedCornerShape(8.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Slider(
                    value = state.positionSec.toFloat(),
                    onValueChange = { onSetPosition(it.toInt()) },
                    valueRange = 0f..tape.durationSec.toFloat(),
                    modifier = Modifier.testTag("tape_timeline_slider"),
                    colors = SliderDefaults.colors(
                        thumbColor = VhsAmber,
                        activeTrackColor = VhsAmber,
                        inactiveTrackColor = CrtBorder
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onScrub(-5) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("tape_rewind_button"),
                        border = BorderStroke(1.dp, CrtBorder)
                    ) {
                        Icon(Icons.Default.FastRewind, contentDescription = "Retroceder", tint = StaticWhite)
                        Spacer(Modifier.width(4.dp))
                        Text("-5s", color = StaticWhite)
                    }

                    Button(
                        onClick = onTogglePlay,
                        modifier = Modifier
                            .weight(1.2f)
                            .height(48.dp)
                            .testTag("tape_play_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VhsAmber,
                            contentColor = CrtVoidBlack
                        )
                    ) {
                        Icon(
                            if (state.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(if (state.isPlaying) "PAUSA" else "VER")
                    }

                    OutlinedButton(
                        onClick = { onScrub(5) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("tape_ff_button"),
                        border = BorderStroke(1.dp, CrtBorder)
                    ) {
                        Text("+5s", color = StaticWhite)
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Default.FastForward, contentDescription = "Adelantar", tint = StaticWhite)
                    }
                }

                // Tracking Adjustment
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "AJUSTE DE TRACKING",
                        style = MaterialTheme.typography.labelMedium,
                        color = StaticMuted
                    )
                    Text(
                        text = String.format(Locale.US, "%+.2f", state.trackingOffset),
                        style = MaterialTheme.typography.labelMedium,
                        color = PhosphorGreen
                    )
                }
                Slider(
                    value = state.trackingOffset,
                    onValueChange = onUpdateTracking,
                    valueRange = -0.8f..0.8f,
                    modifier = Modifier.testTag("tape_tracking_slider"),
                    colors = SliderDefaults.colors(
                        thumbColor = PhosphorGreen,
                        activeTrackColor = PhosphorGreen,
                        inactiveTrackColor = CrtBorder
                    )
                )

                Button(
                    onClick = onInspectFrame,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("inspect_frame_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PhosphorGreen,
                        contentColor = CrtVoidBlack
                    )
                ) {
                    Icon(Icons.Default.Search, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("EXTRAER FOTOGRAMA OCULTO", style = MaterialTheme.typography.labelLarge)
                }
            }

            // Clue / Redacted Discovery Banner
            val bannerText = if (isDiscovered) tape.hiddenTranscript else state.lastDiscoveryBanner
            if (bannerText != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CrtSurfaceElevated),
                    border = BorderStroke(1.dp, if (isDiscovered) PhosphorGreen else SignalCrimson)
                ) {
                    Text(
                        text = bannerText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isDiscovered) PhosphorGreen else StaticWhite,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            // Tape Synopsis & Timeline Transcript
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CrtSurface),
                border = BorderStroke(1.dp, CrtBorder)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${tape.title} (${tape.year})",
                        style = MaterialTheme.typography.titleMedium,
                        color = StaticWhite
                    )
                    Text(
                        text = tape.synopsis,
                        style = MaterialTheme.typography.bodySmall,
                        color = StaticMuted
                    )
                    tape.timelineNotes.forEach { (sec, note) ->
                        val reached = state.positionSec >= sec
                        Text(
                            text = note,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (reached) StaticWhite else StaticMuted.copy(alpha = 0.45f)
                        )
                    }
                }
            }
        }
    }
}

private fun formatSeconds(sec: Int): String {
    val m = sec / 60
    val s = sec % 60
    return "${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}"
}
