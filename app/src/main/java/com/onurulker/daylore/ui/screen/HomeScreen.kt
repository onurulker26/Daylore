package com.onurulker.daylore.ui.screen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.onurulker.daylore.model.EventCategory
import com.onurulker.daylore.network.model.WikiBirth
import com.onurulker.daylore.ui.neonBorder
import com.onurulker.daylore.ui.theme.*
import com.onurulker.daylore.ui.viewmodel.HomeViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: HomeViewModel = viewModel()) {
    val events        by viewModel.events.collectAsStateWithLifecycle()
    val births        by viewModel.births.collectAsStateWithLifecycle()
    val streak        by viewModel.streak.collectAsStateWithLifecycle()
    val isLoading     by viewModel.isLoading.collectAsStateWithLifecycle()
    val error         by viewModel.error.collectAsStateWithLifecycle()
    val showMilestone by viewModel.showMilestone.collectAsStateWithLifecycle()
    val categories    by viewModel.categories.collectAsStateWithLifecycle()

    var selectedEventIndex by remember { mutableStateOf<Int?>(null) }
    var selectedBirth      by remember { mutableStateOf<WikiBirth?>(null) }
    var selectedCategory   by remember { mutableStateOf<EventCategory?>(null) }

    val filteredEvents = remember(events, categories, selectedCategory) {
        if (selectedCategory == null) events
        else events.filter { viewModel.categoryFor(it) == selectedCategory }
    }
    val availableCategories = remember(events, categories) {
        events.map { viewModel.categoryFor(it) }.distinct().sortedBy { it.label }
    }

    if (showMilestone && streak != null) {
        MilestoneDialog(streak = streak!!.currentStreak, onDismiss = viewModel::dismissMilestone)
    }
    selectedEventIndex?.let { idx ->
        filteredEvents.getOrNull(idx)?.let { event ->
            val isFav by viewModel.isFavoriteFlow(event.uniqueId)
                .collectAsStateWithLifecycle(initialValue = false)
            EventDetailBottomSheet(
                event = event,
                isFavorite = isFav,
                onFavoriteClick = { viewModel.toggleFavorite(event, isFav) },
                onDismiss = { selectedEventIndex = null }
            )
        }
    }
    selectedBirth?.let { birth ->
        BornTodayDetailBottomSheet(birth = birth, onDismiss = { selectedBirth = null })
    }

    Box(modifier = Modifier.fillMaxSize().background(NavyDark)) {
        // ── Referans arka plan çizgileri (SecondScreen Canvas) ─────────────────
        Canvas(modifier = Modifier.fillMaxSize()) {
            val path1 = Path().apply {
                moveTo(0f, size.height * 0.2f)
                cubicTo(size.width * 0.5f, size.height * 0.1f, size.width * 0.5f, size.height * 0.4f, size.width, size.height * 0.3f)
            }
            drawPath(path1, NeonYellow.copy(alpha = 0.25f), style = Stroke(width = 3.dp.toPx()))

            val path2 = Path().apply {
                moveTo(0f, size.height * 0.5f)
                cubicTo(size.width * 0.3f, size.height * 0.8f, size.width * 0.7f, size.height * 0.4f, size.width, size.height * 0.7f)
            }
            drawPath(path2, NeonCyan.copy(alpha = 0.25f), style = Stroke(width = 3.dp.toPx()))

            val path3 = Path().apply {
                moveTo(size.width * 0.2f, size.height)
                cubicTo(size.width * 0.4f, size.height * 0.8f, size.width * 0.8f, size.height * 0.9f, size.width, size.height * 0.6f)
            }
            drawPath(path3, NeonPink.copy(alpha = 0.25f), style = Stroke(width = 3.dp.toPx()))
        }

        PullToRefreshBox(
            isRefreshing = isLoading,
            onRefresh = viewModel::loadEvents,
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                // ── Header: Tarih + Streak (SecondScreen referansı) ──────────────
                item { DateHeader(streakCount = streak?.currentStreak ?: 0) }

                // ── "Bugün Tarihte" ──────────────────────────────────────────────
                item {
                    Text(
                        text = "Bugün Tarihte",
                        style = MaterialTheme.typography.headlineLarge,
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                    )
                }

                // ── Kategori chip'leri ────────────────────────────────────────────
                if (availableCategories.isNotEmpty()) {
                    item { CategoryChipRow(availableCategories, selectedCategory) { cat ->
                        selectedCategory = if (selectedCategory == cat) null else cat
                        selectedEventIndex = null
                    } }
                }

                // ── Hata ─────────────────────────────────────────────────────────
                if (error != null) {
                    item {
                        Text(
                            text = "⚠ ${error}",
                            color = CategoryWar,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                        )
                    }
                }

                // ── Skeleton ─────────────────────────────────────────────────────
                if (isLoading && events.isEmpty()) {
                    items(3) { GlassCardSkeleton() }
                }

                // ── Boş durum ────────────────────────────────────────────────────
                if (!isLoading && events.isNotEmpty() && filteredEvents.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(48.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("🔍", fontSize = 40.sp)
                            Spacer(Modifier.height(12.dp))
                            Text("Bu kategoride bugün olay yok", color = TextMuted, textAlign = TextAlign.Center)
                        }
                    }
                }

                // ── GlassCard olay kartları ───────────────────────────────────────
                items(filteredEvents.size) { idx ->
                    val event = filteredEvents[idx]
                    val isFav by viewModel.isFavoriteFlow(event.uniqueId)
                        .collectAsStateWithLifecycle(initialValue = false)
                    EventCard(
                        event = event,
                        category = viewModel.categoryFor(event),
                        isFavorite = isFav,
                        onFavoriteClick = { viewModel.toggleFavorite(event, isFav) },
                        onClick = { selectedEventIndex = idx }
                    )
                }

                // ── Bugün Doğanlar (FirstScreen referansı) ────────────────────────
                if (births.isNotEmpty()) {
                    item { BornTodaySection(births = births, onBirthClick = { selectedBirth = it }) }
                }
            }
        }
    }
}

// ── Tarih + Streak başlığı (SecondScreen) ─────────────────────────────────────
@Composable
private fun DateHeader(streakCount: Int) {
    val today     = LocalDate.now()
    val monthFmt  = DateTimeFormatter.ofPattern("MMMM", Locale("tr"))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(fontSize = 64.sp, fontWeight = FontWeight.Bold, color = TextPrimary)) {
                    append("${today.dayOfMonth} ")
                }
                withStyle(SpanStyle(fontSize = 24.sp, fontWeight = FontWeight.Medium, color = TextMuted)) {
                    append("${today.format(monthFmt).replaceFirstChar { it.uppercase() }}\n")
                }
                withStyle(SpanStyle(fontSize = 32.sp, fontWeight = FontWeight.Bold, color = NeonYellow)) {
                    append("${today.year}")
                }
            },
            lineHeight = 36.sp
        )

        if (streakCount > 0) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalFireDepartment,
                    contentDescription = "Seri",
                    tint = CategoryWar,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "$streakCount günlük\nseri",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// ── Kategori chip satırı (SecondScreen CategoryChip) ─────────────────────────
@Composable
private fun CategoryChipRow(
    categories: List<EventCategory>,
    selected: EventCategory?,
    onSelect: (EventCategory) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.padding(bottom = 16.dp)
    ) {
        // Tümü chip'i
        item {
            val allSel = selected == null
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(ChipBlue.copy(alpha = if (allSel) 0.35f else 0.15f))
                    .border(1.dp, ChipBlue, RoundedCornerShape(20.dp))
                    .clickable { if (!allSel) onSelect(categories.first()) }
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    "🌐 Tümü",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (allSel) TextPrimary else TextMuted
                )
            }
        }
        items(categories.size) { i ->
            val cat = categories[i]
            val isSel = selected == cat
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(cat.color.copy(alpha = if (isSel) 0.3f else 0.15f))
                    .border(1.dp, cat.color, RoundedCornerShape(20.dp))
                    .clickable { onSelect(cat) }
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    cat.display,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isSel) TextPrimary else TextMuted
                )
            }
        }
    }
}

// ── Born Today section (FirstScreen referansı) ────────────────────────────────
@Composable
private fun BornTodaySection(births: List<WikiBirth>, onBirthClick: (WikiBirth) -> Unit) {
    Column(modifier = Modifier.padding(top = 12.dp)) {
        // Başlık: "Bugün Doğanlar\nKeşfet 🎂"
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = TextPrimary)) { append("Bugün ") }
                withStyle(SpanStyle(color = NeonYellow)) { append("Doğanlar\nKeşfet ") }
                withStyle(SpanStyle(color = NeonCyan)) { append("🎂") }
            },
            style = MaterialTheme.typography.displayLarge.copy(
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 56.sp
            ),
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
        )

        Spacer(Modifier.height(24.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(births.size) { idx ->
                BirthdayCard(birth = births[idx], onClick = { onBirthClick(births[idx]) })
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

// ── BirthdayCard (FirstScreen referansından birebir) ─────────────────────────
@Composable
private fun BirthdayCard(birth: WikiBirth, onClick: () -> Unit) {
    val context = LocalContext.current
    val borderColor = NeonCyan

    Box(
        modifier = Modifier
            .width(220.dp)
            .height(380.dp)
            .neonBorder(color = borderColor, cornerRadius = 32.dp, blurRadius = 12.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(NavyDark)
            .padding(24.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize()
        ) {
            // Avatar dairesi + neon ring
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .neonBorder(color = borderColor, cornerRadius = 50.dp, blurRadius = 12.dp, borderWidth = 3.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(listOf(borderColor.copy(alpha = 0.5f), NavyDark))
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (!birth.imageUrl.isNullOrEmpty()) {
                    SubcomposeAsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(birth.imageUrl).crossfade(300).build(),
                        contentDescription = birth.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                        loading  = { Icon(Icons.Rounded.Person, null, tint = borderColor.copy(alpha = 0.4f), modifier = Modifier.size(52.dp)) },
                        error    = { Icon(Icons.Rounded.Person, null, tint = borderColor, modifier = Modifier.size(52.dp)) }
                    )
                } else {
                    Icon(Icons.Rounded.Person, contentDescription = null, tint = borderColor, modifier = Modifier.size(52.dp))
                }
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = birth.name,
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(10.dp))
            Text(birth.year.toString(), style = MaterialTheme.typography.titleLarge, color = NeonYellow)
            Spacer(Modifier.height(6.dp))
            if (birth.description.isNotEmpty()) {
                Text(
                    text = birth.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
            }

            Spacer(Modifier.weight(1f))

            // "Detayları gör →" (referans butonu)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .neonBorder(color = NeonYellow, cornerRadius = 24.dp, blurRadius = 8.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .clickable(onClick = onClick)
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Detayları gör →",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

// ── Skeleton ──────────────────────────────────────────────────────────────────
@Composable
private fun GlassCardSkeleton() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(GlassBackground)
            .border(1.dp, GlassBorder, RoundedCornerShape(24.dp))
    )
}

// ── Milestone diyalogu ────────────────────────────────────────────────────────
@Composable
private fun MilestoneDialog(streak: Int, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavyMedium,
        title = { Text("🎉 Tebrikler!", style = MaterialTheme.typography.headlineMedium, color = NeonYellow) },
        text = {
            Text(
                "$streak günlük seri tamamlandı! Tarihin içine dalmaya devam et! 🔥",
                color = TextPrimary,
                style = MaterialTheme.typography.bodyLarge
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Harika!", color = NeonYellow, fontWeight = FontWeight.Bold)
            }
        }
    )
}
