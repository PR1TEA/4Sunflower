// SPDX-License-Identifier: GPL-3.0-only
package dev.pr1tea.foursunflower.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

// No document FK: a note survives deletion and reattaches only to identical bytes.
// An empty path denotes a document note. Offsets count UTF-16 units in rendered text.
@Entity(tableName = "notes", indices = [Index("contentHash")])
data class Note(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val contentHash: String,
    val title: String,
    val path: String = "",
    val offset: Int = 0,
    val quote: String = "",
    val body: String = "",
    val author: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = createdAt,
) {
    fun matches(text: String) = quote.isNotEmpty() && text.startsWith(quote, offset)
}

data class NoteGroup(
    val contentHash: String,
    val title: String,
    val documentId: Long?,
    val count: Int,
)
