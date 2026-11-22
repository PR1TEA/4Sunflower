package dev.pr1tea.foursunflower.data

import android.content.Context
import dev.pr1tea.foursunflower.R
import dev.pr1tea.foursunflower.markdown.DefaultMarkdownParser
import dev.pr1tea.foursunflower.markdown.MarkdownParser
import dev.pr1tea.foursunflower.markdown.model.Block
import dev.pr1tea.foursunflower.markdown.model.plainText
import kotlin.math.ceil

/**
 * 書庫中的一份文件：已解析好的區塊，加上列表需要的摘要資訊。
 */
data class LibraryDocument(
    val id: String,
    val title: String,
    val excerpt: String,
    val readingMinutes: Int,
    val blocks: List<Block>,
)

/**
 * 文件來源。
 *
 * 目前只提供 App 內建的範例文件（放在 res/raw，離線可用、UTF-8 解碼）。
 * 之後接上本機檔案時，只需在此新增來源，UI 不必改動。
 */
class DocumentRepository(
    context: Context,
    private val parser: MarkdownParser = DefaultMarkdownParser,
) {
    private val appContext = context.applicationContext

    private val documents: List<LibraryDocument> by lazy {
        SAMPLE_SOURCES.map(::load)
    }

    fun documents(): List<LibraryDocument> = documents

    fun document(id: String): LibraryDocument? = documents.firstOrNull { it.id == id }

    private fun load(source: SampleSource): LibraryDocument {
        val blocks = parser.parse(readText(source.rawResourceId))
        val title = blocks
            .filterIsInstance<Block.Heading>()
            .firstOrNull()
            ?.inlines
            ?.plainText()
            ?.takeIf { it.isNotBlank() }
            ?: appContext.getString(R.string.untitled_document)

        val excerpt = blocks
            .filterIsInstance<Block.Paragraph>()
            .firstOrNull()
            ?.inlines
            ?.plainText()
            .orEmpty()

        val characters = blocks.plainText().count { !it.isWhitespace() }
        val minutes = ceil(characters / CHARACTERS_PER_MINUTE).toInt().coerceAtLeast(1)

        return LibraryDocument(
            id = source.id,
            title = title,
            excerpt = excerpt,
            readingMinutes = minutes,
            blocks = blocks,
        )
    }

    private fun readText(rawResourceId: Int): String =
        appContext.resources.openRawResource(rawResourceId)
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }

    private class SampleSource(val id: String, val rawResourceId: Int)

    private companion object {
        const val CHARACTERS_PER_MINUTE = 400.0

        val SAMPLE_SOURCES = listOf(
            SampleSource("welcome", R.raw.sample_welcome),
            SampleSource("reading", R.raw.sample_reading),
            SampleSource("reference", R.raw.sample_reference),
        )
    }
}
