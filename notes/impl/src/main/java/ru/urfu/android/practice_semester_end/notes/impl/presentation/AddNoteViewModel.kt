package ru.urfu.android.practice_semester_end.notes.impl.presentation

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.urfu.android.practice_semester_end.core.navigation.Navigator
import ru.urfu.android.practice_semester_end.events.api.EventSummary
import ru.urfu.android.practice_semester_end.events.api.GetEventSummaries
import ru.urfu.android.practice_semester_end.notes.impl.domain.usecase.AddNoteUseCase
import ru.urfu.android.practice_semester_end.notes.impl.presentation.model.AddNoteViewState

class AddNoteViewModel(
    private val navigator: Navigator,
    private val addNote: AddNoteUseCase,
    private val getEventSummaries: GetEventSummaries,
    initialEvent: EventSummary? = null,
) : ViewModel() {

    private val mutableState = MutableStateFlow(AddNoteViewState(selectedEvent = initialEvent))
    val viewState = mutableState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                val events = getEventSummaries()
                mutableState.update { it.copy(events = events) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                mutableState.update { it.copy(eventLoadFailed = true) }
            }
        }
    }

    fun onEventSelected(event: EventSummary?) {
        mutableState.update { it.copy(selectedEvent = event) }
    }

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
            addNote(state.text, state.photoUri?.toString(), state.selectedEvent)
            navigator.goBack()
        }
    }
}