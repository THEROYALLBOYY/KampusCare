package com.kampuscare.app.data.model

/**
 * SATU-SATUNYA tempat batas validasi. Mengubah angka di sini otomatis mengubah
 * validasi (NoteValidator), pesan error, dan penghitung karakter di form.
 */
object Rules {
    const val JUDUL_MIN = 5
    const val JUDUL_MAX = 100
    const val LOKASI_MIN = 3
    const val LOKASI_MAX = 80
    const val DESKRIPSI_MIN = 20
    const val DESKRIPSI_MAX = 500
}

/** Daftar kategori yang valid. Teks "Pilih kategori" hanyalah hint dan BUKAN kategori. */
object Kategori {
    const val PENERANGAN = "Penerangan"
    const val KEBERSIHAN = "Kebersihan"
    const val PERABOT = "Perabot"
    const val JARINGAN = "Jaringan"
    const val LAINNYA = "Lainnya"

    val SEMUA: List<String> = listOf(PENERANGAN, KEBERSIHAN, PERABOT, JARINGAN, LAINNYA)

    fun isValid(value: String?): Boolean = value != null && value in SEMUA
}
