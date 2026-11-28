package com.kampuscare.app.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.kampuscare.app.data.entity.Catatan

/**
 * DAO = daftar operasi database. Room membuat implementasi SQL-nya saat compile (KSP).
 * Fungsi `suspend` berjalan di luar main thread; fungsi LiveData selalu memperbarui UI saat tabel berubah.
 */
@Dao
interface CatatanDao {

    @Insert
    suspend fun insert(catatan: Catatan): Long

    /** Mengembalikan jumlah baris yang diperbarui (0 = ID tidak ada). */
    @Update
    suspend fun update(catatan: Catatan): Int

    /** Mengembalikan jumlah baris yang dihapus (0 = ID tidak ada). */
    @Query("DELETE FROM catatan WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("SELECT * FROM catatan WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): Catatan?

    @Query("SELECT * FROM catatan WHERE id = :id LIMIT 1")
    fun observeById(id: Long): LiveData<Catatan?>

    // Sorting berdasarkan waktuDibuat; id sebagai pembeda bila timestamp sama (urutan deterministik).
    @Query("SELECT * FROM catatan ORDER BY waktuDibuat DESC, id DESC")
    fun observeNewest(): LiveData<List<Catatan>>

    @Query("SELECT * FROM catatan ORDER BY waktuDibuat ASC, id ASC")
    fun observeOldest(): LiveData<List<Catatan>>

    @Query("SELECT COUNT(*) FROM catatan")
    fun observeCount(): LiveData<Int>

    @Query("SELECT COUNT(*) FROM catatan")
    suspend fun count(): Int
}
