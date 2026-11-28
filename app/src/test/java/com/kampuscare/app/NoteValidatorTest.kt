package com.kampuscare.app

import com.kampuscare.app.data.model.Kategori
import com.kampuscare.app.data.model.Rules
import com.kampuscare.app.data.repository.FieldError
import com.kampuscare.app.data.repository.NoteInput
import com.kampuscare.app.data.repository.NoteValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Unit test JVM untuk aturan validasi (tidak butuh emulator). Jalankan: Android Studio > klik kanan > Run. */
class NoteValidatorTest {

    private fun valid() = NoteInput(
        judul = "Lampu padam",
        kategori = Kategori.PENERANGAN,
        lokasi = "Lab 2",
        deskripsi = "Lampu di bagian belakang ruangan mati total."
    )

    @Test fun inputValid_tidakAdaError() {
        assertFalse(NoteValidator.validate(valid()).hasError)
    }

    @Test fun semuaKosong_semuaError() {
        val e = NoteValidator.validate(NoteInput("", "", "", ""))
        assertEquals(FieldError.EMPTY, e.judul)
        assertEquals(FieldError.INVALID, e.kategori)
        assertEquals(FieldError.EMPTY, e.lokasi)
        assertEquals(FieldError.EMPTY, e.deskripsi)
    }

    @Test fun judul_batasBawahDanAtas() {
        assertEquals(FieldError.TOO_SHORT, NoteValidator.validate(valid().copy(judul = "a".repeat(Rules.JUDUL_MIN - 1))).judul)
        assertNull(NoteValidator.validate(valid().copy(judul = "a".repeat(Rules.JUDUL_MIN))).judul)
        assertNull(NoteValidator.validate(valid().copy(judul = "a".repeat(Rules.JUDUL_MAX))).judul)
        assertEquals(FieldError.TOO_LONG, NoteValidator.validate(valid().copy(judul = "a".repeat(Rules.JUDUL_MAX + 1))).judul)
    }

    @Test fun spasiTepiDibuangSebelumValidasi() {
        // "  abc  " = 3 karakter setelah trim -> terlalu pendek untuk judul (min 5)
        assertEquals(FieldError.TOO_SHORT, NoteValidator.validate(valid().copy(judul = "  abc  ")).judul)
        assertEquals(FieldError.EMPTY, NoteValidator.validate(valid().copy(judul = "      ")).judul)
    }

    @Test fun lokasi_dan_deskripsi_batas() {
        assertEquals(FieldError.TOO_SHORT, NoteValidator.validate(valid().copy(lokasi = "ab")).lokasi)
        assertEquals(FieldError.TOO_LONG, NoteValidator.validate(valid().copy(lokasi = "a".repeat(Rules.LOKASI_MAX + 1))).lokasi)
        assertEquals(FieldError.TOO_SHORT, NoteValidator.validate(valid().copy(deskripsi = "a".repeat(Rules.DESKRIPSI_MIN - 1))).deskripsi)
        assertEquals(FieldError.TOO_LONG, NoteValidator.validate(valid().copy(deskripsi = "a".repeat(Rules.DESKRIPSI_MAX + 1))).deskripsi)
    }

    @Test fun kategoriPlaceholderBukanKategoriValid() {
        assertEquals(FieldError.INVALID, NoteValidator.validate(valid().copy(kategori = "Pilih kategori")).kategori)
        assertTrue(Kategori.SEMUA.all { Kategori.isValid(it) })
    }
}
