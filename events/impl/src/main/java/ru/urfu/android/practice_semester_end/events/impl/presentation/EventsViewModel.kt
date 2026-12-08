package ru.urfu.android.practice_semester_end.events.impl.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.urfu.android.practice_semester_end.core.navigation.Navigator
import ru.urfu.android.practice_semester_end.events.api.EventSummary
import ru.urfu.android.practice_semester_end.events.impl.domain.model.Event
import ru.urfu.android.practice_semester_end.events.impl.domain.usecase.GetEventsUseCase
import ru.urfu.android.practice_semester_end.notes.api.AddNoteRoute

data class EventsViewState(
    val events: List<Event> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)

class EventsViewModel(
    private val navigator: Navigator,
    private val getEvents: GetEventsUseCase,
) : ViewModel() {

    private val _viewState = MutableStateFlow(EventsViewState())
    val viewState: StateFlow<EventsViewState> = _viewState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _viewState.value = _viewState.value.copy(
                isLoading = true,
                errorMessage = null,
            )

            try {
                val events = getEvents()
                _viewState.value = EventsViewState(events = events)
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _viewState.value = _viewState.value.copy(
                    isLoading = false,
                    errorMessage = "Не удалось загрузить события. Проверьте подключение к серверу.",
                )
            }
        }
    }

    fun onAddNoteClick(event: Event) {
        navigator.goTo(AddNoteRoute(EventSummary(event.id, event.title)))
    }
}