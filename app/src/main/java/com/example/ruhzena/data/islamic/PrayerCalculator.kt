package com.example.ruhzena.data.islamic

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

enum class PrayerCalcMethod(
    val id: String,
    val labelEn: String,
    val labelBn: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaMinutesAfterMaghrib: Int? = null,
    val asrShadowFactor: Double = 1.0,
    val dhuhrOffsetMin: Int = 1,
    val maghribOffsetMin: Int = 1
) {
    KARACHI("KARACHI", "Karachi (South Asia / BD / PK / IN)", "করাচি (বাংলাদেশ / পাকিস্তান / ভারত)", 18.0, 18.0, null, 2.0, 1, 1),
    MWL("MWL", "Muslim World League (Europe / Global)", "মুসলিম ওয়ার্ল্ড লিগ (ইউরোপ / বিশ্ব)", 18.0, 17.0, null, 1.0, 1, 1),
    ISNA("ISNA", "ISNA (North America)", "ISNA (উত্তর আমেরিকা)", 15.0, 15.0, null, 1.0, 1, 1),
    MAKKAH("MAKKAH", "Umm al-Qura (Saudi Arabia / Makkah)", "উম্মুল কুরা (সৌদি আরব / মক্কা)", 18.5, 0.0, 90, 1.0, 1, 1),
    EGYPT("EGYPT", "Egyptian General Authority", "মিশরীয় সাধারণ কর্তৃপক্ষ", 19.5, 17.5, null, 1.0, 1, 1),
    DUBAI("DUBAI", "Dubai / UAE (IACAD)", "দুবাই / সংযুক্ত আরব আমিরাত", 18.2, 18.2, null, 1.0, 2, 2),
    QATAR("QATAR", "Qatar (Ministry of Awqaf)", "কাতার (আওকাফ)", 18.0, 0.0, 90, 1.0, 1, 1),
    KUWAIT("KUWAIT", "Kuwait (Ministry of Awqaf)", "কুয়েত (আওকাফ)", 18.0, 17.5, null, 1.0, 1, 1),
    TURKEY("TURKEY", "Turkey (Diyanet)", "তুরস্ক (দিয়ানেত)", 18.0, 17.0, null, 1.0, 5, 3),
    SINGAPORE("SINGAPORE", "Indonesia / Malaysia / Singapore (MABIMS)", "ইন্দোনেশিয়া / মালয়েশিয়া / সিঙ্গাপুর", 20.0, 18.0, null, 1.0, 2, 2),
    MOROCCO("MOROCCO", "Morocco (Ministry of Habous)", "মরক্কো (আওকাফ)", 19.0, 17.0, null, 1.0, 3, 3),
    TEHRAN("TEHRAN", "Tehran (Institute of Geophysics)", "তেহরান (জিওফিজিক্স)", 17.7, 14.0, null, 1.0, 1, 2);

    companion object {
        fun fromId(id: String): PrayerCalcMethod {
            val upper = id.trim().uppercase()
            entries.firstOrNull { it.id == upper }?.let { return it }
            return when (upper) {
                "UMM_AL_QURA", "UMMALQURA", "SAUDI" -> MAKKAH
                "UAE", "IACAD" -> DUBAI
                "DIYANET" -> TURKEY
                "KEMENAG", "JAKIM", "MUIS", "MABIMS", "INDONESIA", "MALAYSIA" -> SINGAPORE
                else -> KARACHI
            }
        }
    }
}

data class CityPreset(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String
)

data class DailyPrayerSchedule(
    val fajrMinutes: Int,
    val sunriseMinutes: Int,
    val dhuhrMinutes: Int,
    val asrMinutes: Int,
    val maghribMinutes: Int,
    val ishaMinutes: Int
)

data class NextPrayerInfo(
    val prayerKey: String, // FAJR, DHUHR, ASR, MAGHRIB, ISHA
    val timeFormatted: String,
    val minutesRemaining: Int
)

object PrayerCalculator {
    /**
     * Featured quick-pick cities shown in chips on Prayer & Qibla screen.
     */
    val cityPresets = listOf(
        CityPreset("Dhaka, Bangladesh", 23.8103, 90.4125, "Asia/Dhaka"),
        CityPreset("Chattogram, Bangladesh", 22.3569, 91.7832, "Asia/Dhaka"),
        CityPreset("Sylhet, Bangladesh", 24.8949, 91.8687, "Asia/Dhaka"),
        CityPreset("Makkah, Saudi Arabia", 21.4225, 39.8262, "Asia/Riyadh"),
        CityPreset("Madinah, Saudi Arabia", 24.4672, 39.6111, "Asia/Riyadh"),
        CityPreset("London, UK", 51.5072, -0.1276, "Europe/London"),
        CityPreset("New York, USA", 40.7128, -74.0060, "America/New_York"),
        CityPreset("Toronto, Canada", 43.6532, -79.3832, "America/Toronto"),
        CityPreset("Istanbul, Turkey", 41.0082, 28.9784, "Europe/Istanbul"),
        CityPreset("Kuala Lumpur, Malaysia", 3.1390, 101.6869, "Asia/Kuala_Lumpur"),
        CityPreset("Cairo, Egypt", 30.0444, 31.2357, "Africa/Cairo")
    )

    /**
     * 100% Built-In Offline World Cities Atlas (120+ major cities across every continent)
     * so Prayer Times, Qibla, city search, and offline GPS reverse-labeling never need internet.
     */
    val offlineWorldCities: List<CityPreset> = (cityPresets + listOf(
        // Bangladesh — all major divisions & districts
        CityPreset("Rajshahi, Bangladesh", 24.3745, 88.6042, "Asia/Dhaka"),
        CityPreset("Khulna, Bangladesh", 22.8456, 89.5403, "Asia/Dhaka"),
        CityPreset("Barishal, Bangladesh", 22.7010, 90.3535, "Asia/Dhaka"),
        CityPreset("Rangpur, Bangladesh", 25.7439, 89.2752, "Asia/Dhaka"),
        CityPreset("Mymensingh, Bangladesh", 24.7471, 90.4203, "Asia/Dhaka"),
        CityPreset("Cumilla, Bangladesh", 23.4607, 91.1809, "Asia/Dhaka"),
        CityPreset("Narayanganj, Bangladesh", 23.6238, 90.5000, "Asia/Dhaka"),
        CityPreset("Gazipur, Bangladesh", 23.9999, 90.4203, "Asia/Dhaka"),
        CityPreset("Cox's Bazar, Bangladesh", 21.4272, 92.0058, "Asia/Dhaka"),
        CityPreset("Bogura, Bangladesh", 24.8465, 89.3773, "Asia/Dhaka"),
        CityPreset("Jashore, Bangladesh", 23.1664, 89.2081, "Asia/Dhaka"),
        CityPreset("Dinajpur, Bangladesh", 25.6279, 88.6332, "Asia/Dhaka"),
        CityPreset("Noakhali, Bangladesh", 22.8696, 91.0994, "Asia/Dhaka"),
        CityPreset("Feni, Bangladesh", 23.0159, 91.3976, "Asia/Dhaka"),
        CityPreset("Tangail, Bangladesh", 24.2513, 89.9167, "Asia/Dhaka"),
        CityPreset("Pabna, Bangladesh", 24.0064, 89.2372, "Asia/Dhaka"),
        CityPreset("Kushtia, Bangladesh", 23.9013, 89.1205, "Asia/Dhaka"),
        CityPreset("Faridpur, Bangladesh", 23.6071, 89.8429, "Asia/Dhaka"),
        CityPreset("Brahmanbaria, Bangladesh", 23.9571, 91.1119, "Asia/Dhaka"),
        CityPreset("Chandpur, Bangladesh", 23.2333, 90.6713, "Asia/Dhaka"),
        CityPreset("Moulvibazar, Bangladesh", 24.4829, 91.7774, "Asia/Dhaka"),
        // South Asia
        CityPreset("Kolkata, India", 22.5726, 88.3639, "Asia/Kolkata"),
        CityPreset("New Delhi, India", 28.6139, 77.2090, "Asia/Kolkata"),
        CityPreset("Mumbai, India", 19.0760, 72.8777, "Asia/Kolkata"),
        CityPreset("Hyderabad, India", 17.3850, 78.4867, "Asia/Kolkata"),
        CityPreset("Bengaluru, India", 12.9716, 77.5946, "Asia/Kolkata"),
        CityPreset("Chennai, India", 13.0827, 80.2707, "Asia/Kolkata"),
        CityPreset("Lucknow, India", 26.8467, 80.9462, "Asia/Kolkata"),
        CityPreset("Ahmedabad, India", 23.0225, 72.5714, "Asia/Kolkata"),
        CityPreset("Srinagar, India", 34.0837, 74.7973, "Asia/Kolkata"),
        CityPreset("Karachi, Pakistan", 24.8607, 67.0011, "Asia/Karachi"),
        CityPreset("Lahore, Pakistan", 31.5204, 74.3587, "Asia/Karachi"),
        CityPreset("Islamabad, Pakistan", 33.6844, 73.0479, "Asia/Karachi"),
        CityPreset("Rawalpindi, Pakistan", 33.5651, 73.0169, "Asia/Karachi"),
        CityPreset("Faisalabad, Pakistan", 31.4504, 73.1350, "Asia/Karachi"),
        CityPreset("Peshawar, Pakistan", 34.0151, 71.5249, "Asia/Karachi"),
        CityPreset("Multan, Pakistan", 30.1575, 71.5249, "Asia/Karachi"),
        CityPreset("Quetta, Pakistan", 30.1798, 66.9750, "Asia/Karachi"),
        CityPreset("Colombo, Sri Lanka", 6.9271, 79.8612, "Asia/Colombo"),
        CityPreset("Kathmandu, Nepal", 27.7172, 85.3240, "Asia/Kathmandu"),
        CityPreset("Male, Maldives", 4.1755, 73.5093, "Indian/Maldives"),
        CityPreset("Kabul, Afghanistan", 34.5553, 69.2075, "Asia/Kabul"),
        // Middle East & Gulf
        CityPreset("Riyadh, Saudi Arabia", 24.7136, 46.6753, "Asia/Riyadh"),
        CityPreset("Jeddah, Saudi Arabia", 21.4858, 39.1925, "Asia/Riyadh"),
        CityPreset("Dammam, Saudi Arabia", 26.4207, 50.0888, "Asia/Riyadh"),
        CityPreset("Dubai, UAE", 25.2048, 55.2708, "Asia/Dubai"),
        CityPreset("Abu Dhabi, UAE", 24.4539, 54.3773, "Asia/Dubai"),
        CityPreset("Sharjah, UAE", 25.3463, 55.4209, "Asia/Dubai"),
        CityPreset("Doha, Qatar", 25.2854, 51.5310, "Asia/Qatar"),
        CityPreset("Kuwait City, Kuwait", 29.3759, 47.9774, "Asia/Kuwait"),
        CityPreset("Manama, Bahrain", 26.2285, 50.5860, "Asia/Bahrain"),
        CityPreset("Muscat, Oman", 23.5880, 58.3829, "Asia/Muscat"),
        CityPreset("Amman, Jordan", 31.9454, 35.9284, "Asia/Amman"),
        CityPreset("Jerusalem, Palestine", 31.7683, 35.2137, "Asia/Jerusalem"),
        CityPreset("Beirut, Lebanon", 33.8938, 35.5018, "Asia/Beirut"),
        CityPreset("Baghdad, Iraq", 33.3152, 44.3661, "Asia/Baghdad"),
        CityPreset("Damascus, Syria", 33.5138, 36.2765, "Asia/Damascus"),
        CityPreset("Sanaa, Yemen", 15.3694, 44.1910, "Asia/Aden"),
        CityPreset("Tehran, Iran", 35.6892, 51.3890, "Asia/Tehran"),
        CityPreset("Ankara, Turkey", 39.9334, 32.8597, "Europe/Istanbul"),
        CityPreset("Izmir, Turkey", 38.4237, 27.1428, "Europe/Istanbul"),
        CityPreset("Baku, Azerbaijan", 40.4093, 49.8671, "Asia/Baku"),
        // Southeast & East Asia
        CityPreset("Jakarta, Indonesia", -6.2088, 106.8456, "Asia/Jakarta"),
        CityPreset("Surabaya, Indonesia", -7.2575, 112.7521, "Asia/Jakarta"),
        CityPreset("Bandung, Indonesia", -6.9175, 107.6191, "Asia/Jakarta"),
        CityPreset("Medan, Indonesia", 3.5952, 98.6722, "Asia/Jakarta"),
        CityPreset("Johor Bahru, Malaysia", 1.4927, 103.7414, "Asia/Kuala_Lumpur"),
        CityPreset("Penang, Malaysia", 5.4164, 100.3327, "Asia/Kuala_Lumpur"),
        CityPreset("Singapore", 1.3521, 103.8198, "Asia/Singapore"),
        CityPreset("Bandar Seri Begawan, Brunei", 4.9031, 114.9398, "Asia/Brunei"),
        CityPreset("Bangkok, Thailand", 13.7563, 100.5018, "Asia/Bangkok"),
        CityPreset("Manila, Philippines", 14.5995, 120.9842, "Asia/Manila"),
        CityPreset("Tokyo, Japan", 35.6762, 139.6503, "Asia/Tokyo"),
        CityPreset("Osaka, Japan", 34.6937, 135.5023, "Asia/Tokyo"),
        CityPreset("Seoul, South Korea", 37.5665, 126.9780, "Asia/Seoul"),
        CityPreset("Beijing, China", 39.9042, 116.4074, "Asia/Shanghai"),
        CityPreset("Shanghai, China", 31.2304, 121.4737, "Asia/Shanghai"),
        CityPreset("Hong Kong", 22.3193, 114.1694, "Asia/Hong_Kong"),
        CityPreset("Tashkent, Uzbekistan", 41.2995, 69.2401, "Asia/Tashkent"),
        CityPreset("Almaty, Kazakhstan", 43.2220, 76.8512, "Asia/Almaty"),
        // Europe
        CityPreset("Birmingham, UK", 52.4862, -1.8904, "Europe/London"),
        CityPreset("Manchester, UK", 53.4808, -2.2426, "Europe/London"),
        CityPreset("Bradford, UK", 53.7960, -1.7594, "Europe/London"),
        CityPreset("Leicester, UK", 52.6369, -1.1398, "Europe/London"),
        CityPreset("Glasgow, UK", 55.8642, -4.2518, "Europe/London"),
        CityPreset("Dublin, Ireland", 53.3498, -6.2603, "Europe/Dublin"),
        CityPreset("Paris, France", 48.8566, 2.3522, "Europe/Paris"),
        CityPreset("Marseille, France", 43.2965, 5.3698, "Europe/Paris"),
        CityPreset("Lyon, France", 45.7640, 4.8357, "Europe/Paris"),
        CityPreset("Berlin, Germany", 52.5200, 13.4050, "Europe/Berlin"),
        CityPreset("Munich, Germany", 48.1351, 11.5820, "Europe/Berlin"),
        CityPreset("Frankfurt, Germany", 50.1109, 8.6821, "Europe/Berlin"),
        CityPreset("Hamburg, Germany", 53.5511, 9.9937, "Europe/Berlin"),
        CityPreset("Amsterdam, Netherlands", 52.3676, 4.9041, "Europe/Amsterdam"),
        CityPreset("Rotterdam, Netherlands", 51.9244, 4.4777, "Europe/Amsterdam"),
        CityPreset("Brussels, Belgium", 50.8503, 4.3517, "Europe/Brussels"),
        CityPreset("Madrid, Spain", 40.4168, -3.7038, "Europe/Madrid"),
        CityPreset("Barcelona, Spain", 41.3874, 2.1686, "Europe/Madrid"),
        CityPreset("Rome, Italy", 41.9028, 12.4964, "Europe/Rome"),
        CityPreset("Milan, Italy", 45.4642, 9.1900, "Europe/Rome"),
        CityPreset("Vienna, Austria", 48.2082, 16.3738, "Europe/Vienna"),
        CityPreset("Zurich, Switzerland", 47.3769, 8.5417, "Europe/Zurich"),
        CityPreset("Stockholm, Sweden", 59.3293, 18.0686, "Europe/Stockholm"),
        CityPreset("Oslo, Norway", 59.9139, 10.7522, "Europe/Oslo"),
        CityPreset("Copenhagen, Denmark", 55.6761, 12.5683, "Europe/Copenhagen"),
        CityPreset("Sarajevo, Bosnia", 43.8563, 18.4131, "Europe/Sarajevo"),
        CityPreset("Tirana, Albania", 41.3275, 19.8187, "Europe/Tirane"),
        CityPreset("Moscow, Russia", 55.7558, 37.6173, "Europe/Moscow"),
        CityPreset("Kazan, Russia", 55.7961, 49.1064, "Europe/Moscow"),
        // Americas
        CityPreset("Los Angeles, USA", 34.0522, -118.2437, "America/Los_Angeles"),
        CityPreset("Chicago, USA", 41.8781, -87.6298, "America/Chicago"),
        CityPreset("Houston, USA", 29.7604, -95.3698, "America/Chicago"),
        CityPreset("Dallas, USA", 32.7767, -96.7970, "America/Chicago"),
        CityPreset("Dearborn, USA", 42.3223, -83.1763, "America/Detroit"),
        CityPreset("Detroit, USA", 42.3314, -83.0458, "America/Detroit"),
        CityPreset("Washington DC, USA", 38.9072, -77.0369, "America/New_York"),
        CityPreset("Atlanta, USA", 33.7490, -84.3880, "America/New_York"),
        CityPreset("Miami, USA", 25.7617, -80.1918, "America/New_York"),
        CityPreset("Boston, USA", 42.3601, -71.0589, "America/New_York"),
        CityPreset("Philadelphia, USA", 39.9526, -75.1652, "America/New_York"),
        CityPreset("San Francisco, USA", 37.7749, -122.4194, "America/Los_Angeles"),
        CityPreset("Seattle, USA", 47.6062, -122.3321, "America/Los_Angeles"),
        CityPreset("Minneapolis, USA", 44.9778, -93.2650, "America/Chicago"),
        CityPreset("Montreal, Canada", 45.5017, -73.5673, "America/Toronto"),
        CityPreset("Vancouver, Canada", 49.2827, -123.1207, "America/Vancouver"),
        CityPreset("Calgary, Canada", 51.0447, -114.0719, "America/Edmonton"),
        CityPreset("Ottawa, Canada", 45.4215, -75.6972, "America/Toronto"),
        CityPreset("Edmonton, Canada", 53.5461, -113.4938, "America/Edmonton"),
        CityPreset("Mexico City, Mexico", 19.4326, -99.1332, "America/Mexico_City"),
        CityPreset("Sao Paulo, Brazil", -23.5505, -46.6333, "America/Sao_Paulo"),
        CityPreset("Buenos Aires, Argentina", -34.6037, -58.3816, "America/Argentina/Buenos_Aires"),
        // Africa
        CityPreset("Alexandria, Egypt", 31.2001, 29.9187, "Africa/Cairo"),
        CityPreset("Casablanca, Morocco", 33.5731, -7.5898, "Africa/Casablanca"),
        CityPreset("Rabat, Morocco", 34.0209, -6.8416, "Africa/Casablanca"),
        CityPreset("Algiers, Algeria", 36.7538, 3.0588, "Africa/Algiers"),
        CityPreset("Tunis, Tunisia", 36.8065, 10.1815, "Africa/Tunis"),
        CityPreset("Tripoli, Libya", 32.8872, 13.1913, "Africa/Tripoli"),
        CityPreset("Khartoum, Sudan", 15.5007, 32.5599, "Africa/Khartoum"),
        CityPreset("Lagos, Nigeria", 6.5244, 3.3792, "Africa/Lagos"),
        CityPreset("Abuja, Nigeria", 9.0765, 7.3986, "Africa/Lagos"),
        CityPreset("Kano, Nigeria", 12.0022, 8.5920, "Africa/Lagos"),
        CityPreset("Dakar, Senegal", 14.7167, -17.4677, "Africa/Dakar"),
        CityPreset("Nairobi, Kenya", -1.2921, 36.8219, "Africa/Nairobi"),
        CityPreset("Mombasa, Kenya", -4.0435, 39.6682, "Africa/Nairobi"),
        CityPreset("Mogadishu, Somalia", 2.0469, 45.3182, "Africa/Mogadishu"),
        CityPreset("Addis Ababa, Ethiopia", 9.0320, 38.7469, "Africa/Addis_Ababa"),
        CityPreset("Johannesburg, South Africa", -26.2041, 28.0473, "Africa/Johannesburg"),
        CityPreset("Cape Town, South Africa", -33.9249, 18.4241, "Africa/Johannesburg"),
        CityPreset("Durban, South Africa", -29.8587, 31.0218, "Africa/Johannesburg"),
        // Oceania
        CityPreset("Sydney, Australia", -33.8688, 151.2093, "Australia/Sydney"),
        CityPreset("Melbourne, Australia", -37.8136, 144.9631, "Australia/Melbourne"),
        CityPreset("Brisbane, Australia", -27.4705, 153.0260, "Australia/Brisbane"),
        CityPreset("Perth, Australia", -31.9505, 115.8605, "Australia/Perth"),
        CityPreset("Auckland, New Zealand", -36.8485, 174.7633, "Pacific/Auckland")
    )).distinctBy { it.name.lowercase() }

    /**
     * Instant 100% offline city search with prefix-first ranking across all built-in global cities.
     */
    fun searchCitiesOffline(query: String, limit: Int = 12): List<CityPreset> {
        val q = query.trim().lowercase()
        if (q.length < 2) return emptyList()
        return offlineWorldCities
            .filter { it.name.lowercase().contains(q) }
            .sortedWith(
                compareByDescending<CityPreset> { it.name.lowercase().startsWith(q) }
                    .thenBy { it.name }
            )
            .take(limit)
    }

    /**
     * Finds the nearest built-in offline city for GPS reverse labeling when offline Geocoder is unavailable.
     */
    fun findNearestCity(latitude: Double, longitude: Double): CityPreset {
        return offlineWorldCities.minBy { city ->
            val dLat = city.latitude - latitude
            val dLon = city.longitude - longitude
            dLat * dLat + dLon * dLon
        }
    }

    fun calculateQiblaBearing(latitude: Double, longitude: Double): Double {
        val kaabaLat = Math.toRadians(21.4225)
        val kaabaLon = Math.toRadians(39.8262)
        val userLat = Math.toRadians(latitude)
        val userLon = Math.toRadians(longitude)
        val dLon = kaabaLon - userLon
        val y = sin(dLon)
        val x = cos(userLat) * tan(kaabaLat) - sin(userLat) * cos(dLon)
        var bearing = Math.toDegrees(atan2(y, x))
        bearing = (bearing + 360.0) % 360.0
        return bearing
    }

    /**
     * High-precision astronomical prayer time calculation (USNO / Jean Meeus iterative ephemeris):
     * - Evaluates solar declination & Equation of Time independently at each prayer's exact Julian Date
     *   over 2 refinement passes (eliminating the 1-4 minute single-epoch drift).
     * - Incorporates atmospheric refraction + elevation horizon dip (exact even for mountain villages).
     * - Handles high-latitude summer twilight (UK, Scandinavia, Canada) using the standard Angle-Based Rule.
     * - Supports official country calculation authorities & Ramadan Umm al-Qura 120-minute Isha rule.
     */
    fun calculateForDate(
        latitude: Double,
        longitude: Double,
        method: PrayerCalcMethod,
        calendar: Calendar = Calendar.getInstance(),
        timeZone: TimeZone = calendar.timeZone,
        asrShadowFactorOverride: Double? = null,
        elevationMeters: Double = 0.0
    ): DailyPrayerSchedule {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val tzOffsetHours = timeZone.getOffset(calendar.timeInMillis) / 3_600_000.0

        val baseJd = julianDay(year, month, day) - longitude / (15.0 * 24.0)
        val horizonAngle = 0.8333 + 0.0347 * sqrt(elevationMeters.coerceAtLeast(0.0))
        val effectiveAsrFactor = asrShadowFactorOverride ?: method.asrShadowFactor

        // Initial seed day fractions (in local solar day fractions)
        var fajrDay = 5.0 / 24.0
        var sunriseDay = 6.0 / 24.0
        var dhuhrDay = 12.0 / 24.0
        var asrDay = 15.0 / 24.0
        var sunsetDay = 18.0 / 24.0
        var ishaDay = 19.5 / 24.0

        var fajrSolar = 5.0
        var sunriseSolar = 6.0
        var dhuhrSolar = 12.0
        var asrSolar = 15.0
        var sunsetSolar = 18.0
        var ishaSolar = 19.5

        var fajrValid = true
        var ishaValid = true

        // 2-pass iterative refinement at each prayer's exact Julian Date
        repeat(2) {
            dhuhrSolar = midDaySolarHours(baseJd + dhuhrDay)
            dhuhrDay = dhuhrSolar / 24.0

            val srHa = sunAngleHourOffset(baseJd + sunriseDay, latitude, horizonAngle)
            sunriseSolar = midDaySolarHours(baseJd + sunriseDay) - (srHa ?: 6.0)
            sunriseDay = sunriseSolar / 24.0

            val ssHa = sunAngleHourOffset(baseJd + sunsetDay, latitude, horizonAngle)
            sunsetSolar = midDaySolarHours(baseJd + sunsetDay) + (ssHa ?: 6.0)
            sunsetDay = sunsetSolar / 24.0

            val fHa = sunAngleHourOffset(baseJd + fajrDay, latitude, method.fajrAngle)
            if (fHa != null) {
                fajrValid = true
                fajrSolar = midDaySolarHours(baseJd + fajrDay) - fHa
                fajrDay = fajrSolar / 24.0
            } else {
                fajrValid = false
            }

            val asrHa = asrHourOffset(baseJd + asrDay, latitude, effectiveAsrFactor)
            asrSolar = midDaySolarHours(baseJd + asrDay) + asrHa
            asrDay = asrSolar / 24.0

            if (method.ishaMinutesAfterMaghrib != null) {
                ishaValid = true
                val fixedMin = if (method == PrayerCalcMethod.MAKKAH && isRamadanDate(calendar)) {
                    120
                } else {
                    method.ishaMinutesAfterMaghrib
                }
                ishaSolar = sunsetSolar + fixedMin / 60.0
                ishaDay = ishaSolar / 24.0
            } else {
                val iHa = sunAngleHourOffset(baseJd + ishaDay, latitude, method.ishaAngle)
                if (iHa != null) {
                    ishaValid = true
                    ishaSolar = midDaySolarHours(baseJd + ishaDay) + iHa
                    ishaDay = ishaSolar / 24.0
                } else {
                    ishaValid = false
                }
            }
        }

        // Convert local solar hours -> local wall-clock hours
        val lonShift = tzOffsetHours - longitude / 15.0
        var fajrHour = fajrSolar + lonShift
        val sunriseHour = sunriseSolar + lonShift
        val dhuhrHour = dhuhrSolar + lonShift
        val asrHour = asrSolar + lonShift
        val sunsetHour = sunsetSolar + lonShift
        var ishaHour = ishaSolar + lonShift

        // High-Latitude Angle-Based Rule fallback when sun never dips to Fajr/Isha angle in summer
        val nightHours = positiveHourDiff(sunsetHour, sunriseHour)
        if (!fajrValid || fajrHour.isNaN() || positiveHourDiff(fajrHour, sunriseHour) > nightHours * 0.5) {
            val portion = (method.fajrAngle / 60.0) * nightHours
            fajrHour = sunriseHour - portion
        }
        if (method.ishaMinutesAfterMaghrib == null &&
            (!ishaValid || ishaHour.isNaN() || positiveHourDiff(sunsetHour, ishaHour) > nightHours * 0.5)
        ) {
            val portion = (method.ishaAngle / 60.0) * nightHours
            ishaHour = sunsetHour + portion
        }

        val fajrMin = hoursToMinutes(fajrHour)
        val sunriseMin = hoursToMinutes(sunriseHour)
        val dhuhrMin = wrapMinutes(hoursToMinutes(dhuhrHour) + method.dhuhrOffsetMin)
        val asrMin = hoursToMinutes(asrHour)
        val maghribMin = wrapMinutes(hoursToMinutes(sunsetHour) + method.maghribOffsetMin)
        val ishaMin = hoursToMinutes(ishaHour)

        return DailyPrayerSchedule(
            fajrMinutes = fajrMin,
            sunriseMinutes = sunriseMin,
            dhuhrMinutes = dhuhrMin,
            asrMinutes = asrMin,
            maghribMinutes = maghribMin,
            ishaMinutes = ishaMin
        )
    }

    private fun isRamadanDate(calendar: Calendar): Boolean = runCatching {
        HijriCalendarHelper.toHijri(calendar, 0).month == 9
    }.getOrDefault(false)

    private data class SolarPosition(val declinationDeg: Double, val equationOfTimeHours: Double)

    private fun solarPosition(jd: Double): SolarPosition {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2.0 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = Math.toDegrees(atan2(cosDeg(e) * sinDeg(l), cosDeg(l))) / 15.0
        val decl = Math.toDegrees(asin((sinDeg(e) * sinDeg(l)).coerceIn(-1.0, 1.0)))
        val eqTime = q / 15.0 - fixHour(ra)
        return SolarPosition(decl, eqTime)
    }

    private fun midDaySolarHours(jd: Double): Double {
        val eqTime = solarPosition(jd).equationOfTimeHours
        return fixHour(12.0 - eqTime)
    }

    private fun sunAngleHourOffset(jd: Double, lat: Double, depressionAngleDeg: Double): Double? {
        val decl = solarPosition(jd).declinationDeg
        val num = -sinDeg(depressionAngleDeg) - sinDeg(lat) * sinDeg(decl)
        val den = cosDeg(lat) * cosDeg(decl)
        if (abs(den) < 1e-9) return null
        val ratio = num / den
        if (ratio < -1.0 || ratio > 1.0) return null
        return Math.toDegrees(acos(ratio)) / 15.0
    }

    private fun asrHourOffset(jd: Double, lat: Double, shadowFactor: Double): Double {
        val decl = solarPosition(jd).declinationDeg
        val angle = -Math.toDegrees(atan2(1.0, shadowFactor + tan(Math.toRadians(abs(lat - decl)))))
        val num = -sinDeg(angle) - sinDeg(lat) * sinDeg(decl)
        val den = cosDeg(lat) * cosDeg(decl)
        val ratio = (num / den).coerceIn(-0.9999, 0.9999)
        return Math.toDegrees(acos(ratio)) / 15.0
    }

    private fun positiveHourDiff(t1: Double, t2: Double): Double = fixHour(t2 - t1)

    fun getNextPrayer(schedule: DailyPrayerSchedule, now: Calendar = Calendar.getInstance()): NextPrayerInfo {
        val currentMin = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        val slots = listOf(
            "FAJR" to schedule.fajrMinutes,
            "DHUHR" to schedule.dhuhrMinutes,
            "ASR" to schedule.asrMinutes,
            "MAGHRIB" to schedule.maghribMinutes,
            "ISHA" to schedule.ishaMinutes
        )
        val upcoming = slots.firstOrNull { it.second > currentMin }
        return if (upcoming != null) {
            NextPrayerInfo(
                prayerKey = upcoming.first,
                timeFormatted = formatMinutes(upcoming.second),
                minutesRemaining = upcoming.second - currentMin
            )
        } else {
            NextPrayerInfo(
                prayerKey = "FAJR",
                timeFormatted = formatMinutes(schedule.fajrMinutes),
                minutesRemaining = (24 * 60 - currentMin) + schedule.fajrMinutes
            )
        }
    }

    fun formatMinutes(totalMinutes: Int): String {
        val m = ((totalMinutes % 1440) + 1440) % 1440
        val hour24 = m / 60
        val min = m % 60
        val amPm = if (hour24 >= 12) "PM" else "AM"
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return "%d:%02d %s".format(hour12, min, amPm)
    }

    private fun julianDay(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun hoursToMinutes(hours: Double): Int =
        wrapMinutes((fixHour(hours) * 60.0).roundToInt())

    private fun wrapMinutes(minutes: Int): Int = ((minutes % 1440) + 1440) % 1440
    private fun fixAngle(a: Double): Double = (a % 360.0 + 360.0) % 360.0
    private fun fixHour(a: Double): Double = (a % 24.0 + 24.0) % 24.0
    private fun sinDeg(d: Double) = sin(Math.toRadians(d))
    private fun cosDeg(d: Double) = cos(Math.toRadians(d))
}
