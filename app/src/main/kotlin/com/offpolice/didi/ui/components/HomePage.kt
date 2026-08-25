package com.offpolice.didi.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.offpolice.didi.model.SearchEngine
import com.offpolice.didi.ui.theme.SophisticatedBackground
import com.offpolice.didi.ui.theme.SophisticatedIncognitoAccent
import com.offpolice.didi.ui.theme.SophisticatedIncognitoContainer
import com.offpolice.didi.ui.theme.SophisticatedOutline
import com.offpolice.didi.ui.theme.SophisticatedPrimary
import com.offpolice.didi.ui.theme.SophisticatedSurface
import com.offpolice.didi.ui.theme.SophisticatedSurfaceHigh
import com.offpolice.didi.ui.theme.SophisticatedText
import com.offpolice.didi.ui.theme.SophisticatedTextMuted

@Composable
fun HomePage(
    isIncognito: Boolean,
    isAdBlockerEnabled: Boolean = true,
    totalBlockedAds: Int = 0,
    selectedSearchEngine: SearchEngine,
    availableSearchEngines: List<SearchEngine>,
    onSelectSearchEngine: (SearchEngine) -> Unit,
    onNavigateUrl: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var isSearchEngineDropdownOpen by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SophisticatedBackground)
            .statusBarsPadding()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                focusManager.clearFocus()
            }
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(48.dp))

        // Hero Brand Title & Incognito Badge
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(bottom = 32.dp)
        ) {
            Text(
                text = "DiDi",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 48.sp,
                letterSpacing = (-0.5).sp,
                textAlign = TextAlign.Center
            )

            if (isIncognito) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(SophisticatedIncognitoContainer)
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(SophisticatedIncognitoAccent)
                            .alpha(pulseAlpha)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "INCOGNITO ACTIVE",
                        color = SophisticatedIncognitoAccent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                }
            }
        }

        // Search Input Box in Sophisticated Pill Style with Search Engine Dropdown Icon
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = {
                Text(
                    text = "Search with ${selectedSearchEngine.name}…",
                    color = SophisticatedTextMuted,
                    fontSize = 15.sp
                )
            },
            leadingIcon = {
                Box {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .padding(start = 6.dp, end = 2.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(SophisticatedSurfaceHigh)
                            .clickable {
                                focusManager.clearFocus()
                                isSearchEngineDropdownOpen = true
                            }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        SearchEngineBadgeIcon(selectedSearchEngine, size = 22.dp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Выбрать поисковую систему",
                            tint = SophisticatedTextMuted,
                            modifier = Modifier.size(18.dp)
                        )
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
                            val isSelected = engine.id == selectedSearchEngine.id
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        SearchEngineBadgeIcon(engine, size = 24.dp)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = engine.name,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) SophisticatedPrimary else Color.Unspecified
                                        )
                                        if (isSelected) {
                                            Spacer(modifier = Modifier.weight(1f))
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = SophisticatedPrimary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                },
                                onClick = {
                                    onSelectSearchEngine(engine)
                                    isSearchEngineDropdownOpen = false
                                },
                                modifier = Modifier.testTag("home_engine_dropdown_${engine.id}")
                            )
                        }
                    }
                }
            },
            trailingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Искать",
                    tint = SophisticatedPrimary,
                    modifier = Modifier
                        .size(24.dp)
                        .clickable {
                            if (searchQuery.isNotBlank()) {
                                val searchUrl = selectedSearchEngine.buildSearchUrl(searchQuery)
                                onNavigateUrl(searchUrl)
                                focusManager.clearFocus()
                            }
                        }
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(28.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SophisticatedSurface,
                unfocusedContainerColor = SophisticatedSurface,
                focusedBorderColor = SophisticatedPrimary,
                unfocusedBorderColor = SophisticatedOutline.copy(alpha = 0.6f),
                focusedTextColor = SophisticatedText,
                unfocusedTextColor = SophisticatedText
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(
                onSearch = {
                    if (searchQuery.isNotBlank()) {
                        val searchUrl = selectedSearchEngine.buildSearchUrl(searchQuery)
                        onNavigateUrl(searchUrl)
                        focusManager.clearFocus()
                    }
                }
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_search_input")
        )

        Spacer(modifier = Modifier.height(40.dp))
    }
}
