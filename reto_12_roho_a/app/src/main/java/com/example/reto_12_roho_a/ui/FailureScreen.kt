package com.example.reto_12_roho_a.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.reto_12_roho_a.R
import com.example.reto_12_roho_a.auth.AuthError

@Composable
fun FailureScreen(
    error: AuthError,
    detail: String?,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CenteredColumn(modifier) {
        Icon(
            Icons.Filled.Cancel,
            contentDescription = null,
            modifier = Modifier.size(72.dp),
            tint = MaterialTheme.colorScheme.error,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.failure_title),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(error.message()),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        if (!detail.isNullOrBlank()) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.failure_detail, detail),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(Modifier.height(32.dp))
        Button(onClick = onRetry, modifier = ActionModifier) {
            Text(stringResource(R.string.button_retry))
        }
        Spacer(Modifier.height(4.dp))
        TextButton(onClick = onBack, modifier = ActionModifier) {
            Text(stringResource(R.string.button_back))
        }
    }
}

private fun AuthError.message(): Int = when (this) {
    AuthError.CANCELLED -> R.string.failure_cancelled
    AuthError.NO_ACCOUNT -> R.string.failure_no_account
    AuthError.UNAVAILABLE -> R.string.failure_unavailable
    AuthError.PROVIDER -> R.string.failure_provider
    AuthError.INVALID_TOKEN -> R.string.failure_invalid_token
    AuthError.NOT_CONFIGURED -> R.string.failure_not_configured
}
