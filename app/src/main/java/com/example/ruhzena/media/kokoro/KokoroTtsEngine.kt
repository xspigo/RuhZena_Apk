package com.example.ruhzena.media.kokoro

import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import ai.onnxruntime.TensorInfo
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.nio.LongBuffer
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs
import kotlin.math.min

private const val KOKORO_ENGINE_TAG = "KokoroTtsEngine"

/**
 * Pure float32 `.bin` voice embedding reader and `(1, 256)` style slicer for Kokoro-82M-v1.0-ONNX.
 * Separated so it can be tested deterministically on the JVM without native Android ONNX binaries.
 */
object KokoroVoiceStyleLoader {
    const val STYLE_DIM = 256

    fun loadStyleMatrix(binFile: File): FloatArray? {
        if (!binFile.exists() || !binFile.isFile) return null
        val bytes = binFile.readBytes()
        return parseStyleMatrixBytes(bytes)
    }

    fun parseStyleMatrixBytes(bytes: ByteArray): FloatArray? {
        if (bytes.size < STYLE_DIM * 4 || bytes.size % (STYLE_DIM * 4) != 0) return null
        val floatCount = bytes.size / 4
        val floats = FloatArray(floatCount)
        ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).asFloatBuffer().get(floats)
        return floats
    }

    /**
     * Slices the 256-dim style vector matching Kokoro-82M's indexing convention:
     * row index = `phonemeTokenCount` (length before BOS/EOS padding), clamped to `[0, rowCount - 1]`.
     */
    fun sliceStyleVector(styleMatrix: FloatArray, phonemeTokenCount: Int): FloatArray {
        val totalRows = (styleMatrix.size / STYLE_DIM).coerceAtLeast(1)
        val rowIndex = phonemeTokenCount.coerceIn(0, totalRows - 1)
        val offset = rowIndex * STYLE_DIM
        return styleMatrix.copyOfRange(offset, offset + STYLE_DIM)
    }

    /**
     * Converts 24 kHz float32 waveform samples in `[-1.0, 1.0]` into clean 16-bit signed PCM
     * with peak safety normalization and 4ms edge fade-in/out to prevent clicks between chunks.
     */
    fun floatWaveformToPcm16(samples: FloatArray, sampleRate: Int = 24_000): ByteArray {
        if (samples.isEmpty()) return ByteArray(0)
        var maxAbs = 0f
        for (s in samples) {
            val a = abs(s)
            if (a > maxAbs) maxAbs = a
        }
        val gain = if (maxAbs > 0.96f) 0.96f / maxAbs else 1.0f
        val fadeSamples = min((sampleRate * 0.004f).toInt(), samples.size / 4)

        val pcm = ByteArray(samples.size * 2)
        for (i in samples.indices) {
            var v = samples[i] * gain
            if (fadeSamples > 0) {
                if (i < fadeSamples) {
                    v *= i.toFloat() / fadeSamples
                } else if (i >= samples.size - fadeSamples) {
                    v *= (samples.size - 1 - i).toFloat() / fadeSamples
                }
            }
            val clamped = v.coerceIn(-1f, 1f)
            val s16 = (clamped * 32767f).toInt().coerceIn(-32768, 32767)
            pcm[i * 2] = (s16 and 0xFF).toByte()
            pcm[i * 2 + 1] = ((s16 ushr 8) and 0xFF).toByte()
        }
        return pcm
    }
}

/**
 * Real local ONNX Runtime Android inference engine for `onnx-community/Kokoro-82M-v1.0-ONNX`.
 *
 * - Lazily loads and caches a single `OrtSession` with tuned Android thread count & memory pattern.
 * - Caches loaded `.bin` voice embeddings in RAM (each is ~510 KB).
 * - Cleans up all `OnnxTensor` and `OrtSession.Result` native handles after every inference call.
 * - Handles unsupported ABIs, missing files, and low-RAM failures gracefully without crashing.
 */
class KokoroTtsEngine(
    private val modelManager: KokoroModelManager
) {
    private val sessionMutex = Mutex()
    private val inferenceMutex = Mutex()

    @Volatile
    private var ortEnv: OrtEnvironment? = null

    @Volatile
    private var ortSession: OrtSession? = null

    @Volatile
    private var tokenizer: KokoroTokenizer? = null

    @Volatile
    private var inputIdsTensorName: String = "input_ids"

    @Volatile
    private var styleTensorRank: Int = 2

    @Volatile
    private var speedIsScalar: Boolean = false

    @Volatile
    private var deviceUnsupportedReason: String? = null

    private val _lastEngineError = MutableStateFlow<String?>(null)
    val lastEngineError: StateFlow<String?> = _lastEngineError.asStateFlow()

    private val voiceMatrixCache = ConcurrentHashMap<String, FloatArray>()

    fun isDeviceSupported(): Boolean = deviceUnsupportedReason == null

    fun isAvailableAndReady(): Boolean = deviceUnsupportedReason == null && modelManager.isReady()

    data class KokoroSynthesisResult(
        val pcm16: ByteArray,
        val actualVoiceId: String
    )

    /**
     * Synthesizes one text chunk into 24,000 Hz 16-bit mono PCM bytes completely offline,
     * returning both the PCM audio and the exact voice ID used for inference.
     */
    suspend fun synthesizeChunkPcm16WithMeta(
        chunkText: String,
        voiceId: String,
        speed: Float = 1.0f
    ): KokoroSynthesisResult? = withContext(Dispatchers.Default) {
        if (chunkText.isBlank() || deviceUnsupportedReason != null) return@withContext null
        if (!ensureSessionLoaded()) return@withContext null

        val env = ortEnv ?: return@withContext null
        val session = ortSession ?: return@withContext null
        val tok = tokenizer ?: return@withContext null

        val resolved = loadOrResolveVoiceMatrix(voiceId) ?: return@withContext null
        val (resolvedVoiceId, styleMatrix) = resolved
        val phonemes = KokoroPhonemizer.phonemize(chunkText)
        if (phonemes.isBlank()) return@withContext null

        val inputIds = tok.encodePhonemes(phonemes)
        if (inputIds.size <= 2) return@withContext null

        // Kokoro indexes voice style by the number of phoneme tokens (excluding BOS/EOS pad)
        val phonemeTokenCount = (inputIds.size - 2).coerceAtLeast(1)
        val styleVec = KokoroVoiceStyleLoader.sliceStyleVector(styleMatrix, phonemeTokenCount)
        val clampedSpeed = speed.coerceIn(0.65f, 1.5f)

        inferenceMutex.withLock {
            var inputIdsTensor: OnnxTensor? = null
            var styleTensor: OnnxTensor? = null
            var speedTensor: OnnxTensor? = null
            var results: OrtSession.Result? = null
            try {
                val styleShape = if (styleTensorRank == 3) {
                    longArrayOf(1L, 1L, KokoroVoiceStyleLoader.STYLE_DIM.toLong())
                } else {
                    longArrayOf(1L, KokoroVoiceStyleLoader.STYLE_DIM.toLong())
                }
                val speedShape = if (speedIsScalar) longArrayOf() else longArrayOf(1L)

                inputIdsTensor = OnnxTensor.createTensor(
                    env,
                    LongBuffer.wrap(inputIds),
                    longArrayOf(1L, inputIds.size.toLong())
                )
                styleTensor = OnnxTensor.createTensor(
                    env,
                    FloatBuffer.wrap(styleVec),
                    styleShape
                )
                speedTensor = OnnxTensor.createTensor(
                    env,
                    FloatBuffer.wrap(floatArrayOf(clampedSpeed)),
                    speedShape
                )

                val inputs = mapOf(
                    inputIdsTensorName to inputIdsTensor,
                    "style" to styleTensor,
                    "speed" to speedTensor
                )
                results = session.run(inputs)
                val audioTensor = results.get(0) as? OnnxTensor ?: return@withLock null
                val floatBuf = audioTensor.floatBuffer ?: return@withLock null
                val samples = FloatArray(floatBuf.remaining())
                floatBuf.get(samples)
                if (samples.size < 240) return@withLock null

                var maxAbs = 0f
                for (i in samples.indices) {
                    val v = samples[i]
                    if (!v.isFinite()) {
                        samples[i] = 0f
                    } else {
                        val a = abs(v)
                        if (a > maxAbs) maxAbs = a
                    }
                }
                if (maxAbs < 0.002f) {
                    Log.w(KOKORO_ENGINE_TAG, "Kokoro ONNX produced silent waveform (peak=$maxAbs), falling back")
                    return@withLock null
                }

                _lastEngineError.value = null
                val pcm = KokoroVoiceStyleLoader.floatWaveformToPcm16(samples, SAMPLE_RATE_HZ)
                KokoroSynthesisResult(pcm16 = pcm, actualVoiceId = resolvedVoiceId)
            } catch (e: Throwable) {
                Log.w(KOKORO_ENGINE_TAG, "Kokoro ONNX chunk synthesis failed", e)
                _lastEngineError.value = e.message ?: "Kokoro ONNX synthesis failed"
                if (modelManager.isLegacyFp16Variant()) {
                    Log.i(KOKORO_ENGINE_TAG, "Detected legacy q8f16 failure — auto-repairing to CPU quantized model")
                    releaseInternal()
                    modelManager.repairModelToCpuQuantized(setOf(voiceId))
                }
                null
            } finally {
                runCatching { results?.close() }
                runCatching { inputIdsTensor?.close() }
                runCatching { styleTensor?.close() }
                runCatching { speedTensor?.close() }
            }
        }
    }

    /**
     * Synthesizes one text chunk into 24,000 Hz 16-bit mono PCM bytes completely offline.
     * Returns `null` if the model isn't installed or inference fails so the caller can fall back gracefully.
     */
    suspend fun synthesizeChunkPcm16(
        chunkText: String,
        voiceId: String,
        speed: Float = 1.0f
    ): ByteArray? = synthesizeChunkPcm16WithMeta(chunkText, voiceId, speed)?.pcm16

    private suspend fun ensureSessionLoaded(): Boolean {
        if (ortSession != null && tokenizer != null) return true
        return sessionMutex.withLock {
            if (ortSession != null && tokenizer != null) return@withLock true
            val verification = modelManager.verifyInstallation()
            if (!verification.isValid) return@withLock false

            try {
                val loadedTokenizer = KokoroTokenizer.fromTokenizerJsonFile(modelManager.tokenizerFile)
                    ?: return@withLock false
                val env = OrtEnvironment.getEnvironment()
                val options = OrtSession.SessionOptions().apply {
                    setOptimizationLevel(OrtSession.SessionOptions.OptLevel.ALL_OPT)
                    val cores = Runtime.getRuntime().availableProcessors().coerceAtLeast(2)
                    setIntraOpNumThreads((cores / 2).coerceIn(2, 4))
                    setInterOpNumThreads(1)
                    setMemoryPatternOptimization(true)
                }
                val session = try {
                    env.createSession(modelManager.modelFile.absolutePath, options)
                } finally {
                    runCatching { options.close() }
                }

                // Detect token input name (`input_ids` in onnx-community, `tokens` in some exports)
                val names = session.inputNames
                inputIdsTensorName = when {
                    "input_ids" in names -> "input_ids"
                    "tokens" in names -> "tokens"
                    else -> names.firstOrNull() ?: "input_ids"
                }

                // Dynamically inspect `style` and `speed` tensor ranks for 100% ONNX export compatibility
                val inputInfos = runCatching { session.inputInfo }.getOrNull().orEmpty()
                val styleShape = (inputInfos["style"]?.info as? TensorInfo)?.shape
                styleTensorRank = if (styleShape != null && styleShape.size == 3) 3 else 2
                val speedShape = (inputInfos["speed"]?.info as? TensorInfo)?.shape
                speedIsScalar = speedShape != null && speedShape.isEmpty()

                ortEnv = env
                ortSession = session
                tokenizer = loadedTokenizer
                _lastEngineError.value = null
                Log.i(
                    KOKORO_ENGINE_TAG,
                    "Kokoro-82M ONNX session ready (inputs=$names, styleRank=$styleTensorRank, speedScalar=$speedIsScalar)"
                )
                true
            } catch (e: UnsatisfiedLinkError) {
                deviceUnsupportedReason = "ONNX Runtime native library unavailable on this CPU architecture."
                _lastEngineError.value = deviceUnsupportedReason
                Log.e(KOKORO_ENGINE_TAG, deviceUnsupportedReason, e)
                false
            } catch (e: OutOfMemoryError) {
                _lastEngineError.value = "Low memory while loading Kokoro-82M session."
                Log.e(KOKORO_ENGINE_TAG, "Low memory while loading Kokoro-82M session", e)
                releaseInternal()
                false
            } catch (e: Throwable) {
                _lastEngineError.value = e.message ?: "Failed to initialize Kokoro-82M ONNX session."
                Log.e(KOKORO_ENGINE_TAG, "Failed to initialize Kokoro-82M ONNX session", e)
                releaseInternal()
                if (modelManager.isLegacyFp16Variant()) {
                    Log.i(KOKORO_ENGINE_TAG, "Auto-repairing incompatible legacy q8f16 model to CPU quantized")
                    modelManager.repairModelToCpuQuantized()
                }
                false
            }
        }
    }

    private fun loadOrResolveVoiceMatrix(requestedVoiceId: String): Pair<String, FloatArray>? {
        val clean = requestedVoiceId.trim().lowercase()
        voiceMatrixCache[clean]?.let { return clean to it }

        val targetFile = modelManager.voiceFile(clean)
        if (KokoroModelManager.isValidVoiceBinFile(targetFile)) {
            val loaded = KokoroVoiceStyleLoader.loadStyleMatrix(targetFile)
            if (loaded != null) {
                // Keep at most 6 voice matrices cached in RAM (~3 MB total)
                if (voiceMatrixCache.size >= 6) voiceMatrixCache.clear()
                voiceMatrixCache[clean] = loaded
                return clean to loaded
            }
        }

        // Fall back to another installed voice of the SAME gender first, then any installed voice,
        // and explicitly report the fallback ID so callers never cache it under `requestedVoiceId`.
        val wantedGender = KokoroVoiceCatalog.inferGenderForVoiceId(clean)
        val installed = modelManager.installedVoices.value
        val sameGenderFallback = installed.firstOrNull { KokoroVoiceCatalog.inferGenderForVoiceId(it) == wantedGender }
        val anyFallback = sameGenderFallback ?: installed.firstOrNull() ?: return null
        voiceMatrixCache[anyFallback]?.let { return anyFallback to it }
        val fallbackFile = modelManager.voiceFile(anyFallback)
        return KokoroVoiceStyleLoader.loadStyleMatrix(fallbackFile)?.let {
            voiceMatrixCache[anyFallback] = it
            anyFallback to it
        }
    }

    fun release() {
        releaseInternal()
    }

    private fun releaseInternal() {
        voiceMatrixCache.clear()
        runCatching { ortSession?.close() }
        ortSession = null
        tokenizer = null
    }

    companion object {
        const val SAMPLE_RATE_HZ = 24_000
    }
}
