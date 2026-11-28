package com.kampuscare.app.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.map
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.kampuscare.app.KampusCareApp
import com.kampuscare.app.data.entity.Catatan
import com.kampuscare.app.data.model.SortOrder
import com.kampuscare.app.data.prefs.SortPreference
import com.kampuscare.app.data.repository.CatatanRepository
import com.kampuscare.app.data.repository.DeleteResult
import kotlinx.coroutines.launch

sealed class DetailState {
    object Loading : DetailState()
    data class Found(val note: Catatan) : DetailState()
    object NotFound : DetailState()
}

sealed class UiEvent {
    object NoteDeleted : UiEvent()
    object DeleteNotFound : UiEvent()
    object DeleteFailed : UiEvent()
}

/**
 * ViewModel yang dipakai bersama Beranda, Daftar, Rincian, dan Pengaturan (scope: MainActivity).
 * UI hanya mengamati LiveData di sini; semua akses data lewat Repository.
 */
class CatatanViewModel(
    private val repository: CatatanRepository,
    private val sortPreference: SortPreference
) : ViewModel() {

    // ---------- Urutan (dipulihkan dari SharedPreferences saat ViewModel dibuat) ----------
    private val _sortOrder = MutableLiveData(sortPreference.get())
    val sortOrder: LiveData<SortOrder> = _sortOrder

    fun setSortOrder(order: SortOrder) {
        if (_sortOrder.value == order) return
        sortPreference.set(order)      // simpan ke SharedPreferences
        _sortOrder.value = order       // daftar otomatis dimuat ulang lewat switchMap
    }

    // ---------- Daftar & jumlah (dari Room) ----------
    /** Tidak mengirim nilai sampai query Room pertama selesai -> UI menampilkan loading. */
    val notes: LiveData<List<Catatan>> = _sortOrder.switchMap { repository.observeAll(it) }

    val count: LiveData<Int> = repository.observeCount()

    // ---------- Rincian ----------
    private val selectedId = MutableLiveData<Long>()
    private var deleting = false

    val detail: LiveData<DetailState> = selectedId.switchMap { id ->
        repository.observeById(id).map { note ->
            val state: DetailState = when {
                note != null -> DetailState.Found(note)
                deleting -> DetailState.Loading        // sedang dihapus: jangan tampilkan "tidak ditemukan"
                else -> DetailState.NotFound
            }
            state
        }
    }

    fun selectNote(id: Long) {
        if (selectedId.value == id && !deleting) return
        deleting = false
        selectedId.value = id
    }

    // ---------- Hapus ----------
    private val _events = MutableLiveData<Event<UiEvent>>()
    val events: LiveData<Event<UiEvent>> = _events

    fun deleteNote(id: Long) {
        if (deleting) return                           // cegah penghapusan ganda
        deleting = true
        viewModelScope.launch {
            when (repository.delete(id)) {
                DeleteResult.Deleted -> _events.value = Event(UiEvent.NoteDeleted)
                DeleteResult.NotFound -> {
                    deleting = false
                    _events.value = Event(UiEvent.DeleteNotFound)
                }
                DeleteResult.Failure -> {
                    deleting = false
                    _events.value = Event(UiEvent.DeleteFailed)
                }
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as KampusCareApp
                CatatanViewModel(app.repository, app.sortPreference)
            }
        }
    }
}
