package com.onurulker.daylore.ui.screen

import android.content.Intent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.onurulker.daylore.model.EventCategory
import com.onurulker.daylore.network.model.WikiEvent
import com.onurulker.daylore.ui.neonBorder
import com.onurulker.daylore.ui.theme.*

/** Referans GlassCard: glassmorphism arka plan + neon kenarlık */
@Composable
fun EventCard(
    event: WikiEvent,
    category: EventCategory,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val heartColor by animateColorAsState(
        targetValue = if (isFavorite) NeonPink else TextMuted,
        animationSpec = tween(300),
        label = "heartColor"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .neonBorder(color = category.color, cornerRadius = 24.dp, blurRadius = 10.dp, borderWidth = 1.5.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(GlassBackground)
            .border(1.dp, GlassBorder, RoundedCornerShape(24.dp))
            .clickable { onClick() }
            .padding(20.dp)
    ) {
        Column {
            // Üst satır: Yıl (sol) + Kategori chip (sağ)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = event.year.toString(),
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Box(
                    modifier = Modifier
                        .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                        .border(0.5.dp, category.color.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = category.display,
                        style = MaterialTheme.typography.labelLarge,
                        color = category.color,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Başlık
            Text(
                text = event.title,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(8.dp))

            // Açıklama
            Text(
                text = event.text,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary.copy(alpha = 0.8f),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 20.sp
            )

            Spacer(Modifier.height(16.dp))

            // Alt satır
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Detaylar için dokun →",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextMuted,
                    modifier = Modifier.clickable { onClick() }
                )
                Row {
                    IconButton(onClick = {
                        val txt = "📅 ${event.year} yılında bugün:\n${event.title}\n\n${event.text}\n\n#BugünTarihte"
                        context.startActivity(
                            Intent.createChooser(
                                Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"; putExtra(Intent.EXTRA_TEXT, txt)
                                }, null
                            )
                        )
                    }) {
                        Icon(Icons.Rounded.Share, contentDescription = "Paylaş", tint = TextPrimary)
                    }
                    IconButton(onClick = onFavoriteClick) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Favori",
                            tint = heartColor
                        )
                    }
                }
            }
        }
    }
}
