package ru.urfu.android.practice_semester_end.notes.impl.domain.usecase

import ru.urfu.android.practice_semester_end.events.api.EventSummary
import ru.urfu.android.practice_semester_end.notes.impl.domain.repository.NotesRepository

class AddNoteUseCase(
    private val repository: NotesRepository,
) {
    suspend operator fun invoke(
        text: String,
        photoUriString: String? = null,
        event: EventSummary? = null,
    ) = repository.addNote(text, photoUriString, event)
}
