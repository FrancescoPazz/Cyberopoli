package com.unibo.cyberopoli.ui.screens.auth.view.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.ui.components.CyberOutlinedTextField
import com.unibo.cyberopoli.ui.navigation.CyberopoliRoute

@Composable
fun GuestCard(
    navController: NavController,
    loginAnonymously: (name: String, onSuccess: () -> Unit) -> Unit,
) {
    val guestName = rememberSaveable { mutableStateOf("") }

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        CyberOutlinedTextField(guestName, stringResource(R.string.name), imageVector = Icons.Default.Person, singleLine = true)
        Button(
            onClick = {
                if (guestName.value.isNotBlank()) {
                    loginAnonymously(guestName.value) {
                        navController.navigate(CyberopoliRoute.Scan) {
                            popUpTo(navController.graph.startDestinationId)
                            launchSingleTop = true
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) {
            Text(stringResource(R.string.enter))
        }
    }
}
