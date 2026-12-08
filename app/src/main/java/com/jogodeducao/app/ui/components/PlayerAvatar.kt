package com.jogodeducao.app.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jogodeducao.app.ui.theme.CrimsonAccent
import com.jogodeducao.app.ui.theme.GoldAccent

private val AvatarPalette = listOf(
    Color(0xFF4F6D7A),
    Color(0xFF7B4B94),
    Color(0xFF3E8989),
    Color(0xFFB56576),
    Color(0xFF5C6BC0),
    Color(0xFF8D6E63),
    Color(0xFF2E7D32),
    Color(0xFFD84315)
)

/**
 * Avatar circular reutilizável: exibe foto da galeria (se configurada) ou iniciais coloridas.
 */
@Composable
fun PlayerAvatar(
    name: String,
    index: Int,
    modifier: Modifier = Modifier,
    photoUri: String? = null,
    size: Dp = 68.dp,
    selected: Boolean = false,
    isDead: Boolean = false,
    badgeCount: Int = 0,
    nameColor: Color = Color.White,
    showNameLabel: Boolean = true,
    onClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val bitmap: ImageBitmap? = remember(photoUri) {
        if (photoUri.isNullOrBlank()) null
        else runCatching {
            val uri = Uri.parse(photoUri)
            val orientation = context.contentResolver.openInputStream(uri)?.use { exifStream ->
                ExifInterface(exifStream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            } ?: ExifInterface.ORIENTATION_NORMAL

            val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
            val raw = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, opts)
            } ?: return@runCatching null

            val degrees = when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
            val finalBmp = if (degrees != 0f) {
                val matrix = Matrix().apply { postRotate(degrees) }
                Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
            } else {
                raw
            }
            finalBmp.asImageBitmap()
        }.getOrNull()
    }

    val bgColor = AvatarPalette[index % AvatarPalette.size]
    val initials = name.trim()
        .split(" ")
        .filter { it.isNotEmpty() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifEmpty { "?" }

    val borderColor = when {
        selected -> CrimsonAccent
        isDead -> Color.Gray
        else -> Color.White.copy(alpha = 0.28f)
    }

    Column(
        modifier = modifier
            .alpha(if (isDead) 0.45f else 1f)
            .let { mod -> if (onClick != null) mod.clickable(onClick = onClick) else mod }
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(bgColor)
                    .border(width = if (selected) 3.5.dp else 2.dp, color = borderColor, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (bitmap != null && !isDead) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = if (isDead) "✕" else initials,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 2.dp, y = 2.dp)
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(GoldAccent)
                        .border(1.5.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = badgeCount.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF1A1F38),
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
        if (showNameLabel && name.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = name,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) GoldAccent else nameColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}
