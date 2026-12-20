package com.dailyplazaa.pos.core.platform.scanner

import android.media.AudioManager
import android.media.ToneGenerator
import com.dailyplazaa.pos.core.domain.ports.BarcodeScannerPort
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Ported directly from DailyPlazaa MVP `CounterBarcodeScannerSheet.playScanBeepTone()`.
 * Uses ToneGenerator(AudioManager.STREAM_MUSIC, 100) + TONE_PROP_BEEP (150ms) with clean reuse/release.
 */
@Singleton
class BeepSoundPlayer @Inject constructor() : BarcodeScannerPort {
    private var toneGenerator: ToneGenerator? = null

    override fun playScanBeep() {
        runCatching {
            if (toneGenerator == null) {
                toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 100)
            }
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, BEEP_DURATION_MS)
        }
    }

    fun release() {
        runCatching { toneGenerator?.release() }
        toneGenerator = null
    }

    companion object {
        const val BEEP_DURATION_MS = 150
        const val DEBOUNCE_MS = 1200L
    }
}
