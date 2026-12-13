package com.example.model

import androidx.annotation.DrawableRes
import com.example.R

enum class ChannelId(
    val code: String,
    val title: String,
    val locationDesc: String,
    @DrawableRes val feedRes: Int,
    val baseTrackOffset: Float
) {
    CH_01(
        code = "CH-01",
        title = "PASILLO B2",
        locationDesc = "Ala oeste subterránea — Sensor infrarrojo",
        feedRes = R.drawable.img_cam_hallway,
        baseTrackOffset = 0.08f
    ),
    CH_02(
        code = "CH-02",
        title = "ARCHIVO VHS",
        locationDesc = "Bóveda magnética — Cámara fija 04",
        feedRes = R.drawable.img_cam_archive,
        baseTrackOffset = -0.12f
    ),
    CH_03(
        code = "CH-03",
        title = "TORRE NORTE",
        locationDesc = "Repetidora exterior — Lente nocturna",
        feedRes = R.drawable.img_cam_antenna,
        baseTrackOffset = 0.16f
    ),
    CH_04(
        code = "CH-04",
        title = "SEÑAL MADRE",
        locationDesc = "Frecuencia de emergencia 47.0 MHz",
        feedRes = R.drawable.img_tape_entity,
        baseTrackOffset = -0.20f
    )
}

enum class AnomalyKind(
    val label: String,
    val shortCode: String,
    val manualHint: String,
    val isDirectBreach: Boolean
) {
    INTRUSO(
        label = "Intruso",
        shortCode = "INTR",
        manualHint = "Silueta oscura o rostro pálido en pasillos o cámaras.",
        isDirectBreach = false
    ),
    DISTORSION(
        label = "Distorsión",
        shortCode = "DIST",
        manualHint = "Desgarro geométrico, anillos rojos o mensajes en la señal.",
        isDirectBreach = false
    ),
    OBJETO_ALTERADO(
        label = "Objeto Alterado",
        shortCode = "OBJ",
        manualHint = "Símbolos o marcas inexplicables aparecidas en la escena.",
        isDirectBreach = false
    ),
    ENTIDAD_PANTALLA(
        label = "Mirada Directa",
        shortCode = "BRECHA",
        manualHint = "Rostro frente al cristal. ¡CORTA EMISIÓN o DESMAGNETIZA!",
        isDirectBreach = true
    )
}

data class ActiveAnomaly(
    val id: String,
    val channel: ChannelId,
    val kind: AnomalyKind,
    val spawnedTick: Int,
    val severity: Float,
    val broadcastWhisper: String
)

data class ShiftConfig(
    val id: Int,
    val title: String,
    val subtitle: String,
    val dateLabel: String,
    val totalTicks: Int,
    val spawnIntervalTicks: Int,
    val maxConcurrent: Int,
    val trackingDriftRate: Float
)

val AVAILABLE_SHIFTS = listOf(
    ShiftConfig(
        id = 1,
        title = "TURNO I: PRUEBA DE SEÑAL",
        subtitle = "Estabiliza las 4 cámaras y purga cualquier presencia anómala.",
        dateLabel = "03 NOV 1994",
        totalTicks = 360, // 90s at 250ms/tick
        spawnIntervalTicks = 44,
        maxConcurrent = 2,
        trackingDriftRate = 0.008f
    ),
    ShiftConfig(
        id = 2,
        title = "TURNO II: INTRUSIÓN CIVIL",
        subtitle = "La frecuencia pirata aumenta. Vigila la infección en pantalla.",
        dateLabel = "04 NOV 1994",
        totalTicks = 440, // 110s
        spawnIntervalTicks = 34,
        maxConcurrent = 3,
        trackingDriftRate = 0.013f
    ),
    ShiftConfig(
        id = 3,
        title = "TURNO III: ECLIPSE DE ESTÁTICA",
        subtitle = "Múltiples brechas simultáneas. No mires demasiado tiempo.",
        dateLabel = "05 NOV 1994",
        totalTicks = 520, // 130s
        spawnIntervalTicks = 26,
        maxConcurrent = 4,
        trackingDriftRate = 0.018f
    )
)

enum class ShiftPhase {
    BRIEFING,
    ACTIVE,
    VICTORY,
    GAME_OVER
}

data class LogEntry(
    val clock: String,
    val message: String,
    val isAlert: Boolean = false
)

data class MonitorUiState(
    val selectedShift: ShiftConfig = AVAILABLE_SHIFTS.first(),
    val phase: ShiftPhase = ShiftPhase.BRIEFING,
    val currentTick: Int = 0,
    val clockDisplay: String = "00:00",
    val selectedChannel: ChannelId = ChannelId.CH_01,
    val trackingSlider: Float = 0.08f,
    val targetTracking: Float = 0.08f,
    val stability: Float = 100f,
    val breachRisk: Float = 0f,
    val isBlackout: Boolean = false,
    val degaussCooldownTicks: Int = 0,
    val staticBurstTicks: Int = 0,
    val anomalies: List<ActiveAnomaly> = emptyList(),
    val selectedKindToPurge: AnomalyKind = AnomalyKind.INTRUSO,
    val purgedCount: Int = 0,
    val falsePurgeCount: Int = 0,
    val logs: List<LogEntry> = emptyList(),
    val gameOverReason: String = "",
    val whisperBanner: String? = null
)

data class VhsTape(
    val id: String,
    val code: String,
    val title: String,
    val year: String,
    val durationSec: Int,
    @DrawableRes val baseFrameRes: Int,
    @DrawableRes val anomalyFrameRes: Int,
    val anomalyTimeStart: Int,
    val anomalyTimeEnd: Int,
    val targetTracking: Float,
    val synopsis: String,
    val hiddenTranscript: String,
    val timelineNotes: List<Pair<Int, String>>
)

val ARCHIVE_TAPES = listOf(
    VhsTape(
        id = "tape_01",
        code = "VHS-1989-A",
        title = "Defensa Civil: Protocolo Nocturno",
        year = "1989",
        durationSec = 45,
        baseFrameRes = R.drawable.img_cam_hallway,
        anomalyFrameRes = R.drawable.img_tape_entity,
        anomalyTimeStart = 18,
        anomalyTimeEnd = 25,
        targetTracking = -0.35f,
        synopsis = "Cinta instructiva oficial emitida antes del apagón de 1990. Se detectaron fotogramas injertados.",
        hiddenTranscript = "TRANSCRIPCIÓN OCULTA [00:21]: «Si escuchas tu propio nombre desde el televisor apagado, no respondas. Ya sabe dónde duermes.»",
        timelineNotes = listOf(
            0 to "INICIO: Logotipo de la Red de Emergencia Civil. Audio limpio.",
            12 to "LOCUTOR: «Permanezca en interiores y mantenga las persianas cerradas.»",
            20 to "INTERFERENCIA: Corte brusco en la pista magnética. Ajustar TRACKING.",
            32 to "FINAL CORRUPTO: Zumbido de 60 Hz continuo hasta el fin de la cinta."
        )
    ),
    VhsTape(
        id = "tape_02",
        code = "VHS-1992-911",
        title = "Llamada 911 — Sector Norte",
        year = "1992",
        durationSec = 50,
        baseFrameRes = R.drawable.img_cam_antenna,
        anomalyFrameRes = R.drawable.img_tape_entity,
        anomalyTimeStart = 26,
        anomalyTimeEnd = 33,
        targetTracking = 0.42f,
        synopsis = "Registro audiovisual sincronizado desde la torre norte durante la tormenta eléctrica.",
        hiddenTranscript = "TRANSCRIPCIÓN OCULTA [00:29]: «Operadora: ¿Sigue frente a la ventana? — Voz: No... ahora está dentro del monitor.»",
        timelineNotes = listOf(
            0 to "00:00 — Grabación policial automática activada.",
            15 to "00:15 — El testigo reporta luces inmóviles sobre la antena.",
            28 to "00:28 — Distorsión severa de fase. Posible silueta oculta.",
            40 to "00:40 — Pérdida total de portadora. Fin del registro."
        )
    ),
    VhsTape(
        id = "tape_03",
        code = "VHS-1993-CRT",
        title = "Calibración Facial — Canal 47",
        year = "1993",
        durationSec = 40,
        baseFrameRes = R.drawable.img_cam_archive,
        anomalyFrameRes = R.drawable.img_tape_entity,
        anomalyTimeStart = 14,
        anomalyTimeEnd = 20,
        targetTracking = -0.50f,
        synopsis = "Prueba técnica de laboratorio archivada en la bóveda B2 tras la clausura del estudio.",
        hiddenTranscript = "TRANSCRIPCIÓN OCULTA [00:17]: «Prueba 47-B: Los sujetos que miraron la estática más de 12 segundos dejaron de parpadear.»",
        timelineNotes = listOf(
            0 to "00:00 — Patrón de barras SMPTE y tono de referencia.",
            16 to "00:16 — Empalme anómalo en pista de luminancia.",
            30 to "00:30 — La bóveda aparece vacía pese a figurar 2 técnicos en acta."
        )
    ),
    VhsTape(
        id = "tape_04",
        code = "VHS-1994-LAST",
        title = "Última Transmisión del Técnico",
        year = "1994",
        durationSec = 55,
        baseFrameRes = R.drawable.img_tape_entity,
        anomalyFrameRes = R.drawable.img_tape_entity,
        anomalyTimeStart = 35,
        anomalyTimeEnd = 43,
        targetTracking = 0.20f,
        synopsis = "Cinta hallada dentro del reproductor principal la mañana en que desapareció tu predecesor.",
        hiddenTranscript = "TRANSCRIPCIÓN OCULTA [00:39]: «Si lees esto en tu turno, NO PURGUES EL CANAL 04. Solo apaga el tubo y no mires atrás.»",
        timelineNotes = listOf(
            0 to "00:00 — Grabación manual con cámara de servicio.",
            18 to "00:18 — Respiración agitada. Se escucha el botón de desmagnetizar.",
            38 to "00:38 — Mensaje directo grabado sobre la pista de audio.",
            50 to "00:50 — Golpe seco contra el cristal del monitor."
        )
    )
)

data class StationPreferences(
    val soundEnabled: Boolean = true,
    val scanlinesEnabled: Boolean = true,
    val highThreatFlash: Boolean = true
)
