package com.onurulker.daylore.ui.screen

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.onurulker.daylore.ui.neonBorder
import com.onurulker.daylore.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    val pages = listOf(
        OnboardingPage(
            title = "Tarihi Yeniden Keşfet",
            description = "Geçmişte bugün neler yaşandı? Türkiye ve dünya tarihinin derinliklerine dalın. Yapay zeka destekli kürasyonumuzla her gün en önemli olaylar cebinizde.",
            emoji = "\uD83D\uDD2E", // 🔮 Kristal Küre
            color = NeonCyan
        ),
        OnboardingPage(
            title = "Kategorilerine Göre Ara",
            description = "Bilim, sanat, savaş veya siyaset... İlgilendiğiniz kategorilerdeki gelişmeleri keşfedin. Tarihi olayları daha düzenli ve kolayca inceleyin.",
            emoji = "\uD83D\uDD2C", // 🔬 Bilim
            color = NeonPink
        ),
        OnboardingPage(
            title = "Kendi Serini Oluştur",
            description = "Her gün Daylore'a göz atarak serini geliştir. Favori olaylarını kaydet, arşivini oluştur ve geçmişin bir parçası ol.",
            emoji = "\uD83D\uDD25", // 🔥 Ateş
            color = NeonYellow
        )
    )

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(NavyDark, NavyMedium)))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            
            Spacer(modifier = Modifier.height(60.dp))
            
            // Üst kısım atla butonu
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onFinish,
                    colors = ButtonDefaults.textButtonColors(contentColor = TextMuted)
                ) {
                    Text("Atla", fontWeight = FontWeight.Medium)
                }
            }

            // Pager kısmı
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { position ->
                OnboardingPageContent(page = pages[position])
            }

            // Alt Kısım: Indicator ve Buton
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp, vertical = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Page Indicator
                Row(
                    modifier = Modifier.padding(bottom = 32.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    repeat(pages.size) { iteration ->
                        val isSelected = pagerState.currentPage == iteration
                        val width by animateDpAsState(
                            targetValue = if (isSelected) 32.dp else 12.dp,
                            animationSpec = spring(), label = "indicator"
                        )
                        val color = if (isSelected) pages[pagerState.currentPage].color else GlassBorder

                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .height(6.dp)
                                .width(width)
                                .clip(CircleShape)
                                .background(color)
                        )
                    }
                }

                // Neon Buton
                val isLastPage = pagerState.currentPage == pages.size - 1
                val buttonText = if (isLastPage) "Başla \uD83D\uDE80" else "İleri"
                val buttonColor = pages[pagerState.currentPage].color

                Button(
                    onClick = {
                        if (isLastPage) {
                            onFinish()
                        } else {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .neonBorder(
                            color = buttonColor.copy(alpha = 0.8f),
                            cornerRadius = 28.dp,
                            blurRadius = 16.dp
                        ),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = buttonColor.copy(alpha = 0.1f),
                        contentColor = buttonColor
                    )
                ) {
                    Text(
                        text = buttonText,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}

@Composable
fun OnboardingPageContent(page: OnboardingPage) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Neon halkalı ikon tutucu
        Box(
            modifier = Modifier
                .size(160.dp)
                .neonBorder(color = page.color, cornerRadius = 80.dp, blurRadius = 24.dp)
                .background(page.color.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(text = page.emoji, fontSize = 72.sp)
        }

        Spacer(modifier = Modifier.height(48.dp))

        // Başlık
        Text(
            text = page.title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Black,
            color = TextPrimary,
            textAlign = TextAlign.Center,
            lineHeight = 40.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Açıklama
        Text(
            text = page.description,
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            lineHeight = 26.sp
        )
    }
}

data class OnboardingPage(
    val title: String,
    val description: String,
    val emoji: String,
    val color: Color
)
