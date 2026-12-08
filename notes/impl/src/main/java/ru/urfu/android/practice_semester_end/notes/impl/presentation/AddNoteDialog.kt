package ru.urfu.android.practice_semester_end.notes.impl.presentation

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import ru.urfu.android.practice_semester_end.events.api.EventSummary
import ru.urfu.android.practice_semester_end.notes.impl.presentation.model.AddNoteViewState

@Composable
fun AddNoteDialog(
    event: EventSummary? = null,
    viewModel: AddNoteViewModel = koinViewModel(parameters = { parametersOf(event) }),
) {
    val state by viewModel.viewState.collectAsStateWithLifecycle()

    AddNoteDialog(
        state = state,
        onTextChange = viewModel::onTextChange,
        onPhotoSelected = viewModel::onPhotoSelected,
        onRemovePhotoClick = viewModel::onRemovePhotoClicked,
        onEventSelected = viewModel::onEventSelected,
        onSaveClick = viewModel::onSaveClicked,
        onDismiss = viewModel::onBack,
    )
}

@Composable
fun AddNoteDialog(
    state: AddNoteViewState,
    onTextChange: (String) -> Unit = {},
    onPhotoSelected: (Uri?) -> Unit = {},
    onRemovePhotoClick: () -> Unit = {},
    onSaveClick: () -> Unit = {},
    onDismiss: () -> Unit = {},
    onEventSelected: (EventSummary?) -> Unit = {},
) {
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> onPhotoSelected(uri) },
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Новая заметка") },
        text = {
            Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = state.text,
                    onValueChange = onTextChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Текст заметки") },
                )
                Spacer(modifier = Modifier.height(12.dp))
                if (state.photoUri != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(8.dp)),
                    ) {
                        AsyncImage(
                            model = state.photoUri,
                            contentDescription = "Прикрепленное фото",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                        )
                        IconButton(
                            onClick = onRemovePhotoClick,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                                .background(Color.Black.copy(alpha = 0.5f), CircleShape),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Удалить фото",
                                tint = Color.White,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 8.dp),
                    )
                    Text(if (state.photoUri == null) "Выбрать фото из галереи" else "Изменить фото")
                }
                Spacer(modifier = Modifier.height(12.dp))
                NoteEventPicker(state = state, onEventSelected = onEventSelected)
            }
        },
        confirmButton = {
            TextButton(
                onClick = onSaveClick,
                enabled = state.text.isNotBlank() || state.photoUri != null,
            ) {
                Text("Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        },
    )
}

@Composable
private fun NoteEventPicker(
    state: AddNoteViewState,
    onEventSelected: (EventSummary?) -> Unit,
) {
    val events = state.events.orEmpty()
    var expanded by remember { mutableStateOf(false) }

    Text("Событие (необязательно)", style = MaterialTheme.typography.labelLarge)
    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = { expanded = true },
            enabled = events.isNotEmpty(),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = state.selectedEvent?.title ?: "Без события",
                modifier = Modifier.weight(1f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text("Без события") },
                onClick = {
                    onEventSelected(null)
                    expanded = false
                },
            )
            for (event in events) {
                DropdownMenuItem(
                    text = { Text(event.title, maxLines = 2, overflow = TextOverflow.Ellipsis) },
                    onClick = {
                        onEventSelected(event)
                        expanded = false
                    },
                )
            }
        }
    }

    val status = when {
        state.eventLoadFailed -> "Не удалось загрузить события"
        state.events == null -> "Загрузка событий…"
        events.isEmpty() -> "Нет доступных событий"
        else -> null
    }
    if (status != null) {
        Text(status, style = MaterialTheme.typography.bodySmall)
    }
}

@Preview(showBackground = true)
@Composable
private fun AddNoteDialogPreview() {
    MaterialTheme {
        AddNoteDialog(state = AddNoteViewState("Пример текста"))
    }
}