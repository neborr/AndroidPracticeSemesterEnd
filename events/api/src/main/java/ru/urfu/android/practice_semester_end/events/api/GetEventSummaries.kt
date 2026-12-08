package ru.urfu.android.practice_semester_end.events.api

data class EventSummary(val id: Long, val title: String)

fun interface GetEventSummaries {
    suspend operator fun invoke(): List<EventSummary>
}
