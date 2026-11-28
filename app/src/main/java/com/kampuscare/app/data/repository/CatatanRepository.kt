package com.kampuscare.app.data.repository

import androidx.lifecycle.LiveData
import com.kampuscare.app.data.dao.CatatanDao
import com.kampuscare.app.data.entity.Catatan
import com.kampuscare.app.data.model.SortOrder
import com.kampuscare.app.utils.AppLog
import kotlinx.coroutines.CancellationException

/**
 * Repository = perantara ViewModel dan DAO. Di sinilah:
 *  - akses DAO dipusatkan,
 *  - validasi dijalankan SEBELUM menyimpan,
 *  - aturan bisnis ditegakkan (update mempertahankan id & waktuDibuat, waktuDibuat dibuat otomatis).
 */
class CatatanRepository(
    private val dao: CatatanDao,
    private val clock: () -> Long = { System.currentTimeMillis() }
) {

    // ---------- READ ----------
    fun observeAll(order: SortOrder): LiveData<List<Catatan>> = when (order) {
        SortOrder.NEWEST -> dao.observeNewest()
        SortOrder.OLDEST -> dao.observeOldest()
    }

    fun observeCount(): LiveData<Int> = dao.observeCount()

    fun observeById(id: Long): LiveData<Catatan?> = dao.observeById(id)

    suspend fun getById(id: Long): Catatan? = dao.getById(id)

    fun validate(input: NoteInput): ValidationErrors = NoteValidator.validate(input)

    // ---------- CREATE ----------
    suspend fun insert(input: NoteInput): SaveResult {
        val errors = validate(input)
        if (errors.hasError) return SaveResult.Invalid(errors)

        val n = NoteValidator.normalize(input)
        return try {
            val newId = dao.insert(
                Catatan(
                    judul = n.judul,
                    kategori = n.kategori,
                    lokasi = n.lokasi,
                    deskripsi = n.deskripsi,
                    waktuDibuat = clock()          // otomatis, hanya saat pertama disimpan
                )
            )
            AppLog.d(TAG, "insert ok, id=$newId")
            SaveResult.Success(newId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AppLog.e(TAG, "insert gagal", e)
            SaveResult.Failure(e)
        }
    }

    // ---------- UPDATE ----------
    suspend fun update(id: Long, input: NoteInput): SaveResult {
        val errors = validate(input)
        if (errors.hasError) return SaveResult.Invalid(errors)

        val n = NoteValidator.normalize(input)
        return try {
            val existing = dao.getById(id) ?: return SaveResult.NotFound
            // copy() mempertahankan id dan waktuDibuat; hanya 4 field isian yang diganti.
            val rows = dao.update(
                existing.copy(
                    judul = n.judul,
                    kategori = n.kategori,
                    lokasi = n.lokasi,
                    deskripsi = n.deskripsi
                )
            )
            if (rows == 0) {
                SaveResult.NotFound
            } else {
                AppLog.d(TAG, "update ok, id=$id")
                SaveResult.Success(id)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AppLog.e(TAG, "update gagal", e)
            SaveResult.Failure(e)
        }
    }

    // ---------- DELETE ----------
    suspend fun delete(id: Long): DeleteResult = try {
        if (dao.deleteById(id) > 0) {
            AppLog.d(TAG, "delete ok, id=$id")
            DeleteResult.Deleted
        } else {
            DeleteResult.NotFound
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        AppLog.e(TAG, "delete gagal", e)
        DeleteResult.Failure
    }

    companion object {
        private const val TAG = "Repository"
    }
}
