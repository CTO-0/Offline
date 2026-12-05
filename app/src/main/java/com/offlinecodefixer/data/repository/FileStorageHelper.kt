package com.offlinecodefixer.data.repository

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.nio.ByteBuffer
import java.nio.charset.CodingErrorAction
import java.nio.charset.StandardCharsets
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FileStorageHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private const val MAX_FILE_BYTES = 1_500_000
    }

    suspend fun readUri(uri: Uri): Result<Pair<String, String>> = withContext(Dispatchers.IO) {
        runCatching {
            val fileName = resolveFileName(uri) ?: "opened_file"
            val bytes = context.contentResolver.openInputStream(uri)?.use { input ->
                val buffer = input.readNBytes(MAX_FILE_BYTES + 1)
                if (buffer.size > MAX_FILE_BYTES) {
                    throw IllegalStateException("File exceeds 1.5 MB safe offline editor limit.")
                }
                buffer
            } ?: throw IllegalStateException("Unable to open selected file.")

            val decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPLACE)
                .onUnmappableCharacter(CodingErrorAction.REPLACE)
            val decoded = decoder.decode(ByteBuffer.wrap(bytes)).toString()
                .removePrefix("\uFEFF")
                .replace("\r\n", "\n")
                .replace("\r", "\n")
            fileName to decoded
        }
    }

    suspend fun writeUri(uri: Uri, content: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.openOutputStream(uri, "wt")?.use { out ->
                out.write(content.toByteArray(StandardCharsets.UTF_8))
                out.flush()
            } ?: throw IllegalStateException("Unable to write to selected destination.")
        }
    }

    private fun resolveFileName(uri: Uri): String? {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) return c.getString(0)
        }
        return uri.lastPathSegment
    }
}
