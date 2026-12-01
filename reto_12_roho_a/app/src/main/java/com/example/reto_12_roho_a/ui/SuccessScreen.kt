package com.example.reto_12_roho_a.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.reto_12_roho_a.R
import com.example.reto_12_roho_a.auth.GoogleUser
import java.text.DateFormat
import java.util.Date

private val SuccessGreen = Color(0xFF2E9E5B)

@Composable
fun SuccessScreen(
    user: GoogleUser,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CenteredColumn(modifier) {
        Icon(
            Icons.Filled.CheckCircle,
            contentDescription = null,
            modifier = Modifier.size(72.dp),
            tint = SuccessGreen,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.success_title),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))
        ProfilePicture(user.pictureUrl)
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.success_welcome, user.name),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))

        Card(modifier = ActionModifier) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val expires = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                    .format(Date(user.expiresAtSeconds * 1000))
                Field(stringResource(R.string.field_email), user.email)
                Field(stringResource(R.string.field_user_id), user.id)
                Field(stringResource(R.string.field_issuer), user.issuer)
                Field(stringResource(R.string.field_expires), expires)
            }
        }
        Spacer(Modifier.height(24.dp))
        OutlinedButton(onClick = onSignOut, modifier = ActionModifier) {
            Text(stringResource(R.string.button_sign_out))
        }
    }
}

@Composable
private fun Field(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(text = value, style = MaterialTheme.typography.bodyLarge)
    }
}
