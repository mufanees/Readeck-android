package com.example.project_readeck

import com.example.project_readeck.data.Annotation
import com.example.project_readeck.data.Bookmark
import com.example.project_readeck.data.BookmarkIcon
import com.example.project_readeck.data.BookmarkResources
import com.example.project_readeck.data.ReadeckRepository
import com.example.project_readeck.data.Thumbnail
import com.example.project_readeck.data.datastore.UserPreferences
import com.example.project_readeck.data.datastore.UserPreferencesRepository
import com.example.project_readeck.domain.ReaderUiState
import com.example.project_readeck.domain.ReaderViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class ReaderViewModelArchiveTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: ReadeckRepository
    private lateinit var prefsRepo: UserPreferencesRepository
    private lateinit var viewModel: ReaderViewModel

    private val bookmarkId = "bookmark-123"
    private val testBookmark = Bookmark(
        id = bookmarkId,
        title = "Test Article",
        url = "https://example.com/article",
        description = "A test article",
        resources = BookmarkResources(
            thumbnail = Thumbnail("https://example.com/thumb.jpg"),
            icon = BookmarkIcon("https://example.com/icon.png")
        )
    )

    @Before
    fun setup() {
        repository = mock()
        prefsRepo = mock()
        whenever(prefsRepo.userPreferencesFlow).thenReturn(flowOf(UserPreferences()))
        viewModel = ReaderViewModel(repository, prefsRepo)
    }

    private suspend fun kotlinx.coroutines.test.TestScope.loadArticle() {
        whenever(repository.getBookmarkDetails(bookmarkId)).thenReturn(testBookmark)
        whenever(repository.getArticleContent(bookmarkId)).thenReturn("<p>Article content</p>")
        whenever(repository.getBookmarkAnnotations(bookmarkId)).thenReturn(emptyList<Annotation>())
        viewModel.loadArticle(bookmarkId)
        advanceUntilIdle()
    }

    // ── Happy path ────────────────────────────────────────────────────────────

    @Test
    fun `archiveBookmark calls repository with correct id`() = runTest {
        loadArticle()

        viewModel.archiveBookmark()
        advanceUntilIdle()

        verify(repository).archiveBookmark(bookmarkId)
    }

    @Test
    fun `archiveBookmark sets archiveDone to true on success`() = runTest {
        loadArticle()
        assertFalse(viewModel.archiveDone.value)

        viewModel.archiveBookmark()
        advanceUntilIdle()

        assertTrue(viewModel.archiveDone.value)
    }

    @Test
    fun `archiveDoneHandled resets archiveDone to false`() = runTest {
        loadArticle()
        viewModel.archiveBookmark()
        advanceUntilIdle()
        assertTrue(viewModel.archiveDone.value)

        viewModel.archiveDoneHandled()

        assertFalse(viewModel.archiveDone.value)
    }

    @Test
    fun `archiveBookmark leaves highlightError null on success`() = runTest {
        loadArticle()

        viewModel.archiveBookmark()
        advanceUntilIdle()

        assertNull(viewModel.highlightError.value)
    }

    @Test
    fun `reader is in Success state before archive`() = runTest {
        loadArticle()

        val state = viewModel.uiState.value
        assertTrue(state is ReaderUiState.Success)
        assertEquals(bookmarkId, (state as ReaderUiState.Success).bookmark.id)
    }

    // ── Error path ────────────────────────────────────────────────────────────

    @Test
    fun `archiveBookmark sets highlightError when repository throws`() = runTest {
        loadArticle()
        whenever(repository.archiveBookmark(bookmarkId))
            .doAnswer { throw RuntimeException("Network error") }

        viewModel.archiveBookmark()
        advanceUntilIdle()

        val error = viewModel.highlightError.value
        assertTrue(error != null && error.contains("Archive failed"))
    }

    @Test
    fun `archiveBookmark does not set archiveDone on failure`() = runTest {
        loadArticle()
        whenever(repository.archiveBookmark(bookmarkId))
            .doAnswer { throw RuntimeException("Network error") }

        viewModel.archiveBookmark()
        advanceUntilIdle()

        assertFalse(viewModel.archiveDone.value)
    }

    // ── Guard: no article loaded ──────────────────────────────────────────────

    @Test
    fun `archiveBookmark does nothing when no article is loaded`() = runTest {
        // Do NOT call loadArticle — uiState is still Loading
        viewModel.archiveBookmark()
        advanceUntilIdle()

        assertFalse(viewModel.archiveDone.value)
        assertNull(viewModel.highlightError.value)
        verify(repository, never()).archiveBookmark(bookmarkId)
    }

    // ── Unarchive ─────────────────────────────────────────────────────────────

    @Test
    fun `unarchiveBookmark calls repository with correct id`() = runTest {
        loadArticle()

        viewModel.unarchiveBookmark()
        advanceUntilIdle()

        verify(repository).unarchiveBookmark(bookmarkId)
    }

    @Test
    fun `unarchiveBookmark sets unarchiveDone to true on success`() = runTest {
        loadArticle()
        assertFalse(viewModel.unarchiveDone.value)

        viewModel.unarchiveBookmark()
        advanceUntilIdle()

        assertTrue(viewModel.unarchiveDone.value)
    }

    @Test
    fun `unarchiveBookmark updates uiState bookmark to isArchived false`() = runTest {
        loadArticle()

        viewModel.unarchiveBookmark()
        advanceUntilIdle()

        val state = viewModel.uiState.value as? ReaderUiState.Success
        assertFalse(state?.bookmark?.isArchived ?: true)
    }

    @Test
    fun `unarchiveDoneHandled resets unarchiveDone to false`() = runTest {
        loadArticle()
        viewModel.unarchiveBookmark()
        advanceUntilIdle()

        viewModel.unarchiveDoneHandled()

        assertFalse(viewModel.unarchiveDone.value)
    }

    @Test
    fun `unarchiveBookmark sets highlightError when repository throws`() = runTest {
        loadArticle()
        whenever(repository.unarchiveBookmark(bookmarkId))
            .doAnswer { throw RuntimeException("Network error") }

        viewModel.unarchiveBookmark()
        advanceUntilIdle()

        val error = viewModel.highlightError.value
        assertTrue(error != null && error.contains("Unarchive failed"))
        assertFalse(viewModel.unarchiveDone.value)
    }

    @Test
    fun `unarchiveBookmark does nothing when no article is loaded`() = runTest {
        viewModel.unarchiveBookmark()
        advanceUntilIdle()

        assertFalse(viewModel.unarchiveDone.value)
        assertNull(viewModel.highlightError.value)
        verify(repository, never()).unarchiveBookmark(bookmarkId)
    }
}
