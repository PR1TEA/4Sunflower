// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.data.files

import java.io.File
import java.util.UUID
import java.util.concurrent.TimeUnit

/** Each outgoing URI keeps its own snapshot, even when two articles have the same name. */
internal class ShareFiles(cacheDir: File) {
    private val root = File(cacheDir, "share")

    fun sweep(now: Long = System.currentTimeMillis()) {
        val cutoff = now - TimeUnit.DAYS.toMillis(1)
        root.listFiles()?.filter { it.lastModified() < cutoff }?.forEach { it.deleteRecursively() }
    }

    fun notes(name: String, bytes: ByteArray): File {
        require(name.endsWith(".4snote") && File(name).name == name)
        sweep()
        val directory = File(root, UUID.randomUUID().toString())
        check(directory.mkdirs())
        return File(directory, name).apply { writeBytes(bytes) }
    }

    fun prepare(source: File, originalName: String, title: String): File {
        val name = shareName(originalName, title, source.extension)
        sweep()
        val directory = File(root, UUID.randomUUID().toString())
        try {
            return source.copyTo(File(directory, name))
        } catch (e: Exception) {
            directory.deleteRecursively()
            throw e
        }
    }
}

internal fun shareName(original: String, title: String, extension: String): String {
    require(extension in ImportRules.ALLOWED_EXTENSIONS)
    val name = ImportRules.sanitizeDisplayName(original).orEmpty()
    val matches = ImportRules.normalizedExtension(name) == extension
    val suffix = if (matches) name.takeLast(extension.length + 1) else ".$extension"
    val stem = when {
        matches -> name.dropLast(suffix.length)
        ImportRules.normalizedExtension(name) != null -> name.substringBeforeLast('.')
        else -> name
    }.ifBlank { title }.replace(Regex("""[\\/:*?"<>|\p{Cc}\u202A-\u202E\u2066-\u2069]"""), "_")
        .trim().trim('.').ifBlank { "article" }

    // Android limits a filename component to 255 bytes. Never split a UTF-8 character.
    var end = minOf(stem.length, 255 - suffix.length)
    while (end > 0 && (stem[end - 1].isHighSurrogate() ||
            stem.substring(0, end).toByteArray().size + suffix.length > 255)) {
        end--
    }
    return stem.take(end) + suffix
}
