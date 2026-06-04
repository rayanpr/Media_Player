package com.example.mediamodern.data.repository

import android.content.Context
import android.os.Build
import android.provider.MediaStore
import com.example.mediamodern.data.model.Folder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File

class FolderRepository(
    private val context: Context,
    private val mediaRepository: MediaRepository
) {
    private val _trackPaths = MutableStateFlow<Map<Long, String>>(emptyMap())

    private val _folders: Flow<List<Folder>> by lazy {
        combine(_trackPaths.asStateFlow(), mediaRepository.tracks) { pathMap, tracks ->
            val trackWithPath = tracks.mapNotNull { track ->
                pathMap[track.id]?.let { path -> track to path }
            }
            val grouped = trackWithPath.groupBy { (_, path) ->
                File(path).parent ?: "/"
            }
            grouped.map { (dirPath, items) ->
                Folder(
                    name = File(dirPath).name,
                    path = dirPath,
                    tracks = items.map { it.first }
                )
            }.sortedBy { it.name.lowercase() }
        }
    }

    fun getFolders(): Flow<List<Folder>> = _folders

    suspend fun loadFolders() {
        withContext(Dispatchers.IO) {
            val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
            } else {
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
            }

            val projection = arrayOf(
                MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.DATA
            )

            val selection = "${MediaStore.Audio.Media.DURATION} > ?"
            val selectionArgs = arrayOf("30000")

            val pathMap = mutableMapOf<Long, String>()

            context.contentResolver.query(
                collection,
                projection,
                selection,
                selectionArgs,
                null
            )?.use { cursor ->
                val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val dataColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idColumn)
                    val data = cursor.getString(dataColumn)
                    if (!data.isNullOrBlank()) {
                        pathMap[id] = data
                    }
                }
            }

            _trackPaths.value = pathMap
        }
    }
}
