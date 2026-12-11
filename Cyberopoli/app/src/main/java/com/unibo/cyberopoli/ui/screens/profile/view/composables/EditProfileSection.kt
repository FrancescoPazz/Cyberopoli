package com.unibo.cyberopoli.ui.screens.profile.view.composables

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.data.models.auth.User
import com.unibo.cyberopoli.ui.components.CyberOutlinedButton
import com.unibo.cyberopoli.ui.components.CyberOutlinedTextField
import com.unibo.cyberopoli.ui.components.IconLabel
import com.unibo.cyberopoli.ui.components.Section
import com.unibo.cyberopoli.ui.components.TightButtonPadding
import com.unibo.cyberopoli.ui.screens.settings.view.composables.ChangePasswordSection

/** How a change to the profile went. */
private enum class Outcome(
    @StringRes val title: Int,
    @StringRes val message: Int,
    val isError: Boolean,
) {
    ProfileSaved(R.string.change_profile_success, R.string.change_profile_success_desc, false),
    ProfileFailed(R.string.change_profile_failed, R.string.change_profile_failed_desc, true),
    PasswordChanged(R.string.change_password_success, R.string.change_password_success_desc, false),
    PasswordFailed(R.string.change_password_failed, R.string.change_password_failed_desc, true),
}

@Composable
fun EditProfileSection(
    user: User,
    updateUserInfo: (String?, String?, () -> Unit, (String) -> Unit) -> Unit,
    updatePasswordWithOldPassword: (oldPassword: String, newPassword: String, onSuccess: () -> Unit, onError: (String) -> Unit) -> Unit,
    modifier: Modifier = Modifier,
) {
    val name = remember(user.name) { mutableStateOf(user.name ?: "") }
    val surname = remember(user.surname) { mutableStateOf(user.surname ?: "") }
    var showProfileForm by remember { mutableStateOf(false) }
    var showPasswordForm by remember { mutableStateOf(false) }
    var outcome by remember { mutableStateOf<Outcome?>(null) }

    outcome?.let { OutcomeDialog(it, onDismiss = { outcome = null }) }

    Section(modifier, title = stringResource(R.string.account)) {
        ToggleButton(Icons.Filled.Edit, R.string.edit_profile, showProfileForm) { showProfileForm = !showProfileForm }
        if (showProfileForm) {
            ProfileForm(name, surname, onSave = {
                updateUserInfo(name.value, surname.value, {
                    outcome = Outcome.ProfileSaved
                    showProfileForm = false
                }, { outcome = Outcome.ProfileFailed })
            })
        }
        ToggleButton(Icons.Filled.Lock, R.string.change_password, showPasswordForm) { showPasswordForm = !showPasswordForm }
        if (showPasswordForm) {
            ChangePasswordSection(onSubmit = { old, new ->
                updatePasswordWithOldPassword(old, new, {
                    outcome = Outcome.PasswordChanged
                    showPasswordForm = false
                }, { outcome = Outcome.PasswordFailed })
            })
        }
    }
}

@Composable
private fun ToggleButton(
    icon: ImageVector,
    @StringRes label: Int,
    isOpen: Boolean,
    onClick: () -> Unit,
) {
    CyberOutlinedButton(onClick = onClick, modifier = Modifier.fillMaxWidth(), contentPadding = TightButtonPadding) {
        IconLabel(icon, stringResource(if (isOpen) R.string.hide else label))
    }
}

@Composable
private fun ProfileForm(
    name: MutableState<String>,
    surname: MutableState<String>,
    onSave: () -> Unit,
) {
    CyberOutlinedTextField(name, stringResource(R.string.name), imageVector = Icons.Default.Person, singleLine = true)
    CyberOutlinedTextField(surname, stringResource(R.string.last_name), imageVector = Icons.Default.AccountCircle, singleLine = true)
    Button(onClick = onSave, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
        Text(stringResource(R.string.save_changes))
    }
}

@Composable
private fun OutcomeDialog(
    outcome: Outcome,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            if (outcome.isError) {
                Icon(Icons.Filled.Error, contentDescription = null, tint = colors.error)
            } else {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = colors.tertiary)
            }
        },
        title = { Text(stringResource(outcome.title), style = MaterialTheme.typography.titleLarge) },
        text = { Text(stringResource(outcome.message)) },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.ok)) } },
    )
}
