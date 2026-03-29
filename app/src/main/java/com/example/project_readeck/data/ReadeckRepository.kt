package com.example.project_readeck.data

import com.example.project_readeck.data.db.BookmarkDao
import com.example.project_readeck.data.db.toBookmark
import com.example.project_readeck.data.db.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReadeckRepository @Inject constructor(
    private val networkClient: ReadeckNetworkClient,
    private val bookmarkDao: BookmarkDao,
    private val articleCache: ArticleCache
) {
    fun observeLibrary(): Flow<List<Bookmark>> =
        bookmarkDao.observeLibrary().map { entities -> entities.map { it.toBookmark() } }

    fun observeArchived(): Flow<List<Bookmark>> =
        bookmarkDao.observeArchived().map { entities -> entities.map { it.toBookmark() } }

    fun observeMarked(): Flow<List<Bookmark>> =
        bookmarkDao.observeMarked().map { it.map { e -> e.toBookmark() } }

    suspend fun refreshBookmarks() {
        val api = networkClient.getApi()
        val library = api.getBookmarks(isArchived = false)
        val archived = api.getBookmarks(isArchived = true)
        bookmarkDao.upsertAll((library + archived).map { it.toEntity() })
    }

    suspend fun searchBookmarks(query: String?, sort: String? = null): List<Bookmark> =
        networkClient.getApi().getBookmarks(isArchived = false, search = query, sort = sort)

    suspend fun createBookmark(url: String): Bookmark {
        val response = networkClient.getApi().createBookmark(BookmarkCreateRequest(url = url))
        if (response.isSuccessful) {
            val bookmark = response.body() ?: throw Exception("Empty response body")
            val bookmarkId = response.headers()["Bookmark-Id"]

            val finalBookmark = if (bookmark.id.isEmpty() && bookmarkId != null) {
                bookmark.copy(id = bookmarkId)
            } else {
                bookmark
            }

            if (finalBookmark.id.isNotEmpty()) {
                bookmarkDao.upsertAll(listOf(finalBookmark.toEntity()))
            }
            return finalBookmark
        } else {
            throw Exception("Failed to create bookmark: ${response.code()}")
        }
    }

    suspend fun archiveBookmark(id: String) {
        networkClient.getApi().updateBookmark(id, BookmarkUpdateRequest(isArchived = true))
        bookmarkDao.setArchived(id, true)
    }

    suspend fun unarchiveBookmark(id: String) {
        networkClient.getApi().updateBookmark(id, BookmarkUpdateRequest(isArchived = false))
        bookmarkDao.setArchived(id, false)
    }

    suspend fun markFavorite(id: String) {
        networkClient.getApi().updateBookmark(id, BookmarkUpdateRequest(isMarked = true))
        bookmarkDao.setMarked(id, true)
    }

    suspend fun unmarkFavorite(id: String) {
        networkClient.getApi().updateBookmark(id, BookmarkUpdateRequest(isMarked = false))
        bookmarkDao.setMarked(id, false)
    }

    suspend fun markAsRead(id: String) {
        networkClient.getApi().updateBookmark(id, BookmarkUpdateRequest(readProgress = 100))
        bookmarkDao.setReadProgress(id, 100)
    }

    suspend fun markAsUnread(id: String) {
        networkClient.getApi().updateBookmark(id, BookmarkUpdateRequest(readProgress = 0))
        bookmarkDao.setReadProgress(id, 0)
    }

    suspend fun updateReadProgress(id: String, progress: Int) {
        networkClient.getApi().updateBookmark(id, BookmarkUpdateRequest(readProgress = progress))
        bookmarkDao.setReadProgress(id, progress)
    }

    suspend fun deleteBookmark(id: String) {
        networkClient.getApi().deleteBookmark(id)
        bookmarkDao.deleteById(id)
        articleCache.delete(id)
    }

    suspend fun getShareLink(id: String): BookmarkShareLink =
        networkClient.getApi().getShareLink(id)

    suspend fun getBookmarkDetails(id: String): Bookmark =
        networkClient.getApi().getBookmarkDetails(id)

    suspend fun getArticleContent(id: String): String? {
        articleCache.get(id)?.let { return it }
        return runCatching { networkClient.getApi().getBookmarkArticle(id) }
            .getOrNull()
            ?.also { html -> articleCache.put(id, html) }
    }

    suspend fun getAnnotations(): List<Annotation> =
        networkClient.getApi().getAnnotations()

    suspend fun getBookmarkAnnotations(bookmarkId: String): List<Annotation> =
        networkClient.getApi().getBookmarkAnnotations(bookmarkId)

    suspend fun createAnnotation(bookmarkId: String, startSelector: String, startOffset: Int, endSelector: String, endOffset: Int): Annotation =
        networkClient.getApi().createAnnotation(
            bookmarkId,
            AnnotationRequest(startSelector, startOffset, endSelector, endOffset)
        )
}
