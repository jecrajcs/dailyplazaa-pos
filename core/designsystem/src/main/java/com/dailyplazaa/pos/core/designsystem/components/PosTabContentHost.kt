package com.dailyplazaa.pos.core.designsystem.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Shared bounded viewport between TopShopAppBar and BottomNavBar.
 * Any screen-specific FAB or floating overlay passed to [floatingContent] is automatically
 * constrained to this content area with window insets and IME padding applied once.
 */
@Composable
fun PosTabContentHost(
    innerPadding: PaddingValues,
    modifier: Modifier = Modifier,
    floatingContent: (@Composable BoxScope.() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .padding(innerPadding)
            .consumeWindowInsets(innerPadding)
            .imePadding()
            .fillMaxSize(),
    ) {
        content()
        if (floatingContent != null) {
            floatingContent()
        }
    }
}
