package com.onurulker.daylore.ui.screen

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.*
import com.onurulker.daylore.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {

    // ── Lottie animasyonu ────────────────────────────────────────────────────
    val composition by rememberLottieComposition(
        LottieCompositionSpec.Asset("splash_lottie.json")
    )
    val lottieProgress by animateLottieCompositionAsState(
        composition = composition,
        iterations  = 3,          // Bir kez oynat
        speed       = 0.7f,
        restartOnPlay = false
    )

    // ── UI aşamaları ─────────────────────────────────────────────────────────
    var titleVisible   by remember { mutableStateOf(false) }
    var taglineVisible by remember { mutableStateOf(false) }
    var barVisible     by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(1000);  titleVisible   = true
        delay(600);   taglineVisible = true
        delay(400);   barVisible     = true
        delay(2000)
        onFinished()
    }

    // ── Yükleme çubuğu progress ───────────────────────────────────────────────
    val barProgress by animateFloatAsState(
        targetValue = if (barVisible) 1f else 0f,
        animationSpec = tween(1800, easing = EaseInOutCubic),
        label = "bar"
    )
    val titleAlpha by animateFloatAsState(
        targetValue = if (titleVisible) 1f else 0f,
        animationSpec = tween(700), label = "titleAlpha"
    )
    val titleOffsetY by animateFloatAsState(
        targetValue = if (titleVisible) 0f else 24f,
        animationSpec = tween(700, easing = EaseOutCubic), label = "titleY"
    )
    val tagAlpha by animateFloatAsState(
        targetValue = if (taglineVisible) 1f else 0f,
        animationSpec = tween(600), label = "tagAlpha"
    )
    val barAlpha by animateFloatAsState(
        targetValue = if (barVisible) 1f else 0f,
        animationSpec = tween(400), label = "barAlpha"
    )

    // ── Pulsing arka plan çizgileri ───────────────────────────────────────────
    val infiniteTransition = rememberInfiniteTransition(label = "bg")
    val bgAlpha by infiniteTransition.animateFloat(
        initialValue = 0.12f, targetValue = 0.35f,
        animationSpec = infiniteRepeatable(tween(1600, easing = EaseInOut), RepeatMode.Reverse),
        label = "bgAlpha"
    )
    // Scan line
    val scanProgress by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart),
        label = "scan"
    )

    // ── Layout ────────────────────────────────────────────────────────────────
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDark),
        contentAlignment = Alignment.Center
    ) {
        // Arka plan dekoratif neon çizgiler + scan line
        Canvas(Modifier.fillMaxSize()) {
            drawLine(
                color = NeonCyan.copy(alpha = bgAlpha),
                start = Offset(0f, size.height * 0.12f),
                end   = Offset(size.width * 0.55f, size.height * 0.32f),
                strokeWidth = 1.5.dp.toPx()
            )
            drawLine(
                color = NeonYellow.copy(alpha = bgAlpha * 0.8f),
                start = Offset(size.width, size.height * 0.72f),
                end   = Offset(size.width * 0.5f, size.height * 0.52f),
                strokeWidth = 1.5.dp.toPx()
            )
            drawLine(
                color = NeonPink.copy(alpha = bgAlpha * 0.6f),
                start = Offset(size.width * 0.1f, size.height),
                end   = Offset(size.width * 0.55f, size.height * 0.65f),
                strokeWidth = 1.dp.toPx()
            )
            // Scan line
            val scanY = size.height * scanProgress
            drawLine(
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, NeonCyan.copy(alpha = 0.5f), Color.Transparent)
                ),
                start = Offset(0f, scanY),
                end   = Offset(size.width, scanY),
                strokeWidth = 2.dp.toPx()
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp)
        ) {
            Spacer(Modifier.weight(1f))

            // ── Lottie animasyonu ─────────────────────────────────────────────
            com.airbnb.lottie.compose.LottieAnimation(
                composition = composition,
                progress    = { lottieProgress },
                modifier    = Modifier.size(260.dp)
            )

            Spacer(Modifier.height(28.dp))

            // ── "DAYLORE" başlığı ─────────────────────────────────────────────
            Text(
                text = "DAYLORE",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontWeight    = FontWeight.ExtraBold,
                    letterSpacing = 10.sp,
                    fontSize      = 42.sp
                ),
                color = TextPrimary,
                modifier = Modifier
                    .alpha(titleAlpha)
                    .offset(y = titleOffsetY.dp)
            )

            Spacer(Modifier.height(10.dp))

            // NeonCyan ayırıcı çizgi
            Canvas(
                modifier = Modifier
                    .width(180.dp)
                    .height(2.dp)
                    .alpha(titleAlpha)
            ) {
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, NeonCyan, Color.Transparent)
                    ),
                    start = Offset(0f, 0f),
                    end   = Offset(size.width, 0f),
                    strokeWidth = size.height
                )
            }

            Spacer(Modifier.height(14.dp))

            // Tagline
            Text(
                text = "Bugün Tarihte",
                style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 4.sp),
                color = NeonCyan,
                modifier = Modifier.alpha(tagAlpha)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Her gün yeni bir keşif · Tarihi yaşa",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(tagAlpha)
            )

            Spacer(Modifier.weight(1f))

            // ── Neon yükleme çubuğu ───────────────────────────────────────────
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .alpha(barAlpha)
            ) {
                drawLine(
                    color = GlassBorder,
                    start = Offset(0f, size.height / 2),
                    end   = Offset(size.width, size.height / 2),
                    strokeWidth = size.height
                )
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(NeonCyan, NeonYellow.copy(alpha = 0.8f))
                    ),
                    start = Offset(0f, size.height / 2),
                    end   = Offset(size.width * barProgress, size.height / 2),
                    strokeWidth = size.height
                )
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = "v1.0  •  Türkiye Odaklı Tarih",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted.copy(alpha = 0.4f),
                modifier = Modifier
                    .alpha(barAlpha)
                    .padding(bottom = 40.dp)
            )
        }
    }
}
