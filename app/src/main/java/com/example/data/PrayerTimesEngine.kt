package com.example.data

import kotlin.math.*
import java.util.Calendar

data class CityInfo(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val timezoneHours: Double = 3.0 // Ethiopia is UTC+3
)

data class PrayerTime(
    val name: String,
    val time: String,
    val iconName: String
)

object PrayerTimesEngine {
    
    val cities = listOf(
        CityInfo("Addis Ababa", 9.03, 38.74),
        CityInfo("Adama", 8.54, 39.27),
        CityInfo("Jimma", 7.67, 36.83),
        CityInfo("Harar", 9.31, 42.12),
        CityInfo("Dire Dawa", 9.59, 41.86),
        CityInfo("Bahir Dar", 11.59, 37.39)
    )

    fun calculateQiblaDirection(city: CityInfo): Double {
        // Makkah coordinates
        val latMakkah = 21.4225 * PI / 180.0
        val lonMakkah = 39.8262 * PI / 180.0
        val latCity = city.latitude * PI / 180.0
        val lonCity = city.longitude * PI / 180.0

        val dLon = lonMakkah - lonCity

        val y = sin(dLon)
        val x = cos(latCity) * tan(latMakkah) - sin(latCity) * cos(dLon)
        var qiblaRad = atan2(y, x)
        var qiblaDeg = qiblaRad * 180.0 / PI
        
        // Normalize to [0...360]
        qiblaDeg = (qiblaDeg + 360.0) % 360.0
        return qiblaDeg
    }

    fun calculateDistanceToMakkah(city: CityInfo): Int {
        val r = 6371.0 // Earth radius in km
        val latMakkah = 21.4225 * PI / 180.0
        val lonMakkah = 39.8262 * PI / 180.0
        val latCity = city.latitude * PI / 180.0
        val lonCity = city.longitude * PI / 180.0

        val dLat = latMakkah - latCity
        val dLon = lonMakkah - lonCity

        val a = sin(dLat / 2.0).pow(2) + cos(latCity) * cos(latMakkah) * sin(dLon / 2.0).pow(2)
        val c = 2.0 * atan2(sqrt(a), sqrt(1.0 - a))
        return (r * c).toInt()
    }

    fun getPrayerTimesForDate(city: CityInfo, calendar: Calendar = Calendar.getInstance()): List<PrayerTime> {
        val julianDay = getJulianDay(calendar)
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
        
        // Approximate calculation using day of year for seasonal variances
        val declination = 0.409 * sin(2.0 * PI * (284.0 + dayOfYear) / 365.0)
        
        // Equation of time approximation (minutes)
        val b = 2.0 * PI * (dayOfYear - 81.0) / 364.0
        val equationOfTime = 9.87 * sin(2.0 * b) - 7.53 * cos(b) - 1.5 * sin(b)

        // Solar Noon in UTC hours
        // solar_noon = 12 - long_hours - eq_time_hours
        val longitudeHours = city.longitude / 15.0
        val solarNoonUtc = 12.0 - longitudeHours - (equationOfTime / 60.0)
        val solarNoonLocal = solarNoonUtc + city.timezoneHours

        // Compute Fajr (Sun at -18 degrees)
        val cosH_fajr = (sin(-18.0 * PI / 180.0) - sin(city.latitude * PI / 180.0) * sin(declination)) / 
                        (cos(city.latitude * PI / 180.0) * cos(declination))
        var hFajr = if (cosH_fajr in -1.0..1.0) acos(cosH_fajr) * 180.0 / PI else 90.0
        val fajrTime = solarNoonLocal - (hFajr / 15.0)

        // Dhuhr is Solar Noon plus simple offset
        val dhuhrTime = solarNoonLocal

        // Asr (Shafi'i: shadow ratio = 1)
        val g = tan(abs(city.latitude - declination * 180.0 / PI) * PI / 180.0)
        val cosH_asr = (sin(atan(1.0 + g)) - sin(city.latitude * PI / 180.0) * sin(declination)) /
                       (cos(city.latitude * PI / 180.0) * cos(declination))
        var hAsr = if (cosH_asr in -1.0..1.0) acos(cosH_asr) * 180.0 / PI else 60.0
        val asrTime = solarNoonLocal + (hAsr / 15.0)

        // Maghrib (Sun at -0.83 degrees)
        val cosH_maghrib = (sin(-0.833 * PI / 180.0) - sin(city.latitude * PI / 180.0) * sin(declination)) / 
                           (cos(city.latitude * PI / 180.0) * cos(declination))
        var hMaghrib = if (cosH_maghrib in -1.0..1.0) acos(cosH_maghrib) * 180.0 / PI else 90.0
        val maghribTime = solarNoonLocal + (hMaghrib / 15.0)

        // Isha (Sun at -17 or -18 degrees)
        val cosH_isha = (sin(-17.0 * PI / 180.0) - sin(city.latitude * PI / 180.0) * sin(declination)) / 
                        (cos(city.latitude * PI / 180.0) * cos(declination))
        var hIsha = if (cosH_isha in -1.0..1.0) acos(cosH_isha) * 180.0 / PI else 90.0
        val ishaTime = solarNoonLocal + (hIsha / 15.0)

        return listOf(
            PrayerTime("Fajr", formatTime(fajrTime), "WbSunny"),
            PrayerTime("Dhuhr", formatTime(dhuhrTime), "WbCloudy"),
            PrayerTime("Asr", formatTime(asrTime), "FilterDrama"),
            PrayerTime("Maghrib", formatTime(maghribTime), "NightsStay"),
            PrayerTime("Isha", formatTime(ishaTime), "Brightness3")
        )
    }

    private fun getJulianDay(calendar: Calendar): Double {
        var year = calendar.get(Calendar.YEAR)
        var month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        if (month <= 2) {
            year -= 1
            month += 12
        }
        val a = floor(year / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (year + 4716.0)) + floor(30.6001 * (month + 1)) + day + b - 1524.5
    }

    private fun formatTime(hours: Double): String {
        var normalized = (hours + 24.0) % 24.0
        val h = normalized.toInt()
        val m = ((normalized - h) * 60.0).roundToInt()
        val adjustedH = if (m >= 60) h + 1 else h
        val adjustedM = if (m >= 60) 0 else m
        return String.format("%02d:%02d", adjustedH % 24, adjustedM)
    }
}
