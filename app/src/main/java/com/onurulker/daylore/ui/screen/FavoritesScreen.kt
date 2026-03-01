package com.onurulker.daylore.ui.screen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.onurulker.daylore.database.entity.FavoriteEvent
import com.onurulker.daylore.ui.neonBorder
import com.onurulker.daylore.ui.theme.*
import com.onurulker.daylore.ui.viewmodel.FavoritesViewModel

@Composable
fun FavoritesScreen(viewModel: FavoritesViewModel = viewModel()) {
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize().background(NavyDark)) {
        // Aynı arka plan çizgileri
        Canvas(modifier = Modifier.fillMaxSize()) {
            val path1 = Path().apply {
                moveTo(0f, size.height * 0.15f)
                cubicTo(size.width * 0.5f, size.height * 0.05f, size.width * 0.5f, size.height * 0.35f, size.width, size.height * 0.25f)
            }
            drawPath(path1, NeonPink.copy(alpha = 0.2f), style = Stroke(width = 3.dp.toPx()))
            val path2 = Path().apply {
                moveTo(0f, size.height * 0.6f)
                cubicTo(size.width * 0.3f, size.height * 0.9f, size.width * 0.7f, size.height * 0.5f, size.width, size.height * 0.75f)
            }
            drawPath(path2, NeonCyan.copy(alpha = 0.2f), style = Stroke(width = 3.dp.toPx()))
        }

        Column(modifier = Modifier.fillMaxSize()) {
            // ── Başlık ────────────────────────────────────────────────────────
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = TextPrimary)) { append("Favori ") }
                    withStyle(SpanStyle(color = NeonPink)) { append("Olaylarım") }
                },
                style = MaterialTheme.typography.displayLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 52.sp
                ),
                modifier = Modifier.padding(start = 24.dp, top = 32.dp, end = 24.dp, bottom = 20.dp)
            )

            // ── İçerik ───────────────────────────────────────────────────────
            if (favorites.isEmpty()) {
                FavoritesEmpty()
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(favorites, key = { it.eventId }) { fav ->
                        FavoriteGlassCard(fav, onRemove = { viewModel.removeFromFavorites(it) })
                    }
                }
            }
        }
    }
}

@Composable
private fun FavoriteGlassCard(fav: FavoriteEvent, onRemove: (String) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .neonBorder(color = NeonPink, cornerRadius = 24.dp, blurRadius = 8.dp, borderWidth = 1.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(GlassBackground)
            .border(1.dp, GlassBorder, RoundedCornerShape(24.dp))
            .padding(20.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Yıl
                Text(
                    text = fav.year.toString(),
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                // Sil butonu
                IconButton(onClick = { onRemove(fav.eventId) }, modifier = Modifier.size(36.dp)) {
                    Icon(
                        Icons.Rounded.Delete,
                        contentDescription = "Kaldır",
                        tint = NeonPink.copy(alpha = 0.8f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = fav.title,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = fav.description,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary.copy(alpha = 0.75f),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
private fun FavoritesEmpty() {
    Column(
        modifier = Modifier.fillMaxSize().padding(48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Favorite,
            contentDescription = null,
            tint = NeonPink,
            modifier = Modifier.size(64.dp)
        )
        Spacer(Modifier.height(24.dp))
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = TextPrimary)) { append("Henüz ") }
                withStyle(SpanStyle(color = NeonPink)) { append("favori\n") }
                withStyle(SpanStyle(color = TextPrimary)) { append("yok") }
            },
            style = MaterialTheme.typography.headlineLarge,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Ana ekrandaki olayları favorile ve burada biriktir!",
            color = TextMuted,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            lineHeight = 24.sp
        )
    }
}
