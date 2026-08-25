package com.offpolice.didi.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.offpolice.didi.model.SearchEngine
import com.offpolice.didi.model.WebTab
import com.offpolice.didi.ui.theme.AdBlockShieldGreen
import com.offpolice.didi.ui.theme.AdBlockShieldRed
import com.offpolice.didi.ui.theme.BrandDiDiPic
import com.offpolice.didi.ui.theme.BrandDuckDuckGo
import com.offpolice.didi.ui.theme.BrandGoogle
import com.offpolice.didi.ui.theme.BrandWikipedia
import com.offpolice.didi.ui.theme.BrandYandex
import com.offpolice.didi.ui.theme.SophisticatedOutline
import com.offpolice.didi.ui.theme.SophisticatedPrimary
import com.offpolice.didi.ui.theme.SophisticatedSurface
import com.offpolice.didi.ui.theme.SophisticatedSurfaceHigh

@Composable
fun AddressBar(
    activeTab: WebTab?,
    isAdBlockerEnabled: Boolean,
    isBookmarked: Boolean,
    selectedSearchEngine: SearchEngine,
    availableSearchEngines: List<SearchEngine>,
    onSelectSearchEngine: (SearchEngine) -> Unit,
    onSubmitUrl: (String) -> Unit,
    onReload: () -> Unit,
    onStopLoading: () -> Unit,
    onToggleBookmark: () -> Unit,
    onOpenAdBlockerInfo: () -> Unit,
    modifier: Modifier = Modifier
) {
    var textFieldValue by remember { mutableStateOf("") }
    var isFocused by remember { mutableStateOf(false) }
    var isSearchEngineDropdownOpen by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }

    val currentUrl = activeTab?.displayUrl ?: ""

    // Update text field value when activeTab URL changes and not focused
    LaunchedEffect(currentUrl, isFocused) {
        if (!isFocused) {
            textFieldValue = if (activeTab?.isBlank == true) "" else currentUrl
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                // Sophisticated Pill Capsule Address Bar Container
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(SophisticatedSurface)
                        .border(
                            width = 1.dp,
                            color = if (isFocused) SophisticatedPrimary else SophisticatedOutline.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(26.dp)
                        )
                        .padding(horizontal = 10.dp)
                ) {
                    // Search Engine Icon Badge Button
                    Box {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(SophisticatedSurfaceHigh)
                                .clickable { isSearchEngineDropdownOpen = true }
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            SearchEngineBadgeIcon(selectedSearchEngine)
                        }

                        DropdownMenu(
                            expanded = isSearchEngineDropdownOpen,
                            onDismissRequest = { isSearchEngineDropdownOpen = false }
                        ) {
                            Text(
                                text = "Поисковая система",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                            availableSearchEngines.forEach { engine ->
                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            SearchEngineBadgeIcon(engine)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(engine.name)
                                        }
                                    },
                                    onClick = {
                                        onSelectSearchEngine(engine)
                                        isSearchEngineDropdownOpen = false
                                    },
                                    modifier = Modifier.testTag("search_engine_${engine.id}")
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // SSL Lock Icon (if not blank)
                    if (activeTab?.isBlank == false && !isFocused) {
                        Icon(
                            imageVector = if (activeTab.isSecure) Icons.Default.Lock else Icons.Default.Warning,
                            contentDescription = if (activeTab.isSecure) "Защищено" else "Не защищено",
                            tint = if (activeTab.isSecure) SophisticatedPrimary else MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }

                    // URL / Search Input Field
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (textFieldValue.isEmpty() && !isFocused) {
                            Text(
                                text = "Search or type URL",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        BasicTextField(
                            value = textFieldValue,
                            onValueChange = { textFieldValue = it },
                            singleLine = true,
                            textStyle = TextStyle(
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Normal
                            ),
                            cursorBrush = SolidColor(SophisticatedPrimary),
                            keyboardOptions = KeyboardOptions(
                                imeAction = ImeAction.Go,
                                keyboardType = KeyboardType.Uri
                            ),
                            keyboardActions = KeyboardActions(
                                onGo = {
                                    onSubmitUrl(textFieldValue)
                                    focusManager.clearFocus()
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester)
                                .onFocusChanged { focusState ->
                                    isFocused = focusState.isFocused
                                    if (focusState.isFocused && textFieldValue.isEmpty() && activeTab?.isBlank == false) {
                                        textFieldValue = activeTab.url
                                    }
                                }
                                .testTag("address_bar_input")
                        )
                    }

                    // Clear button when focused and typing
                    if (isFocused && textFieldValue.isNotEmpty()) {
                        IconButton(
                            onClick = { textFieldValue = "" },
                            modifier = Modifier
                                .size(32.dp)
                                .testTag("clear_url_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Очистить",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Ad Blocker Shield Badge Button
                    IconButton(
                        onClick = onOpenAdBlockerInfo,
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("adblock_shield_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (isAdBlockerEnabled && (activeTab?.blockedAdsCount ?: 0) > 0) {
                                    Badge(
                                        containerColor = AdBlockShieldGreen,
                                        contentColor = Color.Black
                                    ) {
                                        Text(
                                            text = "${activeTab?.blockedAdsCount ?: 0}",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (isAdBlockerEnabled) Icons.Default.Shield else Icons.Default.Security,
                                contentDescription = "Блокировщик рекламы",
                                tint = if (isAdBlockerEnabled) AdBlockShieldGreen else AdBlockShieldRed,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }

                // Bookmark Icon (only when not editing URL)
                AnimatedVisibility(visible = !isFocused && activeTab?.isBlank == false) {
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier
                            .size(38.dp)
                            .padding(start = 4.dp)
                            .testTag("bookmark_button")
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = if (isBookmarked) "Удалить закладку" else "В закладки",
                            tint = if (isBookmarked) SophisticatedPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Reload / Stop Button
                IconButton(
                    onClick = {
                        if (activeTab?.isLoading == true) {
                            onStopLoading()
                        } else {
                            onReload()
                        }
                    },
                    modifier = Modifier
                        .size(38.dp)
                        .padding(start = 2.dp)
                        .testTag("reload_or_stop_button")
                ) {
                    Icon(
                        imageVector = if (activeTab?.isLoading == true) Icons.Default.Close else Icons.Default.Refresh,
                        contentDescription = if (activeTab?.isLoading == true) "Остановить" else "Обновить",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Web Loading Progress Indicator
        AnimatedVisibility(
            visible = activeTab?.isLoading == true && (activeTab.progress in 1..99),
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            LinearProgressIndicator(
                progress = { (activeTab?.progress ?: 0) / 100f },
                color = SophisticatedPrimary,
                trackColor = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
            )
        }
    }
}
