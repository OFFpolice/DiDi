package com.offpolice.didi.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Link
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.offpolice.didi.util.DownloadHelper

sealed class WebContextMenuTarget {
    data class ImageTarget(
        val imageUrl: String,
        val linkUrl: String? = null,
        val title: String? = null,
        val altText: String? = null
    ) : WebContextMenuTarget()

    data class LinkTarget(
        val linkUrl: String,
        val title: String? = null,
        val linkText: String? = null
    ) : WebContextMenuTarget()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WebContextMenuSheet(
    target: WebContextMenuTarget,
    onOpenInNewTab: (url: String, isIncognito: Boolean) -> Unit,
    onOpenUrlInActiveTab: (url: String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            when (target) {
                is WebContextMenuTarget.ImageTarget -> {
                    ImageContextMenuContent(
                        target = target,
                        context = context,
                        onOpenInNewTab = onOpenInNewTab,
                        onOpenUrlInActiveTab = onOpenUrlInActiveTab,
                        onDismiss = onDismiss
                    )
                }
                is WebContextMenuTarget.LinkTarget -> {
                    LinkContextMenuContent(
                        target = target,
                        context = context,
                        onOpenInNewTab = onOpenInNewTab,
                        onDismiss = onDismiss
                    )
                }
            }
        }
    }
}

@Composable
private fun ImageContextMenuContent(
    target: WebContextMenuTarget.ImageTarget,
    context: Context,
    onOpenInNewTab: (url: String, isIncognito: Boolean) -> Unit,
    onOpenUrlInActiveTab: (url: String) -> Unit,
    onDismiss: () -> Unit
) {
    val displayTitle = when {
        !target.altText.isNullOrBlank() -> target.altText
        !target.title.isNullOrBlank() -> target.title
        target.imageUrl.startsWith("data:", ignoreCase = true) -> "Изображение (Data URI)"
        else -> try {
            val uri = Uri.parse(target.imageUrl)
            uri.lastPathSegment?.takeIf { it.isNotBlank() } ?: uri.host ?: target.imageUrl
        } catch (e: Exception) {
            "Изображение"
        }
    }

    // Header with Thumbnail and Title
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(target.imageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = displayTitle,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(56.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = displayTitle,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }

    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
        thickness = 1.dp,
        modifier = Modifier.padding(vertical = 4.dp)
    )

    // Option 1: Открыть в новой вкладке
    ContextMenuRowItem(
        title = "Открыть в новой вкладке",
        onClick = {
            onDismiss()
            val targetUrl = target.linkUrl?.takeIf { it.isNotBlank() } ?: target.imageUrl
            onOpenInNewTab(targetUrl, false)
        },
        tag = "context_menu_open_new_tab"
    )

    // Option 2: Просмотреть изображение
    ContextMenuRowItem(
        title = "Просмотреть изображение",
        onClick = {
            onDismiss()
            onOpenUrlInActiveTab(target.imageUrl)
        },
        tag = "context_menu_view_image"
    )

    // Option 3: Скопировать изображение / адрес
    ContextMenuRowItem(
        title = "Скопировать изображение",
        onClick = {
            onDismiss()
            copyToClipboard(context, "Изображение", target.imageUrl)
            Toast.makeText(context, "Адрес изображения скопирован", Toast.LENGTH_SHORT).show()
        },
        tag = "context_menu_copy_image"
    )

    // Option 4: Скачать изображение (в папку Download/DiDi/download)
    ContextMenuRowItem(
        title = "Скачать изображение",
        onClick = {
            onDismiss()
            DownloadHelper.downloadImage(
                context = context,
                imageUrl = target.imageUrl,
                customTitle = target.altText ?: target.title
            )
        },
        tag = "context_menu_download_image"
    )

    // Option 5: Поделиться изображением
    ContextMenuRowItem(
        title = "Поделиться изображением",
        hasTrailingShareIcon = true,
        onClick = {
            onDismiss()
            shareUrl(context, target.imageUrl, "Поделиться изображением")
        },
        tag = "context_menu_share_image"
    )
}

@Composable
private fun LinkContextMenuContent(
    target: WebContextMenuTarget.LinkTarget,
    context: Context,
    onOpenInNewTab: (url: String, isIncognito: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val displayTitle = when {
        !target.linkText.isNullOrBlank() -> target.linkText
        !target.title.isNullOrBlank() -> target.title
        else -> try {
            Uri.parse(target.linkUrl).host ?: target.linkUrl
        } catch (e: Exception) {
            target.linkUrl
        }
    }

    val displaySubtitle = try {
        val uri = Uri.parse(target.linkUrl)
        val host = uri.host ?: ""
        val path = uri.path ?: ""
        if (host.isNotEmpty()) "$host$path" else target.linkUrl
    } catch (e: Exception) {
        target.linkUrl
    }

    val initialLetter = displayTitle.firstOrNull { it.isLetterOrDigit() }?.uppercaseChar()?.toString() ?: "L"

    // Header with Avatar and Title/Subtitle
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initialLetter,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = displayTitle,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = displaySubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }

    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
        thickness = 1.dp,
        modifier = Modifier.padding(vertical = 4.dp)
    )

    // Option 1: Открыть в новой вкладке
    ContextMenuRowItem(
        title = "Открыть в новой вкладке",
        onClick = {
            onDismiss()
            onOpenInNewTab(target.linkUrl, false)
        },
        tag = "context_menu_open_link_new_tab"
    )

    // Option 2: Открыть в режиме инкогнито
    ContextMenuRowItem(
        title = "Открыть в режиме инкогнито",
        onClick = {
            onDismiss()
            onOpenInNewTab(target.linkUrl, true)
        },
        tag = "context_menu_open_link_incognito"
    )

    // Option 3: Копировать адрес ссылки
    ContextMenuRowItem(
        title = "Копировать адрес ссылки",
        onClick = {
            onDismiss()
            copyToClipboard(context, "Ссылка", target.linkUrl)
            Toast.makeText(context, "Адрес ссылки скопирован", Toast.LENGTH_SHORT).show()
        },
        tag = "context_menu_copy_link_address"
    )

    // Option 4: Скопировать текст ссылки
    ContextMenuRowItem(
        title = "Скопировать текст ссылки",
        onClick = {
            onDismiss()
            val textToCopy = target.linkText?.takeIf { it.isNotBlank() } ?: displayTitle
            copyToClipboard(context, "Текст ссылки", textToCopy)
            Toast.makeText(context, "Текст ссылки скопирован", Toast.LENGTH_SHORT).show()
        },
        tag = "context_menu_copy_link_text"
    )

    // Option 5: Сохранить данные по ссылке (Download)
    ContextMenuRowItem(
        title = "Сохранить данные по ссылке",
        onClick = {
            onDismiss()
            DownloadHelper.downloadViaDownloadManager(
                context = context,
                url = target.linkUrl,
                customTitle = target.title ?: target.linkText
            )
        },
        tag = "context_menu_download_link"
    )

    // Option 6: Поделиться ссылкой
    ContextMenuRowItem(
        title = "Поделиться ссылкой",
        hasTrailingShareIcon = true,
        onClick = {
            onDismiss()
            shareUrl(context, target.linkUrl, "Поделиться ссылкой")
        },
        tag = "context_menu_share_link"
    )
}

@Composable
private fun ContextMenuRowItem(
    title: String,
    onClick: () -> Unit,
    tag: String,
    hasTrailingShareIcon: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
            .fillMaxWidth()
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )

            if (hasTrailingShareIcon) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Поделиться",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText(label, text)
    clipboard.setPrimaryClip(clip)
}

private fun shareUrl(context: Context, url: String, title: String) {
    try {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            putExtra(Intent.EXTRA_TEXT, url)
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(shareIntent)
    } catch (e: Exception) {
        Toast.makeText(context, "Не удалось открыть меню отправки", Toast.LENGTH_SHORT).show()
    }
}
