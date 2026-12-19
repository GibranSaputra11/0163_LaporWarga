package com.example.laporwarga.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object DateFormatter {

    private val indonesianLocale = Locale.forLanguageTag("id-ID")

    private val isoFormats = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        "yyyy-MM-dd HH:mm:ss"
    )

    private fun parseDate(raw: String): Date? {
        if (raw.isBlank()) return null
        for (pattern in isoFormats) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.US).apply {
                    if (pattern.endsWith("'Z'")) {
                        timeZone = TimeZone.getTimeZone("UTC")
                    }
                }
                val parsed = sdf.parse(raw)
                if (parsed != null) return parsed
            } catch (_: Exception) {
                // Coba pola berikutnya
            }
        }
        return null
    }

    fun formatWaktuRingkas(isoString: String): String {
        val date = parseDate(isoString) ?: return "-"
        val diffMillis = System.currentTimeMillis() - date.time
        val diffMinutes = diffMillis / 60_000
        val diffHours = diffMinutes / 60
        val diffDays = diffHours / 24

        return when {
            diffMinutes < 1 -> "Baru saja"
            diffMinutes < 60 -> "$diffMinutes mnt lalu"
            diffHours < 24 -> "$diffHours jam lalu"
            diffDays < 7 -> "$diffDays hari lalu"
            else -> {
                val out = SimpleDateFormat("dd MMM yyyy", indonesianLocale)
                out.format(date)
            }
        }
    }

    fun formatTanggalLengkap(isoString: String): String {
        val date = parseDate(isoString) ?: return "-"
        val out = SimpleDateFormat("dd MMM yyyy, HH:mm", indonesianLocale)
        return "${out.format(date)} WIB"
    }

    fun formatJamChat(isoString: String): String {
        val date = parseDate(isoString) ?: return ""
        val out = SimpleDateFormat("HH:mm", indonesianLocale)
        return out.format(date)
    }

    fun sapaanWaktuSekarang(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 4..10 -> "Selamat pagi,"
            in 11..14 -> "Selamat siang,"
            in 15..18 -> "Selamat sore,"
            else -> "Selamat malam,"
        }
    }
}
