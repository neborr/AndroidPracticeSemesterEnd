package ru.urfu.android.practice_semester_end.notes.impl.data.repository

import android.content.Context
import androidx.core.net.toUri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import ru.urfu.android.practice_semester_end.events.api.EventSummary
import ru.urfu.android.practice_semester_end.notes.impl.data.local.NoteEntity
import ru.urfu.android.practice_semester_end.notes.impl.data.local.NotesDao
import ru.urfu.android.practice_semester_end.notes.impl.data.mapper.toNote
import ru.urfu.android.practice_semester_end.notes.impl.domain.model.Note
import ru.urfu.android.practice_semester_end.notes.impl.domain.repository.NotesRepository
import java.io.File
import java.util.UUID

class NotesRepositoryImpl(
    private val dao: NotesDao,
    private val context: Context,
) : NotesRepository {

    override fun getNotes(): Flow<List<Note>> =
        dao.getAll().map { notes ->
            notes.map { it.toNote() }
        }

    override suspend fun addNote(
        text: String,
        photoUriString: String?,
        event: EventSummary?
    ) {
        val savedPhotoPath = photoUriString?.let {
            savePhotoToInternalStorage(it)
        }

        dao.insert(
            NoteEntity(
                text = text,
                photoPath = savedPhotoPath,
                eventId = event?.id,
                eventTitle = event?.title,
            ),
        )
    }

    override suspend fun deleteAllNotes() {
        dao.deleteAll()

        withContext(Dispatchers.IO) {
            File(
                context.filesDir,
                "note_photos"
            ).deleteRecursively()
        }
    }

    private suspend fun savePhotoToInternalStorage(
        photoUriString: String
    ): String? = withContext(Dispatchers.IO) {

        try {
            val uri = photoUriString.toUri()

            val photosDir = File(
                context.filesDir,
                "note_photos"
            ).apply {
                if (!exists()) mkdirs()
            }

            val photoFile = File(
                photosDir,
                "photo_${UUID.randomUUID()}.jpg"
            )

            context.contentResolver.openInputStream(uri)?.use { input ->
                photoFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext null

            photoFile.absolutePath

        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}