package com.dailyplazaa.pos.core.designsystem.components

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dailyplazaa.pos.core.designsystem.R
import com.dailyplazaa.pos.core.designsystem.theme.extendedColors
import java.io.File
import java.util.Locale

private const val TAG = "PosTTS"
private const val INTER_CHUNK_GAP_MS = 140L
private const val MAX_CHUNK_CHARS = 115

/**
 * Joins tutorial title, description, and optional tip with language-appropriate
 * sentence boundaries so Hindi danda ("।") and ASCII period (".") never collide into "।.".
 */
internal fun buildTutorialSpokenText(title: String, description: String, tip: String?): String {
    val parts = listOfNotNull(title, description, tip)
        .map { it.trim() }
        .filter { it.isNotEmpty() }
    if (parts.isEmpty()) return ""
    val hasDevanagari = parts.any { p -> p.any { it in '\u0900'..'\u097F' } }
    val terminator = if (hasDevanagari) "।" else "."
    return parts.joinToString("$terminator ") { part ->
        part.trimEnd('.', '।', '!', '?')
    } + terminator
}

/**
 * Shared, noise-free Text-to-Speech engine for all tutorials and help cards.
 *
 * Key audio-quality guarantees:
 * 1. Short-sentence chunking (~40-95 chars) so offline hi-IN/en-IN neural voices
 *    never hit long-utterance vocoder glitches ("pip-pip-pip" static) on 200+ char guides.
 * 2. Pipelined `synthesizeToFile(chunk, Bundle(), wavFile, uid)` -> `MediaPlayer` WAV playback:
 *    Chunk N+1 is pre-synthesized while Chunk N plays, eliminating AudioTrack buffer underruns
 *    while keeping inter-sentence transitions seamless.
 * 3. Clean Hindi punctuation normalization (never emits "।.", transliterates embedded Latin
 *    words, and converts "+/minus" symbols to spoken words).
 * 4. Monotonic generation IDs + single-owner LaunchedEffect trigger eliminate double-synthesis races.
 */
@Stable
object PosTutorialTtsEngine {
    private val mainHandler = Handler(Looper.getMainLooper())
    private var appContext: Context? = null
    private var tts: TextToSpeech? = null
    private var mediaPlayer: MediaPlayer? = null
    private var audioFocusRequest: AudioFocusRequest? = null

    private var isReady: Boolean = false
    private var isInitializing: Boolean = false
    private var pendingText: String? = null
    private var pendingHasDevanagari: Boolean = false

    // Generation-guarded chunked WAV playback pipeline (mutated ONLY on mainHandler)
    private var generation: Long = 0L
    private var currentChunks: List<String> = emptyList()
    private var currentHasDevanagari: Boolean = false
    private var nextSynthIndex: Int = 0
    private var playingIndex: Int = 0
    private var isSynthesizing: Boolean = false
    private var isPlayingChunk: Boolean = false
    private var activeSynthUid: String? = null
    private var activeSynthFile: File? = null
    private val readyFiles: MutableMap<Int, File> = mutableMapOf()
    private var gapRunnable: Runnable? = null

    var isSpeaking: Boolean by mutableStateOf(false)
        private set

    var autoReadEnabled: Boolean by mutableStateOf(false)
        private set

    private var prefsLoaded: Boolean = false

    private val hindiLatinTransliterations: List<Pair<Regex, String>> = listOf(
        "Customer Picker" to "ग्राहक चुनें",
        "Credit Blocked" to "उधार ब्लॉक",
        "Daily Ledger" to "डेली हिसाब",
        "savings badge" to "बचत बैज",
        "Shop Dashboard" to "शॉप डैशबोर्ड",
        "Settle Due" to "बकाया जमा",
        "Bill Book" to "बिल बुक",
        "Reset All" to "रीसेट ऑल",
        "Quick Smart" to "क्विक स्मार्ट",
        "Quick-Add" to "क्विक ऐड",
        "Quick Add" to "क्विक ऐड",
        "Newest-on-Top" to "सबसे ऊपर",
        "Newest on Top" to "सबसे ऊपर",
        "Round-Off" to "राउंड ऑफ़",
        "LED Bulb" to "एलईडी बल्ब",
        "Smart AI" to "स्मार्ट वॉइस",
        "Voice AI" to "वॉइस",
        "WhatsApp" to "व्हाट्सऐप",
        "Customers" to "ग्राहक",
        "Customer" to "ग्राहक",
        "Discount" to "डिस्काउंट",
        "Settings" to "सेटिंग्स",
        "Register" to "रजिस्टर",
        "Location" to "लोकेशन",
        "Verified" to "वेरिफ़ाइड",
        "English" to "इंग्लिश",
        "Overdue" to "ओवरड्यू",
        "Catalog" to "कैटलॉग",
        "Android" to "एंड्रॉइड",
        "Gallery" to "गैलरी",
        "Camera" to "कैमरा",
        "Verify" to "वेरिफ़ाई",
        "Return" to "रिटर्न",
        "Udhaar" to "उधार",
        "Credit" to "उधार",
        "Apply" to "अप्लाई",
        "Clear" to "क्लियर",
        "Split" to "स्प्लिट",
        "Shop" to "शॉप",
        "Cash" to "कैश",
        "Edit" to "एडिट",
        "Save" to "सेव",
        "Scan" to "स्कैन",
        "Call" to "कॉल",
        "Void" to "रद्द",
        "Add" to "ऐड",
        "New" to "नया",
        "All" to "सभी",
        "UPI" to "यूपीआई",
        "MRP" to "एमआरपी",
        "OTP" to "ओटीपी",
        "SMS" to "एसएमएस",
        "PIN" to "पिन",
        "POS" to "पीओएस",
        "Tip" to "टिप",
        "AI" to "एआई",
    ).map { (latin, devanagari) ->
        Regex("\\b${Regex.escape(latin)}\\b", RegexOption.IGNORE_CASE) to devanagari
    }

    fun ensureInit(context: Context) {
        val app = context.applicationContext
        appContext = app
        if (!prefsLoaded) {
            prefsLoaded = true
            autoReadEnabled = PosTutorialPrefs.isVoiceGuideEnabled(app)
        }
    }

    /**
     * Toggles continuous Voice Guide mode.
     * Turning ON sets [autoReadEnabled] = true and lets the caller's LaunchedEffect trigger
     * [speak] exactly once (eliminating the double-trigger synthesis race).
     */
    fun toggleVoiceGuide(context: Context, @Suppress("UNUSED_PARAMETER") currentText: String = "") {
        ensureInit(context)
        if (autoReadEnabled) {
            setAutoRead(context, false)
            stop()
        } else {
            setAutoRead(context, true)
        }
    }

    fun setAutoRead(context: Context, enabled: Boolean) {
        ensureInit(context)
        autoReadEnabled = enabled
        PosTutorialPrefs.setVoiceGuideEnabled(context.applicationContext, enabled)
    }

    fun speak(context: Context, rawText: String) {
        ensureInit(context)
        val hasDevanagari = rawText.any { it in '\u0900'..'\u097F' }
        val cleaned = sanitizeForSpeech(rawText, hasDevanagari)
        if (cleaned.isEmpty()) return

        stopPlaybackOnly()
        if (isReady && tts != null) {
            startChunkedPipeline(cleaned, hasDevanagari)
        } else {
            pendingText = cleaned
            pendingHasDevanagari = hasDevanagari
            if (!isInitializing) {
                isInitializing = true
                val app = context.applicationContext
                tts = TextToSpeech(app) { status ->
                    mainHandler.post {
                        isInitializing = false
                        if (status == TextToSpeech.SUCCESS) {
                            isReady = true
                            configureTtsEngine(tts)
                            pendingText?.let { queued ->
                                val queuedHi = pendingHasDevanagari
                                pendingText = null
                                startChunkedPipeline(queued, queuedHi)
                            }
                        } else {
                            Log.w(TAG, "TTS init failed: status=$status")
                            pendingText = null
                            isSpeaking = false
                        }
                    }
                }
            }
        }
    }

    private fun configureTtsEngine(engine: TextToSpeech?) {
        engine ?: return
        runCatching {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
            engine.setAudioAttributes(attrs)
        }
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                if (utteranceId?.startsWith("pos_direct_") == true) {
                    mainHandler.post { isSpeaking = true }
                }
            }

            override fun onDone(utteranceId: String?) {
                mainHandler.post {
                    onUtteranceDoneMain(utteranceId)
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                mainHandler.post {
                    onUtteranceErrorMain(utteranceId, -1)
                }
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                mainHandler.post {
                    onUtteranceErrorMain(utteranceId, errorCode)
                }
            }
        })
    }

    private fun startChunkedPipeline(cleanedText: String, hasDevanagari: Boolean) {
        val engine = tts ?: return
        val targetLocale = Locale.forLanguageTag(if (hasDevanagari) "hi-IN" else "en-IN")
        val langResult = engine.setLanguage(targetLocale)
        if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            engine.setLanguage(if (hasDevanagari) Locale.forLanguageTag("hi") else Locale.US)
        }
        engine.setPitch(1.0f)
        engine.setSpeechRate(1.0f)

        val chunks = splitIntoSpeechChunks(cleanedText, hasDevanagari)
        if (chunks.isEmpty()) return

        generation += 1L
        currentChunks = chunks
        currentHasDevanagari = hasDevanagari
        nextSynthIndex = 0
        playingIndex = 0
        isSynthesizing = false
        isPlayingChunk = false
        isSpeaking = true

        Log.d(
            TAG,
            "startPipeline gen=$generation chunks=${chunks.size} locale=${engine.voice?.locale} voice=${engine.voice?.name} engine=${engine.defaultEngine}",
        )

        val cacheDir = appContext?.cacheDir
        if (cacheDir != null) {
            synthesizeNextChunkIfNeeded(generation)
        } else {
            speakDirectlyFallback(engine, chunks, generation)
        }
    }

    private fun synthesizeNextChunkIfNeeded(gen: Long) {
        if (gen != generation) return
        if (isSynthesizing) return
        if (nextSynthIndex >= currentChunks.size) return
        // Keep at most 2 chunks buffered ahead of playback
        if (nextSynthIndex - playingIndex >= 2) return

        val engine = tts ?: return
        val cacheDir = appContext?.cacheDir ?: return
        val idx = nextSynthIndex
        val chunkText = currentChunks[idx]
        val uid = "pos_wav_${gen}_$idx"
        val wavFile = File(cacheDir, "$uid.wav")

        activeSynthUid = uid
        activeSynthFile = wavFile
        isSynthesizing = true

        val res = runCatching {
            engine.synthesizeToFile(chunkText, Bundle(), wavFile, uid)
        }.getOrDefault(TextToSpeech.ERROR)

        if (res != TextToSpeech.SUCCESS) {
            Log.w(TAG, "synthesizeToFile failed res=$res gen=$gen idx=$idx; falling back to direct speak")
            runCatching { wavFile.delete() }
            isSynthesizing = false
            activeSynthUid = null
            activeSynthFile = null
            if (!isPlayingChunk && playingIndex == idx) {
                speakDirectlyFallback(engine, currentChunks.drop(idx), gen)
            }
        }
    }

    private fun onUtteranceDoneMain(utteranceId: String?) {
        if (utteranceId == null) return
        if (utteranceId.startsWith("pos_direct_")) {
            if (utteranceId == "pos_direct_${generation}_last") {
                isSpeaking = false
                abandonAudioFocus()
            }
            return
        }
        if (utteranceId != activeSynthUid) return

        val gen = generation
        val idx = nextSynthIndex
        val file = activeSynthFile
        isSynthesizing = false
        activeSynthUid = null
        activeSynthFile = null

        if (file != null && file.exists() && file.length() > 44L) {
            Log.d(TAG, "WAV ready gen=$gen idx=$idx bytes=${file.length()} text=\"${currentChunks.getOrNull(idx)}\"")
            readyFiles[idx] = file
            nextSynthIndex += 1
            if (!isPlayingChunk) {
                playNextReadyChunk(gen)
            }
            synthesizeNextChunkIfNeeded(gen)
        } else {
            Log.w(TAG, "WAV empty/missing gen=$gen idx=$idx len=${file?.length() ?: -1}")
            file?.let { runCatching { it.delete() } }
            nextSynthIndex += 1
            if (playingIndex == idx) {
                playingIndex += 1
            }
            if (!isPlayingChunk) {
                playNextReadyChunk(gen)
            }
            synthesizeNextChunkIfNeeded(gen)
        }
    }

    private fun onUtteranceErrorMain(utteranceId: String?, errorCode: Int) {
        if (utteranceId == null) return
        Log.w(TAG, "onError uid=$utteranceId code=$errorCode gen=$generation")
        if (utteranceId.startsWith("pos_direct_")) {
            isSpeaking = false
            abandonAudioFocus()
            return
        }
        if (utteranceId != activeSynthUid) return

        activeSynthFile?.let { runCatching { it.delete() } }
        isSynthesizing = false
        activeSynthUid = null
        activeSynthFile = null

        val engine = tts
        if (!isPlayingChunk && engine != null && playingIndex < currentChunks.size) {
            speakDirectlyFallback(engine, currentChunks.drop(playingIndex), generation)
        } else if (!isPlayingChunk) {
            isSpeaking = false
            abandonAudioFocus()
        }
    }

    private fun playNextReadyChunk(gen: Long) {
        if (gen != generation) return
        if (isPlayingChunk) return
        if (playingIndex >= currentChunks.size) {
            isSpeaking = false
            abandonAudioFocus()
            return
        }
        val wavFile = readyFiles.remove(playingIndex) ?: return

        isPlayingChunk = true
        releaseMediaPlayer()
        requestAudioFocus()

        runCatching {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build(),
                )
                setDataSource(wavFile.absolutePath)
                setOnPreparedListener { player ->
                    if (gen == generation && mediaPlayer === player) {
                        isSpeaking = true
                        player.start()
                    } else {
                        runCatching { player.release() }
                        runCatching { wavFile.delete() }
                    }
                }
                setOnCompletionListener { player ->
                    mainHandler.post {
                        runCatching { wavFile.delete() }
                        if (gen != generation || mediaPlayer !== player) return@post
                        releaseMediaPlayer()
                        isPlayingChunk = false
                        playingIndex += 1
                        if (playingIndex >= currentChunks.size) {
                            isSpeaking = false
                            abandonAudioFocus()
                        } else {
                            synthesizeNextChunkIfNeeded(gen)
                            val nextStep = Runnable {
                                if (gen == generation) {
                                    playNextReadyChunk(gen)
                                }
                            }
                            gapRunnable = nextStep
                            mainHandler.postDelayed(nextStep, INTER_CHUNK_GAP_MS)
                        }
                    }
                }
                setOnErrorListener { player, what, extra ->
                    Log.w(TAG, "MediaPlayer error what=$what extra=$extra gen=$gen")
                    mainHandler.post {
                        runCatching { wavFile.delete() }
                        if (gen != generation || mediaPlayer !== player) return@post
                        releaseMediaPlayer()
                        isPlayingChunk = false
                        playingIndex += 1
                        if (playingIndex >= currentChunks.size) {
                            isSpeaking = false
                            abandonAudioFocus()
                        } else {
                            synthesizeNextChunkIfNeeded(gen)
                            playNextReadyChunk(gen)
                        }
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        }.onFailure { err ->
            Log.w(TAG, "MediaPlayer setup failed: ${err.message}")
            releaseMediaPlayer()
            runCatching { wavFile.delete() }
            isPlayingChunk = false
            isSpeaking = false
            abandonAudioFocus()
        }
    }

    private fun speakDirectlyFallback(engine: TextToSpeech, chunks: List<String>, gen: Long) {
        if (chunks.isEmpty() || gen != generation) return
        requestAudioFocus()
        isSpeaking = true
        chunks.forEachIndexed { i, chunk ->
            val mode = if (i == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            val uid = if (i == chunks.lastIndex) "pos_direct_${gen}_last" else "pos_direct_${gen}_$i"
            engine.speak(chunk, mode, Bundle(), uid)
            if (i < chunks.lastIndex) {
                engine.playSilentUtterance(INTER_CHUNK_GAP_MS, TextToSpeech.QUEUE_ADD, "pos_direct_${gen}_gap_$i")
            }
        }
    }

    private fun releaseMediaPlayer() {
        val mp = mediaPlayer
        mediaPlayer = null
        if (mp != null) {
            runCatching {
                if (mp.isPlaying) mp.stop()
                mp.reset()
                mp.release()
            }
        }
    }

    private fun stopPlaybackOnly() {
        generation += 1L
        gapRunnable?.let { mainHandler.removeCallbacks(it) }
        gapRunnable = null
        currentChunks = emptyList()
        nextSynthIndex = 0
        playingIndex = 0
        isSynthesizing = false
        isPlayingChunk = false
        activeSynthUid = null
        activeSynthFile?.let { runCatching { it.delete() } }
        activeSynthFile = null
        readyFiles.values.forEach { runCatching { it.delete() } }
        readyFiles.clear()
        releaseMediaPlayer()
        runCatching { tts?.stop() }
        isSpeaking = false
        abandonAudioFocus()
    }

    fun stop() {
        pendingText = null
        stopPlaybackOnly()
    }

    private fun requestAudioFocus() {
        val am = appContext?.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val req = audioFocusRequest ?: AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build(),
                    )
                    .build()
                    .also { audioFocusRequest = it }
                am.requestAudioFocus(req)
            } else {
                @Suppress("DEPRECATION")
                am.requestAudioFocus(null, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
            }
        }
    }

    private fun abandonAudioFocus() {
        val am = appContext?.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                audioFocusRequest?.let { am.abandonAudioFocusRequest(it) }
            }
        }
    }

    internal fun sanitizeForSpeech(input: String, hasDevanagari: Boolean = input.any { it in '\u0900'..'\u097F' }): String {
        val sentenceEnd = if (hasDevanagari) "। " else ". "
        var text = input
        text = text.replace(
            Regex("₹\\s*([0-9][0-9,.]*)"),
            if (hasDevanagari) "$1 रुपये" else "$1 rupees",
        )
        // Spoken math controls ("+/-", "+ या −", "− और +") before stripping punctuation
        text = text
            .replace("+/-", if (hasDevanagari) " प्लस या माइनस " else " plus or minus ")
            .replace("+", if (hasDevanagari) " प्लस " else " plus ")
            .replace("−", if (hasDevanagari) " माइनस " else " minus ")
            .replace("₹", if (hasDevanagari) " रुपये " else " rupees ")
            .replace("%", if (hasDevanagari) " प्रतिशत " else " percent ")
            .replace("&", if (hasDevanagari) " और " else " and ")
            .replace("/", if (hasDevanagari) " या " else " or ")
            .replace("→", " ")
            .replace("←", " ")
            .replace("✓", " ")
            .replace("•", sentenceEnd)
            .replace("·", sentenceEnd)
            .replace("—", ", ")
            .replace("–", ", ")
            .replace("-", " ")
            .replace("…", sentenceEnd)
            .replace(":", ", ")
            .replace(Regex("[*\"'()\\[\\]{}|~`#^_?!;]"), " ")
            .replace(Regex("[\\u2600-\\u27BF\\uD83C-\\uDBFF\\uDC00-\\uDFFF]"), " ")

        if (hasDevanagari) {
            hindiLatinTransliterations.forEach { (regex, replacement) ->
                text = text.replace(regex, replacement)
            }
            // Collapse any mixed Hindi danda + ASCII period ("।.", ".।", "।।") into single danda
            text = text
                .replace(Regex("[।.]+"), "।")
        } else {
            text = text.replace(Regex("\\.{2,}"), ".")
        }

        return text
            .replace(Regex(",\\s*,"), ",")
            .replace(Regex("\\s+([।.,])"), "$1")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    internal fun splitIntoSpeechChunks(cleanedText: String, hasDevanagari: Boolean): List<String> {
        val terminator = if (hasDevanagari) "।" else "."
        val rawSentences = cleanedText
            .split(Regex("[।.]+"))
            .map { it.trim().trimStart(',').trim() }
            .filter { it.isNotEmpty() }

        val result = mutableListOf<String>()
        for (sentence in rawSentences) {
            if (sentence.length <= MAX_CHUNK_CHARS) {
                result.add(sentence + terminator)
            } else {
                // Split long Hindi/English sentences at comma boundaries into ~40-95 char chunks
                val clauses = sentence.split(Regex(",\\s*")).map { it.trim() }.filter { it.isNotEmpty() }
                var acc = StringBuilder()
                for (clause in clauses) {
                    if (acc.isEmpty()) {
                        acc.append(clause)
                    } else if (acc.length < 25 || acc.length + 2 + clause.length <= MAX_CHUNK_CHARS) {
                        acc.append(", ").append(clause)
                    } else {
                        result.add(acc.toString() + terminator)
                        acc = StringBuilder(clause)
                    }
                }
                if (acc.isNotEmpty()) {
                    result.add(acc.toString() + terminator)
                }
            }
        }
        return result
    }
}

@Composable
fun rememberPosTutorialSpeaker(): PosTutorialTtsEngine {
    val context = LocalContext.current
    val engine = remember {
        PosTutorialTtsEngine.apply { ensureInit(context) }
    }
    DisposableEffect(Unit) {
        onDispose { engine.stop() }
    }
    return engine
}

@Composable
fun PosListenPillButton(
    isVoiceGuideOn: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = MaterialTheme.extendedColors
    val bgColor = if (isVoiceGuideOn) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surface
    val contentColor = if (isVoiceGuideOn) ext.errorDark else MaterialTheme.colorScheme.onSurface
    val borderColor = if (isVoiceGuideOn) ext.errorBorder else MaterialTheme.colorScheme.outline
    val labelRes = if (isVoiceGuideOn) R.string.tutorial_mute_cta else R.string.tutorial_listen_cta
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier.height(32.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (isVoiceGuideOn) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = stringResource(labelRes),
                tint = contentColor,
                modifier = Modifier.size(15.dp),
            )
            Text(
                text = stringResource(labelRes),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = contentColor,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}
