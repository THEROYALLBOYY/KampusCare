package com.kampuscare.app.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.kampuscare.app.data.dao.CatatanDao
import com.kampuscare.app.data.entity.Catatan

/**
 * Room Database -> membuat/membuka file SQLite "kampuscare.db" di penyimpanan internal aplikasi.
 * File dibuka ulang (bukan dibuat ulang) setiap aplikasi dijalankan, sehingga data bertahan
 * setelah aplikasi ditutup maupun di-force stop.
 *
 * Sengaja TIDAK memakai fallbackToDestructiveMigration() supaya database tidak pernah ter-reset.
 */
@Database(entities = [Catatan::class], version = 1, exportSchema = true)
abstract class KampusCareDatabase : RoomDatabase() {

    abstract fun catatanDao(): CatatanDao

    companion object {
        private const val DB_NAME = "kampuscare.db"

        @Volatile
        private var instance: KampusCareDatabase? = null

        fun getInstance(context: Context): KampusCareDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    KampusCareDatabase::class.java,
                    DB_NAME
                ).build().also { instance = it }
            }
    }
}
