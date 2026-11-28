package com.kampuscare.app.data.repository

import com.kampuscare.app.data.model.Kategori
import com.kampuscare.app.data.model.Rules

/**
 * Logika validasi murni (tanpa Android) sehingga mudah diuji unit test.
 * Dipanggil oleh CatatanRepository, jadi validasi tetap terpusat di Repository.
 */
object NoteValidator {

    /** Spasi di tepi dibuang SEBELUM validasi dan sebelum disimpan. */
    fun normalize(input: NoteInput): NoteInput = NoteInput(
        judul = input.judul.trim(),
        kategori = input.kategori.trim(),
        lokasi = input.lokasi.trim(),
        deskripsi = input.deskripsi.trim()
    )

    fun validate(input: NoteInput): ValidationErrors {
        val n = normalize(input)
        return ValidationErrors(
            judul = checkText(n.judul, Rules.JUDUL_MIN, Rules.JUDUL_MAX),
            kategori = if (Kategori.isValid(n.kategori)) null else FieldError.INVALID,
            lokasi = checkText(n.lokasi, Rules.LOKASI_MIN, Rules.LOKASI_MAX),
            deskripsi = checkText(n.deskripsi, Rules.DESKRIPSI_MIN, Rules.DESKRIPSI_MAX)
        )
    }

    private fun checkText(value: String, min: Int, max: Int): FieldError? = when {
        value.isEmpty() -> FieldError.EMPTY
        value.length < min -> FieldError.TOO_SHORT
        value.length > max -> FieldError.TOO_LONG
        else -> null
    }
}
