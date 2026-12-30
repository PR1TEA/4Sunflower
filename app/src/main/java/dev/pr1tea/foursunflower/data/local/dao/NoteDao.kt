// SPDX-License-Identifier: GPL-3.0-only
package dev.pr1tea.foursunflower.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import dev.pr1tea.foursunflower.data.local.entity.Note
import dev.pr1tea.foursunflower.data.local.entity.NoteGroup
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
    @Query("""
        SELECT n.contentHash, COALESCE(d.title, MIN(n.title)) AS title, d.id AS documentId, COUNT(*) AS count
        FROM notes n LEFT JOIN documents d ON d.contentHash = n.contentHash
        GROUP BY n.contentHash ORDER BY MAX(n.updatedAt) DESC
    """)
    fun groups(): Flow<List<NoteGroup>>

    @Query("SELECT EXISTS(SELECT 1 FROM documents WHERE contentHash = :hash)")
    fun matched(hash: String): Flow<Boolean>

    @Query("SELECT * FROM notes WHERE contentHash = :hash ORDER BY createdAt, id")
    fun observe(hash: String): Flow<List<Note>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(note: Note): Long

    @Update suspend fun update(note: Note)
    @Delete suspend fun delete(note: Note)

    @Transaction
    suspend fun merge(notes: List<Note>): Int = notes.count { insert(it) != -1L }
}
