package com.example.ruhzena.media.kokoro

import android.content.Context
import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

private const val KOKORO_MGR_TAG = "KokoroModelManager"

sealed class KokoroInstallState {
    data object NotInstalled : KokoroInstallState()

    data class Downloading(
        val progress: Float,
        val downloadedBytes: Long,
        val totalBytes: Long,
        val currentStepLabel: String
    ) : KokoroInstallState()

    data class Verifying(
        val stepLabel: String = "Verifying model files..."
    ) : KokoroInstallState()

    data class Installed(
        val totalSizeBytes: Long,
        val modelVariant: String,
        val installedVoiceIds: Set<String>
    ) : KokoroInstallState()

    data class Error(
        val message: String,
        val canRetry: Boolean = true
    ) : KokoroInstallState()
}

data class KokoroVerificationResult(
    val isValid: Boolean,
    val modelVariant: String = "",
    val totalSizeBytes: Long = 0L,
    val installedVoiceIds: Set<String> = emptySet(),
    val missingOrInvalidReason: String? = null
)

/**
 * Manages automatic in-app download, integrity verification, storage reporting, cancellation,
 * on-demand voice pack fetching, and uninstallation for `onnx-community/Kokoro-82M-v1.0-ONNX`
 * inside app-private storage (`filesDir/kokoro_tts_v1`).
 *
 * The large ONNX model is NEVER bundled inside the APK — users download it once in-app and
 * run 100% offline thereafter.
 */
class KokoroModelManager(
    private val baseDir: File,
    private val httpClient: OkHttpClient = defaultDownloadClient(),
    private val minValidModelBytes: Long = DEFAULT_MIN_MODEL_BYTES,
    private val minValidVoiceBytes: Long = DEFAULT_MIN_VOICE_BYTES,
    private val onFilesChanged: () -> Unit = {}
) {
    constructor(context: Context, onFilesChanged: () -> Unit = {}) : this(
        baseDir = File(context.applicationContext.filesDir, ROOT_DIR_NAME),
        onFilesChanged = onFilesChanged
    )

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val downloadMutex = Mutex()
    private val activeCallRef = AtomicReference<Call?>(null)
    private var activeDownloadJob: Job? = null

    private val _installState = MutableStateFlow<KokoroInstallState>(KokoroInstallState.NotInstalled)
    val installState: StateFlow<KokoroInstallState> = _installState.asStateFlow()

    private val _installedVoices = MutableStateFlow<Set<String>>(emptySet())
    val installedVoices: StateFlow<Set<String>> = _installedVoices.asStateFlow()

    private val _downloadingVoiceId = MutableStateFlow<String?>(null)
    val downloadingVoiceId: StateFlow<String?> = _downloadingVoiceId.asStateFlow()

    val modelFile: File get() = File(baseDir, MODEL_FILE_NAME)
    val tokenizerFile: File get() = File(baseDir, TOKENIZER_FILE_NAME)
    val variantMarkerFile: File get() = File(baseDir, VARIANT_MARKER_FILE_NAME)
    val voicesDir: File get() = File(baseDir, VOICES_DIR_NAME)
    private val userUninstalledMarkerFile: File
        get() = File(baseDir.parentFile ?: baseDir, USER_UNINSTALLED_MARKER_FILE_NAME)

    init {
        refreshStatus()
    }

    fun wasManuallyUninstalled(): Boolean = userUninstalledMarkerFile.exists()

    fun isLegacyFp16Variant(): Boolean {
        if (!modelFile.exists()) return false
        if (!variantMarkerFile.exists()) return true
        val variant = runCatching { variantMarkerFile.readText().trim() }.getOrDefault("")
        return variant.equals("q8f16", ignoreCase = true)
    }

    /**
     * Automatically replaces legacy FP16-activation `q8f16` model files (which can fail on Android CPU/x86_64
     * ONNX providers) with universal pure-CPU `model_quantized.onnx`.
     */
    fun repairModelToCpuQuantized(extraVoiceIds: Set<String> = emptySet()) {
        if (activeDownloadJob?.isActive == true) return
        activeDownloadJob = scope.launch {
            runCatching {
                modelFile.delete()
                variantMarkerFile.delete()
                userUninstalledMarkerFile.delete()
            }
            onFilesChanged()
            downloadModelBundle(extraVoiceIds)
        }
    }

    fun voiceFile(voiceId: String): File = File(voicesDir, "${voiceId.trim().lowercase()}.bin")

    fun isVoiceInstalled(voiceId: String): Boolean {
        val f = voiceFile(voiceId)
        return isValidVoiceBinFile(f, minValidVoiceBytes)
    }

    fun isReady(): Boolean = verifyInstallation().isValid

    fun refreshStatus(): KokoroVerificationResult {
        val verification = verifyInstallation()
        _installedVoices.value = verification.installedVoiceIds
        val current = _installState.value
        if (current !is KokoroInstallState.Downloading && current !is KokoroInstallState.Verifying) {
            _installState.value = if (verification.isValid) {
                KokoroInstallState.Installed(
                    totalSizeBytes = verification.totalSizeBytes,
                    modelVariant = verification.modelVariant,
                    installedVoiceIds = verification.installedVoiceIds
                )
            } else {
                KokoroInstallState.NotInstalled
            }
        }
        return verification
    }

    fun verifyInstallation(): KokoroVerificationResult {
        if (!baseDir.exists()) {
            return KokoroVerificationResult(false, missingOrInvalidReason = "Model not installed")
        }
        if (!modelFile.exists() || modelFile.length() < minValidModelBytes) {
            return KokoroVerificationResult(false, missingOrInvalidReason = "ONNX model file missing or incomplete")
        }
        val tokenizer = KokoroTokenizer.fromTokenizerJsonFile(tokenizerFile)
        if (tokenizer == null || tokenizer.vocabSize < 20) {
            return KokoroVerificationResult(false, missingOrInvalidReason = "Tokenizer file missing or corrupted")
        }
        val validVoices = voicesDir.listFiles()
            ?.filter { it.isFile && it.extension.equals("bin", ignoreCase = true) && isValidVoiceBinFile(it, minValidVoiceBytes) }
            ?.map { it.nameWithoutExtension.lowercase() }
            ?.toSet()
            ?: emptySet()

        if (validVoices.isEmpty()) {
            return KokoroVerificationResult(false, missingOrInvalidReason = "No valid Kokoro voice files found")
        }

        val totalSize = calculateDirectorySize(baseDir)
        val variant = variantMarkerFile.takeIf { it.exists() }?.readText()?.trim().orEmpty().ifBlank { "quantized" }
        return KokoroVerificationResult(
            isValid = true,
            modelVariant = variant,
            totalSizeBytes = totalSize,
            installedVoiceIds = validVoices
        )
    }

    /**
     * Starts an automatic in-app download of Kokoro-82M (`onnx/model_quantized.onnx` pure-CPU primary
     * with fallback to `onnx/model_q8f16.onnx`), `tokenizer.json`, and core Male + Female voice `.bin` files.
     */
    fun startDownload(extraVoiceIds: Set<String> = emptySet()) {
        if (activeDownloadJob?.isActive == true) return
        runCatching { userUninstalledMarkerFile.delete() }
        activeDownloadJob = scope.launch {
            downloadModelBundle(extraVoiceIds)
        }
    }

    suspend fun downloadModelBundle(extraVoiceIds: Set<String> = emptySet()): Result<KokoroVerificationResult> =
        downloadMutex.withLock {
            withContext(Dispatchers.IO) {
                try {
                    baseDir.mkdirs()
                    voicesDir.mkdirs()

                    val voicesToFetch = (KokoroVoiceCatalog.coreInstallVoices.map { it.id } + extraVoiceIds)
                        .map { it.trim().lowercase() }
                        .filter { KokoroVoiceCatalog.isValidVoiceId(it) }
                        .distinct()

                    val estimatedTotalBytes = ESTIMATED_MODEL_BYTES + 15_000L + (voicesToFetch.size * 522_240L)
                    var completedBaseBytes = 0L

                    // 1. Download tokenizer.json
                    if (KokoroTokenizer.fromTokenizerJsonFile(tokenizerFile) == null) {
                        _installState.value = KokoroInstallState.Downloading(
                            progress = 0.01f,
                            downloadedBytes = 0L,
                            totalBytes = estimatedTotalBytes,
                            currentStepLabel = "Downloading tokenizer..."
                        )
                        downloadFileAtomic(
                            url = "$HF_BASE_URL/tokenizer.json",
                            destination = tokenizerFile
                        ) { _, _ -> }
                    }
                    completedBaseBytes += tokenizerFile.length()

                    // 2. Download pure-CPU quantized Kokoro-82M ONNX model (`model_quantized.onnx` ~92MB primary
                    //    for 100% Android ARM64/ARMv7/x86_64 CPU compatibility; fallback `model_q8f16.onnx`)
                    if (!modelFile.exists() || modelFile.length() < minValidModelBytes) {
                        val variants = listOf(
                            "quantized" to "$HF_BASE_URL/onnx/model_quantized.onnx",
                            "q8f16" to "$HF_BASE_URL/onnx/model_q8f16.onnx"
                        )
                        var downloadedVariant: String? = null
                        var lastError: Throwable? = null
                        for ((variantName, url) in variants) {
                            try {
                                downloadFileAtomic(
                                    url = url,
                                    destination = modelFile
                                ) { fileRead, fileTotal ->
                                    val expectedModelTotal = if (fileTotal > 0L) fileTotal else ESTIMATED_MODEL_BYTES
                                    val totalAll = expectedModelTotal + tokenizerFile.length() + (voicesToFetch.size * 522_240L)
                                    val soFar = completedBaseBytes + fileRead
                                    val pct = (soFar.toFloat() / totalAll.coerceAtLeast(1L)).coerceIn(0.02f, 0.90f)
                                    _installState.value = KokoroInstallState.Downloading(
                                        progress = pct,
                                        downloadedBytes = soFar,
                                        totalBytes = totalAll,
                                        currentStepLabel = "Downloading Kokoro-82M ($variantName)..."
                                    )
                                }
                                if (modelFile.length() >= minValidModelBytes) {
                                    downloadedVariant = variantName
                                    variantMarkerFile.writeText(variantName)
                                    break
                                }
                            } catch (ce: CancellationException) {
                                throw ce
                            } catch (e: Exception) {
                                lastError = e
                                Log.w(KOKORO_MGR_TAG, "Variant $variantName failed, trying fallback", e)
                                modelFile.delete()
                            }
                        }
                        if (downloadedVariant == null) {
                            throw lastError ?: IllegalStateException("Failed to download Kokoro-82M ONNX model.")
                        }
                    }
                    completedBaseBytes += modelFile.length()

                    // 3. Download core male & female voice style vectors (.bin ~510 KB each)
                    val totalVoiceBytes = voicesToFetch.size * 522_240L
                    val grandTotal = completedBaseBytes + totalVoiceBytes
                    voicesToFetch.forEachIndexed { idx, voiceId ->
                        if (!isActive) throw CancellationException("Download cancelled")
                        val target = voiceFile(voiceId)
                        if (!isValidVoiceBinFile(target, minValidVoiceBytes)) {
                            val option = KokoroVoiceCatalog.findById(voiceId)
                            val label = option?.displayName ?: voiceId
                            _installState.value = KokoroInstallState.Downloading(
                                progress = ((completedBaseBytes + idx * 522_240L).toFloat() / grandTotal.coerceAtLeast(1L))
                                    .coerceIn(0.90f, 0.98f),
                                downloadedBytes = completedBaseBytes + idx * 522_240L,
                                totalBytes = grandTotal,
                                currentStepLabel = "Installing voice: $label (${idx + 1}/${voicesToFetch.size})..."
                            )
                            downloadFileAtomic(
                                url = "$HF_BASE_URL/voices/$voiceId.bin",
                                destination = target
                            ) { _, _ -> }
                        }
                    }

                    // 4. Verify integrity before marking installed
                    _installState.value = KokoroInstallState.Verifying("Verifying Kokoro-82M & voice files...")
                    val verification = verifyInstallation()
                    if (!verification.isValid) {
                        val reason = verification.missingOrInvalidReason ?: "File integrity check failed."
                        _installState.value = KokoroInstallState.Error(reason, canRetry = true)
                        return@withContext Result.failure(IllegalStateException(reason))
                    }

                    _installedVoices.value = verification.installedVoiceIds
                    _installState.value = KokoroInstallState.Installed(
                        totalSizeBytes = verification.totalSizeBytes,
                        modelVariant = verification.modelVariant,
                        installedVoiceIds = verification.installedVoiceIds
                    )
                    onFilesChanged()
                    Result.success(verification)
                } catch (ce: CancellationException) {
                    cleanupTempFiles()
                    val v = verifyInstallation()
                    _installedVoices.value = v.installedVoiceIds
                    _installState.value = if (v.isValid) {
                        KokoroInstallState.Installed(v.totalSizeBytes, v.modelVariant, v.installedVoiceIds)
                    } else {
                        KokoroInstallState.NotInstalled
                    }
                    Result.failure(ce)
                } catch (e: Exception) {
                    cleanupTempFiles()
                    Log.e(KOKORO_MGR_TAG, "Kokoro-82M download failed", e)
                    val friendly = when {
                        e.message?.contains("Unable to resolve host", ignoreCase = true) == true ||
                            e.message?.contains("Failed to connect", ignoreCase = true) == true ->
                            "No internet connection. Connect to Wi-Fi or mobile data and tap Retry."
                        e.message?.contains("ENOSPC", ignoreCase = true) == true ->
                            "Not enough free storage space (about 95 MB needed)."
                        else -> e.message ?: "Download interrupted. Tap Retry to continue."
                    }
                    _installState.value = KokoroInstallState.Error(friendly, canRetry = true)
                    Result.failure(e)
                } finally {
                    activeCallRef.set(null)
                }
            }
        }

    /**
     * Fetches a single Kokoro voice `.bin` (~510 KB) on demand if the user picks an additional
     * voice from the full catalog dropdown. Returns true if the voice is ready locally.
     */
    suspend fun ensureVoiceInstalled(voiceId: String): Boolean = withContext(Dispatchers.IO) {
        val cleanId = voiceId.trim().lowercase()
        if (!KokoroVoiceCatalog.isValidVoiceId(cleanId)) return@withContext false
        val target = voiceFile(cleanId)
        if (isValidVoiceBinFile(target, minValidVoiceBytes)) return@withContext true

        voicesDir.mkdirs()
        _downloadingVoiceId.value = cleanId
        try {
            downloadFileAtomic(
                url = "$HF_BASE_URL/voices/$cleanId.bin",
                destination = target
            ) { _, _ -> }
            val ok = isValidVoiceBinFile(target, minValidVoiceBytes)
            if (ok) {
                val verification = verifyInstallation()
                _installedVoices.value = verification.installedVoiceIds
                if (verification.isValid) {
                    _installState.value = KokoroInstallState.Installed(
                        totalSizeBytes = verification.totalSizeBytes,
                        modelVariant = verification.modelVariant,
                        installedVoiceIds = verification.installedVoiceIds
                    )
                }
            } else {
                target.delete()
            }
            ok
        } catch (e: Exception) {
            Log.w(KOKORO_MGR_TAG, "Failed to fetch extra voice $cleanId", e)
            target.delete()
            false
        } finally {
            if (_downloadingVoiceId.value == cleanId) {
                _downloadingVoiceId.value = null
            }
        }
    }

    fun cancelDownload() {
        activeCallRef.getAndSet(null)?.cancel()
        activeDownloadJob?.cancel()
        activeDownloadJob = null
        cleanupTempFiles()
        val v = verifyInstallation()
        _installedVoices.value = v.installedVoiceIds
        _installState.value = if (v.isValid) {
            KokoroInstallState.Installed(v.totalSizeBytes, v.modelVariant, v.installedVoiceIds)
        } else {
            KokoroInstallState.NotInstalled
        }
    }

    suspend fun uninstallModel(): Boolean = downloadMutex.withLock {
        withContext(Dispatchers.IO) {
            activeCallRef.getAndSet(null)?.cancel()
            activeDownloadJob?.cancel()
            activeDownloadJob = null
            val deleted = if (baseDir.exists()) baseDir.deleteRecursively() else true
            runCatching { userUninstalledMarkerFile.writeText("1") }
            _installedVoices.value = emptySet()
            _installState.value = KokoroInstallState.NotInstalled
            onFilesChanged()
            deleted
        }
    }

    private fun downloadFileAtomic(
        url: String,
        destination: File,
        onProgress: (downloadedBytes: Long, contentLength: Long) -> Unit
    ) {
        destination.parentFile?.mkdirs()
        val tempFile = File(destination.parentFile, "${destination.name}.tmp")
        tempFile.delete()

        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "RuhZena-Android/1.0 (Kokoro-82M-ONNX)")
            .build()
        val call = httpClient.newCall(request)
        activeCallRef.set(call)

        try {
            call.execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException("HTTP ${response.code} downloading ${destination.name}")
                }
                val body = response.body ?: throw IllegalStateException("Empty response body for ${destination.name}")
                val totalLength = body.contentLength()
                var bytesReadTotal = 0L
                var lastReportedMs = 0L

                body.byteStream().use { input ->
                    FileOutputStream(tempFile).use { output ->
                        val buffer = ByteArray(64 * 1024)
                        while (true) {
                            if (call.isCanceled()) throw CancellationException("Download cancelled")
                            val read = input.read(buffer)
                            if (read <= 0) break
                            output.write(buffer, 0, read)
                            bytesReadTotal += read
                            val now = System.currentTimeMillis()
                            if (now - lastReportedMs >= 120L || (totalLength > 0 && bytesReadTotal >= totalLength)) {
                                lastReportedMs = now
                                onProgress(bytesReadTotal, totalLength)
                            }
                        }
                        output.flush()
                    }
                }
            }
            if (destination.exists()) destination.delete()
            if (!tempFile.renameTo(destination)) {
                tempFile.copyTo(destination, overwrite = true)
                tempFile.delete()
            }
        } catch (t: Throwable) {
            tempFile.delete()
            throw t
        } finally {
            activeCallRef.compareAndSet(call, null)
        }
    }

    private fun cleanupTempFiles() {
        runCatching {
            baseDir.walkBottomUp()
                .filter { it.isFile && it.name.endsWith(".tmp") }
                .forEach { it.delete() }
        }
    }

    companion object {
        const val ROOT_DIR_NAME = "kokoro_tts_v1"
        const val MODEL_FILE_NAME = "model.onnx"
        const val TOKENIZER_FILE_NAME = "tokenizer.json"
        const val VARIANT_MARKER_FILE_NAME = "variant.txt"
        const val USER_UNINSTALLED_MARKER_FILE_NAME = "kokoro_tts_uninstalled.flag"
        const val VOICES_DIR_NAME = "voices"

        const val HF_BASE_URL = "https://huggingface.co/onnx-community/Kokoro-82M-v1.0-ONNX/resolve/main"
        const val ESTIMATED_MODEL_BYTES = 92L * 1024L * 1024L
        const val DEFAULT_MIN_MODEL_BYTES = 20L * 1024L * 1024L
        const val DEFAULT_MIN_VOICE_BYTES = 256L * 4L * 256L // At least 256 style rows (official is 510 rows = 522,240 bytes)
        const val STYLE_DIM = 256
        const val BYTES_PER_STYLE_ROW = STYLE_DIM * 4 // 1024 bytes per float32 style vector

        fun isValidVoiceBinFile(file: File, minBytes: Long = DEFAULT_MIN_VOICE_BYTES): Boolean {
            if (!file.exists() || !file.isFile) return false
            val len = file.length()
            return len >= minBytes && (len % BYTES_PER_STYLE_ROW == 0L)
        }

        fun calculateDirectorySize(dir: File): Long {
            if (!dir.exists()) return 0L
            return dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        }

        fun formatMegabytes(bytes: Long): String {
            if (bytes <= 0L) return "0 MB"
            val mb = bytes.toDouble() / (1024.0 * 1024.0)
            return if (mb >= 10.0) String.format(java.util.Locale.US, "%.1f MB", mb)
            else String.format(java.util.Locale.US, "%.2f MB", mb)
        }

        fun defaultDownloadClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(25, TimeUnit.SECONDS)
            .readTimeout(90, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }
}
