package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AnalogAudioEngine
import com.example.data.PreferencesRepository
import com.example.model.ARCHIVE_TAPES
import com.example.model.AVAILABLE_SHIFTS
import com.example.model.ActiveAnomaly
import com.example.model.AnomalyKind
import com.example.model.ChannelId
import com.example.model.LogEntry
import com.example.model.MonitorUiState
import com.example.model.ShiftConfig
import com.example.model.ShiftPhase
import com.example.model.StationPreferences
import com.example.model.VhsTape
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.random.Random

data class TapePlayerState(
    val selectedTape: VhsTape = ARCHIVE_TAPES.first(),
    val positionSec: Int = 0,
    val isPlaying: Boolean = false,
    val trackingOffset: Float = 0f,
    val discoveredTapeIds: Set<String> = emptySet(),
    val lastDiscoveryBanner: String? = null
)

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val prefsRepo = PreferencesRepository(application)
    private val audio = AnalogAudioEngine()

    val preferences: StateFlow<StationPreferences> = prefsRepo.preferences.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StationPreferences()
    )

    private val _monitorState = MutableStateFlow(MonitorUiState())
    val monitorState: StateFlow<MonitorUiState> = _monitorState.asStateFlow()

    private val _tapeState = MutableStateFlow(TapePlayerState())
    val tapeState: StateFlow<TapePlayerState> = _tapeState.asStateFlow()

    private var shiftLoopJob: Job? = null
    private var tapeLoopJob: Job? = null

    private val whisperMessages = listOf(
        "NO MIRES LA ESTÁTICA",
        "EL TÉCNICO ANTERIOR SIGUE AQUÍ",
        "¿QUIÉN ABRIÓ LA PUERTA B2?",
        "NO RESPONDAS AL TELÉFONO",
        "ESTÁ DETRÁS DEL CRISTAL",
        "FRECUENCIA 47 NO EXISTE"
    )

    init {
        viewModelScope.launch {
            preferences.collect { prefs ->
                audio.isMuted = !prefs.soundEnabled
            }
        }
    }

    fun selectShiftConfig(shift: ShiftConfig) {
        _monitorState.update {
            it.copy(
                selectedShift = shift,
                phase = ShiftPhase.BRIEFING
            )
        }
    }

    fun startShift(shift: ShiftConfig = _monitorState.value.selectedShift) {
        shiftLoopJob?.cancel()
        audio.startAmbientHum()
        audio.playStaticBurst(140, 0.5f)

        _monitorState.value = MonitorUiState(
            selectedShift = shift,
            phase = ShiftPhase.ACTIVE,
            currentTick = 0,
            clockDisplay = "00:00",
            selectedChannel = ChannelId.CH_01,
            trackingSlider = ChannelId.CH_01.baseTrackOffset,
            targetTracking = ChannelId.CH_01.baseTrackOffset,
            stability = 100f,
            breachRisk = 0f,
            logs = listOf(
                LogEntry("00:00", "Iniciando guardia en Estación 47 (${shift.dateLabel})."),
                LogEntry("00:00", "Protocolo: Purga anomalías; corta emisión ante Mirada Directa.")
            ),
            staticBurstTicks = 2
        )

        shiftLoopJob = viewModelScope.launch {
            while (isActive) {
                delay(250L)
                tickShiftLoop()
            }
        }
    }

    fun abortShift() {
        shiftLoopJob?.cancel()
        audio.stopAmbientHum()
        _monitorState.update {
            it.copy(
                phase = ShiftPhase.BRIEFING,
                isBlackout = false,
                anomalies = emptyList(),
                breachRisk = 0f
            )
        }
    }

    private fun tickShiftLoop() {
        val current = _monitorState.value
        if (current.phase != ShiftPhase.ACTIVE) return

        val shift = current.selectedShift
        val nextTick = current.currentTick + 1
        val progress = nextTick.toFloat() / shift.totalTicks.toFloat()
        val clock = formatClock(progress)

        if (nextTick >= shift.totalTicks) {
            shiftLoopJob?.cancel()
            audio.stopAmbientHum()
            audio.playPurgeChime()
            _monitorState.update {
                it.copy(
                    currentTick = shift.totalTicks,
                    clockDisplay = "06:00",
                    phase = ShiftPhase.VICTORY,
                    anomalies = emptyList(),
                    isBlackout = false
                )
            }
            return
        }

        val updatedAnomalies = current.anomalies.map { anomaly ->
            val age = nextTick - anomaly.spawnedTick
            val newSeverity = (0.35f + age / 70f).coerceAtMost(1.0f)
            anomaly.copy(severity = newSeverity)
        }.toMutableList()

        val logs = current.logs.toMutableList()
        var whisperBanner = current.whisperBanner

        // Spawn new anomaly periodically
        if (nextTick > 10 &&
            nextTick % shift.spawnIntervalTicks == 0 &&
            updatedAnomalies.size < shift.maxConcurrent
        ) {
            val occupiedChannels = updatedAnomalies.map { it.channel }.toSet()
            val freeChannels = ChannelId.entries.filter { it !in occupiedChannels }
            if (freeChannels.isNotEmpty()) {
                val chosenChannel = freeChannels.random()
                val kindPool = if (nextTick > shift.totalTicks / 4) {
                    AnomalyKind.entries
                } else {
                    listOf(AnomalyKind.INTRUSO, AnomalyKind.DISTORSION, AnomalyKind.OBJETO_ALTERADO)
                }
                val chosenKind = kindPool.random()
                val whisper = whisperMessages.random()
                updatedAnomalies.add(
                    ActiveAnomaly(
                        id = "${chosenChannel.code}_$nextTick",
                        channel = chosenChannel,
                        kind = chosenKind,
                        spawnedTick = nextTick,
                        severity = 0.35f,
                        broadcastWhisper = whisper
                    )
                )
                if (chosenKind.isDirectBreach) {
                    audio.playEasWarning()
                    logs.add(
                        0,
                        LogEntry(clock, "ALERTA CRÍTICA: Mirada Directa en ${chosenChannel.code}", isAlert = true)
                    )
                } else {
                    logs.add(0, LogEntry(clock, "Interferencia detectada en ${chosenChannel.code}."))
                }
            }
        }

        // Slight tracking drift on active channel
        val driftSign = if (Random.nextBoolean()) 1f else -1f
        val newTargetTracking = (current.targetTracking + driftSign * shift.trackingDriftRate * Random.nextFloat())
            .coerceIn(-0.85f, 0.85f)

        // Check breach threat if looking directly at ENTIDAD_PANTALLA without blackout
        val currentCamAnomaly = updatedAnomalies.find { it.channel == current.selectedChannel }
        var newBreach = current.breachRisk
        if (!current.isBlackout && currentCamAnomaly?.kind == AnomalyKind.ENTIDAD_PANTALLA) {
            newBreach = (newBreach + 5.2f).coerceAtMost(100f)
            whisperBanner = currentCamAnomaly.broadcastWhisper
            if (nextTick % 6 == 0) {
                audio.playStaticBurst(60, 0.35f)
            }
        } else {
            newBreach = (newBreach - if (current.isBlackout) 9.5f else 4.0f).coerceAtLeast(0f)
            if (newBreach < 15f) whisperBanner = null
        }

        // If blackout lasts too long while an entity is waiting, or non-breach anomalies fester:
        val unpurgedCount = updatedAnomalies.count { !it.kind.isDirectBreach && (nextTick - it.spawnedTick) > 28 }
        val stabilityDrain = unpurgedCount * 0.65f + (if (current.isBlackout) 0.35f else 0f)
        val newStability = (current.stability - stabilityDrain).coerceIn(0f, 100f)

        if (newBreach >= 100f) {
            shiftLoopJob?.cancel()
            audio.stopAmbientHum()
            audio.playBreachScreech()
            _monitorState.update {
                it.copy(
                    phase = ShiftPhase.GAME_OVER,
                    breachRisk = 100f,
                    gameOverReason = "BRECHA VISUAL EN ${current.selectedChannel.code}: Miraste demasiado tiempo a la Entidad sin cortar la emisión."
                )
            }
            return
        }

        if (newStability <= 0f) {
            shiftLoopJob?.cancel()
            audio.stopAmbientHum()
            audio.playBreachScreech()
            _monitorState.update {
                it.copy(
                    phase = ShiftPhase.GAME_OVER,
                    stability = 0f,
                    gameOverReason = "COLAPSO DE RED: Demasiadas anomalías sin purgar saturaron la estación."
                )
            }
            return
        }

        _monitorState.update {
            it.copy(
                currentTick = nextTick,
                clockDisplay = clock,
                targetTracking = newTargetTracking,
                anomalies = updatedAnomalies,
                breachRisk = newBreach,
                stability = newStability,
                degaussCooldownTicks = (it.degaussCooldownTicks - 1).coerceAtLeast(0),
                staticBurstTicks = (it.staticBurstTicks - 1).coerceAtLeast(0),
                logs = logs.take(14),
                whisperBanner = whisperBanner
            )
        }
    }

    fun selectChannel(channel: ChannelId) {
        audio.playStaticBurst(110, 0.45f)
        _monitorState.update {
            it.copy(
                selectedChannel = channel,
                targetTracking = channel.baseTrackOffset,
                staticBurstTicks = 2,
                isBlackout = false
            )
        }
    }

    fun updateTracking(value: Float) {
        _monitorState.update { it.copy(trackingSlider = value.coerceIn(-1f, 1f)) }
    }

    fun selectAnomalyKind(kind: AnomalyKind) {
        _monitorState.update { it.copy(selectedKindToPurge = kind) }
    }

    fun purgeCurrentChannel() {
        val state = _monitorState.value
        if (state.phase != ShiftPhase.ACTIVE) return
        if (state.isBlackout) return

        val trackingError = abs(state.trackingSlider - state.targetTracking)
        if (trackingError > 0.35f) {
            audio.playStaticBurst(130, 0.55f)
            _monitorState.update {
                it.copy(
                    logs = (listOf(LogEntry(state.clockDisplay, "TRACKING desajustado. Calibra la señal antes de purgar.", true)) + it.logs).take(14)
                )
            }
            return
        }

        val activeOnChannel = state.anomalies.find { it.channel == state.selectedChannel }
        if (activeOnChannel != null && activeOnChannel.kind == state.selectedKindToPurge && !activeOnChannel.kind.isDirectBreach) {
            audio.playPurgeChime()
            _monitorState.update {
                it.copy(
                    anomalies = it.anomalies.filterNot { a -> a.id == activeOnChannel.id },
                    purgedCount = it.purgedCount + 1,
                    stability = (it.stability + 8f).coerceAtMost(100f),
                    staticBurstTicks = 2,
                    logs = (listOf(LogEntry(state.clockDisplay, "Anomalía (${activeOnChannel.kind.label}) purgada en ${state.selectedChannel.code}.")) + it.logs).take(14)
                )
            }
        } else if (activeOnChannel?.kind == AnomalyKind.ENTIDAD_PANTALLA) {
            audio.playEasWarning()
            _monitorState.update {
                it.copy(
                    breachRisk = (it.breachRisk + 14f).coerceAtMost(99f),
                    logs = (listOf(LogEntry(state.clockDisplay, "La purga estándar falló. ¡CORTA EMISIÓN o DESMAGNETIZA!", true)) + it.logs).take(14)
                )
            }
        } else {
            audio.playStaticBurst(160, 0.6f)
            _monitorState.update {
                it.copy(
                    falsePurgeCount = it.falsePurgeCount + 1,
                    stability = (it.stability - 9f).coerceAtLeast(0f),
                    logs = (listOf(LogEntry(state.clockDisplay, "Falsa alarma en ${state.selectedChannel.code} (-9% señal).", true)) + it.logs).take(14)
                )
            }
        }
    }

    fun toggleBlackout() {
        val state = _monitorState.value
        if (state.phase != ShiftPhase.ACTIVE) return
        val nextBlackout = !state.isBlackout
        audio.playStaticBurst(85, 0.35f)
        _monitorState.update {
            // If blackout cuts off a direct breach entity on this channel, expel it after cutting feed
            val filtered = if (nextBlackout) {
                it.anomalies.filterNot { a -> a.channel == it.selectedChannel && a.kind.isDirectBreach }
            } else {
                it.anomalies
            }
            val expelled = filtered.size < it.anomalies.size
            val newLogs = if (expelled) {
                (listOf(LogEntry(it.clockDisplay, "Corte de energía repelió brecha en ${it.selectedChannel.code}.")) + it.logs).take(14)
            } else {
                it.logs
            }
            it.copy(
                isBlackout = nextBlackout,
                anomalies = filtered,
                purgedCount = if (expelled) it.purgedCount + 1 else it.purgedCount,
                logs = newLogs
            )
        }
    }

    fun triggerDegauss() {
        val state = _monitorState.value
        if (state.phase != ShiftPhase.ACTIVE || state.degaussCooldownTicks > 0) return

        audio.playDegaussThump()
        _monitorState.update {
            val expelledOnCurrent = it.anomalies.filterNot { a -> a.channel == it.selectedChannel && a.kind.isDirectBreach }
            val expelled = expelledOnCurrent.size < it.anomalies.size
            it.copy(
                anomalies = expelledOnCurrent,
                degaussCooldownTicks = 24, // 6s cooldown
                staticBurstTicks = 3,
                breachRisk = (it.breachRisk - 45f).coerceAtLeast(0f),
                purgedCount = if (expelled) it.purgedCount + 1 else it.purgedCount,
                trackingSlider = it.targetTracking,
                logs = (listOf(
                    LogEntry(
                        it.clockDisplay,
                        if (expelled) "Desmagnetización exitosa: brecha cerrada." else "CRT desmagnetizado y tracking calibrado."
                    )
                ) + it.logs).take(14)
            )
        }
    }

    // --- VHS Tape Archive Player ---

    fun selectTape(tape: VhsTape) {
        tapeLoopJob?.cancel()
        audio.playStaticBurst(110, 0.4f)
        _tapeState.update {
            it.copy(
                selectedTape = tape,
                positionSec = 0,
                isPlaying = false,
                trackingOffset = 0f,
                lastDiscoveryBanner = null
            )
        }
    }

    fun toggleTapePlay() {
        val current = _tapeState.value
        val nextPlay = !current.isPlaying
        audio.playStaticBurst(70, 0.25f)
        _tapeState.update { it.copy(isPlaying = nextPlay) }

        tapeLoopJob?.cancel()
        if (nextPlay) {
            tapeLoopJob = viewModelScope.launch {
                while (isActive) {
                    delay(1000L)
                    val s = _tapeState.value
                    if (!s.isPlaying) break
                    val nextSec = if (s.positionSec + 1 > s.selectedTape.durationSec) 0 else s.positionSec + 1
                    _tapeState.update { it.copy(positionSec = nextSec) }
                }
            }
        }
    }

    fun scrubTape(deltaSec: Int) {
        audio.playStaticBurst(60, 0.3f)
        _tapeState.update {
            val next = (it.positionSec + deltaSec).coerceIn(0, it.selectedTape.durationSec)
            it.copy(positionSec = next)
        }
    }

    fun setTapePosition(sec: Int) {
        _tapeState.update {
            it.copy(positionSec = sec.coerceIn(0, it.selectedTape.durationSec))
        }
    }

    fun updateTapeTracking(offset: Float) {
        _tapeState.update { it.copy(trackingOffset = offset.coerceIn(-0.8f, 0.8f)) }
    }

    fun inspectTapeFrame() {
        val s = _tapeState.value
        val tape = s.selectedTape
        val inTimeWindow = s.positionSec in tape.anomalyTimeStart..tape.anomalyTimeEnd
        val trackingAligned = abs(s.trackingOffset - tape.targetTracking) <= 0.18f

        if (inTimeWindow && trackingAligned) {
            audio.playPurgeChime()
            _tapeState.update {
                it.copy(
                    discoveredTapeIds = it.discoveredTapeIds + tape.id,
                    lastDiscoveryBanner = tape.hiddenTranscript
                )
            }
        } else {
            audio.playStaticBurst(100, 0.4f)
            val hint = when {
                !inTimeWindow -> "Sin empalme oculto en 00:${s.positionSec.toString().padStart(2, '0')}. Busca la interferencia en la línea de tiempo."
                else -> "Empalme detectado, pero el TRACKING está borroso. Afinar cerca de ${String.format(java.util.Locale.US, "%.2f", tape.targetTracking)}."
            }
            _tapeState.update {
                it.copy(lastDiscoveryBanner = hint)
            }
        }
    }

    // --- Settings ---

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setSoundEnabled(enabled) }
    }

    fun setScanlinesEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setScanlinesEnabled(enabled) }
    }

    fun setHighThreatFlash(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setHighThreatFlash(enabled) }
    }

    fun triggerAudioTest() {
        audio.playEasWarning()
    }

    private fun formatClock(progress: Float): String {
        val totalMinutes = (progress * 360).toInt().coerceIn(0, 360)
        val hours = totalMinutes / 60
        val mins = totalMinutes % 60
        return "${hours.toString().padStart(2, '0')}:${mins.toString().padStart(2, '0')}"
    }

    override fun onCleared() {
        super.onCleared()
        shiftLoopJob?.cancel()
        tapeLoopJob?.cancel()
        audio.stopAmbientHum()
    }
}
