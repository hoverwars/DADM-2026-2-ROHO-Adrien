package com.example.reto_12_roho_a.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/** The round picture of the Google account, or a generic icon while loading and if there is none. */
@Composable
fun ProfilePicture(url: String?, modifier: Modifier = Modifier) {
    val picture by produceState<ImageBitmap?>(initialValue = null, url) {
        value = url?.let { download(it) }
    }
    val sized = modifier.size(96.dp)
    picture?.let {
        Image(it, contentDescription = null, modifier = sized.clip(CircleShape), contentScale = ContentScale.Crop)
    } ?: Icon(
        Icons.Filled.AccountCircle,
        contentDescription = null,
        modifier = sized,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

private suspend fun download(url: String): ImageBitmap? = withContext(Dispatchers.IO) {
    try {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 10_000
        connection.readTimeout = 10_000
        try {
            connection.inputStream.use { BitmapFactory.decodeStream(it) }?.asImageBitmap()
        } finally {
            connection.disconnect()
        }
    } catch (e: IOException) {
        null // the picture is only decoration
    }
}
