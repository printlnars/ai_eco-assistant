package com.example.smr_sessia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.smr_sessia.ui.AnalyticsScreen
import com.example.smr_sessia.ui.ChatScreen
import com.example.smr_sessia.ui.DashboardScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var showChat by remember { mutableStateOf(false) }
                    var selectedUtility by remember { mutableStateOf<String?>(null) }
                    
                    when {
                        showChat -> {
                            ChatScreen(
                                onBackClick = { showChat = false }
                            )
                        }
                        selectedUtility != null -> {
                            AnalyticsScreen(
                                utilityType = selectedUtility!!,
                                onBackClick = { selectedUtility = null }
                            )
                        }
                        else -> {
                            DashboardScreen(
                                onChatClick = { showChat = true },
                                onUtilityClick = { utility -> selectedUtility = utility }
                            )
                        }
                    }
                }
            }
        }
    }
}