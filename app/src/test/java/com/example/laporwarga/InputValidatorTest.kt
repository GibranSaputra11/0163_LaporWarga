package com.example.laporwarga

import com.example.laporwarga.util.InputValidator
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class InputValidatorTest {

    @Test
    fun validateNoTelepon_menerimaNomorIndonesiaValid() {
        assertNull(InputValidator.validateNoTelepon("081234567890"))
        assertNull(InputValidator.validateNoTelepon("6281234567890"))
    }

    @Test
    fun validateNoTelepon_menolakFormatTidakValid() {
        assertNotNull(InputValidator.validateNoTelepon("081234"))
        assertNotNull(InputValidator.validateNoTelepon("071234567890"))
        assertNotNull(InputValidator.validateNoTelepon("0812-3456-789"))
        assertNotNull(InputValidator.validateNoTelepon(""))
    }

    @Test
    fun validateUsername_menolakSimbolAnehDanTerlaluPendek() {
        assertNull(InputValidator.validateUsername("Budi Santoso"))
        assertNull(InputValidator.validateUsername("Pak Dukuh"))
        assertNotNull(InputValidator.validateUsername("ab"))
        assertNotNull(InputValidator.validateUsername("Budi@#\$"))
        assertNotNull(InputValidator.validateUsername("12345"))
    }

    @Test
    fun validateJudul_mewajibkanMinimalDuaKataTanpaSimbolAneh() {
        assertNull(InputValidator.validateJudul("Lampu jalan mati di pertigaan"))
        assertNotNull(InputValidator.validateJudul("Banjir"))
        assertNotNull(InputValidator.validateJudul("Jalan rusak <script>"))
        assertNotNull(InputValidator.validateJudul("123 456"))
    }

    @Test
    fun validateDeskripsi_mewajibkanMinimalDuaKataDanKarakterAman() {
        assertNull(InputValidator.validateDeskripsi("Saluran air tersumbat sampah sejak hujan semalam."))
        assertNull(
            InputValidator.validateDeskripsi(
                "Petugas dusun akan meninjau lokasi besok pagi.",
                "Catatan tindak lanjut"
            )
        )
        assertNotNull(InputValidator.validateDeskripsi("Rusak"))
        assertNotNull(InputValidator.validateDeskripsi("Ada <b>tag</b> html"))
    }

    @Test
    fun validateKomentar_mengizinkanTeksNaturalNamunMenolakTagHtml() {
        assertNull(InputValidator.validateKomentar("Setuju pak, kemarin sore juga gelap banget di sana!"))
        assertNotNull(InputValidator.validateKomentar("   "))
        assertNotNull(InputValidator.validateKomentar("Coba cek <script>alert(1)</script>"))
        assertNotNull(InputValidator.validateKomentar("a".repeat(301)))
    }
}
