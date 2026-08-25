package com.offpolice.didi.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.offpolice.didi.adblock.AdBlockEngine
import com.offpolice.didi.data.database.BookmarkEntity
import com.offpolice.didi.data.database.BrowserDatabase
import com.offpolice.didi.data.database.HistoryEntity
import com.offpolice.didi.data.preferences.PreferencesManager
import com.offpolice.didi.data.repository.BrowserRepository
import com.offpolice.didi.model.SearchEngine
import com.offpolice.didi.model.WebTab
import com.offpolice.didi.ui.components.WebContextMenuTarget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BrowserUiState(
    val regularTabs: List<WebTab> = listOf(WebTab(title = "Новая вкладка")),
    val incognitoTabs: List<WebTab> = emptyList(),
    val currentRegularTabIndex: Int = 0,
    val currentIncognitoTabIndex: Int = 0,
    val isIncognitoMode: Boolean = false,
    val isAdBlockerEnabled: Boolean = true,
    val totalBlockedAds: Int = 0,
    val isBookmarked: Boolean = false,
    val isTabSwitcherOpen: Boolean = false,
    val isMenuSheetOpen: Boolean = false,
    val isBookmarksDialogOpen: Boolean = false,
    val isHistoryDialogOpen: Boolean = false,
    val isSettingsDialogOpen: Boolean = false,
    val isAdBlockerDialogOpen: Boolean = false,
    val isFindInPageOpen: Boolean = false,
    val findQuery: String = "",
    val findActiveMatch: Int = 0,
    val findTotalMatches: Int = 0,
    val isSearchEnginePickerOpen: Boolean = false,
    val contextMenuTarget: WebContextMenuTarget? = null
) {
    val currentTabs: List<WebTab>
        get() = if (isIncognitoMode) incognitoTabs else regularTabs

    val currentTabIndex: Int
        get() = if (isIncognitoMode) currentIncognitoTabIndex else currentRegularTabIndex

    val activeTab: WebTab?
        get() {
            val list = currentTabs
            val idx = currentTabIndex
            return if (list.isNotEmpty() && idx in list.indices) list[idx] else list.firstOrNull()
        }
}

class BrowserViewModel(application: Application) : AndroidViewModel(application) {

    private val db = BrowserDatabase.getInstance(application)
    private val repository = BrowserRepository(
        bookmarkDao = db.bookmarkDao(),
        historyDao = db.historyDao(),
        searchEngineDao = db.searchEngineDao()
    )
    private val prefs = PreferencesManager(application)

    private val _uiState = MutableStateFlow(
        BrowserUiState(
            isAdBlockerEnabled = prefs.isAdBlockerEnabled
        )
    )
    val uiState: StateFlow<BrowserUiState> = _uiState.asStateFlow()

    val searchEngines: StateFlow<List<SearchEngine>> = repository.searchEngines
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SearchEngine.DEFAULT_LIST)

    private val _selectedSearchEngine = MutableStateFlow<SearchEngine>(SearchEngine.GOOGLE)
    val selectedSearchEngine: StateFlow<SearchEngine> = _selectedSearchEngine.asStateFlow()

    val bookmarks: StateFlow<List<BookmarkEntity>> = repository.allBookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val history: StateFlow<List<HistoryEntity>> = repository.allHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _historySearchQuery = MutableStateFlow("")
    val historySearchQuery: StateFlow<String> = _historySearchQuery.asStateFlow()

    val filteredHistory: StateFlow<List<HistoryEntity>> = combine(
        history,
        _historySearchQuery
    ) { allHistory, query ->
        if (query.isBlank()) {
            allHistory
        } else {
            allHistory.filter {
                it.title.contains(query, ignoreCase = true) || it.url.contains(query, ignoreCase = true)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        AdBlockEngine.isEnabled = prefs.isAdBlockerEnabled
        
        // Immediate synchronous engine restore from memory/preferences without disk delay
        val savedId = prefs.defaultSearchEngineId
        val initialEngine = SearchEngine.DEFAULT_LIST.find { it.id == savedId } ?: SearchEngine.GOOGLE
        _selectedSearchEngine.value = initialEngine

        viewModelScope.launch(Dispatchers.IO) {
            repository.ensureDefaultSearchEngines()
        }

        viewModelScope.launch {
            searchEngines.collect { list ->
                val currentSavedId = prefs.defaultSearchEngineId
                val engine = list.find { it.id == currentSavedId } ?: initialEngine
                _selectedSearchEngine.value = engine
            }
        }
    }

    fun setSelectedSearchEngine(engine: SearchEngine) {
        _selectedSearchEngine.value = engine
        prefs.defaultSearchEngineId = engine.id
    }

    fun addCustomSearchEngine(name: String, searchUrl: String, homeUrl: String) {
        if (name.isBlank() || searchUrl.isBlank()) return
        viewModelScope.launch {
            val engine = SearchEngine(
                id = "custom_${System.currentTimeMillis()}",
                name = name.trim(),
                searchUrl = searchUrl.trim(),
                homeUrl = homeUrl.trim().ifEmpty { searchUrl.trim() },
                isCustom = true,
                iconKey = "custom"
            )
            repository.addSearchEngine(engine)
            setSelectedSearchEngine(engine)
        }
    }

    fun deleteCustomSearchEngine(id: String) {
        viewModelScope.launch {
            repository.deleteSearchEngine(id)
            if (_selectedSearchEngine.value.id == id) {
                setSelectedSearchEngine(SearchEngine.GOOGLE)
            }
        }
    }

    // --- Tab Management ---

    fun addNewTab(url: String = "about:blank", isIncognito: Boolean = _uiState.value.isIncognitoMode) {
        val newTab = WebTab(
            url = url,
            title = if (url == "about:blank" || url.isEmpty()) "Новая вкладка" else url,
            isIncognito = isIncognito
        )

        _uiState.value = if (isIncognito) {
            val updated = _uiState.value.incognitoTabs + newTab
            _uiState.value.copy(
                incognitoTabs = updated,
                currentIncognitoTabIndex = updated.size - 1,
                isIncognitoMode = true,
                isTabSwitcherOpen = false
            )
        } else {
            val updated = _uiState.value.regularTabs + newTab
            _uiState.value.copy(
                regularTabs = updated,
                currentRegularTabIndex = updated.size - 1,
                isIncognitoMode = false,
                isTabSwitcherOpen = false
            )
        }
    }

    fun selectTab(tabId: String, isIncognito: Boolean) {
        if (isIncognito) {
            val idx = _uiState.value.incognitoTabs.indexOfFirst { it.id == tabId }
            if (idx >= 0) {
                _uiState.value = _uiState.value.copy(
                    currentIncognitoTabIndex = idx,
                    isIncognitoMode = true,
                    isTabSwitcherOpen = false
                )
            }
        } else {
            val idx = _uiState.value.regularTabs.indexOfFirst { it.id == tabId }
            if (idx >= 0) {
                _uiState.value = _uiState.value.copy(
                    currentRegularTabIndex = idx,
                    isIncognitoMode = false,
                    isTabSwitcherOpen = false
                )
            }
        }
        checkBookmarkState()
    }

    fun closeTab(tabId: String) {
        val state = _uiState.value
        if (state.isIncognitoMode) {
            val list = state.incognitoTabs.toMutableList()
            val index = list.indexOfFirst { it.id == tabId }
            if (index >= 0) {
                list[index].webView?.destroy()
                list.removeAt(index)
                val newIndex = when {
                    list.isEmpty() -> 0
                    state.currentIncognitoTabIndex >= list.size -> list.size - 1
                    state.currentIncognitoTabIndex > index -> state.currentIncognitoTabIndex - 1
                    else -> state.currentIncognitoTabIndex
                }
                _uiState.value = state.copy(
                    incognitoTabs = list,
                    currentIncognitoTabIndex = newIndex,
                    isIncognitoMode = if (list.isEmpty() && state.regularTabs.isNotEmpty()) false else state.isIncognitoMode
                )
            }
        } else {
            val list = state.regularTabs.toMutableList()
            val index = list.indexOfFirst { it.id == tabId }
            if (index >= 0) {
                list[index].webView?.destroy()
                list.removeAt(index)
                if (list.isEmpty()) {
                    list.add(WebTab(title = "Новая вкладка"))
                }
                val newIndex = when {
                    state.currentRegularTabIndex >= list.size -> list.size - 1
                    state.currentRegularTabIndex > index -> state.currentRegularTabIndex - 1
                    else -> state.currentRegularTabIndex
                }
                _uiState.value = state.copy(
                    regularTabs = list,
                    currentRegularTabIndex = newIndex
                )
            }
        }
        checkBookmarkState()
    }

    fun closeAllTabs(isIncognito: Boolean) {
        val state = _uiState.value
        if (isIncognito) {
            state.incognitoTabs.forEach { it.webView?.destroy() }
            _uiState.value = state.copy(
                incognitoTabs = emptyList(),
                currentIncognitoTabIndex = 0,
                isIncognitoMode = false
            )
        } else {
            state.regularTabs.forEach { it.webView?.destroy() }
            val defaultTab = WebTab(title = "Новая вкладка")
            _uiState.value = state.copy(
                regularTabs = listOf(defaultTab),
                currentRegularTabIndex = 0
            )
        }
    }

    fun switchIncognitoMode(isIncognito: Boolean) {
        if (isIncognito && _uiState.value.incognitoTabs.isEmpty()) {
            addNewTab(isIncognito = true)
        } else {
            _uiState.value = _uiState.value.copy(isIncognitoMode = isIncognito)
        }
        checkBookmarkState()
    }

    // --- Tab Updates ---

    fun onTabUrlChanged(tabId: String, url: String) {
        updateTab(tabId) { it.copy(url = url) }
        checkBookmarkState()
        val active = _uiState.value.activeTab
        if (active != null && !active.isIncognito && !active.isBlank) {
            viewModelScope.launch {
                repository.addHistory(active.title, url)
            }
        }
    }

    fun onTabTitleChanged(tabId: String, title: String) {
        updateTab(tabId) { it.copy(title = title.ifBlank { "Новая вкладка" }) }
        val active = _uiState.value.activeTab
        if (active != null && !active.isIncognito && !active.isBlank) {
            viewModelScope.launch {
                repository.addHistory(title, active.url)
            }
        }
    }

    fun onTabProgressChanged(tabId: String, progress: Int, isLoading: Boolean) {
        updateTab(tabId) { it.copy(progress = progress, isLoading = isLoading) }
    }

    fun onTabFaviconChanged(tabId: String, favicon: Bitmap?) {
        updateTab(tabId) { it.copy(favicon = favicon) }
    }

    fun onTabNavigationStateChanged(
        tabId: String,
        canGoBack: Boolean,
        canGoForward: Boolean,
        isSecure: Boolean
    ) {
        updateTab(tabId) {
            it.copy(
                canGoBack = canGoBack,
                canGoForward = canGoForward,
                isSecure = isSecure
            )
        }
    }

    fun onAdBlockedOnTab(tabId: String) {
        updateTab(tabId) { it.copy(blockedAdsCount = it.blockedAdsCount + 1) }
        _uiState.value = _uiState.value.copy(
            totalBlockedAds = AdBlockEngine.totalBlockedCount.get()
        )
    }

    fun toggleDesktopModeForActiveTab() {
        val active = _uiState.value.activeTab ?: return
        val newDesktop = !active.isDesktopMode
        updateTab(active.id) { it.copy(isDesktopMode = newDesktop) }
        active.webView?.let { wv ->
            wv.settings.userAgentString = if (newDesktop) {
                "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.0.0 Safari/537.36"
            } else {
                null
            }
            wv.reload()
        }
    }

    private fun updateTab(tabId: String, transform: (WebTab) -> WebTab) {
        val state = _uiState.value
        val regularIndex = state.regularTabs.indexOfFirst { it.id == tabId }
        if (regularIndex >= 0) {
            val updated = state.regularTabs.toMutableList()
            updated[regularIndex] = transform(updated[regularIndex])
            _uiState.value = state.copy(regularTabs = updated)
            return
        }

        val incognitoIndex = state.incognitoTabs.indexOfFirst { it.id == tabId }
        if (incognitoIndex >= 0) {
            val updated = state.incognitoTabs.toMutableList()
            updated[incognitoIndex] = transform(updated[incognitoIndex])
            _uiState.value = state.copy(incognitoTabs = updated)
        }
    }

    // --- Browser Navigation ---

    fun loadInput(input: String) {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return

        val url = when {
            trimmed.startsWith("http://") || trimmed.startsWith("https://") -> trimmed
            trimmed.contains(".") && !trimmed.contains(" ") -> "https://$trimmed"
            else -> _selectedSearchEngine.value.buildSearchUrl(trimmed)
        }

        val active = _uiState.value.activeTab
        if (active != null) {
            updateTab(active.id) { it.copy(url = url, title = url, progress = 10, isLoading = true) }
            active.webView?.loadUrl(url)
        } else {
            addNewTab(url = url)
        }
    }

    fun goBack() {
        val active = _uiState.value.activeTab ?: return
        if (active.webView?.canGoBack() == true) {
            active.webView?.goBack()
        }
    }

    fun goForward() {
        val active = _uiState.value.activeTab ?: return
        if (active.webView?.canGoForward() == true) {
            active.webView?.goForward()
        }
    }

    fun reload() {
        val active = _uiState.value.activeTab ?: return
        active.webView?.reload()
    }

    fun stopLoading() {
        val active = _uiState.value.activeTab ?: return
        active.webView?.stopLoading()
    }

    fun goHome() {
        val active = _uiState.value.activeTab ?: return
        updateTab(active.id) { it.copy(url = "about:blank", title = "Новая вкладка", favicon = null) }
        active.webView?.loadUrl("about:blank")
    }

    // --- Bookmarks ---

    fun toggleBookmarkCurrentPage() {
        val active = _uiState.value.activeTab ?: return
        if (active.isBlank) return

        viewModelScope.launch {
            if (_uiState.value.isBookmarked) {
                repository.removeBookmarkByUrl(active.url)
                _uiState.value = _uiState.value.copy(isBookmarked = false)
            } else {
                repository.addBookmark(active.title, active.url)
                _uiState.value = _uiState.value.copy(isBookmarked = true)
            }
        }
    }

    private fun checkBookmarkState() {
        val active = _uiState.value.activeTab
        if (active == null || active.isBlank) {
            _uiState.value = _uiState.value.copy(isBookmarked = false)
            return
        }
        viewModelScope.launch {
            val bookmarked = repository.isBookmarked(active.url)
            _uiState.value = _uiState.value.copy(isBookmarked = bookmarked)
        }
    }

    fun deleteBookmark(id: Long) {
        viewModelScope.launch {
            repository.deleteBookmark(id)
            checkBookmarkState()
        }
    }

    // --- History ---

    fun setHistorySearchQuery(query: String) {
        _historySearchQuery.value = query
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch {
            repository.deleteHistoryItem(id)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    // --- Ad Blocker ---

    fun toggleAdBlocker() {
        val newEnabled = !_uiState.value.isAdBlockerEnabled
        AdBlockEngine.isEnabled = newEnabled
        prefs.isAdBlockerEnabled = newEnabled
        _uiState.value = _uiState.value.copy(
            isAdBlockerEnabled = newEnabled
        )
    }

    // --- UI Sheets / Dialogs Visibility ---

    fun setTabSwitcherOpen(isOpen: Boolean) {
        _uiState.value = _uiState.value.copy(isTabSwitcherOpen = isOpen)
    }

    fun setMenuSheetOpen(isOpen: Boolean) {
        _uiState.value = _uiState.value.copy(isMenuSheetOpen = isOpen)
    }

    fun setBookmarksDialogOpen(isOpen: Boolean) {
        _uiState.value = _uiState.value.copy(isBookmarksDialogOpen = isOpen)
    }

    fun setHistoryDialogOpen(isOpen: Boolean) {
        _uiState.value = _uiState.value.copy(isHistoryDialogOpen = isOpen)
    }

    fun setSettingsDialogOpen(isOpen: Boolean) {
        _uiState.value = _uiState.value.copy(isSettingsDialogOpen = isOpen)
    }

    fun setAdBlockerDialogOpen(isOpen: Boolean) {
        _uiState.value = _uiState.value.copy(isAdBlockerDialogOpen = isOpen)
    }

    fun setSearchEnginePickerOpen(isOpen: Boolean) {
        _uiState.value = _uiState.value.copy(isSearchEnginePickerOpen = isOpen)
    }

    fun setFindInPageOpen(isOpen: Boolean) {
        _uiState.value = _uiState.value.copy(
            isFindInPageOpen = isOpen,
            findQuery = if (isOpen) _uiState.value.findQuery else ""
        )
        if (!isOpen) {
            val active = _uiState.value.activeTab
            active?.webView?.clearMatches()
        }
    }

    fun onFindQueryChanged(query: String) {
        _uiState.value = _uiState.value.copy(findQuery = query)
        val active = _uiState.value.activeTab ?: return
        if (query.isNotBlank()) {
            active.webView?.findAllAsync(query)
        } else {
            active.webView?.clearMatches()
            _uiState.value = _uiState.value.copy(findActiveMatch = 0, findTotalMatches = 0)
        }
    }

    fun findNextMatch() {
        val active = _uiState.value.activeTab ?: return
        active.webView?.findNext(true)
    }

    fun findPreviousMatch() {
        val active = _uiState.value.activeTab ?: return
        active.webView?.findNext(false)
    }

    fun updateFindMatches(active: Int, total: Int) {
        _uiState.value = _uiState.value.copy(
            findActiveMatch = active,
            findTotalMatches = total
        )
    }

    // --- Web Context Menu (Image & Link long-press) ---

    fun showImageContextMenu(imageUrl: String, linkUrl: String? = null, title: String? = null, altText: String? = null) {
        _uiState.value = _uiState.value.copy(
            contextMenuTarget = WebContextMenuTarget.ImageTarget(
                imageUrl = imageUrl,
                linkUrl = linkUrl,
                title = title,
                altText = altText
            )
        )
    }

    fun showLinkContextMenu(linkUrl: String, title: String? = null, linkText: String? = null) {
        _uiState.value = _uiState.value.copy(
            contextMenuTarget = WebContextMenuTarget.LinkTarget(
                linkUrl = linkUrl,
                title = title,
                linkText = linkText
            )
        )
    }

    fun dismissContextMenu() {
        _uiState.value = _uiState.value.copy(contextMenuTarget = null)
    }
}
