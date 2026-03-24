package com.powerteam.rutinasfit.component

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

/**
 * Componente reutilizable que muestra la foto de perfil del usuario.
 * Soporta:
 * - URLs normales (https://...)
 * - Data URIs base64 (data:image/jpeg;base64,...)
 * - Fallback al icono de persona si no hay foto
 */
@Composable
fun ProfilePhoto(
    photoUrl: String?,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    iconTint: Color = Color.White,
    iconSize: Dp = 36.dp
) {
    if (photoUrl.isNullOrBlank()) {
        // Sin foto → icono por defecto
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Person, contentDescription = null, tint = iconTint, modifier = Modifier.size(iconSize))
        }
    } else if (photoUrl.startsWith("data:image")) {
        // Base64 data URI → decodificar a Bitmap
        val bitmap = remember(photoUrl) {
            try {
                val base64Part = photoUrl.substringAfter("base64,")
                val bytes = Base64.decode(base64Part, Base64.DEFAULT)
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            } catch (e: Exception) {
                null
            }
        }
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Foto de perfil",
                modifier = modifier.clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(modifier = modifier, contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Person, contentDescription = null, tint = iconTint, modifier = Modifier.size(iconSize))
            }
        }
    } else {
        // URL normal → usar Coil
        AsyncImage(
            model = photoUrl,
            contentDescription = "Foto de perfil",
            modifier = modifier.clip(CircleShape),
            contentScale = ContentScale.Crop
        )
    }
}
