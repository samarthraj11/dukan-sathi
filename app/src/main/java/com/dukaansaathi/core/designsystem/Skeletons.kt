package com.dukaansaathi.core.designsystem

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.dukaansaathi.core.i18n.tr
import com.dukaansaathi.ui.theme.Ds

// Grey shapes with a light passing over them, standing where content from the server will appear.

private val BoneBase = Color(0xFFE9E7E1)
private val BoneShine = Color(0xFFF7F5F0)

/** One shimmering shape. */
@Composable
private fun Bone(width: Dp, height: Dp, corner: Dp = 6.dp) = Bone(Modifier.size(width, height), corner)

@Composable
private fun Bone(modifier: Modifier, corner: Dp = 6.dp) {
    val progress by rememberInfiniteTransition(label = "shimmer").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Restart),
        label = "shimmer",
    )
    Box(
        modifier.clip(RoundedCornerShape(corner)).drawBehind {
            val band = size.width.coerceAtLeast(120.dp.toPx())
            val x = -band + progress * (size.width + 2 * band)
            drawRect(Brush.linearGradient(listOf(BoneBase, BoneShine, BoneBase), start = Offset(x, 0f), end = Offset(x + band, 0f)))
        },
    )
}

/** Tells a screen reader that this part is still loading. */
private fun Modifier.loading() = semantics(mergeDescendants = true) { contentDescription = tr("Loading", "लोड हो रहा है") }

@Composable
private fun SkeletonCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Box(modifier.fillMaxWidth().clip(shape).background(Color.White).border(1.dp, Ds.Line, shape).padding(14.dp)) { content() }
}

/** A picture, two or three lines of text and, on the right, a button. */
@Composable
private fun PictureRow(art: Dp = 64.dp, button: Boolean = true) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Bone(art, art, 10.dp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Bone(150.dp, 18.dp)
            Bone(70.dp, 13.dp)
            Bone(100.dp, 13.dp)
        }
        if (button) Bone(84.dp, 46.dp, 10.dp)
    }
}

/** The catalogue's product cards. */
@Composable
fun ProductSkeletons(count: Int = 5) {
    Column(Modifier.loading(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        repeat(count) { SkeletonCard { PictureRow() } }
    }
}

/** Order cards, on Home and Orders. */
@Composable
fun OrderSkeletons(modifier: Modifier = Modifier, count: Int = 3) {
    Column(modifier.loading(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        repeat(count) {
            SkeletonCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Bone(80.dp, 22.dp)
                        Bone(60.dp, 22.dp)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Bone(60.dp, 14.dp)
                        Bone(170.dp, 20.dp, 10.dp)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                        Bone(160.dp, 14.dp)
                        Bone(104.dp, 34.dp, 10.dp)
                    }
                }
            }
        }
    }
}

/** Home or Catalogue before the first distributor has arrived: header band, then cards. */
@Composable
fun PageSkeleton(products: Boolean, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Bone(180.dp, 46.dp, 12.dp)
            Bone(46.dp, 46.dp, 12.dp)
        }
        if (products) {
            Bone(Modifier.fillMaxWidth().height(52.dp), 12.dp)
            ProductSkeletons(4)
        } else {
            Bone(200.dp, 24.dp)
            Bone(Modifier.fillMaxWidth().height(220.dp), 16.dp)
            Bone(140.dp, 24.dp)
            OrderSkeletons(count = 2)
        }
    }
}

/** Distributor search results. */
@Composable
fun ResultSkeletons(count: Int = 4) {
    Column(Modifier.loading().padding(top = 14.dp), verticalArrangement = Arrangement.spacedBy(28.dp)) {
        repeat(count) { PictureRow(art = 52.dp) }
    }
}

/** The cart while another distributor's cart is fetched: a line card and the summary. */
@Composable
fun CartSkeleton(modifier: Modifier = Modifier) {
    Column(modifier.loading().padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SkeletonCard {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                PictureRow(art = 48.dp, button = false)
                repeat(2) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Bone(110.dp, 34.dp)
                        Bone(130.dp, 40.dp, 12.dp)
                    }
                }
            }
        }
        SkeletonCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Bone(150.dp, 20.dp)
                Bone(Modifier.fillMaxWidth().height(44.dp), 10.dp)
            }
        }
    }
}

/** An order's items before they arrive. */
@Composable
fun DetailSkeleton() {
    Column(Modifier.loading(), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Bone(90.dp, 26.dp)
        repeat(3) { PictureRow(art = 60.dp, button = false) }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Bone(80.dp, 28.dp)
            Bone(90.dp, 28.dp)
        }
    }
}
