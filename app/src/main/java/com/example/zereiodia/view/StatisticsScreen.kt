package com.example.zereiodia.view

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.zereiodia.viewmodel.StatisticsUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
    uiState: StatisticsUiState,
    onBackClick: () -> Unit = {}
) {

    val isDark = isSystemInDarkTheme()
    val backgroundColor = if (isDark) Color(0xFF121212) else Color.White

    val primaryColor = if (isDark) Color(0xFFFFB2C9) else Color(0xFFF06292)
    val primaryContainerColor = if (isDark) Color(0xFF702B3E) else Color(0xFFFCE4EC)
    val onPrimaryContainerColor = if (isDark) Color(0xFFFFD9E2) else Color(0xFF880E4F)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Dashboard de Produtividade",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryColor
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar",
                            tint = primaryColor
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = backgroundColor
                )
            )
        },
        containerColor = backgroundColor
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Card para exibir Taxa de Conclusão Diária com a data atual
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = primaryContainerColor
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Taxa de Conclusão Diária: ${uiState.currentDate}",
                        fontSize = 14.sp,
                        color = onPrimaryContainerColor,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${String.format("%.1f", uiState.completionPercentage)}%",
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold,
                        color = onPrimaryContainerColor
                    )
                }
            }

            // 2. Cards de contagem de tasks do dia (Total, Concluídas, Pendentes)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatCard(
                    title = "Total Hoje",
                    value = uiState.totalTasks.toString(),
                    containerColor = primaryContainerColor,
                    contentColor = onPrimaryContainerColor,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Concluídas",
                    value = uiState.completedTasks.toString(),
                    containerColor = primaryContainerColor,
                    contentColor = onPrimaryContainerColor,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Pendentes",
                    value = uiState.pendingTasks.toString(),
                    containerColor = primaryContainerColor,
                    contentColor = onPrimaryContainerColor,
                    modifier = Modifier.weight(1f)
                )
            }

            // 3. Card de ilustração dinâmica carregada via Coil
            DailyIllustrationCard(
                completionRate = uiState.completionPercentage.toInt(),
                totalTasks = uiState.totalTasks
            )

            // 4. Card para exibir o Streak
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = primaryContainerColor
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Ofensiva Atual (Streak)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = onPrimaryContainerColor
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Dias consecutivos concluindo tarefas",
                            fontSize = 12.sp,
                            color = onPrimaryContainerColor.copy(alpha = 0.8f)
                        )
                    }
                    Text(
                        text = "🔥 ${uiState.currentStreak} dias",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = onPrimaryContainerColor
                    )
                }
            }
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor
        )
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}