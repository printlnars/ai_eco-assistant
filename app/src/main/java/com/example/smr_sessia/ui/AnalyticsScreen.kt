package com.example.smr_sessia.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AnalyticsScreen(
    utilityType: String,
    onBackClick: () -> Unit = {}
) {
    val analyticsData = getAnalyticsData(utilityType)
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Назад"
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            
            Text(
                text = "Аналитика ${analyticsData.title}",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF333333)
            )
        }
        
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Current Month Summary
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = analyticsData.color)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Text(
                            text = "Текущий месяц",
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = analyticsData.currentUsage,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = analyticsData.currentCost,
                            fontSize = 20.sp,
                            color = Color.White
                        )
                    }
                }
            }
            
            // Monthly Trend
            item {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Динамика за 6 месяцев",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Simple bar chart simulation
                        analyticsData.monthlyData.forEach { data ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = data.month,
                                    modifier = Modifier.width(60.dp),
                                    fontSize = 14.sp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                LinearProgressIndicator(
                                    progress = data.usagePercent / 100f,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(8.dp),
                                    color = analyticsData.color
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = data.usage,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
            
            // Statistics
            item {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Статистика",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            StatItem(
                                label = "Среднее в день",
                                value = analyticsData.dailyAverage,
                                modifier = Modifier.weight(1f)
                            )
                            StatItem(
                                label = "Максимум",
                                value = analyticsData.maxUsage,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            StatItem(
                                label = "Экономия",
                                value = analyticsData.savings,
                                modifier = Modifier.weight(1f)
                            )
                            StatItem(
                                label = "Прогноз на месяц",
                                value = analyticsData.forecast,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
            
            // Tips
            item {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Советы по экономии",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        analyticsData.tips.forEach { tip ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = "•",
                                    fontSize = 16.sp,
                                    color = analyticsData.color
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = tip,
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF333333)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            color = Color(0xFF666666)
        )
    }
}

data class AnalyticsData(
    val title: String,
    val color: Color,
    val currentUsage: String,
    val currentCost: String,
    val monthlyData: List<MonthlyData>,
    val dailyAverage: String,
    val maxUsage: String,
    val savings: String,
    val forecast: String,
    val tips: List<String>
)

data class MonthlyData(
    val month: String,
    val usage: String,
    val usagePercent: Float
)

fun getAnalyticsData(utilityType: String): AnalyticsData {
    return when (utilityType) {
        "Water" -> AnalyticsData(
            title = "Вода",
            color = Color(0xFF2196F3),
            currentUsage = "12.5 м³",
            currentCost = "2,340 ₸",
            monthlyData = listOf(
                MonthlyData("Июнь", "10.2 м³", 82f),
                MonthlyData("Июль", "11.8 м³", 94f),
                MonthlyData("Авг", "9.5 м³", 76f),
                MonthlyData("Сен", "13.2 м³", 106f),
                MonthlyData("Окт", "11.9 м³", 95f),
                MonthlyData("Ноя", "12.5 м³", 100f)
            ),
            dailyAverage = "0.42 м³",
            maxUsage = "13.2 м³",
            savings = "-8%",
            forecast = "13.8 м³",
            tips = listOf(
                "Устанавливайте аэраторы на краны для снижения расхода",
                "Принимайте душ вместо ванны",
                "Проверяйте краны на протечки регулярно",
                "Используйте посудомоечную машину только при полной загрузке"
            )
        )
        
        "Gas" -> AnalyticsData(
            title = "Газ",
            color = Color(0xFFFFC107),
            currentUsage = "45.8 м³",
            currentCost = "5,120 ₸",
            monthlyData = listOf(
                MonthlyData("Июнь", "38.2 м³", 83f),
                MonthlyData("Июль", "42.1 м³", 92f),
                MonthlyData("Авг", "35.8 м³", 78f),
                MonthlyData("Сен", "48.5 м³", 106f),
                MonthlyData("Окт", "44.2 м³", 96f),
                MonthlyData("Ноя", "45.8 м³", 100f)
            ),
            dailyAverage = "1.53 м³",
            maxUsage = "48.5 м³",
            savings = "-5%",
            forecast = "47.2 м³",
            tips = listOf(
                "Готовьте с крышкой на кастрюле",
                "Используйте микроволновку для разогрева",
                "Поддерживайте котел в чистоте",
                "Утепляйте трубы и окна"
            )
        )
        
        "Electricity" -> AnalyticsData(
            title = "Электричество",
            color = Color(0xFFFF9800),
            currentUsage = "234 kWh",
            currentCost = "8,760 ₸",
            monthlyData = listOf(
                MonthlyData("Июнь", "198 kWh", 85f),
                MonthlyData("Июль", "215 kWh", 92f),
                MonthlyData("Авг", "189 kWh", 81f),
                MonthlyData("Сен", "245 kWh", 105f),
                MonthlyData("Окт", "228 kWh", 98f),
                MonthlyData("Ноя", "234 kWh", 100f)
            ),
            dailyAverage = "7.8 kWh",
            maxUsage = "245 kWh",
            savings = "-12%",
            forecast = "252 kWh",
            tips = listOf(
                "Выключайте свет при выходе из комнаты",
                "Используйте LED лампы",
                "Отключайте устройства от розеток в режиме ожидания",
                "Выбирайте бытовую технику класса A+++"
            )
        )
        
        "Heating" -> AnalyticsData(
            title = "Отопление",
            color = Color(0xFFF44336),
            currentUsage = "156 kWh",
            currentCost = "6,890 ₸",
            monthlyData = listOf(
                MonthlyData("Июнь", "0 kWh", 0f),
                MonthlyData("Июль", "0 kWh", 0f),
                MonthlyData("Авг", "0 kWh", 0f),
                MonthlyData("Сен", "45 kWh", 29f),
                MonthlyData("Окт", "142 kWh", 91f),
                MonthlyData("Ноя", "156 kWh", 100f)
            ),
            dailyAverage = "5.2 kWh",
            maxUsage = "156 kWh",
            savings = "-15%",
            forecast = "168 kWh",
            tips = listOf(
                "Устанавливайте программируемые термостаты",
                "Утепляйте окна и двери",
                "Поддерживайте температуру 20-22°C",
                "Используйте тепловые шторы"
            )
        )
        
        else -> AnalyticsData(
            title = "Неизвестно",
            color = Color.Gray,
            currentUsage = "0",
            currentCost = "0 ₸",
            monthlyData = emptyList(),
            dailyAverage = "0",
            maxUsage = "0",
            savings = "0%",
            forecast = "0",
            tips = emptyList()
        )
    }
}