package ru.urfu.android.practice_semester_end.notes.impl.presentation.model

import android.net.Uri
import ru.urfu.android.practice_semester_end.events.api.EventSummary

data class AddNoteViewState(
    val text: String = "",
    val photoUri: Uri? = null,
    val events: List<EventSummary>? = null,
    val eventLoadFailed: Boolean = false,
    val selectedEvent: EventSummary? = null,
)
