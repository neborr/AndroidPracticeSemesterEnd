package ru.urfu.android.practice_semester_end.notes.impl.presentation

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.urfu.android.practice_semester_end.core.navigation.Navigator
import ru.urfu.android.practice_semester_end.notes.impl.domain.usecase.AddNoteUseCase
import ru.urfu.android.practice_semester_end.notes.impl.presentation.model.AddNoteViewState

class AddNoteViewModel(
    private val navigator: Navigator,
    private val addNote: AddNoteUseCase,
) : ViewModel() {

    private val mutableState = MutableStateFlow(AddNoteViewState())
    val viewState = mutableState.asStateFlow()

    fun onTextChange(text: String) {
        mutableState.update { it.copy(text = text) }
    }

    fun onPhotoSelected(uri: Uri?) {
        mutableState.update { it.copy(photoUri = uri) }
    }

    fun onRemovePhotoClicked() {
        mutableState.update { it.copy(photoUri = null) }
    }

    fun onBack() {
        navigator.goBack()
    }

    fun onSaveClicked() {
        viewModelScope.launch {
            val state = viewState.value
            addNote(state.text, state.photoUri?.toString())
            navigator.goBack()
        }
    }
}
