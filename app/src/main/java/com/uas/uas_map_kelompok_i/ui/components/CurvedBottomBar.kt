package com.uas.uas_map_kelompok_i.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.uas.uas_map_kelompok_i.ui.screens.BottomNavItem
import com.uas.uas_map_kelompok_i.ui.theme.Black
import com.uas.uas_map_kelompok_i.ui.theme.BrightYellow
import com.uas.uas_map_kelompok_i.ui.theme.White

@Composable
fun CurvedBottomBar(
    items: List<BottomNavItem>,
    selectedItem: Int,
    onItemClick: (Int) -> Unit
) {
    val barHeight = 64.dp
    val circleRadius = 28.dp

    BoxWithConstraints(
        modifier = Modifier
            .height(barHeight + circleRadius)
            .fillMaxWidth()
    ) {
        val itemWidth = this.maxWidth / items.size
        val indicatorOffset by animateDpAsState(
            targetValue = (itemWidth * selectedItem) + (itemWidth / 2),
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessLow
            ),
            label = "indicator"
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .height(barHeight)
                .fillMaxWidth()
                .shadow(
                    elevation = 8.dp,
                    shape = BottomBarShape(indicatorOffset, circleRadius)
                )
                .clip(BottomBarShape(indicatorOffset, circleRadius))
                .background(MaterialTheme.colorScheme.surface)
        )

        Box(
            modifier = Modifier
                .offset(x = indicatorOffset - circleRadius, y = 0.dp)
                .size(circleRadius * 2)
                .shadow(6.dp, CircleShape)
                .clip(CircleShape)
                .background(BrightYellow),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = items[selectedItem].icon,
                contentDescription = null,
                tint = Black,
                modifier = Modifier.size(24.dp)
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .height(barHeight)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { index, item ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            onItemClick(index)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (selectedItem != index) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            tint = Color.Gray,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }
    }
}

class BottomBarShape(
    private val offset: Dp,
    private val radius: Dp
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        return Outline.Generic(
            path = Path().apply {
                val offsetPx = with(density) { offset.toPx() }
                val radiusPx = with(density) { radius.toPx() }
                val curveDepth = radiusPx * 1.5f

                moveTo(0f, 0f)

                lineTo(offsetPx - curveDepth, 0f)

                cubicTo(
                    offsetPx - radiusPx, 0f,
                    offsetPx - radiusPx, radiusPx,
                    offsetPx, radiusPx
                )

                cubicTo(
                    offsetPx + radiusPx, radiusPx,
                    offsetPx + radiusPx, 0f,
                    offsetPx + curveDepth, 0f
                )

                lineTo(size.width, 0f)
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }
        )
    }
}
