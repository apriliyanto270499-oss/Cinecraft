package com.example.ui.util

import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.window.core.layout.WindowSizeClass

/**
 * Representasi resmi Material 3 Width Window Size Class.
 * Breakpoint standar:
 * - COMPACT: width < 600dp (ponsel portrait)
 * - MEDIUM: 600dp <= width < 840dp (tablet portrait, foldable terbentang portrait)
 * - EXPANDED: width >= 840dp (tablet landscape, desktop, foldable landscape)
 */
enum class AppWidthSizeClass {
    COMPACT,
    MEDIUM,
    EXPANDED
}

/**
 * Representasi resmi Material 3 Height Window Size Class.
 * Breakpoint standar:
 * - COMPACT: height < 480dp (ponsel landscape)
 * - MEDIUM: 480dp <= height < 900dp (ponsel portrait, tablet landscape)
 * - EXPANDED: height >= 900dp (tablet portrait)
 */
enum class AppHeightSizeClass {
    COMPACT,
    MEDIUM,
    EXPANDED
}

fun WindowSizeClass.toWidthSizeClass(): AppWidthSizeClass = when {
    isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND) -> AppWidthSizeClass.EXPANDED
    isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND) -> AppWidthSizeClass.MEDIUM
    else -> AppWidthSizeClass.COMPACT
}

fun WindowSizeClass.toHeightSizeClass(): AppHeightSizeClass = when {
    isHeightAtLeastBreakpoint(WindowSizeClass.HEIGHT_DP_EXPANDED_LOWER_BOUND) -> AppHeightSizeClass.EXPANDED
    isHeightAtLeastBreakpoint(WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND) -> AppHeightSizeClass.MEDIUM
    else -> AppHeightSizeClass.COMPACT
}

val WindowSizeClass.isCompactWidth: Boolean
    get() = toWidthSizeClass() == AppWidthSizeClass.COMPACT

val WindowSizeClass.isMediumWidth: Boolean
    get() = toWidthSizeClass() == AppWidthSizeClass.MEDIUM

val WindowSizeClass.isExpandedWidth: Boolean
    get() = toWidthSizeClass() == AppWidthSizeClass.EXPANDED

val WindowSizeClass.isLargeWidth: Boolean
    get() = isWidthAtLeastBreakpoint(1200)

val WindowSizeClass.isCompactHeight: Boolean
    get() = toHeightSizeClass() == AppHeightSizeClass.COMPACT

val WindowSizeClass.isExpandedHeight: Boolean
    get() = isHeightAtLeastBreakpoint(WindowSizeClass.HEIGHT_DP_EXPANDED_LOWER_BOUND)

val WindowSizeClass.supportsTwoPane: Boolean
    get() = isExpandedWidth

@Composable
fun rememberStudioWindowSizeClass(): WindowSizeClass {
    return currentWindowAdaptiveInfo(supportLargeAndXLargeWidth = true).windowSizeClass
}
