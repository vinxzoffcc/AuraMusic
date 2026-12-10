/**
 * Auramusic Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.auramusic.app.ui.component

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.auramusic.app.ui.screens.Screens

@Immutable
private data class NavItemState(
    val isSelected: Boolean,
    val iconRes: Int
)

@Stable
private fun isRouteSelected(currentRoute: String?, screenRoute: String, navigationItems: List<Screens>): Boolean {
    if (currentRoute == null) return false
    if (currentRoute == screenRoute) return true
    return navigationItems.any { it.route == screenRoute } && 
           currentRoute.startsWith("$screenRoute/")
}

@Composable
fun AppNavigationRail(
    navigationItems: List<Screens>,
    currentRoute: String?,
    onItemClick: (Screens, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    pureBlack: Boolean = false,
) {
    val containerColor = if (pureBlack) Color.Black else MaterialTheme.colorScheme.surfaceContainer
    
    // The rail stacks its items from the top, which put the navigation in the corner
    // instead of halfway down the side. Centring is done here rather than left to the
    // rail, because the rail gives no way to say so.
    NavigationRail(
        modifier = modifier.fillMaxHeight(),
        containerColor = containerColor,
    ) {
        // weight, not fillMaxWidth: filling the available width made the rail's own
        // width follow it, so the whole control sat in the middle of the screen instead
        // of hugging the edge.
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
        navigationItems.forEach { screen ->
            val isSelected = remember(currentRoute, screen.route) {
                isRouteSelected(currentRoute, screen.route, navigationItems)
            }
            val iconRes = remember(isSelected, screen) {
                if (isSelected) screen.iconIdActive else screen.iconIdInactive
            }
            
            NavigationRailItem(
                selected = isSelected,
                onClick = { onItemClick(screen, isSelected) },
                icon = {
                    Icon(
                        painter = painterResource(id = iconRes),
                        contentDescription = stringResource(screen.titleId)
                    )
                }
            )
        }
        }
    }
}

/**
 * Floating, glassy bottom navigation. Instead of a bar glued to the screen edge, this
 * draws a rounded "pill" inset from the sides with a soft translucent surface. The
 * selected item is marked by a highlight that slides between positions, and every item
 * dips a little when pressed so taps feel responsive.
 */
@Composable
fun AppNavigationBar(
    navigationItems: List<Screens>,
    currentRoute: String?,
    onItemClick: (Screens, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    pureBlack: Boolean = false,
    slimNav: Boolean = false,
) {
    if (navigationItems.isEmpty()) return

    val contentColor = if (pureBlack) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
    val highlightColor = if (pureBlack) {
        Color.White.copy(alpha = 0.16f)
    } else {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.20f)
    }

    // Set while a finger drags across the bar (-1 when idle) so the highlight can follow it.
    var dragIndex by remember { mutableStateOf(-1) }
    val barScale by animateFloatAsState(
        targetValue = if (dragIndex >= 0) 0.985f else 1f,
        animationSpec = tween(durationMillis = 160),
        label = "navBarScale",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (slimNav) 48.dp else 64.dp)
                .graphicsLayer {
                    scaleX = barScale
                    scaleY = barScale
                }
                .liquidGlass(RoundedCornerShape(30.dp)),
            contentAlignment = Alignment.Center,
        ) {
            val itemWidth = maxWidth / navigationItems.size
            val itemWidthPx = with(LocalDensity.current) { itemWidth.toPx() }
            val selectedIndex = navigationItems.indexOfFirst { screen ->
                isRouteSelected(currentRoute, screen.route, navigationItems)
            }
            val indicatorTarget = if (dragIndex >= 0) dragIndex else selectedIndex

            // The highlight slides horizontally (and follows a drag) from one item to the next.
            val indicatorOffset by animateDpAsState(
                targetValue = itemWidth * indicatorTarget.coerceAtLeast(0),
                animationSpec = tween(durationMillis = 340, easing = FastOutSlowInEasing),
                label = "navIndicatorOffset",
            )
            val indicatorAlpha by animateFloatAsState(
                targetValue = if (indicatorTarget >= 0) 1f else 0f,
                animationSpec = tween(durationMillis = 220),
                label = "navIndicatorAlpha",
            )

            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(itemWidth)
                    .fillMaxHeight()
                    .padding(horizontal = 8.dp, vertical = 7.dp)
                    .alpha(indicatorAlpha)
                    .clip(RoundedCornerShape(24.dp))
                    .background(highlightColor),
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(navigationItems, itemWidthPx) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                dragIndex = (offset.x / itemWidthPx).toInt()
                                    .coerceIn(0, navigationItems.lastIndex)
                            },
                            onDrag = { change, _ ->
                                dragIndex = (change.position.x / itemWidthPx).toInt()
                                    .coerceIn(0, navigationItems.lastIndex)
                                change.consume()
                            },
                            onDragEnd = {
                                val index = dragIndex
                                if (index in navigationItems.indices) {
                                    val screen = navigationItems[index]
                                    onItemClick(
                                        screen,
                                        isRouteSelected(currentRoute, screen.route, navigationItems),
                                    )
                                }
                                dragIndex = -1
                            },
                            onDragCancel = { dragIndex = -1 },
                        )
                    },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                navigationItems.forEach { screen ->
                    val isSelected = isRouteSelected(currentRoute, screen.route, navigationItems)
                    val iconRes = if (isSelected) screen.iconIdActive else screen.iconIdInactive
                    GlassNavItem(
                        selected = isSelected,
                        iconRes = iconRes,
                        label = stringResource(screen.titleId),
                        showLabel = !slimNav,
                        contentColor = contentColor,
                        onClick = { onItemClick(screen, isSelected) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun GlassNavItem(
    selected: Boolean,
    iconRes: Int,
    label: String,
    showLabel: Boolean,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.86f else 1f,
        animationSpec = tween(durationMillis = 140),
        label = "navItemScale",
    )
    val activeColor = if (selected) MaterialTheme.colorScheme.primary else contentColor

    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(24.dp))
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                tint = activeColor,
                modifier = Modifier.size(24.dp),
            )
            if (showLabel) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = label,
                    color = activeColor,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
