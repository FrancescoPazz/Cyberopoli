package com.unibo.cyberopoli.ui.screens.settings.view.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.ui.components.CyberOutlinedTextField

/** The form that changes the password; [onSubmit] only runs once the new one is typed the same way twice. */
@Composable
fun ChangePasswordSection(
    onSubmit: (oldPassword: String, newPassword: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val old = remember { mutableStateOf("") }
    val new = remember { mutableStateOf("") }
    val confirm = remember { mutableStateOf("") }
    val differ = new.value != confirm.value

    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        CyberOutlinedTextField(old, stringResource(R.string.old_password), imageVector = Icons.Default.Lock, isPassword = true)
        CyberOutlinedTextField(new, stringResource(R.string.new_password), imageVector = Icons.Default.Lock, isPassword = true)
        CyberOutlinedTextField(
            value = confirm,
            placeholder = stringResource(R.string.password_confirm),
            imageVector = Icons.Default.Lock,
            isPassword = true,
            errorMessage = if (differ && confirm.value.isNotEmpty()) stringResource(R.string.password_not_match) else null,
        )
        Button(
            onClick = { if (!differ) onSubmit(old.value, new.value) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) {
            Text(stringResource(R.string.change_password))
        }
    }
}
