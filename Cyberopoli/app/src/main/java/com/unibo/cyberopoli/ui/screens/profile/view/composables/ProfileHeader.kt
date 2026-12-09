package com.unibo.cyberopoli.ui.screens.profile.view.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.data.models.auth.User
import com.unibo.cyberopoli.ui.components.Avatar
import com.unibo.cyberopoli.ui.components.IconLabel
import com.unibo.cyberopoli.ui.components.Section
import com.unibo.cyberopoli.ui.components.TightButtonPadding

@Composable
fun ProfileHeader(
    user: User,
    onChangeAvatar: () -> Unit,
) {
    Section {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Avatar(user.avatarUrl, size = 80.dp)
            Text(
                user.username,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f).semantics { heading() },
            )
        }
        FilledTonalButton(
            onClick = onChangeAvatar,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            contentPadding = TightButtonPadding,
        ) {
            IconLabel(Icons.Filled.Autorenew, stringResource(R.string.change_avatar))
        }
    }
}
