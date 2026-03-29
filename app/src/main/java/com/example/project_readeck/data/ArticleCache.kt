package com.example.project_readeck.data

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Persistent file-based cache for article HTML content.
 * Stored in filesDir/articles/{bookmarkId}.html — survives app restarts, not cleared by OS.
 */
@Singleton
class ArticleCache @Inject constructor(@ApplicationContext context: Context) {

    private val dir = File(context.filesDir, "articles").also { it.mkdirs() }

    fun get(bookmarkId: String): String? {
        val file = File(dir, "$bookmarkId.html")
        return if (file.exists()) file.readText() else null
    }

    fun put(bookmarkId: String, html: String) {
        File(dir, "$bookmarkId.html").writeText(html)
    }

    fun has(bookmarkId: String): Boolean = File(dir, "$bookmarkId.html").exists()

    fun delete(bookmarkId: String) {
        File(dir, "$bookmarkId.html").delete()
    }
}
