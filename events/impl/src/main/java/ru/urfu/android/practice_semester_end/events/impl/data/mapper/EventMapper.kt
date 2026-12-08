package ru.urfu.android.practice_semester_end.events.impl.data.mapper

import ru.urfu.android.practice_semester_end.events.impl.data.api.dto.EventDto
import ru.urfu.android.practice_semester_end.events.impl.domain.model.Event
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeParseException

private val eventZone = ZoneId.of("Asia/Yekaterinburg")

fun EventDto.toEvent(): Event = Event(
    id = id,
    title = title,
    details = details,
    time = time?.let {
        try {
            LocalDateTime.parse(it).atZone(eventZone).toInstant()
        } catch (_: DateTimeParseException) {
            null
        }
    },
)
