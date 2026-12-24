package com.unibo.cyberopoli.ui.screens.auth.view.composables

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.ui.theme.isLargeText

/** Log in, sign up or play as a guest; with large text the three tabs scroll instead of breaking their names. */
@Composable
fun AuthTabs(
    selected: Int,
    onSelect: (Int) -> Unit,
) {
    val tabs: @Composable () -> Unit = {
        listOf(R.string.login, R.string.signup, R.string.guest).forEachIndexed { index, title ->
            Tab(
                selected = selected == index,
                onClick = { onSelect(index) },
                selectedContentColor = MaterialTheme.colorScheme.primary,
                unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                text = { Text(stringResource(title), maxLines = 1) },
            )
        }
    }
    if (isLargeText) {
        SecondaryScrollableTabRow(selected, containerColor = Color.Transparent, edgePadding = 0.dp, tabs = tabs)
    } else {
        SecondaryTabRow(selected, containerColor = Color.Transparent, tabs = tabs)
    }
}
