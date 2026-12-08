package ru.urfu.android.practice_semester_end.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import ru.urfu.android.practice_semester_end.notes.impl.domain.usecase.DeleteAllNotesUseCase

class SettingsViewModel(
    private val deleteAllNotes: DeleteAllNotesUseCase
) : ViewModel() {

    fun clearNotes() {
        viewModelScope.launch {
            deleteAllNotes()
        }
    }
}