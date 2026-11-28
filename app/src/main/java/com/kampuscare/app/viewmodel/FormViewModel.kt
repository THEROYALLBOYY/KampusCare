package com.kampuscare.app.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.kampuscare.app.KampusCareApp
import com.kampuscare.app.data.entity.Catatan
import com.kampuscare.app.data.repository.CatatanRepository
import com.kampuscare.app.data.repository.FormField
import com.kampuscare.app.data.repository.NoteInput
import com.kampuscare.app.data.repository.SaveResult
import com.kampuscare.app.data.repository.ValidationErrors
import com.kampuscare.app.utils.IntentKeys
import kotlinx.coroutines.launch

sealed class FormEvent {
    data class Saved(val isEdit: Boolean) : FormEvent()
    data class Invalid(val firstField: FormField) : FormEvent()
    object NotFound : FormEvent()
    object Failed : FormEvent()
}

/**
 * ViewModel untuk FormActivity (tambah/ubah).
 *  - bertahan saat rotasi (ViewModel), dan kategori + status "sudah diisi" juga bertahan
 *    saat proses dimatikan sistem (SavedStateHandle);
 *  - mengelola status menyimpan agar ketukan berulang tidak membuat record ganda.
 */
class FormViewModel(
    private val repository: CatatanRepository,
    private val state: SavedStateHandle
) : ViewModel() {

    private var started = false
    private var editId = IntentKeys.NO_ID
    val isEditMode: Boolean get() = editId != IntentKeys.NO_ID

    /** Kategori yang dipilih (disimpan di SavedStateHandle). */
    var kategori: String
        get() = state.get<String>(KEY_KATEGORI).orEmpty()
        set(value) { state[KEY_KATEGORI] = value }

    /** Sudah true setelah data lama dimasukkan ke form (agar rotasi tidak menimpa ketikan pengguna). */
    var prefilled: Boolean
        get() = state.get<Boolean>(KEY_PREFILLED) ?: false
        set(value) { state[KEY_PREFILLED] = value }

    private val _isSaving = MutableLiveData(false)
    val isSaving: LiveData<Boolean> = _isSaving

    private val _errors = MutableLiveData(ValidationErrors())
    val errors: LiveData<ValidationErrors> = _errors

    private val _loadedNote = MutableLiveData<Catatan?>()
    val loadedNote: LiveData<Catatan?> = _loadedNote

    private val _events = MutableLiveData<Event<FormEvent>>()
    val events: LiveData<Event<FormEvent>> = _events

    /** Dipanggil dari onCreate. noteId == NO_ID -> mode tambah; selain itu mode ubah. */
    fun start(noteId: Long) {
        if (started) return
        started = true
        editId = noteId
        if (isEditMode && !prefilled) {
            viewModelScope.launch {
                val note = repository.getById(noteId)       // baca dari database berdasarkan ID
                if (note == null) {
                    _events.value = Event(FormEvent.NotFound)
                } else {
                    _loadedNote.value = note
                }
            }
        }
    }

    fun clearError(field: FormField) {
        val current = _errors.value ?: return
        if (current.hasError) _errors.value = current.without(field)
    }

    fun save(input: NoteInput) {
        if (_isSaving.value == true) return     // cegah double submit: abaikan ketukan saat proses berjalan
        _isSaving.value = true

        viewModelScope.launch {
            val result = if (isEditMode) repository.update(editId, input) else repository.insert(input)
            when (result) {
                is SaveResult.Success -> {
                    _errors.value = ValidationErrors()
                    // isSaving sengaja dibiarkan true: layar akan ditutup, tombol tetap terkunci.
                    _events.value = Event(FormEvent.Saved(isEditMode))
                }
                is SaveResult.Invalid -> {
                    _errors.value = result.errors
                    _events.value = Event(FormEvent.Invalid(result.errors.firstInvalidField ?: FormField.JUDUL))
                    _isSaving.value = false
                }
                is SaveResult.NotFound -> {
                    _events.value = Event(FormEvent.NotFound)
                    _isSaving.value = false
                }
                is SaveResult.Failure -> {
                    _events.value = Event(FormEvent.Failed)
                    _isSaving.value = false
                }
            }
        }
    }

    companion object {
        private const val KEY_KATEGORI = "kategori"
        private const val KEY_PREFILLED = "prefilled"

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as KampusCareApp
                FormViewModel(app.repository, createSavedStateHandle())
            }
        }
    }
}
