package com.offpolice.didi.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.offpolice.didi.model.WebTab
import com.offpolice.didi.ui.theme.SophisticatedBackground
import com.offpolice.didi.ui.theme.SophisticatedIncognitoAccent
import com.offpolice.didi.ui.theme.SophisticatedIncognitoOnAccent
import com.offpolice.didi.ui.theme.SophisticatedOutline
import com.offpolice.didi.ui.theme.SophisticatedPrimary
import com.offpolice.didi.ui.theme.SophisticatedSurface
import com.offpolice.didi.ui.theme.SophisticatedSurfaceVariant

@Composable
fun BottomBar(
    activeTab: WebTab?,
    tabsCount: Int,
    isIncognito: Boolean,
    onGoBack: () -> Unit,
    onGoForward: () -> Unit,
    onGoHome: () -> Unit,
    onOpenTabSwitcher: () -> Unit,
    onOpenMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = SophisticatedSurface,
        modifier = modifier
            .fillMaxWidth()
            .border(width = 1.dp, color = SophisticatedOutline.copy(alpha = 0.6f))
            .navigationBarsPadding()
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 8.dp)
        ) {
            // Back Button
            IconButton(
                onClick = onGoBack,
                enabled = activeTab?.canGoBack == true,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .testTag("bottom_bar_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Назад",
                    tint = if (activeTab?.canGoBack == true) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                    }
                )
            }

            // Forward Button
            IconButton(
                onClick = onGoForward,
                enabled = activeTab?.canGoForward == true,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .testTag("bottom_bar_forward_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Вперед",
                    tint = if (activeTab?.canGoForward == true) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                    }
                )
            }

            // Modern Center Home Action Button
            val isCurrentHome = activeTab == null || activeTab.isBlank
            val homeShape = RoundedCornerShape(16.dp)

            val homeBackgroundBrush = if (isIncognito) {
                Brush.linearGradient(
                    colors = listOf(
                        SophisticatedIncognitoAccent,
                        Color(0xFFFF8FA3)
                    )
                )
            } else {
                if (isCurrentHome) {
                    Brush.linearGradient(
                        colors = listOf(
                            SophisticatedPrimary,
                            Color(0xFFE8DEFF)
                        )
                    )
                } else {
                    Brush.linearGradient(
                        colors = listOf(
                            SophisticatedPrimary,
                            Color(0xFF9E86E8)
                        )
                    )
                }
            }

            val iconColor = if (isIncognito) {
                SophisticatedIncognitoOnAccent
            } else {
                SophisticatedBackground
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(width = 54.dp, height = 42.dp)
                    .clip(homeShape)
                    .background(homeBackgroundBrush)
                    .border(
                        width = 1.dp,
                        color = if (isCurrentHome) Color.White.copy(alpha = 0.4f) else Color.White.copy(alpha = 0.15f),
                        shape = homeShape
                    )
                    .clickable(onClick = onGoHome)
                    .testTag("bottom_bar_home_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "Главная",
                    tint = iconColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            // Tabs Switcher Button
            IconButton(
                onClick = onOpenTabSwitcher,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .testTag("bottom_bar_tabs_button")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(24.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .border(
                            width = 2.dp,
                            color = if (isIncognito) SophisticatedPrimary else MaterialTheme.colorScheme.onSurface,
                            shape = RoundedCornerShape(6.dp)
                        )
                        .background(
                            if (isIncognito) SophisticatedPrimary.copy(alpha = 0.15f) else Color.Transparent
                        )
                ) {
                    if (isIncognito) {
                        Icon(
                            imageVector = Icons.Default.VisibilityOff,
                            contentDescription = "Инкогнито",
                            tint = SophisticatedPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                    } else {
                        Text(
                            text = if (tabsCount > 99) "99+" else "$tabsCount",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // More Menu Button
            IconButton(
                onClick = onOpenMenu,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .testTag("bottom_bar_menu_button")
            ) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "Меню",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
