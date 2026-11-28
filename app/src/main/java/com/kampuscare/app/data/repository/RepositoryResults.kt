package com.kampuscare.app.data.repository

/** Input mentah dari form. */
data class NoteInput(
    val judul: String,
    val kategori: String,
    val lokasi: String,
    val deskripsi: String
)

enum class FormField { JUDUL, KATEGORI, LOKASI, DESKRIPSI }

/** Jenis kesalahan per field; UI yang menerjemahkannya menjadi pesan (strings.xml). */
enum class FieldError { EMPTY, TOO_SHORT, TOO_LONG, INVALID }

data class ValidationErrors(
    val judul: FieldError? = null,
    val kategori: FieldError? = null,
    val lokasi: FieldError? = null,
    val deskripsi: FieldError? = null
) {
    val hasError: Boolean
        get() = judul != null || kategori != null || lokasi != null || deskripsi != null

    /** Field pertama (urutan tampil di form) yang bermasalah, untuk diberi fokus. */
    val firstInvalidField: FormField?
        get() = when {
            judul != null -> FormField.JUDUL
            kategori != null -> FormField.KATEGORI
            lokasi != null -> FormField.LOKASI
            deskripsi != null -> FormField.DESKRIPSI
            else -> null
        }

    fun without(field: FormField): ValidationErrors = when (field) {
        FormField.JUDUL -> copy(judul = null)
        FormField.KATEGORI -> copy(kategori = null)
        FormField.LOKASI -> copy(lokasi = null)
        FormField.DESKRIPSI -> copy(deskripsi = null)
    }
}

sealed class SaveResult {
    data class Success(val id: Long) : SaveResult()
    data class Invalid(val errors: ValidationErrors) : SaveResult()
    object NotFound : SaveResult()
    data class Failure(val cause: Throwable?) : SaveResult()
}

sealed class DeleteResult {
    object Deleted : DeleteResult()
    object NotFound : DeleteResult()
    object Failure : DeleteResult()
}
