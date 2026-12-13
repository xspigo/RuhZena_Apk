package com.example.ruhzena.core.sensors

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import android.os.Looper
import android.view.Surface
import android.view.WindowManager
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import com.example.ruhzena.data.islamic.CityPreset
import com.example.ruhzena.data.islamic.PrayerCalculator
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.math.abs
import kotlin.math.roundToInt

data class CompassState(
    val azimuthDegrees: Float = 0f,
    val pitchDegrees: Float = 0f,
    val rollDegrees: Float = 0f,
    val magneticFieldMicroTesla: Float = 0f,
    val magneticInterference: Boolean = false,
    val sensorAvailable: Boolean = false,
    val hasLiveReading: Boolean = false,
    val declinationDeg: Float = 0f,
    val accuracy: Int = SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM,
    val sensorSource: String = "Idle"
)

class CompassSensorManager(private val context: Context) : SensorEventListener {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    private val geomagneticRotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR)
    private val gravitySensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GRAVITY)
    private val accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val magSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
    @Suppress("DEPRECATION")
    private val legacyOrientationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ORIENTATION)

    private val _state = MutableStateFlow(
        CompassState(
            sensorAvailable = rotationSensor != null ||
                geomagneticRotationSensor != null ||
                ((gravitySensor != null || accelSensor != null) && magSensor != null) ||
                legacyOrientationSensor != null
        )
    )
    val state: StateFlow<CompassState> = _state.asStateFlow()

    private val rotationMatrix = FloatArray(9)
    private val remappedMatrix = FloatArray(9)
    private val orientationAngles = FloatArray(3)
    private val rawTiltAngles = FloatArray(3)
    private val gravity = FloatArray(3)
    private val geomagnetic = FloatArray(3)
    private var hasGravity = false
    private var hasGeo = false
    private var lastRotationVectorMillis = 0L
    private var lastAccelMagMillis = 0L
    private var smoothedAzimuth = 0f
    private var smoothedPitch = 0f
    private var smoothedRoll = 0f
    private var smoothedFieldUt = 0f
    private var hasSmoothedInit = false
    private var isUprightMode = false
    private var declinationDegrees = 0f

    fun setCoordinates(latitude: Double, longitude: Double) {
        val field = runCatching {
            GeomagneticField(latitude.toFloat(), longitude.toFloat(), 0f, System.currentTimeMillis())
        }.getOrNull()
        declinationDegrees = field?.declination ?: 0f
        _state.value = _state.value.copy(declinationDeg = declinationDegrees)
    }

    fun start() {
        val sm = sensorManager ?: return
        lastRotationVectorMillis = 0L
        lastAccelMagMillis = 0L
        hasSmoothedInit = false
        isUprightMode = false
        var registered = false
        val rate = SensorManager.SENSOR_DELAY_GAME
        if (rotationSensor != null) {
            registered = sm.registerListener(this, rotationSensor, rate) || registered
        }
        if (geomagneticRotationSensor != null) {
            registered = sm.registerListener(this, geomagneticRotationSensor, rate) || registered
        }
        if (magSensor != null) {
            val magOk = sm.registerListener(this, magSensor, rate)
            val gravOk = if (gravitySensor != null) {
                sm.registerListener(this, gravitySensor, rate)
            } else {
                false
            }
            val accOk = if (accelSensor != null) {
                sm.registerListener(this, accelSensor, rate)
            } else {
                false
            }
            registered = registered || (magOk && (gravOk || accOk))
        }
        if (legacyOrientationSensor != null) {
            registered = sm.registerListener(this, legacyOrientationSensor, rate) || registered
        }
        _state.value = _state.value.copy(
            sensorAvailable = registered || _state.value.sensorAvailable,
            sensorSource = if (registered) "Listening" else "Unavailable"
        )
    }

    fun restart() {
        stop()
        start()
    }

    fun stop() {
        sensorManager?.unregisterListener(this)
        lastRotationVectorMillis = 0L
        lastAccelMagMillis = 0L
        hasGravity = false
        hasGeo = false
        hasSmoothedInit = false
    }

    @Suppress("DEPRECATION")
    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return
        when (event.sensor.type) {
            Sensor.TYPE_ROTATION_VECTOR,
            Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR -> {
                if (event.values.size < 3) return
                val hasNonZero = event.values.take(3).any { abs(it) > 1e-5f }
                if (!hasNonZero) return
                val vector = if (event.values.size > 4) event.values.copyOfRange(0, 4) else event.values
                runCatching {
                    SensorManager.getRotationMatrixFromVector(rotationMatrix, vector)
                    val azimuth = extractTiltCompensatedAzimuth(rotationMatrix)
                    if (!azimuth.isNaN()) {
                        lastRotationVectorMillis = System.currentTimeMillis()
                        val (pitchDeg, rollDeg) = extractPitchRoll(rotationMatrix)
                        val src = if (event.sensor.type == Sensor.TYPE_ROTATION_VECTOR) "Fusion" else "GeoFusion"
                        updateAzimuth(azimuth + declinationDegrees, pitchDeg, rollDeg, src)
                    }
                }
            }
            Sensor.TYPE_GRAVITY -> {
                System.arraycopy(event.values, 0, gravity, 0, 3)
                hasGravity = true
                if (System.currentTimeMillis() - lastRotationVectorMillis > 350L) {
                    computeFallback()
                }
            }
            Sensor.TYPE_ACCELEROMETER -> {
                if (gravitySensor == null || !hasGravity) {
                    val alpha = 0.82f
                    if (!hasGravity) {
                        System.arraycopy(event.values, 0, gravity, 0, 3)
                        hasGravity = true
                    } else {
                        gravity[0] = alpha * gravity[0] + (1f - alpha) * event.values[0]
                        gravity[1] = alpha * gravity[1] + (1f - alpha) * event.values[1]
                        gravity[2] = alpha * gravity[2] + (1f - alpha) * event.values[2]
                    }
                }
                if (System.currentTimeMillis() - lastRotationVectorMillis > 350L) {
                    computeFallback()
                }
            }
            Sensor.TYPE_MAGNETIC_FIELD -> {
                val rawFieldUt = kotlin.math.sqrt(
                    event.values[0] * event.values[0] +
                        event.values[1] * event.values[1] +
                        event.values[2] * event.values[2]
                )
                smoothedFieldUt = if (smoothedFieldUt <= 0.1f) rawFieldUt else smoothedFieldUt * 0.85f + rawFieldUt * 0.15f
                val interference = smoothedFieldUt > 72f || (smoothedFieldUt in 0.5f..18f)

                val alpha = 0.80f
                if (!hasGeo) {
                    System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                    hasGeo = true
                } else {
                    geomagnetic[0] = alpha * geomagnetic[0] + (1f - alpha) * event.values[0]
                    geomagnetic[1] = alpha * geomagnetic[1] + (1f - alpha) * event.values[1]
                    geomagnetic[2] = alpha * geomagnetic[2] + (1f - alpha) * event.values[2]
                }
                _state.value = _state.value.copy(
                    magneticFieldMicroTesla = smoothedFieldUt,
                    magneticInterference = interference
                )
                if (System.currentTimeMillis() - lastRotationVectorMillis > 350L) {
                    computeFallback()
                }
            }
            Sensor.TYPE_ORIENTATION -> {
                val now = System.currentTimeMillis()
                if (now - lastRotationVectorMillis > 600L && now - lastAccelMagMillis > 600L && event.values.isNotEmpty()) {
                    val rawHeading = event.values[0]
                    val pitchDeg = event.values.getOrNull(1)?.let { -it } ?: 0f
                    val rollDeg = event.values.getOrNull(2) ?: 0f
                    if (!rawHeading.isNaN()) {
                        updateAzimuth(rawHeading + declinationDegrees, pitchDeg, rollDeg, "Orientation")
                    }
                }
            }
        }
    }

    private fun computeFallback() {
        if (!hasGravity || !hasGeo) return
        val magMag = geomagnetic[0] * geomagnetic[0] + geomagnetic[1] * geomagnetic[1] + geomagnetic[2] * geomagnetic[2]
        if (magMag < 1e-4f) return
        if (SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
            val azimuth = extractTiltCompensatedAzimuth(rotationMatrix)
            if (!azimuth.isNaN()) {
                lastAccelMagMillis = System.currentTimeMillis()
                val (pitchDeg, rollDeg) = extractPitchRoll(rotationMatrix)
                updateAzimuth(azimuth + declinationDegrees, pitchDeg, rollDeg, "Magnetometer")
            }
        }
    }

    private fun extractPitchRoll(rawMatrix: FloatArray): Pair<Float, Float> {
        SensorManager.getOrientation(rawMatrix, rawTiltAngles)
        val pitch = Math.toDegrees(rawTiltAngles[1].toDouble()).toFloat().takeIf { !it.isNaN() } ?: 0f
        val roll = Math.toDegrees(rawTiltAngles[2].toDouble()).toFloat().takeIf { !it.isNaN() } ?: 0f
        return pitch to roll
    }

    private fun extractTiltCompensatedAzimuth(rawMatrix: FloatArray): Float {
        val displayRot = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                context.display?.rotation ?: Surface.ROTATION_0
            } else {
                @Suppress("DEPRECATION")
                (context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager)?.defaultDisplay?.rotation ?: Surface.ROTATION_0
            }
        }.getOrDefault(Surface.ROTATION_0)

        // Hysteresis prevents abrupt 180-degree heading flips during normal handheld tilting (~30-55 deg)
        val absZ = abs(rawMatrix[8])
        if (!isUprightMode && absZ < 0.38f) {
            isUprightMode = true
        } else if (isUprightMode && absZ > 0.56f) {
            isUprightMode = false
        }

        val (axisX, axisY) = if (isUprightMode) {
            when (displayRot) {
                Surface.ROTATION_90 -> SensorManager.AXIS_Z to SensorManager.AXIS_MINUS_X
                Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_Z
                Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Z to SensorManager.AXIS_X
                else -> SensorManager.AXIS_X to SensorManager.AXIS_Z
            }
        } else {
            when (displayRot) {
                Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
            }
        }

        SensorManager.remapCoordinateSystem(rawMatrix, axisX, axisY, remappedMatrix)
        SensorManager.getOrientation(remappedMatrix, orientationAngles)
        val rawRad = orientationAngles[0].toDouble()
        if (rawRad.isNaN()) return Float.NaN
        return ((Math.toDegrees(rawRad) + 360.0) % 360.0).toFloat()
    }

    private fun updateAzimuth(rawTrueNorthDeg: Float, pitchDeg: Float, rollDeg: Float, source: String) {
        val normalized = ((rawTrueNorthDeg % 360f) + 360f) % 360f
        if (!hasSmoothedInit) {
            smoothedAzimuth = normalized
            smoothedPitch = pitchDeg
            smoothedRoll = rollDeg
            hasSmoothedInit = true
        } else {
            val diff = ((normalized - smoothedAzimuth + 540f) % 360f) - 180f
            smoothedAzimuth = (smoothedAzimuth + diff * 0.22f + 360f) % 360f
            smoothedPitch += (pitchDeg - smoothedPitch) * 0.25f
            smoothedRoll += (rollDeg - smoothedRoll) * 0.25f
        }
        _state.value = _state.value.copy(
            azimuthDegrees = smoothedAzimuth.roundToInt().toFloat(),
            pitchDegrees = smoothedPitch,
            rollDegrees = smoothedRoll,
            magneticFieldMicroTesla = smoothedFieldUt,
            sensorAvailable = true,
            hasLiveReading = true,
            declinationDeg = declinationDegrees,
            sensorSource = source
        )
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        if (sensor?.type == Sensor.TYPE_MAGNETIC_FIELD || sensor?.type == Sensor.TYPE_ROTATION_VECTOR) {
            _state.value = _state.value.copy(accuracy = accuracy)
        }
    }
}

data class ResolvedLocation(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String = TimeZone.getDefault().id,
    val isApproximateNetwork: Boolean = false,
    val altitudeMeters: Double = 0.0,
    val countryCode: String? = null
)

sealed interface LocationFetchResult {
    data class Success(val location: ResolvedLocation) : LocationFetchResult
    data object PermissionMissing : LocationFetchResult
    data object LocationServicesDisabled : LocationFetchResult
    data object Unavailable : LocationFetchResult
}

object LocationHelper {
    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(7, TimeUnit.SECONDS)
            .build()
    }

    fun hasFineLocationPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    fun hasCoarseLocationPermission(context: Context): Boolean =
        hasFineLocationPermission(context) ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    fun isLocationEnabled(context: Context): Boolean {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return false
        return runCatching { LocationManagerCompat.isLocationEnabled(lm) }.getOrDefault(false)
    }

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentOrLastLocation(context: Context): LocationFetchResult {
        if (!hasCoarseLocationPermission(context)) return LocationFetchResult.PermissionMissing
        if (!isLocationEnabled(context)) return LocationFetchResult.LocationServicesDisabled

        val hasFine = hasFineLocationPermission(context)
        val client = LocationServices.getFusedLocationProviderClient(context)

        // 1. Try fresh Play Services Fused High-Accuracy GPS (works offline via satellites in any village!)
        val cts = CancellationTokenSource()
        val priority = if (hasFine) Priority.PRIORITY_HIGH_ACCURACY else Priority.PRIORITY_BALANCED_POWER_ACCURACY
        val fusedFresh: Location? = withTimeoutOrNull(5500L) {
            suspendCancellableCoroutine { cont ->
                cont.invokeOnCancellation { cts.cancel() }
                runCatching {
                    client.getCurrentLocation(priority, cts.token)
                        .addOnSuccessListener { if (cont.isActive) cont.resume(it) }
                        .addOnFailureListener { if (cont.isActive) cont.resume(null) }
                }.onFailure {
                    if (cont.isActive) cont.resume(null)
                }
            }
        }

        // 2. Try native Android LocationManager (GPS satellite first when fine permission granted!)
        val nativeFresh: Location? = fusedFresh ?: requestNativeCurrentLocation(context, hasFine)

        // 3. Fallback to cached fused lastLocation or LocationManager lastKnownLocation
        val cachedLocation: Location? = nativeFresh
            ?: withTimeoutOrNull(2000L) {
                suspendCancellableCoroutine { cont ->
                    runCatching {
                        client.lastLocation
                            .addOnSuccessListener { if (cont.isActive) cont.resume(it) }
                            .addOnFailureListener { if (cont.isActive) cont.resume(null) }
                    }.onFailure { if (cont.isActive) cont.resume(null) }
                }
            }
            ?: readLocationManagerFallback(context)

        if (cachedLocation != null) {
            val (resolvedLabel, countryCode) = reverseGeocodeDetails(
                context,
                cachedLocation.latitude,
                cachedLocation.longitude
            )
            val altitude = if (cachedLocation.hasAltitude()) cachedLocation.altitude.coerceAtLeast(0.0) else 0.0
            return LocationFetchResult.Success(
                ResolvedLocation(
                    name = resolvedLabel,
                    latitude = cachedLocation.latitude,
                    longitude = cachedLocation.longitude,
                    timeZoneId = TimeZone.getDefault().id,
                    isApproximateNetwork = false,
                    altitudeMeters = altitude,
                    countryCode = countryCode
                )
            )
        }

        // 4. Online coarse city fallback when GPS/PlayServices returned null
        val networkCoarse = fetchNetworkCityFallback()
        if (networkCoarse != null) {
            return LocationFetchResult.Success(networkCoarse)
        }

        return LocationFetchResult.Unavailable
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestNativeCurrentLocation(context: Context, preferGps: Boolean): Location? {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val orderedProviders = if (preferGps) {
            listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
        } else {
            listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER)
        }
        val providersToTry = orderedProviders.filter { p -> runCatching { lm.isProviderEnabled(p) }.getOrDefault(false) }

        for (provider in providersToTry) {
            val loc = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val cs = CancellationSignal()
                withTimeoutOrNull(4500L) {
                    suspendCancellableCoroutine<Location?> { cont ->
                        cont.invokeOnCancellation { cs.cancel() }
                        runCatching {
                            lm.getCurrentLocation(
                                provider,
                                cs,
                                ContextCompat.getMainExecutor(context)
                            ) { location ->
                                if (cont.isActive) cont.resume(location)
                            }
                        }.onFailure {
                            if (cont.isActive) cont.resume(null)
                        }
                    }
                }
            } else {
                withTimeoutOrNull(4500L) {
                    suspendCancellableCoroutine<Location?> { cont ->
                        val listener = object : LocationListener {
                            override fun onLocationChanged(location: Location) {
                                lm.removeUpdates(this)
                                if (cont.isActive) cont.resume(location)
                            }
                            override fun onProviderDisabled(provider: String) {}
                            override fun onProviderEnabled(provider: String) {}
                        }
                        cont.invokeOnCancellation { runCatching { lm.removeUpdates(listener) } }
                        runCatching {
                            lm.requestLocationUpdates(provider, 0L, 0f, listener, Looper.getMainLooper())
                        }.onFailure {
                            if (cont.isActive) cont.resume(null)
                        }
                    }
                }
            }
            if (loc != null) return loc
        }
        return null
    }

    suspend fun fetchLastKnownLocation(context: Context): ResolvedLocation? =
        (fetchCurrentOrLastLocation(context) as? LocationFetchResult.Success)?.location

    @SuppressLint("MissingPermission")
    private fun readLocationManagerFallback(context: Context): Location? {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val providers = runCatching { lm.getProviders(true) }.getOrDefault(emptyList())
        var best: Location? = null
        for (provider in providers) {
            val candidate = runCatching { lm.getLastKnownLocation(provider) }.getOrNull() ?: continue
            if (best == null || candidate.time > best.time) {
                best = candidate
            }
        }
        return best
    }

    private suspend fun fetchNetworkCityFallback(): ResolvedLocation? = null

    private suspend fun reverseGeocodeDetails(
        context: Context,
        lat: Double,
        lon: Double
    ): Pair<String, String?> = withContext(Dispatchers.IO) {
        val fromPlatform = runCatching {
            @Suppress("DEPRECATION")
            val list = Geocoder(context, Locale.getDefault()).getFromLocation(lat, lon, 1)
            val addr = list?.firstOrNull()
            val villageOrLocality = listOfNotNull(
                addr?.subLocality?.takeIf { it.isNotBlank() },
                addr?.locality?.takeIf { it.isNotBlank() },
                addr?.subAdminArea?.takeIf { it.isNotBlank() },
                addr?.adminArea?.takeIf { it.isNotBlank() }
            ).distinct().take(2)
            val label = (villageOrLocality + listOfNotNull(addr?.countryName?.takeIf { it.isNotBlank() }))
                .distinct()
                .joinToString(", ")
            if (label.isNotBlank()) label to addr?.countryCode else null
        }.getOrNull()
        if (fromPlatform != null) return@withContext fromPlatform

        // 100% Built-In Offline nearest-city & coordinate labeler — works offline in any village!
        val nearest = PrayerCalculator.findNearestCity(lat, lon)
        val dLat = nearest.latitude - lat
        val dLon = nearest.longitude - lon
        val label = if (dLat * dLat + dLon * dLon <= 4.0) {
            "Near ${nearest.name}"
        } else {
            "GPS %.4f, %.4f".format(Locale.US, lat, lon)
        }
        label to null
    }

    /**
     * 100% Built-In Offline City Search across 120+ global cities (zero network dependency).
     */
    suspend fun searchCityOnline(query: String): List<CityPreset> = withContext(Dispatchers.Default) {
        PrayerCalculator.searchCitiesOffline(query, limit = 15)
    }
}
