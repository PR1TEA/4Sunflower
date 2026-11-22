package dev.pr1tea.foursunflower.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import dev.pr1tea.foursunflower.R
import dev.pr1tea.foursunflower.markdown.DefaultMarkdownParser
import dev.pr1tea.foursunflower.markdown.MarkdownParser
import dev.pr1tea.foursunflower.markdown.model.Block
import dev.pr1tea.foursunflower.markdown.model.plainText
import java.io.File
import java.io.IOException

/**
 * 由外部開啟的文件：已經解析完成，直接交給閱讀畫面。
 */
data class IncomingDocument(
    val title: String,
    val blocks: List<Block>,
)

/**
 * 把外部 Intent 轉成可閱讀的文件。
 *
 * 支援兩種來源：
 * - ACTION_VIEW：檔案管理員「開啟方式」（content:// 或 file://）
 * - ACTION_SEND：其他 App 分享過來的檔案（EXTRA_STREAM）或純文字（EXTRA_TEXT）
 *
 * 一律以 UTF-8 解碼。讀不到內容時回傳 null，由呼叫端決定如何提示。
 */
class IntentDocumentReader(
    context: Context,
    private val parser: MarkdownParser = DefaultMarkdownParser,
) {
    private val appContext = context.applicationContext

    fun read(intent: Intent?): IncomingDocument? {
        if (intent == null) return null

        val source = when (intent.action) {
            Intent.ACTION_VIEW -> intent.data?.let(::load)
            Intent.ACTION_SEND -> loadFromSend(intent)
            else -> null
        } ?: return null

        val blocks = parser.parse(source.markdown)
        val heading = blocks
            .filterIsInstance<Block.Heading>()
            .firstOrNull()
            ?.inlines
            ?.plainText()
            ?.takeIf { it.isNotBlank() }
        val fileName = source.displayName
            ?.substringAfterLast('/')
            ?.substringBeforeLast('.')

        return IncomingDocument(
            title = heading ?: fileName?.takeIf { it.isNotBlank() }
            ?: appContext.getString(R.string.untitled_document),
            blocks = blocks,
        )
    }

    private fun loadFromSend(intent: Intent): Source? {
        intent.streamUri()?.let { uri ->
            load(uri)?.let { return it }
        }
        val text = intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString()
        return text?.let { Source(markdown = it, displayName = null) }
    }

    private fun load(uri: Uri): Source? {
        val markdown = try {
            when (uri.scheme) {
                "content" -> appContext.contentResolver.openInputStream(uri)?.use { input ->
                    input.bufferedReader(Charsets.UTF_8).readText()
                }

                "file" -> uri.path?.let { File(it).readText(Charsets.UTF_8) }
                else -> null
            }
        } catch (e: IOException) {
            null
        } catch (e: SecurityException) {
            null
        }

        return markdown?.let { Source(markdown = it, displayName = displayName(uri)) }
    }

    private fun displayName(uri: Uri): String? = try {
        appContext.contentResolver
            .query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
    } catch (e: RuntimeException) {
        // file:// 等沒有 ContentProvider 的 URI 會丟 IllegalArgumentException
        null
    }

    private fun Intent.streamUri(): Uri? {
        val stream = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
        } else {
            @Suppress("DEPRECATION")
            getParcelableExtra(Intent.EXTRA_STREAM)
        }
        return stream ?: clipData?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.uri
    }

    private class Source(val markdown: String, val displayName: String?)
}
