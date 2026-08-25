package com.offpolice.didi.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.offpolice.didi.model.SearchEngine
import com.offpolice.didi.ui.theme.SophisticatedPrimary
import com.offpolice.didi.ui.theme.SophisticatedSurface

/**
 * Loads authentic search engine icons dynamically parsed from the internet
 * (using live favicon & icon endpoints), with graceful fallback to vector brand logos.
 */
@Composable
fun SearchEngineBadgeIcon(
    engine: SearchEngine,
    size: Dp = 24.dp,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val iconUrl = engine.getIconUrl()

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Color.White)
    ) {
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(context)
                .data(iconUrl)
                .crossfade(true)
                .build(),
            contentDescription = engine.name,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(size * 0.12f),
            loading = {
                FallbackVectorIcon(engine = engine, size = size)
            },
            error = {
                FallbackVectorIcon(engine = engine, size = size)
            }
        )
    }
}

/**
 * Fallback vector badge icon when offline or during initial cache warmup.
 */
@Composable
fun FallbackVectorIcon(
    engine: SearchEngine,
    size: Dp,
    modifier: Modifier = Modifier
) {
    when (engine.id) {
        "google" -> GoogleIcon(size = size, modifier = modifier)
        "yandex" -> YandexIcon(size = size, modifier = modifier)
        "duckduckgo" -> DuckDuckGoIcon(size = size, modifier = modifier)
        "wikipedia" -> WikipediaIcon(size = size, modifier = modifier)
        "didipic" -> DiDiPicIcon(size = size, modifier = modifier)
        "brave" -> BraveIcon(size = size, modifier = modifier)
        "bing" -> BingIcon(size = size, modifier = modifier)
        "ecosia" -> EcosiaIcon(size = size, modifier = modifier)
        else -> GenericEngineIcon(engine = engine, size = size, modifier = modifier)
    }
}

/**
 * Authentic 4-color Google "G" vector logo inside a clean circular badge.
 */
@Composable
fun GoogleIcon(size: Dp = 24.dp, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Color.White)
    ) {
        Canvas(modifier = Modifier.size(size * 0.72f)) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val strokeW = w * 0.22f
            val radius = (w - strokeW) / 2f

            // Red segment (top & top-left)
            drawArc(
                color = Color(0xFFEA4335),
                startAngle = -150f,
                sweepAngle = 105f,
                useCenter = false,
                style = Stroke(width = strokeW, cap = StrokeCap.Butt)
            )

            // Yellow segment (bottom-left)
            drawArc(
                color = Color(0xFFFBBC05),
                startAngle = -225f,
                sweepAngle = 75f,
                useCenter = false,
                style = Stroke(width = strokeW, cap = StrokeCap.Butt)
            )

            // Green segment (bottom)
            drawArc(
                color = Color(0xFF34A853),
                startAngle = 45f,
                sweepAngle = 100f,
                useCenter = false,
                style = Stroke(width = strokeW, cap = StrokeCap.Butt)
            )

            // Blue segment (arc on right + horizontal bar)
            drawArc(
                color = Color(0xFF4285F4),
                startAngle = -45f,
                sweepAngle = 90f,
                useCenter = false,
                style = Stroke(width = strokeW, cap = StrokeCap.Butt)
            )

            // Horizontal crossbar of G
            drawLine(
                color = Color(0xFF4285F4),
                start = Offset(cx - w * 0.05f, cy),
                end = Offset(w - strokeW * 0.15f, cy),
                strokeWidth = strokeW,
                cap = StrokeCap.Square
            )
        }
    }
}

/**
 * Authentic Yandex "Я" inside red circle badge.
 */
@Composable
fun YandexIcon(size: Dp = 24.dp, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Color(0xFFFC3F1D))
    ) {
        Text(
            text = "Я",
            color = Color.White,
            fontSize = (size.value * 0.6f).sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.SansSerif
        )
    }
}

/**
 * Authentic DuckDuckGo badge with recognizable duck bill / orange badge.
 */
@Composable
fun DuckDuckGoIcon(size: Dp = 24.dp, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Color(0xFFDE5833))
    ) {
        Canvas(modifier = Modifier.size(size * 0.72f)) {
            val w = this.size.width
            val h = this.size.height

            // White duck head
            drawCircle(
                color = Color.White,
                radius = w * 0.38f,
                center = Offset(w * 0.46f, h * 0.48f)
            )

            // Green bowtie / collar
            val bowPath = Path().apply {
                moveTo(w * 0.28f, h * 0.82f)
                lineTo(w * 0.62f, h * 0.82f)
                lineTo(w * 0.45f, h * 0.70f)
                close()
            }
            drawPath(bowPath, color = Color(0xFF388E3C))

            // Orange beak
            val beakPath = Path().apply {
                moveTo(w * 0.58f, h * 0.42f)
                lineTo(w * 0.95f, h * 0.50f)
                lineTo(w * 0.58f, h * 0.58f)
                close()
            }
            drawPath(beakPath, color = Color(0xFFFFB300))

            // Eye
            drawCircle(
                color = Color(0xFF222222),
                radius = w * 0.07f,
                center = Offset(w * 0.42f, h * 0.40f)
            )
        }
    }
}

/**
 * Authentic Wikipedia "W" badge.
 */
@Composable
fun WikipediaIcon(size: Dp = 24.dp, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Color(0xFFF8F9FA))
    ) {
        Text(
            text = "W",
            color = Color(0xFF1E1E1E),
            fontSize = (size.value * 0.58f).sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif
        )
    }
}

/**
 * DiDiPic badge with gradient glow.
 */
@Composable
fun DiDiPicIcon(size: Dp = 24.dp, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(SophisticatedPrimary)
    ) {
        Text(
            text = "DP",
            color = SophisticatedSurface,
            fontSize = (size.value * 0.42f).sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.5).sp
        )
    }
}

/**
 * Authentic Brave browser lion badge.
 */
@Composable
fun BraveIcon(size: Dp = 24.dp, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Color(0xFFFF3800))
    ) {
        Canvas(modifier = Modifier.size(size * 0.65f)) {
            val w = this.size.width
            val h = this.size.height

            val lionPath = Path().apply {
                moveTo(w * 0.5f, h * 0.08f)
                lineTo(w * 0.85f, h * 0.32f)
                lineTo(w * 0.72f, h * 0.88f)
                lineTo(w * 0.5f, h * 0.98f)
                lineTo(w * 0.28f, h * 0.88f)
                lineTo(w * 0.15f, h * 0.32f)
                close()
            }
            drawPath(lionPath, color = Color.White)

            // Inner feature
            drawCircle(
                color = Color(0xFFFF3800),
                radius = w * 0.12f,
                center = Offset(w * 0.5f, h * 0.52f)
            )
        }
    }
}

/**
 * Authentic Microsoft Bing badge.
 */
@Composable
fun BingIcon(size: Dp = 24.dp, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Color(0xFF008373))
    ) {
        Text(
            text = "b",
            color = Color.White,
            fontSize = (size.value * 0.65f).sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.SansSerif
        )
    }
}

/**
 * Authentic Ecosia tree / leaf badge.
 */
@Composable
fun EcosiaIcon(size: Dp = 24.dp, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Color(0xFF00A562))
    ) {
        Canvas(modifier = Modifier.size(size * 0.65f)) {
            val w = this.size.width
            val h = this.size.height

            // Tree top
            drawCircle(
                color = Color.White,
                radius = w * 0.35f,
                center = Offset(w * 0.5f, h * 0.38f)
            )

            // Trunk
            drawRect(
                color = Color.White,
                topLeft = Offset(w * 0.42f, h * 0.55f),
                size = Size(w * 0.16f, h * 0.35f)
            )
        }
    }
}

/**
 * Generic Fallback Icon for Custom Search Engines.
 */
@Composable
fun GenericEngineIcon(
    engine: SearchEngine,
    size: Dp = 24.dp,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(SophisticatedPrimary)
    ) {
        val letter = engine.name.trim().take(1).uppercase().ifEmpty { "S" }
        Text(
            text = letter,
            color = SophisticatedSurface,
            fontSize = (size.value * 0.52f).sp,
            fontWeight = FontWeight.Bold
        )
    }
}
