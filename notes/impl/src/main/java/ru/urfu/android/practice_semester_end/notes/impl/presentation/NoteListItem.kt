package ru.urfu.android.practice_semester_end.notes.impl.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import ru.urfu.android.practice_semester_end.notes.impl.domain.model.Note
import java.io.File

@Composable
fun NoteListItem(
    note: Note,
    modifier: Modifier = Modifier,
) {
    val photoPath = note.photoPath?.takeIf { it.isNotBlank() }
    val event = note.event
    val supportingContent = if (photoPath == null && event == null) {
        null
    } else {
        @Composable {
            Column {
                if (event != null) {
                    Text("Событие: ${event.title}")
                }
                if (photoPath != null) {
                    AsyncImage(
                        model = File(photoPath),
                        contentDescription = "Фото заметки",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .padding(top = 8.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop,
                    )
                }
            }
        }
    }
    ListItem(
        modifier = modifier,
        headlineContent = {
            if (note.text.isNotBlank()) {
                Text(note.text)
            } else if (!note.photoPath.isNullOrBlank()) {
                Text("Заметка с фото")
            }
        },
        supportingContent = supportingContent,
    )
}
