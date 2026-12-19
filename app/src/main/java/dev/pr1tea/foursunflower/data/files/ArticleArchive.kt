// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.data.files

import android.util.JsonReader
import android.util.JsonToken
import java.io.File
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import java.util.zip.ZipFile

internal data class ArticleMetadata(
    val title: String? = null,
    val author: String? = null,
    val date: String? = null,
    val category: String? = null,
    val tags: List<String> = emptyList(),
)

/** Keep the original ZIP as the single source for reading, deduplication and backups. */
internal data class ArticleArchive(val text: String, val metadata: ArticleMetadata) {
    companion object {
        private const val MAX_METADATA = 64 * 1024L
        private val images = setOf("png", "jpg", "jpeg", "webp", "gif")

        // Import/restore checks actual sizes and CRCs. Reopening reads only the two text entries.
        fun read(file: File, verifyImages: Boolean = true): ArticleArchive = ZipFile(file).use { zip ->
            require(zip.size() in 1..512)
            val names = mutableSetOf<String>()
            var remaining = ImportRules.MAX_ZIP_BYTES
            var text: String? = null
            var metadata = ArticleMetadata()
            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
            for (entry in zip.entries()) {
                val name = entry.name.removeSuffix("/")
                require(name.length <= 512 && names.add(name) && '\\' !in name && ':' !in name)
                require(name.split('/').none { it.isBlank() || it == "." || it == ".." })
                require(entry.size >= 0)
                remaining -= entry.size
                if (remaining < 0) throw FileTooLargeException(ImportRules.MAX_ZIP_BYTES)
                val ext = name.substringAfterLast('.', "").lowercase()
                when {
                    entry.isDirectory -> require(entry.size == 0L)
                    name == "metadata.json" -> {
                        require(entry.size <= MAX_METADATA)
                        metadata = parseMetadata(zip.readEntry(entry, buffer, true))
                    }
                    '/' !in name && ext in ImportRules.MARKDOWN_EXTENSIONS -> {
                        require(text == null)
                        if (entry.size > ImportRules.MAX_FILE_SIZE_BYTES) {
                            throw FileTooLargeException(ImportRules.MAX_FILE_SIZE_BYTES)
                        }
                        text = zip.readEntry(entry, buffer, true)
                        require(text.isNotBlank())
                    }
                    ext in images -> if (verifyImages) zip.readEntry(entry, buffer, false)
                    else -> error("Unexpected article entry") // Includes backup manifests and databases.
                }
            }
            ArticleArchive(requireNotNull(text), metadata)
        }

        private fun ZipFile.readEntry(entry: ZipEntry, buffer: ByteArray, keep: Boolean): String {
            val bytes = if (keep) ByteArray(entry.size.toInt()) else null
            val crc = CRC32()
            var offset = 0
            getInputStream(entry).use { input ->
                while (true) {
                    val n = input.read(buffer)
                    if (n < 0) break
                    require(offset + n <= entry.size)
                    crc.update(buffer, 0, n)
                    if (bytes != null) buffer.copyInto(bytes, offset, 0, n)
                    offset += n
                }
            }
            require(offset.toLong() == entry.size && crc.value == entry.crc)
            return bytes?.decodeToString(throwOnInvalidSequence = true)?.removePrefix("\uFEFF").orEmpty()
        }

        private fun parseMetadata(json: String): ArticleMetadata = JsonReader(json.reader()).use { reader ->
            fun field(limit: Int): String {
                require(reader.peek() == JsonToken.STRING)
                return reader.nextString().trim().also { require(it.length in 1..limit) }
            }
            val fields = mutableMapOf<String, String>()
            val tags = mutableListOf<String>()
            val seen = mutableSetOf<String>()
            reader.beginObject()
            while (reader.hasNext()) {
                val name = reader.nextName()
                require(seen.add(name))
                when (name) {
                    "title", "author", "date" -> fields[name] = field(255)
                    "category" -> fields[name] = field(64)
                    "tags" -> {
                        reader.beginArray()
                        while (reader.hasNext()) {
                            require(tags.size < 32)
                            tags += field(64)
                        }
                        reader.endArray()
                    }
                    else -> reader.skipValue()
                }
            }
            reader.endObject()
            require(reader.peek() == JsonToken.END_DOCUMENT)
            ArticleMetadata(fields["title"], fields["author"], fields["date"], fields["category"], tags.distinct())
        }
    }
}
