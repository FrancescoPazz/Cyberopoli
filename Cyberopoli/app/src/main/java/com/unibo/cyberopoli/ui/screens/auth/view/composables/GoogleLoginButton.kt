package com.unibo.cyberopoli.ui.screens.auth.view.composables

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.ui.components.CyberOutlinedButton
import com.unibo.cyberopoli.ui.components.TightButtonPadding

@Composable
fun GoogleSignInButton(onClick: () -> Unit) {
    CyberOutlinedButton(onClick = onClick, modifier = Modifier.fillMaxWidth(), contentPadding = TightButtonPadding) {
        Image(painterResource(R.drawable.ic_google), contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.google_sign_in))
    }
}
