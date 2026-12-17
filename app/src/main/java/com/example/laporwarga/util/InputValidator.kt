package com.example.laporwarga.util

object InputValidator {
    private val EMAIL_REGEX = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
    private val PHONE_ID_REGEX = Regex("^(08|628)\\d{8,13}$")
    private val USERNAME_REGEX = Regex("^[a-zA-Z0-9 .']+$")
    private val HAS_LETTER_REGEX = Regex("[a-zA-Z]")
    private val ALAMAT_REGEX = Regex("^[a-zA-Z0-9 ,./-]+$")
    private val JUDUL_REGEX = Regex("^[a-zA-Z0-9 ,./()-]+$")
    private val LOKASI_REGEX = Regex("^[a-zA-Z0-9 ,./()-]+$")
    private val DESKRIPSI_REGEX = Regex("^[a-zA-Z0-9\\s.,!?/():;'\"-]+$")
    private val FORBIDDEN_CHAT_REGEX = Regex("[<>]|[\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F\\x7F]")

    private fun countWordsWithLetter(text: String): Int {
        return text.trim()
            .split(Regex("\\s+"))
            .count { HAS_LETTER_REGEX.containsMatchIn(it) }
    }

    fun validateUsername(raw: String): String? {
        val value = raw.trim()
        return when {
            value.isEmpty() -> "Username wajib diisi"
            value.length < 3 || value.length > 30 -> "Username harus 3–30 karakter"
            !USERNAME_REGEX.matches(value) || !HAS_LETTER_REGEX.containsMatchIn(value) ->
                "Username hanya boleh huruf, angka, spasi, titik, atau petik tunggal"
            else -> null
        }
    }

    fun validateEmail(raw: String): String? {
        val value = raw.trim().lowercase()
        return when {
            value.isEmpty() -> "Email wajib diisi"
            value.length > 255 || !EMAIL_REGEX.matches(value) -> "Format email tidak valid"
            else -> null
        }
    }

    fun validateNoTelepon(raw: String): String? {
        val value = raw.trim()
        return when {
            value.isEmpty() -> "Nomor telepon wajib diisi"
            !value.all { it.isDigit() } -> "Nomor telepon hanya boleh berisi angka"
            value.length < 10 || value.length > 15 -> "Nomor telepon harus 10–15 digit"
            !PHONE_ID_REGEX.matches(value) -> "Nomor HP Indonesia harus diawali 08 atau 628"
            else -> null
        }
    }

    fun validateAlamat(raw: String): String? {
        val value = raw.trim()
        return when {
            value.isEmpty() -> "Alamat wajib diisi"
            value.length < 5 || value.length > 100 -> "Alamat harus 5–100 karakter"
            !ALAMAT_REGEX.matches(value) || !HAS_LETTER_REGEX.containsMatchIn(value) ->
                "Alamat mengandung simbol yang tidak diizinkan"
            else -> null
        }
    }

    fun validatePassword(raw: String): String? {
        return when {
            raw.isBlank() -> "Kata sandi wajib diisi"
            raw.length < 8 -> "Kata sandi minimal 8 karakter"
            raw.length > 64 -> "Kata sandi maksimal 64 karakter"
            else -> null
        }
    }

    fun validateLoginPassword(raw: String): String? {
        return if (raw.isBlank()) "Kata sandi wajib diisi" else null
    }

    fun validateJudul(raw: String): String? {
        val value = raw.trim()
        return when {
            value.isEmpty() -> "Judul laporan wajib diisi"
            value.length < 5 || value.length > 100 -> "Judul laporan harus 5–100 karakter"
            !JUDUL_REGEX.matches(value) || !HAS_LETTER_REGEX.containsMatchIn(value) ->
                "Judul tidak boleh mengandung simbol aneh"
            countWordsWithLetter(value) < 2 -> "Judul minimal terdiri dari 2 kata yang jelas"
            else -> null
        }
    }

    fun validatePatokanLokasi(raw: String): String? {
        val value = raw.trim()
        return when {
            value.isEmpty() -> "Patokan lokasi wajib diisi"
            value.length < 5 || value.length > 100 -> "Patokan lokasi harus 5–100 karakter"
            !LOKASI_REGEX.matches(value) || !HAS_LETTER_REGEX.containsMatchIn(value) ->
                "Patokan lokasi mengandung simbol yang tidak diizinkan"
            else -> null
        }
    }

    fun validateDeskripsi(raw: String, label: String = "Deskripsi masalah"): String? {
        val value = raw.trim()
        return when {
            value.isEmpty() -> "$label wajib diisi"
            value.length < 5 || value.length > 300 -> "$label harus 5–300 karakter"
            !DESKRIPSI_REGEX.matches(value) || !HAS_LETTER_REGEX.containsMatchIn(value) ->
                "$label mengandung simbol yang tidak diperbolehkan"
            countWordsWithLetter(value) < 2 -> "$label minimal terdiri dari 2 kata"
            else -> null
        }
    }

    fun validateKomentar(raw: String): String? {
        val value = raw.trim()
        return when {
            value.isEmpty() -> "Komentar tidak boleh kosong"
            value.length > 300 -> "Komentar maksimal 300 karakter"
            FORBIDDEN_CHAT_REGEX.containsMatchIn(value) ->
                "Komentar mengandung karakter yang tidak diperbolehkan"
            else -> null
        }
    }
}
