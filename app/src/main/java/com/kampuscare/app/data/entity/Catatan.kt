package com.kampuscare.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity Room = struktur tabel "catatan" di SQLite.
 *
 * - id          : primary key otomatis (AUTOINCREMENT), TIDAK berubah saat edit.
 * - waktuDibuat : Unix timestamp (milidetik, Long), diisi sekali saat pertama disimpan.
 *                 Dipakai untuk sorting (bukan string tampilan tanggal).
 */
@Entity(tableName = "catatan")
data class Catatan(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val judul: String,
    val kategori: String,
    val lokasi: String,
    val deskripsi: String,
    val waktuDibuat: Long
)
