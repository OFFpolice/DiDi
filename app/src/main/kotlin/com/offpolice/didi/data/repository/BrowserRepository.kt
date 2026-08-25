package com.offpolice.didi.data.repository

import com.offpolice.didi.data.database.BookmarkDao
import com.offpolice.didi.data.database.BookmarkEntity
import com.offpolice.didi.data.database.HistoryDao
import com.offpolice.didi.data.database.HistoryEntity
import com.offpolice.didi.data.database.SearchEngineDao
import com.offpolice.didi.data.database.SearchEngineEntity
import com.offpolice.didi.model.SearchEngine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BrowserRepository(
    private val bookmarkDao: BookmarkDao,
    private val historyDao: HistoryDao,
    private val searchEngineDao: SearchEngineDao
) {
    // Bookmarks
    val allBookmarks: Flow<List<BookmarkEntity>> = bookmarkDao.getAllBookmarks()

    suspend fun isBookmarked(url: String): Boolean {
        return bookmarkDao.getBookmarkByUrl(url) != null
    }

    suspend fun addBookmark(title: String, url: String) {
        if (url.isEmpty() || url == "about:blank") return
        bookmarkDao.insertBookmark(BookmarkEntity(title = title.ifBlank { url }, url = url))
    }

    suspend fun removeBookmarkByUrl(url: String) {
        bookmarkDao.deleteBookmarkByUrl(url)
    }

    suspend fun deleteBookmark(id: Long) {
        bookmarkDao.deleteBookmarkById(id)
    }

    // History
    val allHistory: Flow<List<HistoryEntity>> = historyDao.getAllHistory()

    fun searchHistory(query: String): Flow<List<HistoryEntity>> = historyDao.searchHistory(query)

    suspend fun addHistory(title: String, url: String) {
        if (url.isEmpty() || url == "about:blank" || url.startsWith("data:")) return
        historyDao.insertHistory(
            HistoryEntity(
                title = title.ifBlank { url },
                url = url,
                visitedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteHistoryItem(id: Long) {
        historyDao.deleteHistoryById(id)
    }

    suspend fun clearHistory() {
        historyDao.clearAllHistory()
    }

    // Search Engines
    val searchEngines: Flow<List<SearchEngine>> = searchEngineDao.getAllSearchEngines().map { list ->
        if (list.isEmpty()) {
            SearchEngine.DEFAULT_LIST
        } else {
            list.map { it.toDomain() }
        }
    }

    suspend fun addSearchEngine(searchEngine: SearchEngine) {
        searchEngineDao.insertSearchEngine(SearchEngineEntity.fromDomain(searchEngine))
    }

    suspend fun deleteSearchEngine(id: String) {
        searchEngineDao.deleteSearchEngineById(id)
    }

    suspend fun ensureDefaultSearchEngines() {
        val defaultEntities = SearchEngine.DEFAULT_LIST.mapIndexed { index, engine ->
            SearchEngineEntity.fromDomain(engine, isDefault = index == 0)
        }
        searchEngineDao.insertSearchEngines(defaultEntities)
    }
}
