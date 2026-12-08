package ru.urfu.android.practice_semester_end.notes.api

import ru.urfu.android.practice_semester_end.core.navigation.Route
import ru.urfu.android.practice_semester_end.events.api.EventSummary


data class AddNoteRoute(val event: EventSummary? = null) : Route