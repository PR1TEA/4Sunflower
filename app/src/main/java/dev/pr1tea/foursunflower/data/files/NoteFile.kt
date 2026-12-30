// SPDX-License-Identifier: GPL-3.0-only
package dev.pr1tea.foursunflower.data.files

import android.util.JsonReader
import android.util.JsonToken
import android.util.JsonWriter
import dev.pr1tea.foursunflower.data.local.entity.Note
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID

/** A .4snote carries one exact article identity and no article payload. */
object NoteFile {
    const val MIME = "application/vnd.4sunflower.notes+json"
    const val MAX_TEXT = 32_768
    private const val FORMAT = "4sunflower-annotations"
    private const val MAX_BYTES = 8 * 1024 * 1024
    private val hashPattern = Regex("[0-9a-f]{64}")
    private val pathPattern = Regex("""[0-9]{1,9}(\.[0-9]{1,9}){0,63}""")

    fun encode(notes: List<Note>): ByteArray {
        val first = notes.first()
        require(notes.size <= 10_000 && notes.all { it.contentHash == first.contentHash })
        val output = java.io.ByteArrayOutputStream()
        JsonWriter(output.writer()).use { writer ->
            with(writer) {
                beginObject()
                name("format").value(FORMAT)
                name("version").value(1L)
                name("contentHash").value(first.contentHash)
                name("title").value(first.title)
                name("annotations").beginArray()
                for (note in notes) {
                    beginObject()
                    name("id").value(note.id)
                    name("path").value(note.path)
                    name("offset").value(note.offset.toLong())
                    name("quote").value(note.quote)
                    name("body").value(note.body)
                    name("author").value(note.author)
                    name("createdAt").value(note.createdAt)
                    name("updatedAt").value(note.updatedAt)
                    endObject()
                    require(output.size() <= MAX_BYTES)
                }
                endArray()
                endObject()
            }
        }
        require(output.size() <= MAX_BYTES)
        return output.toByteArray()
    }

    fun decode(input: InputStream): List<Note> {
        val bytes = java.io.ByteArrayOutputStream()
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            require(bytes.size() + count <= MAX_BYTES)
            bytes.write(buffer, 0, count)
        }
        val reader = JsonReader(bytes.toByteArray().decodeToString(throwOnInvalidSequence = true).reader())
        return reader.use {
            var hash = ""
            var title = ""
            val notes = mutableListOf<Note>()
            val keys = mutableSetOf<String>()
            reader.beginObject()
            while (reader.hasNext()) {
                val key = reader.nextName()
                require(keys.add(key))
                when (key) {
                    "format" -> require(reader.nextString() == FORMAT)
                    "version" -> require(reader.nextInt() == 1)
                    "contentHash" -> hash = reader.nextString()
                    "title" -> title = reader.nextString()
                    "annotations" -> {
                        reader.beginArray()
                        while (reader.hasNext()) {
                            require(notes.size < 10_000)
                            notes.add(reader.readNote())
                        }
                        reader.endArray()
                    }
                    else -> error("Unknown field")
                }
            }
            reader.endObject()
            require(reader.peek() == JsonToken.END_DOCUMENT && keys.size == 5)
            require(hashPattern.matches(hash) && title.isNotBlank() && title.length <= 1024)
            require(notes.isNotEmpty() && notes.distinctBy { it.id }.size == notes.size)
            notes.map { it.copy(contentHash = hash, title = title) }
        }
    }

    private fun JsonReader.readNote(): Note {
        val fields = mutableMapOf<String, String>()
        beginObject()
        while (hasNext()) {
            val key = nextName()
            require(fields.size < 8 && fields.put(key, nextString()) == null)
        }
        endObject()
        val note = Note(
            id = fields.getValue("id"), contentHash = "", title = "",
            path = fields.getValue("path"), offset = fields.getValue("offset").toInt(),
            quote = fields.getValue("quote"), body = fields.getValue("body"),
            author = fields.getValue("author"), createdAt = fields.getValue("createdAt").toLong(),
            updatedAt = fields.getValue("updatedAt").toLong(),
        )
        require(UUID.fromString(note.id).toString() == note.id)
        require(note.body.length <= MAX_TEXT && note.quote.length <= MAX_TEXT && note.author.length <= 80)
        if (note.path.isEmpty()) {
            require(note.offset == 0 && note.quote.isEmpty() && note.body.isNotBlank())
        } else {
            require(pathPattern.matches(note.path) && note.offset >= 0 && note.quote.isNotBlank())
        }
        return note
    }

    fun markdown(notes: List<Note>, output: OutputStream) {
        output.bufferedWriter().use { writer ->
            writer.write("# ${notes.first().title}\n\n")
            for (note in notes) {
                if (note.quote.isNotEmpty()) writer.write(note.quote.prependIndent("> ") + "\n\n")
                if (note.body.isNotEmpty()) writer.write(note.body + "\n\n")
                if (note.author.isNotBlank()) writer.write("— ${note.author}\n\n")
                writer.write("---\n\n")
            }
        }
    }
}
