package com.example.smr_sessia.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DashboardScreen(
    onChatClick: () -> Unit = {},
    onUtilityClick: (String) -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(20.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Eco-Assistant",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF333333)
                )
                Text(
                    text = "Track your utilities efficiently",
                    fontSize = 14.sp,
                    color = Color(0xFF999999)
                )
            }
            
            // Chat Button
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = Color(0xFF90EE90),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable { onChatClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Chat,
                    contentDescription = "Chat",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Utility Cards Grid (2x2)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // First Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                UtilityCard(
                    title = "Water",
                    usage = "12.5 m³",
                    cost = "2,340 ₸",
                    backgroundColor = Color(0xFFE3F2FD),
                    iconColor = Color(0xFF2196F3),
                    icon = "💧",
                    modifier = Modifier.weight(1f),
                    onClick = { onUtilityClick("Water") }
                )
                UtilityCard(
                    title = "Gas",
                    usage = "45.8 m³",
                    cost = "5,120 ₸",
                    backgroundColor = Color(0xFFFFF9C4),
                    iconColor = Color(0xFFFFC107),
                    icon = "🔥",
                    modifier = Modifier.weight(1f),
                    onClick = { onUtilityClick("Gas") }
                )
            }
            
            // Second Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                UtilityCard(
                    title = "Electricity",
                    usage = "234 kWh",
                    cost = "8,760 ₸",
                    backgroundColor = Color(0xFFFFE0B2),
                    iconColor = Color(0xFFFF9800),
                    icon = "⚡",
                    modifier = Modifier.weight(1f),
                    onClick = { onUtilityClick("Electricity") }
                )
                UtilityCard(
                    title = "Heating",
                    usage = "156 kWh",
                    cost = "6,890 ₸",
                    backgroundColor = Color(0xFFFFCDD2),
                    iconColor = Color(0xFFF44336),
                    icon = "🌡️",
                    modifier = Modifier.weight(1f),
                    onClick = { onUtilityClick("Heating") }
                )
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Total Monthly Cost Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = Color(0xFF4CAF50),
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(20.dp)
        ) {
            Column {
                Text(
                    text = "Total Monthly Cost",
                    fontSize = 14.sp,
                    color = Color(0xFFC8E6C9),
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "23,110 ₸",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "-12% from last month",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
fun UtilityCard(
    title: String,
    usage: String,
    cost: String,
    backgroundColor: Color,
    iconColor: Color,
    icon: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .background(
                color = backgroundColor,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = icon,
                fontSize = 32.sp
            )
            Column {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF333333)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = usage,
                    fontSize = 14.sp,
                    color = Color(0xFF666666)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = cost,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF333333)
                )
            }
        }
    }
}

