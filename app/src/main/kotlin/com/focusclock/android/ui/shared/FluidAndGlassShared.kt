package com.focusclock.android.ui.shared

import android.graphics.BitmapFactory
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.focusclock.android.data.PieSlice
import com.focusclock.android.data.ReadinessLevel
import com.focusclock.android.data.SavedBgImage
import com.focusclock.android.data.SurfaceAppearance
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun FocusAdaptiveBackdrop(
    appearance: SurfaceAppearance,
    accent: Color,
    bgOverrideHex: String,
    activeBgImage: SavedBgImage?,
    bgBlurDp: Float,
    darkMode: Boolean,
    modifier: Modifier = Modifier,
) {
    val bgBitmap = remember(activeBgImage?.path) {
        activeBgImage?.path?.let { p -> runCatching { BitmapFactory.decodeFile(p)?.asImageBitmap() }.getOrNull() }
    }
    if (bgBitmap != null) {
        Box(modifier = modifier.fillMaxSize()) {
            Image(
                bitmap = bgBitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (bgBlurDp > 0f) Modifier.blur(bgBlurDp.dp) else Modifier),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = if (darkMode) 0.35f else 0.12f)),
            )
        }
        return
    }

    val baseBg = when {
        bgOverrideHex.isNotBlank() -> runCatching {
            Color(android.graphics.Color.parseColor(bgOverrideHex))
        }.getOrDefault(if (darkMode) Color(0xFF0A0C12) else Color(0xFFF3F6FC))
        darkMode -> Color(0xFF0B0E14)
        else -> Color(0xFFF2F5FB)
    }

    if (appearance == SurfaceAppearance.FLUID) {
        val transition = rememberInfiniteTransition(label = "fluid-backdrop")
        val phase by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2 * PI).toFloat(),
            animationSpec = infiniteRepeatable(animation = tween(durationMillis = 9000, easing = LinearEasing), repeatMode = RepeatMode.Restart),
            label = "fluid-phase",
        )
        Canvas(modifier = modifier.fillMaxSize().background(baseBg)) {
            val w = size.width
            val h = size.height
            val c1 = Offset(w * (0.28f + 0.16f * cos(phase)), h * (0.22f + 0.10f * sin(phase)))
            val c2 = Offset(w * (0.76f - 0.18f * sin(phase)), h * (0.48f + 0.14f * cos(phase)))
            val c3 = Offset(w * (0.45f + 0.14f * sin(phase * 1.3f)), h * (0.82f - 0.08f * cos(phase)))
            drawCircle(Brush.radialGradient(listOf(accent.copy(alpha = if (darkMode) 0.42f else 0.30f), Color.Transparent), c1, w * 0.78f), w * 0.78f, c1)
            drawCircle(Brush.radialGradient(listOf(Color(0xFF30B0C7).copy(alpha = if (darkMode) 0.32f else 0.24f), Color.Transparent), c2, w * 0.70f), w * 0.70f, c2)
            drawCircle(Brush.radialGradient(listOf(Color(0xFFAF52DE).copy(alpha = if (darkMode) 0.28f else 0.18f), Color.Transparent), c3, w * 0.72f), w * 0.72f, c3)
        }
    } else {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(accent.copy(alpha = if (darkMode) 0.24f else 0.16f), baseBg, baseBg))),
        )
    }
}

/**
 * 1:1 复刻原版 LiveScrollWheel 双滚轮（0..12h / 0..59m）。
 */
@Composable
fun DualDurationWheel(
    hours: Int,
    minutes: Int,
    accent: Color,
    textColor: Color,
    onChange: (Int, Int) -> Unit,
    onDraggingChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(128.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WheelColumn(range = 0..12, selected = hours, suffix = "h", accent = accent, textColor = textColor, onSelect = { h -> onChange(h, minutes) }, onDraggingChange = onDraggingChange, modifier = Modifier.weight(1f))
        Text(":", color = textColor, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        WheelColumn(range = 0..59, selected = minutes, suffix = "m", accent = accent, textColor = textColor, onSelect = { m -> onChange(hours, m) }, onDraggingChange = onDraggingChange, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun WheelColumn(
    range: IntRange,
    selected: Int,
    suffix: String,
    accent: Color,
    textColor: Color,
    onSelect: (Int) -> Unit,
    onDraggingChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val items = remember(range) { range.toList() }
    val initialIndex = (selected - range.first).coerceIn(0, items.lastIndex)
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    val fling = rememberSnapFlingBehavior(lazyListState = listState)

    LaunchedEffect(listState.isScrollInProgress) {
        onDraggingChange(listState.isScrollInProgress)
        if (!listState.isScrollInProgress) {
            val idx = listState.firstVisibleItemIndex.coerceIn(0, items.lastIndex)
            if (items[idx] != selected) onSelect(items[idx])
        }
    }

    LazyColumn(
        state = listState,
        flingBehavior = fling,
        contentPadding = PaddingValues(vertical = 44.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.height(128.dp),
    ) {
        items(items.size) { idx ->
            val v = items[idx]
            val isCurrent = idx == listState.firstVisibleItemIndex
            Box(modifier = Modifier.height(40.dp), contentAlignment = Alignment.Center) {
                Text(
                    text = "%02d %s".format(v, suffix),
                    color = if (isCurrent) accent else textColor.copy(alpha = 0.45f),
                    fontSize = if (isCurrent) 22.sp else 16.sp,
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                    fontFeatureSettings = "tnum",
                )
            }
        }
    }
}

@Composable
fun StandByClockDigits(
    text: String,
    countsDown: Boolean,
    isDraggingWheel: Boolean,
    color: Color,
) {
    val fontSize = if (text.length > 5) 46.sp else 64.sp
    AnimatedContent(
        targetState = text,
        transitionSpec = {
            val springSpec = if (isDraggingWheel) {
                spring<IntOffset>(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow)
            } else {
                spring<IntOffset>(dampingRatio = 0.82f, stiffness = Spring.StiffnessLow)
            }
            val dir = if (countsDown) 1 else -1
            (slideInVertically(springSpec) { h -> dir * h / 3 } + fadeIn()) togetherWith
                (slideOutVertically(springSpec) { h -> -dir * h / 3 } + fadeOut())
        },
        label = "standby-digits",
    ) { formatted ->
        Text(
            text = formatted,
            color = color,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            fontFeatureSettings = "tnum",
            maxLines = 1,
        )
    }
}

@Composable
fun SwipeDeleteRow(
    rowKey: String,
    activeSwipedKey: String?,
    onSwipedKeyChange: (String?) -> Unit,
    deleteLabel: String,
    onDelete: () -> Unit,
    content: @Composable () -> Unit,
) {
    val revealWidthPx = 190f
    var dragOffset by remember(rowKey) { mutableFloatStateOf(0f) }
    val targetOffset = if (activeSwipedKey == rowKey) -revealWidthPx else dragOffset

    Box(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFFFF3B30).copy(alpha = 0.90f))
                .clickable(onClick = onDelete)
                .padding(end = 20.dp),
            contentAlignment = Alignment.CenterEnd,
        ) {
            Text(deleteLabel, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
        Box(
            modifier = Modifier
                .offset { IntOffset(targetOffset.roundToInt(), 0) }
                .pointerInput(rowKey, activeSwipedKey) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (dragOffset < -revealWidthPx * 0.45f) onSwipedKeyChange(rowKey) else onSwipedKeyChange(null)
                            dragOffset = 0f
                        },
                        onDragCancel = { dragOffset = 0f },
                        onHorizontalDrag = { _, delta -> dragOffset = (dragOffset + delta).coerceIn(-revealWidthPx, 0f) },
                    )
                },
        ) {
            content()
        }
    }
}

@Composable
fun CustomPieChart(
    slices: List<PieSlice>,
    primaryText: Color,
    secondaryText: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Canvas(modifier = Modifier.size(136.dp)) {
            val stroke = 26.dp.toPx()
            val inset = stroke / 2f
            val arcSize = Size(size.width - stroke, size.height - stroke)
            var start = -90f
            slices.forEach { s ->
                val sweep = s.fraction * 360f
                drawArc(s.color, start, sweep.coerceAtLeast(1f), false, Offset(inset, inset), arcSize, style = Stroke(stroke, cap = StrokeCap.Butt))
                start += sweep
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            slices.forEach { s ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(s.color))
                    Spacer(Modifier.width(8.dp))
                    Text(s.label, color = primaryText, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.width(8.dp))
                    Text("${s.seconds / 60}m", color = secondaryText, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
fun BuddyIndicator(level: ReadinessLevel, accent: Color) {
    val badgeColor = when (level) {
        ReadinessLevel.HIGH -> Color(0xFF34C759)
        ReadinessLevel.MODERATE -> accent
        ReadinessLevel.LOW -> Color(0xFFFF9500)
    }
    val glyph = when (level) {
        ReadinessLevel.HIGH -> "✦"
        ReadinessLevel.MODERATE -> "●"
        ReadinessLevel.LOW -> "☾"
    }
    Box(
        modifier = Modifier.size(48.dp).clip(CircleShape).background(badgeColor.copy(alpha = 0.18f)),
        contentAlignment = Alignment.Center,
    ) {
        Text(glyph, color = badgeColor, fontSize = 22.sp, fontWeight = FontWeight.Bold)
    }
}
