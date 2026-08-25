package com.offpolice.didi.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.offpolice.didi.ui.components.AdBlockerInfoDialog
import com.offpolice.didi.ui.components.AddressBar
import com.offpolice.didi.ui.components.BookmarksDialog
import com.offpolice.didi.ui.components.BottomBar
import com.offpolice.didi.ui.components.FindInPageBar
import com.offpolice.didi.ui.components.HistoryDialog
import com.offpolice.didi.ui.components.HomePage
import com.offpolice.didi.ui.components.MenuBottomSheet
import com.offpolice.didi.ui.components.SettingsDialog
import com.offpolice.didi.ui.components.TabSwitcherSheet
import com.offpolice.didi.ui.components.WebContextMenuSheet
import com.offpolice.didi.ui.components.WebViewContainer
import com.offpolice.didi.ui.theme.MyApplicationTheme

@Composable
fun BrowserScreen(
    viewModel: BrowserViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchEngines by viewModel.searchEngines.collectAsStateWithLifecycle()
    val selectedSearchEngine by viewModel.selectedSearchEngine.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val filteredHistory by viewModel.filteredHistory.collectAsStateWithLifecycle()
    val historySearchQuery by viewModel.historySearchQuery.collectAsStateWithLifecycle()

    val activeTab = uiState.activeTab
    val focusManager = LocalFocusManager.current

    // Handle system back button
    BackHandler(enabled = true) {
        when {
            uiState.contextMenuTarget != null -> viewModel.dismissContextMenu()
            uiState.isFindInPageOpen -> viewModel.setFindInPageOpen(false)
            uiState.isBookmarksDialogOpen -> viewModel.setBookmarksDialogOpen(false)
            uiState.isHistoryDialogOpen -> viewModel.setHistoryDialogOpen(false)
            uiState.isSettingsDialogOpen -> viewModel.setSettingsDialogOpen(false)
            uiState.isAdBlockerDialogOpen -> viewModel.setAdBlockerDialogOpen(false)
            uiState.isTabSwitcherOpen -> viewModel.setTabSwitcherOpen(false)
            activeTab?.canGoBack == true -> viewModel.goBack()
            activeTab?.isBlank == false -> viewModel.goHome()
            else -> {
                // If in incognito with tabs, close them or exit
                if (uiState.isIncognitoMode) {
                    viewModel.switchIncognitoMode(false)
                }
            }
        }
    }

    MyApplicationTheme(
        isIncognito = uiState.isIncognitoMode
    ) {
        Scaffold(
            topBar = {
                val isHomePage = activeTab == null || activeTab.isBlank
                if (!isHomePage || uiState.isFindInPageOpen) {
                    Column(modifier = Modifier.statusBarsPadding()) {
                        if (!isHomePage) {
                            AddressBar(
                                activeTab = activeTab,
                                isAdBlockerEnabled = uiState.isAdBlockerEnabled,
                                isBookmarked = uiState.isBookmarked,
                                selectedSearchEngine = selectedSearchEngine,
                                availableSearchEngines = searchEngines,
                                onSelectSearchEngine = { viewModel.setSelectedSearchEngine(it) },
                                onSubmitUrl = { viewModel.loadInput(it) },
                                onReload = { viewModel.reload() },
                                onStopLoading = { viewModel.stopLoading() },
                                onToggleBookmark = { viewModel.toggleBookmarkCurrentPage() },
                                onOpenAdBlockerInfo = { viewModel.setAdBlockerDialogOpen(true) }
                            )
                        }

                        AnimatedVisibility(
                            visible = uiState.isFindInPageOpen,
                            enter = slideInVertically() + fadeIn(),
                            exit = slideOutVertically() + fadeOut()
                        ) {
                            FindInPageBar(
                                query = uiState.findQuery,
                                activeMatch = uiState.findActiveMatch,
                                totalMatches = uiState.findTotalMatches,
                                onQueryChange = { viewModel.onFindQueryChanged(it) },
                                onNextMatch = { viewModel.findNextMatch() },
                                onPreviousMatch = { viewModel.findPreviousMatch() },
                                onClose = { viewModel.setFindInPageOpen(false) }
                            )
                        }
                    }
                }
            },
            bottomBar = {
                BottomBar(
                    activeTab = activeTab,
                    tabsCount = if (uiState.isIncognitoMode) uiState.incognitoTabs.size else uiState.regularTabs.size,
                    isIncognito = uiState.isIncognitoMode,
                    onGoBack = { viewModel.goBack() },
                    onGoForward = { viewModel.goForward() },
                    onGoHome = { viewModel.goHome() },
                    onOpenTabSwitcher = { viewModel.setTabSwitcherOpen(true) },
                    onOpenMenu = { viewModel.setMenuSheetOpen(true) }
                )
            },
            modifier = modifier.fillMaxSize()
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        focusManager.clearFocus()
                    }
            ) {
                if (activeTab == null || activeTab.isBlank) {
                    HomePage(
                        isIncognito = uiState.isIncognitoMode,
                        isAdBlockerEnabled = uiState.isAdBlockerEnabled,
                        totalBlockedAds = uiState.totalBlockedAds,
                        selectedSearchEngine = selectedSearchEngine,
                        availableSearchEngines = searchEngines,
                        onSelectSearchEngine = { viewModel.setSelectedSearchEngine(it) },
                        onNavigateUrl = { viewModel.loadInput(it) }
                    )
                } else {
                    WebViewContainer(
                        tab = activeTab,
                        isAdBlockerEnabled = uiState.isAdBlockerEnabled,
                        onUrlChanged = { viewModel.onTabUrlChanged(activeTab.id, it) },
                        onTitleChanged = { viewModel.onTabTitleChanged(activeTab.id, it) },
                        onProgressChanged = { progress, isLoading ->
                            viewModel.onTabProgressChanged(activeTab.id, progress, isLoading)
                        },
                        onFaviconChanged = { viewModel.onTabFaviconChanged(activeTab.id, it) },
                        onNavigationStateChanged = { canBack, canFwd, isSec ->
                            viewModel.onTabNavigationStateChanged(activeTab.id, canBack, canFwd, isSec)
                        },
                        onAdBlocked = { viewModel.onAdBlockedOnTab(activeTab.id) },
                        onFindMatchesUpdated = { cur, tot -> viewModel.updateFindMatches(cur, tot) },
                        onShowImageContextMenu = { imageUrl, linkUrl, title, altText ->
                            viewModel.showImageContextMenu(imageUrl, linkUrl, title, altText)
                        },
                        onShowLinkContextMenu = { linkUrl, title, linkText ->
                            viewModel.showLinkContextMenu(linkUrl, title, linkText)
                        }
                    )
                }
            }
        }

        // Web Context Menu (Long-press on Image or Link)
        uiState.contextMenuTarget?.let { target ->
            WebContextMenuSheet(
                target = target,
                onOpenInNewTab = { url, isIncognito ->
                    viewModel.addNewTab(url = url, isIncognito = isIncognito)
                },
                onOpenUrlInActiveTab = { url ->
                    viewModel.loadInput(url)
                },
                onDismiss = { viewModel.dismissContextMenu() }
            )
        }

        // Tab Switcher Dialog/Sheet
        if (uiState.isTabSwitcherOpen) {
            TabSwitcherSheet(
                regularTabs = uiState.regularTabs,
                incognitoTabs = uiState.incognitoTabs,
                currentRegularTabIndex = uiState.currentRegularTabIndex,
                currentIncognitoTabIndex = uiState.currentIncognitoTabIndex,
                isIncognitoMode = uiState.isIncognitoMode,
                onSelectTab = { tabId, isIncognito -> viewModel.selectTab(tabId, isIncognito) },
                onCloseTab = { viewModel.closeTab(it) },
                onCloseAllTabs = { viewModel.closeAllTabs(it) },
                onAddNewTab = { viewModel.addNewTab(isIncognito = it) },
                onSwitchMode = { viewModel.switchIncognitoMode(it) },
                onDismiss = { viewModel.setTabSwitcherOpen(false) }
            )
        }

        // Main Menu Bottom Sheet
        if (uiState.isMenuSheetOpen) {
            MenuBottomSheet(
                activeTab = activeTab,
                isAdBlockerEnabled = uiState.isAdBlockerEnabled,
                onAddNewTab = { viewModel.addNewTab(isIncognito = false) },
                onAddNewIncognitoTab = { viewModel.addNewTab(isIncognito = true) },
                onReload = { viewModel.reload() },
                onOpenBookmarks = { viewModel.setBookmarksDialogOpen(true) },
                onOpenHistory = { viewModel.setHistoryDialogOpen(true) },
                onOpenSettings = { viewModel.setSettingsDialogOpen(true) },
                onOpenFindInPage = { viewModel.setFindInPageOpen(true) },
                onToggleDesktopMode = { viewModel.toggleDesktopModeForActiveTab() },
                onToggleAdBlocker = { viewModel.toggleAdBlocker() },
                onDismiss = { viewModel.setMenuSheetOpen(false) }
            )
        }

        // Bookmarks Dialog
        if (uiState.isBookmarksDialogOpen) {
            BookmarksDialog(
                bookmarks = bookmarks,
                onOpenBookmark = { viewModel.loadInput(it) },
                onDeleteBookmark = { viewModel.deleteBookmark(it) },
                onDismiss = { viewModel.setBookmarksDialogOpen(false) }
            )
        }

        // History Dialog
        if (uiState.isHistoryDialogOpen) {
            HistoryDialog(
                historyList = filteredHistory,
                searchQuery = historySearchQuery,
                onSearchQueryChange = { viewModel.setHistorySearchQuery(it) },
                onOpenHistoryItem = { viewModel.loadInput(it) },
                onDeleteHistoryItem = { viewModel.deleteHistoryItem(it) },
                onClearAllHistory = { viewModel.clearAllHistory() },
                onDismiss = { viewModel.setHistoryDialogOpen(false) }
            )
        }

        // Settings Dialog
        if (uiState.isSettingsDialogOpen) {
            SettingsDialog(
                selectedSearchEngine = selectedSearchEngine,
                availableSearchEngines = searchEngines,
                isAdBlockerEnabled = uiState.isAdBlockerEnabled,
                onSelectSearchEngine = { viewModel.setSelectedSearchEngine(it) },
                onAddCustomSearchEngine = { name, searchUrl, homeUrl ->
                    viewModel.addCustomSearchEngine(name, searchUrl, homeUrl)
                },
                onDeleteCustomSearchEngine = { viewModel.deleteCustomSearchEngine(it) },
                onToggleAdBlocker = { viewModel.toggleAdBlocker() },
                onDismiss = { viewModel.setSettingsDialogOpen(false) }
            )
        }

        // AdBlocker Info Dialog
        if (uiState.isAdBlockerDialogOpen) {
            AdBlockerInfoDialog(
                activeTab = activeTab,
                isAdBlockerEnabled = uiState.isAdBlockerEnabled,
                totalBlockedAds = uiState.totalBlockedAds,
                onToggleAdBlocker = { viewModel.toggleAdBlocker() },
                onDismiss = { viewModel.setAdBlockerDialogOpen(false) }
            )
        }
    }
}
