package com.kampuscare.app

import android.app.Application
import com.kampuscare.app.data.database.KampusCareDatabase
import com.kampuscare.app.data.prefs.SortPreference
import com.kampuscare.app.data.repository.CatatanRepository

/**
 * Application class: tempat membuat satu instance Database, Repository, dan SortPreference
 * yang dipakai bersama oleh seluruh ViewModel (tanpa library dependency injection).
 */
class KampusCareApp : Application() {
    val database: KampusCareDatabase by lazy { KampusCareDatabase.getInstance(this) }
    val repository: CatatanRepository by lazy { CatatanRepository(database.catatanDao()) }
    val sortPreference: SortPreference by lazy { SortPreference(this) }
}
