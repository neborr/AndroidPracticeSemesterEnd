package ru.urfu.android.practice_semester_end.events.impl.presentation

import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Create
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import ru.urfu.android.practice_semester_end.events.impl.R
import ru.urfu.android.practice_semester_end.events.impl.domain.model.Event

@Composable
fun EventListItem(
    event: Event,
    onReminderClick: () -> Unit,
    onAddNoteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ListItem(
        modifier = modifier,
        headlineContent = { Text(event.title) },
        supportingContent = { Text(event.details) },
        trailingContent = {
            Row {
                if (event.time != null) {
                    IconButton(onClick = onReminderClick) {
                        Icon(
                            painterResource(R.drawable.ic_event_reminder),
                            contentDescription = stringResource(R.string.event_reminder_action),
                        )
                    }
                }
                IconButton(onClick = onAddNoteClick) {
                    Icon(
                        imageVector = Icons.Default.Create,
                        contentDescription = "Создать заметку",
                    )
                }
            }
        },
    )
}