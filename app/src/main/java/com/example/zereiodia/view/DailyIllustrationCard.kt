package com.example.zereiodia.view

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest

private data class BannerVisualState(
    val imageUrl: String,
    val badge: String,
    val title: String,
    val subtitle: String
)

@Composable
fun DailyIllustrationCard(
    completionRate: Int,
    totalTasks: Int,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val fallbackBg = if (isDark) Color(0xFF702B3E) else Color(0xFFFCE4EC)
    val accentColor = if (isDark) Color(0xFFFFB2C9) else Color(0xFFF06292)

    val scrimBrush = Brush.verticalGradient(
        colors = listOf(
            Color.Black.copy(alpha = 0.12f),
            Color(0xFF4A0E24).copy(alpha = 0.65f),
            Color(0xFF2B0714).copy(alpha = 0.92f)
        )
    )

    val state = when {
        totalTasks > 0 && completionRate == 100 -> BannerVisualState(
            imageUrl = "https://images.unsplash.com/photo-1513151233558-d860c5398176?auto=format&fit=crop&w=900&q=80",
            badge = "100% CONCLUÍDO",
            title = "Parabéns, você zerou o dia!",
            subtitle = "Todas as metas de hoje foram alcançadas. Aproveite o descanso!"
        )
        totalTasks > 0 && completionRate > 0 -> BannerVisualState(
            imageUrl = "https://images.unsplash.com/photo-1484480974693-6ca0a78fb36b?auto=format&fit=crop&w=900&q=80",
            badge = "EM PROGRESSO • $completionRate%",
            title = "Ritmo excelente!",
            subtitle = "Você já avançou nas tarefas de hoje. Falta pouco para zerar o dia!"
        )
        else -> BannerVisualState(
            imageUrl = "https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=900&q=80",
            badge = "NOVO DIA",
            title = "Dia começando",
            subtitle = if (totalTasks == 0) {
                "Adicione suas tarefas de hoje para começar a acompanhar seu foco."
            } else {
                "Sua lista está pronta. Conclua a primeira tarefa para ganhar embalo."
            }
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(190.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = fallbackBg)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {

            SubcomposeAsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(state.imageUrl)
                    .crossfade(400)
                    .build(),
                contentDescription = state.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(28.dp),
                            color = accentColor,
                            strokeWidth = 3.dp
                        )
                    }
                }
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(scrimBrush)
            )
            
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = accentColor.copy(alpha = 0.92f)
                ) {
                    Text(
                        text = state.badge,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color(0xFF3E0018) else Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Column {
                    Text(
                        text = state.title,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = state.subtitle,
                        fontSize = 13.sp,
                        color = Color(0xFFFFD9E2),
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}