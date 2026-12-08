package ru.urfu.android.practice_semester_end.di

import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

import ru.urfu.android.practice_semester_end.events.api.EventSummary
import ru.urfu.android.practice_semester_end.events.api.GetEventSummaries
import ru.urfu.android.practice_semester_end.events.impl.domain.usecase.GetEventsUseCase
import ru.urfu.android.practice_semester_end.events.impl.presentation.EventsViewModel

import ru.urfu.android.practice_semester_end.notes.impl.domain.usecase.AddNoteUseCase
import ru.urfu.android.practice_semester_end.notes.impl.domain.usecase.GetNotesUseCase
import ru.urfu.android.practice_semester_end.notes.impl.domain.usecase.DeleteAllNotesUseCase

import ru.urfu.android.practice_semester_end.notes.impl.presentation.AddNoteViewModel
import ru.urfu.android.practice_semester_end.notes.impl.presentation.NotesViewModel

import ru.urfu.android.practice_semester_end.presentation.SettingsViewModel

val viewModelModule = module {

    single {
        GetEventsUseCase(get())
    }

    single {
        val getEvents = get<GetEventsUseCase>()

        GetEventSummaries {
            getEvents().map {
                EventSummary(it.id, it.title)
            }
        }
    }

    single {
        GetNotesUseCase(get())
    }

    single {
        AddNoteUseCase(get())
    }

    single {
        DeleteAllNotesUseCase(get())
    }

    viewModelOf(::EventsViewModel)

    viewModelOf(::NotesViewModel)

    viewModel { params ->
        AddNoteViewModel(
            navigator = get(),
            addNote = get(),
            getEventSummaries = get(),
            initialEvent = params.getOrNull<EventSummary>(),
        )
    }

    viewModelOf(::SettingsViewModel)
}