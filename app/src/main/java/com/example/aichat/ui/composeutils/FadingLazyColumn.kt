package com.example.aichat.ui.composeutils

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.LinearGradientShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.abs

/**
 * 带边沿渐变的 LazyColumn
 * 渐变施加在视口上，任意一条消息滑到屏幕顶部都会带透明效果；向下滑动时移除顶部透明。
 */
@Composable
fun FadingLazyColumn(
    modifier: Modifier = Modifier,
    state: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    topEdgeWidth: Dp = 300.dp,
    bottomEdgeWidth: Dp = 30.dp,
    scrollThreshold: Dp = 50.dp,
    content: LazyListScope.() -> Unit
) {

    val density = LocalDensity.current
    val thresholdPx = with(density) { scrollThreshold.toPx().toInt() }

    val isScrollingDown = rememberIsScrollingDownWithThreshold(state, thresholdPx)

    val effectiveTopEdgeWidth = when {
        isScrollingDown -> topEdgeWidth          // 向下滚动，隐藏渐变
        else -> 0.dp           // 向上滚动，显示渐变
    }

    Box(
        modifier = modifier
            .verticalEdgeFade(
                topEdgeWidth = effectiveTopEdgeWidth,
                bottomEdgeWidth = bottomEdgeWidth
            )
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = state,
            contentPadding = contentPadding,
            content = content
        )
    }
}


/**
 * 检测滚动方向，带距离阈值
 */
@Composable
fun rememberIsScrollingDownWithThreshold(
    listState: LazyListState,
    thresholdPx: Int = 100
): Boolean {
    var isScrollingDown by remember { mutableStateOf(false) }
    var lastIndex by remember { mutableIntStateOf(0) }
    var lastOffset by remember { mutableIntStateOf(0) }
    var scrollDistance by remember { mutableIntStateOf(0) }

    LaunchedEffect(listState) {
        snapshotFlow {
            listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset
        }.collect { (index, offset) ->
            val delta = when {
                index > lastIndex -> offset + (index - lastIndex) * 1000
                index < lastIndex -> -(lastOffset + (lastIndex - index) * 1000 - offset)
                else -> offset - lastOffset
            }

            // 累积同方向的滚动距离
            if ((delta > 0) == isScrollingDown) {
                scrollDistance += abs(delta)
            } else {
                scrollDistance = abs(delta)
            }

            // 超过阈值才改变方向
            if (scrollDistance >= thresholdPx) {
                isScrollingDown = delta > 0
                scrollDistance = 0
            }

            lastIndex = index
            lastOffset = offset
        }
    }

    return isScrollingDown
}


/**
 * 垂直滚动列表边沿渐变 Modifier（高性能版本）
 * @param topEdgeWidth 顶部渐变宽度
 * @param bottomEdgeWidth 底部渐变宽度
 */
fun Modifier.verticalEdgeFade(
    topEdgeWidth: Dp = 30.dp,
    bottomEdgeWidth: Dp = 30.dp
): Modifier = this
    .graphicsLayer {
        compositingStrategy = CompositingStrategy.Offscreen
    }
    .drawWithCache {
        val topWidth = topEdgeWidth.toPx()

        val topShader = if (topWidth > 0) {
            LinearGradientShader(
                from = Offset(0f, 0f),
                to = Offset(0f, topWidth),
                colors = listOf(
                    Color.Black,
                    Color.Black,
                    Color.Transparent
                ),
                colorStops = listOf(0f, 0.4f, 1f), // 控制渐变节点
                tileMode = TileMode.Clamp
            )
        } else null

        onDrawWithContent {
            drawContent()
            // 顶部渐变
            topShader?.let {
                drawRect(
                    brush = ShaderBrush(it),
                    blendMode = BlendMode.DstOut
                )
            }
        }
    }



