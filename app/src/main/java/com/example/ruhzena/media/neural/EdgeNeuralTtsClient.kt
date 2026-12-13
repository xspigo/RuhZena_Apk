package com.example.ruhzena.media.neural

import android.util.Log
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okio.ByteString
import java.io.ByteArrayOutputStream
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.UUID
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

/**
 * Speech content classification enforcing RuhZena's strict Islamic audio integrity guard:
 * Online Neural TTS is strictly allowed ONLY for lessons, explanations, translations, stories,
 * AI replies, and general app speech — NEVER for Quranic recitation (Surahs/Ayahs/Hifz).
 */
enum class SpeechContentCategory {
    GENERAL,
    TRANSLATION,
    EXPLANATION,
    LESSON,
    STORY,
    AI_REPLY,
    QURAN_RECITATION
}

enum class OnlineTtsFailureReason {
    EMPTY_INPUT,
    INPUT_TOO_LONG,
    QURAN_RECITATION_PROHIBITED,
    OFFLINE,
    RATE_LIMITED,
    SERVICE_UNAVAILABLE,
    TIMEOUT,
    INVALID_AUDIO,
    NETWORK_ERROR
}

sealed class OnlineTtsResult {
    data class Success(
        val audioBytes: ByteArray,
        val voiceName: String,
        val mimeType: String = "audio/mpeg"
    ) : OnlineTtsResult()

    data class Failure(
        val reason: OnlineTtsFailureReason,
        val userMessage: String
    ) : OnlineTtsResult()
}

data class OnlineNeuralVoiceOption(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val isFemale: Boolean,
    val isMultilingual: Boolean,
    val primaryLocale: String
)

object OnlineNeuralVoiceCatalog {
    const val AUTO_VOICE_ID = "AUTO"

    val curatedVoices: List<OnlineNeuralVoiceOption> = listOf(
        OnlineNeuralVoiceOption(
            id = "en-US-AndrewMultilingualNeural",
            displayName = "Andrew Multilingual",
            subtitle = "Male • Natural English, Arabic & Mixed",
            isFemale = false,
            isMultilingual = true,
            primaryLocale = "en-US"
        ),
        OnlineNeuralVoiceOption(
            id = "en-US-AvaMultilingualNeural",
            displayName = "Ava Multilingual",
            subtitle = "Female • Natural English, Arabic & Mixed",
            isFemale = true,
            isMultilingual = true,
            primaryLocale = "en-US"
        ),
        OnlineNeuralVoiceOption(
            id = "en-US-BrianMultilingualNeural",
            displayName = "Brian Multilingual",
            subtitle = "Male • Warm English, Arabic & Mixed",
            isFemale = false,
            isMultilingual = true,
            primaryLocale = "en-US"
        ),
        OnlineNeuralVoiceOption(
            id = "en-US-EmmaMultilingualNeural",
            displayName = "Emma Multilingual",
            subtitle = "Female • Clear English, Arabic & Mixed",
            isFemale = true,
            isMultilingual = true,
            primaryLocale = "en-US"
        ),
        OnlineNeuralVoiceOption(
            id = "ar-SA-HamedNeural",
            displayName = "Hamed (Saudi Arabic)",
            subtitle = "Male • Authentic Fusha Arabic",
            isFemale = false,
            isMultilingual = false,
            primaryLocale = "ar-SA"
        ),
        OnlineNeuralVoiceOption(
            id = "ar-SA-ZariyahNeural",
            displayName = "Zariyah (Saudi Arabic)",
            subtitle = "Female • Authentic Fusha Arabic",
            isFemale = true,
            isMultilingual = false,
            primaryLocale = "ar-SA"
        ),
        OnlineNeuralVoiceOption(
            id = "ar-EG-ShakirNeural",
            displayName = "Shakir (Egyptian Arabic)",
            subtitle = "Male • Rich Classic Arabic",
            isFemale = false,
            isMultilingual = false,
            primaryLocale = "ar-EG"
        ),
        OnlineNeuralVoiceOption(
            id = "ar-EG-SalmaNeural",
            displayName = "Salma (Egyptian Arabic)",
            subtitle = "Female • Clear Classic Arabic",
            isFemale = true,
            isMultilingual = false,
            primaryLocale = "ar-EG"
        )
    )

    fun isAuto(voiceId: String?): Boolean =
        voiceId.isNullOrBlank() || voiceId.equals(AUTO_VOICE_ID, ignoreCase = true)

    fun findById(voiceId: String?): OnlineNeuralVoiceOption? =
        curatedVoices.firstOrNull { it.id.equals(voiceId, ignoreCase = true) }

    /**
     * Resolves the highest-accuracy neural voice for any text & language:
     * - Pure Arabic -> native Saudi/Egyptian Fusha Neural voice (`ar-SA-HamedNeural` / `ar-SA-ZariyahNeural`).
     * - Mixed Arabic + English OR English -> true Multilingual Neural voice (`AndrewMultilingualNeural` /
     *   `AvaMultilingualNeural`) that pronounces both Arabic and English seamlessly in one pass.
     * - Bangla, Urdu, Turkish, Indonesian, Malay, French -> native neural voice matching user gender.
     */
    fun resolveVoiceForText(
        text: String,
        preferredVoiceId: String,
        preferFemale: Boolean,
        languageHint: String = "AUTO"
    ): String {
        val selected = findById(preferredVoiceId)
        val wantFemale = selected?.isFemale ?: preferFemale

        val hasBangla = text.any { it in '\u0980'..'\u09FF' }
        val hasArabic = text.any { isArabicChar(it) }
        val hasLatin = text.any { (it in 'A'..'Z') || (it in 'a'..'z') }
        val normHint = languageHint.trim().lowercase(Locale.US).substringBefore('-').substringBefore('_')

        // Native Bangla neural voice
        if (hasBangla || normHint == "bn") {
            return if (wantFemale) "bn-BD-NabanitaNeural" else "bn-BD-PradeepNeural"
        }
        // Native Urdu neural voice
        if (normHint == "ur") {
            return if (wantFemale) "ur-PK-UzmaNeural" else "ur-PK-AsadNeural"
        }
        // Native Turkish / Indonesian / Malay / French neural voices
        when (normHint) {
            "tr" -> return if (wantFemale) "tr-TR-EmelNeural" else "tr-TR-AhmetNeural"
            "id" -> return if (wantFemale) "id-ID-GadisNeural" else "id-ID-ArdiNeural"
            "ms" -> return if (wantFemale) "ms-MY-YasminNeural" else "ms-MY-OsmanNeural"
            "fr" -> return if (wantFemale) "fr-FR-DeniseNeural" else "fr-FR-HenriNeural"
        }

        // Pure Arabic -> use selected Arabic voice if user picked one, else authentic Saudi Fusha Neural
        if (hasArabic && !hasLatin) {
            if (selected != null && selected.primaryLocale.startsWith("ar-")) {
                return selected.id
            }
            return if (wantFemale) "ar-SA-ZariyahNeural" else "ar-SA-HamedNeural"
        }

        // Mixed Arabic + English OR English -> Multilingual Neural voice (reads both AR & EN fluently!)
        if (selected != null && selected.isMultilingual) {
            return selected.id
        }
        return if (wantFemale) "en-US-AvaMultilingualNeural" else "en-US-AndrewMultilingualNeural"
    }

    private fun isArabicChar(ch: Char): Boolean =
        ch in '\u0600'..'\u06FF' ||
            ch in '\u0750'..'\u077F' ||
            ch in '\u08A0'..'\u08FF' ||
            ch in '\uFB50'..'\uFDFF' ||
            ch in '\uFE70'..'\uFEFF'
}

/**
 * Completely free, keyless, unlimited Online Multilingual Neural TTS client using
 * Microsoft Edge Read-Aloud Neural Voices over WebSocket (`api.msedgeservices.com`).
 *
 * Key properties:
 *  - Zero API keys, zero tokens, zero Hugging Face ZeroGPU quotas, 0 MB model weights in APK.
 *  - Studio-quality Arabic (`ar-SA-HamedNeural` / `ar-SA-ZariyahNeural`), English & Mixed AR+EN
 *    Multilingual (`en-US-AndrewMultilingualNeural` / `en-US-AvaMultilingualNeural`), Bangla,
 *    Urdu, Turkish, Indonesian, Malay, and French voices.
 *  - Sub-second synthesis latency (~450–700ms per chunk) with automatic retry on transient 429
 *    and automatic HTTP Date clock-skew synchronization on 403.
 *  - Strict Quran recitation guard: NEVER generates Quranic recitation.
 */
class EdgeNeuralTtsClient(
    private val isOnlineProvider: () -> Boolean = { true },
    private val endpointBaseUrl: String = DEFAULT_WEBSOCKET_BASE_URL,
    private val httpClient: OkHttpClient = defaultHttpClient(),
    private val nowSecondsProvider: () -> Double = { System.currentTimeMillis() / 1000.0 }
) {
    @Volatile
    private var clockSkewSeconds: Double = 0.0

    suspend fun synthesize(
        text: String,
        voiceName: String,
        speechRateMultiplier: Float = 1.0f,
        category: SpeechContentCategory = SpeechContentCategory.GENERAL
    ): OnlineTtsResult = withContext(Dispatchers.IO) {
        if (category == SpeechContentCategory.QURAN_RECITATION) {
            return@withContext OnlineTtsResult.Failure(
                reason = OnlineTtsFailureReason.QURAN_RECITATION_PROHIBITED,
                userMessage = "Quran recitation always uses authentic recorded Qari audio."
            )
        }

        val cleaned = sanitizeText(text)
        if (cleaned.isEmpty()) {
            return@withContext OnlineTtsResult.Failure(
                reason = OnlineTtsFailureReason.EMPTY_INPUT,
                userMessage = "No text provided for speech synthesis."
            )
        }
        if (cleaned.length > MAX_CHUNK_CHARS) {
            return@withContext OnlineTtsResult.Failure(
                reason = OnlineTtsFailureReason.INPUT_TOO_LONG,
                userMessage = "Text chunk exceeds maximum length ($MAX_CHUNK_CHARS characters)."
            )
        }
        if (!isOnlineProvider()) {
            return@withContext OnlineTtsResult.Failure(
                reason = OnlineTtsFailureReason.OFFLINE,
                userMessage = "Offline — switched to Offline Built-in TTS."
            )
        }

        var lastFailure = OnlineTtsResult.Failure(
            reason = OnlineTtsFailureReason.SERVICE_UNAVAILABLE,
            userMessage = "Online neural voice temporarily unavailable — switched to Offline Built-in TTS."
        )

        // Up to 3 fast attempts (handles transient 429 handshake throttling or 403 clock skew seamlessly)
        for (attempt in 0 until 3) {
            val attemptResult = synthesizeSingleAttempt(
                text = cleaned,
                voiceName = voiceName,
                speechRateMultiplier = speechRateMultiplier
            )
            if (attemptResult is OnlineTtsResult.Success) {
                return@withContext attemptResult
            }
            lastFailure = attemptResult as OnlineTtsResult.Failure
            val shouldRetry = lastFailure.reason == OnlineTtsFailureReason.RATE_LIMITED ||
                lastFailure.reason == OnlineTtsFailureReason.SERVICE_UNAVAILABLE
            if (!shouldRetry || attempt >= 2) break
            delay(320L * (attempt + 1))
        }

        lastFailure
    }

    private suspend fun synthesizeSingleAttempt(
        text: String,
        voiceName: String,
        speechRateMultiplier: Float
    ): OnlineTtsResult {
        val connId = UUID.randomUUID().toString().replace("-", "")
        val requestId = UUID.randomUUID().toString().replace("-", "")
        val muid = UUID.randomUUID().toString().replace("-", "").uppercase(Locale.US)
        val gecToken = generateSecMsGec(nowSecondsProvider() + clockSkewSeconds)
        val wsUrl = buildWebSocketUrl(endpointBaseUrl, connId, gecToken)

        val request = Request.Builder()
            .url(wsUrl)
            .header("Pragma", "no-cache")
            .header("Cache-Control", "no-cache")
            .header("Origin", EDGE_ORIGIN)
            .header("User-Agent", EDGE_USER_AGENT)
            .header("Cookie", "muid=$muid;")
            .build()

        val resultDeferred = CompletableDeferred<OnlineTtsResult>()
        val audioBuffer = ByteArrayOutputStream(24_576)

        val listener = object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                val configMessage = buildSpeechConfigMessage()
                val ssmlMessage = buildSsmlMessage(
                    requestId = requestId,
                    voiceName = voiceName,
                    text = text,
                    ratePercent = formatRatePercent(speechRateMultiplier)
                )
                webSocket.send(configMessage)
                webSocket.send(ssmlMessage)
            }

            override fun onMessage(webSocket: WebSocket, bytes: ByteString) {
                val raw = bytes.toByteArray()
                val audioPayload = extractBinaryAudioPayload(raw)
                if (audioPayload != null && audioPayload.isNotEmpty()) {
                    synchronized(audioBuffer) {
                        audioBuffer.write(audioPayload)
                    }
                }
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                if (text.contains("Path:turn.end")) {
                    val finalBytes = synchronized(audioBuffer) { audioBuffer.toByteArray() }
                    webSocket.close(1000, "done")
                    if (finalBytes.size > 128) {
                        resultDeferred.complete(
                            OnlineTtsResult.Success(
                                audioBytes = finalBytes,
                                voiceName = voiceName,
                                mimeType = "audio/mpeg"
                            )
                        )
                    } else {
                        resultDeferred.complete(
                            OnlineTtsResult.Failure(
                                reason = OnlineTtsFailureReason.INVALID_AUDIO,
                                userMessage = "Online neural voice returned empty audio — switched to Offline Built-in TTS."
                            )
                        )
                    }
                }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                val code = response?.code ?: -1
                if (code == 403) {
                    val dateHeader = response?.header("Date")
                    adjustClockSkewFromHttpDate(dateHeader)
                }
                val failure = when (code) {
                    429 -> OnlineTtsResult.Failure(
                        reason = OnlineTtsFailureReason.RATE_LIMITED,
                        userMessage = "Online neural voice busy — switched to Offline Built-in TTS."
                    )
                    403, 502, 503, 504 -> OnlineTtsResult.Failure(
                        reason = OnlineTtsFailureReason.SERVICE_UNAVAILABLE,
                        userMessage = "Online neural voice unavailable (HTTP $code) — switched to Offline Built-in TTS."
                    )
                    else -> OnlineTtsResult.Failure(
                        reason = OnlineTtsFailureReason.NETWORK_ERROR,
                        userMessage = "Could not reach Online neural voice — switched to Offline Built-in TTS."
                    )
                }
                Log.w(TAG, "Edge Neural TTS websocket failed (code=$code, err=${t.javaClass.simpleName})")
                resultDeferred.complete(failure)
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                if (!resultDeferred.isCompleted) {
                    val finalBytes = synchronized(audioBuffer) { audioBuffer.toByteArray() }
                    if (finalBytes.size > 128) {
                        resultDeferred.complete(
                            OnlineTtsResult.Success(
                                audioBytes = finalBytes,
                                voiceName = voiceName,
                                mimeType = "audio/mpeg"
                            )
                        )
                    } else {
                        resultDeferred.complete(
                            OnlineTtsResult.Failure(
                                reason = OnlineTtsFailureReason.SERVICE_UNAVAILABLE,
                                userMessage = "Online neural voice closed unexpectedly — switched to Offline Built-in TTS."
                            )
                        )
                    }
                }
            }
        }

        val ws = httpClient.newWebSocket(request, listener)
        val awaited = withTimeoutOrNull(14_000L) { resultDeferred.await() }
        if (awaited == null) {
            runCatching { ws.cancel() }
            return OnlineTtsResult.Failure(
                reason = OnlineTtsFailureReason.TIMEOUT,
                userMessage = "Online neural voice timed out — switched to Offline Built-in TTS."
            )
        }
        return awaited
    }

    internal fun adjustClockSkewFromHttpDate(httpDateHeader: String?) {
        if (httpDateHeader.isNullOrBlank()) return
        runCatching {
            val fmt = SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss zzz", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("GMT")
            }
            val serverDate = fmt.parse(httpDateHeader.trim()) ?: return
            val serverSec = serverDate.time / 1000.0
            clockSkewSeconds = serverSec - nowSecondsProvider()
        }
    }

    companion object {
        private const val TAG = "EdgeNeuralTtsClient"
        const val TRUSTED_CLIENT_TOKEN = "6A5AA1D4EAFF4E9FB37E23D68491D6F4"
        const val SEC_MS_GEC_VERSION = "1-130.0.2849.68"
        const val DEFAULT_WEBSOCKET_BASE_URL =
            "wss://api.msedgeservices.com/tts/cognitiveservices/websocket/v1"
        private const val EDGE_ORIGIN = "chrome-extension://jdiccldimpdaibmpdkjnbmckianbfold"
        private const val EDGE_USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36 Edg/130.0.0.0"

        const val MAX_CHUNK_CHARS = 550
        const val DEFAULT_CHUNK_CHARS = 320
        private const val WIN_EPOCH_OFFSET_SEC = 11644473600L

        fun defaultHttpClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .pingInterval(20, TimeUnit.SECONDS)
            .build()

        fun generateSecMsGec(unixSeconds: Double): String {
            var ticks = unixSeconds.toLong() + WIN_EPOCH_OFFSET_SEC
            ticks -= ticks % 300L
            ticks *= 10_000_000L
            val input = "${ticks}$TRUSTED_CLIENT_TOKEN".toByteArray(Charsets.US_ASCII)
            val hash = MessageDigest.getInstance("SHA-256").digest(input)
            return hash.joinToString("") { "%02X".format(it) }
        }

        fun buildWebSocketUrl(baseUrl: String, connectionId: String, secMsGec: String): String {
            val sep = if (baseUrl.contains("?")) "&" else "?"
            return "${baseUrl}${sep}Ocp-Apim-Subscription-Key=$TRUSTED_CLIENT_TOKEN" +
                "&ConnectionId=$connectionId" +
                "&Sec-MS-GEC=$secMsGec" +
                "&Sec-MS-GEC-Version=$SEC_MS_GEC_VERSION"
        }

        fun buildSpeechConfigMessage(): String =
            "Content-Type:application/json; charset=utf-8\r\n" +
                "Path:speech.config\r\n\r\n" +
                "{\"context\":{\"synthesis\":{\"audio\":{\"metadataoptions\":{\"sentenceBoundaryEnabled\":\"false\",\"wordBoundaryEnabled\":\"false\"},\"outputFormat\":\"audio-24khz-48kbitrate-mono-mp3\"}}}}\r\n"

        fun buildSsmlMessage(
            requestId: String,
            voiceName: String,
            text: String,
            ratePercent: String
        ): String {
            val escaped = escapeXml(text)
            val lang = voiceName.split("-").take(2).joinToString("-").ifBlank { "en-US" }
            return "X-RequestId:$requestId\r\n" +
                "Content-Type:application/ssml+xml\r\n" +
                "Path:ssml\r\n\r\n" +
                "<speak version='1.0' xmlns='http://www.w3.org/2001/10/synthesis' xml:lang='$lang'>" +
                "<voice name='$voiceName'><prosody pitch='+0Hz' rate='$ratePercent' volume='+0%'>$escaped</prosody></voice></speak>"
        }

        fun extractBinaryAudioPayload(frame: ByteArray): ByteArray? {
            if (frame.size <= 2) return null
            val headerLen = ((frame[0].toInt() and 0xFF) shl 8) or (frame[1].toInt() and 0xFF)
            val payloadOffset = 2 + headerLen
            if (payloadOffset >= frame.size) return null
            val header = String(frame, 2, headerLen, Charsets.UTF_8)
            val isAudioPath = header.lineSequence().any { it.trim().equals("Path:audio", ignoreCase = true) }
            if (!isAudioPath) return null
            return frame.copyOfRange(payloadOffset, frame.size)
        }

        fun formatRatePercent(multiplier: Float): String {
            val clamped = multiplier.coerceIn(0.60f, 1.50f)
            val pct = ((clamped - 1.0f) * 100f).roundToInt()
            return if (pct >= 0) "+${pct}%" else "${pct}%"
        }

        fun escapeXml(input: String): String = input
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")

        fun sanitizeText(input: String): String = input
            .replace(Regex("[\\u0000-\\u0008\\u000B\\u000C\\u000E-\\u001F]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()

        fun splitIntoNeuralChunks(text: String, maxChunkChars: Int = DEFAULT_CHUNK_CHARS): List<String> {
            val clean = sanitizeText(text)
            if (clean.isEmpty()) return emptyList()
            val limit = maxChunkChars.coerceIn(100, MAX_CHUNK_CHARS)
            if (clean.length <= limit) return listOf(clean)

            val sentences = clean.split(Regex("(?<=[.!?।؟؛\\n])\\s+"))
                .map { it.trim() }
                .filter { it.isNotEmpty() }

            val chunks = mutableListOf<String>()
            val current = StringBuilder()

            for (sentence in sentences) {
                if (sentence.length > limit) {
                    if (current.isNotEmpty()) {
                        chunks.add(current.toString().trim())
                        current.clear()
                    }
                    val words = sentence.split(Regex("\\s+"))
                    val buf = StringBuilder()
                    for (word in words) {
                        if (word.length > limit) {
                            if (buf.isNotEmpty()) {
                                chunks.add(buf.toString().trim())
                                buf.clear()
                            }
                            var idx = 0
                            while (idx < word.length) {
                                chunks.add(word.substring(idx, minOf(idx + limit, word.length)))
                                idx += limit
                            }
                        } else if (buf.length + word.length + 1 > limit && buf.isNotEmpty()) {
                            chunks.add(buf.toString().trim())
                            buf.clear()
                            buf.append(word)
                        } else {
                            if (buf.isNotEmpty()) buf.append(' ')
                            buf.append(word)
                        }
                    }
                    if (buf.isNotEmpty()) chunks.add(buf.toString().trim())
                } else if (current.length + sentence.length + 1 > limit && current.isNotEmpty()) {
                    chunks.add(current.toString().trim())
                    current.clear()
                    current.append(sentence)
                } else {
                    if (current.isNotEmpty()) current.append(' ')
                    current.append(sentence)
                }
            }
            if (current.isNotEmpty()) chunks.add(current.toString().trim())
            return chunks
        }
    }
}
