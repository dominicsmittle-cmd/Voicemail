package com.voicemail.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val bg = Color(0xFF101114)
            val panel = Color(0xFF1B1D22)
            val accent = Color(0xFF9BE15D)
            var number by remember { mutableStateOf("") }
            var tab by remember { mutableIntStateOf(0) }
            MaterialTheme(colorScheme = darkColorScheme(
                background = bg, surface = panel, primary = accent,
                onBackground = Color.White, onSurface = Color.White
            )) {
                Scaffold(containerColor = bg) { padding ->
                    Column(Modifier.fillMaxSize().padding(padding).padding(20.dp)) {
                        Text("Voicemail √", fontSize = 28.sp, color = Color.White)
                        Text("Your messages, in one place", color = Color.LightGray)
                        Spacer(Modifier.height(22.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FilterChip(selected = tab == 0, onClick = { tab = 0 }, label = { Text("Inbox") })
                            FilterChip(selected = tab == 1, onClick = { tab = 1 }, label = { Text("Setup") })
                        }
                        Spacer(Modifier.height(18.dp))
                        if (tab == 0) {
                            Box(Modifier.fillMaxWidth().weight(1f).background(panel, RoundedCornerShape(20.dp)).padding(20.dp), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("No messages yet", fontSize = 20.sp)
                                    Spacer(Modifier.height(8.dp))
                                    Text("Visual voicemail syncing isn't connected yet.", color = Color.LightGray)
                                    Text("Carrier support is being built.", color = Color.LightGray)
                                }
                            }
                        } else {
                            Text("Carrier setup", fontSize = 20.sp)
                            Spacer(Modifier.height(8.dp))
                            Text("Enter your carrier's voicemail dial-in number. This does not make Voicemail √ your default phone app.", color = Color.LightGray)
                            Spacer(Modifier.height(16.dp))
                            OutlinedTextField(value = number, onValueChange = { number = it }, label = { Text("Voicemail number") }, singleLine = true)
                            Spacer(Modifier.height(14.dp))
                            Button(onClick = {
                                if (number.isNotBlank()) {
                                    startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode(number))))
                                }
                            }, enabled = number.isNotBlank()) {
                                Icon(Icons.Default.Call, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Open phone dialer")
                            }
                            Spacer(Modifier.height(14.dp))
                            Text("Note: carrier visual voicemail access varies. This starter build does not yet retrieve or transcribe messages.", color = Color.LightGray)
                        }
                    }
                }
            }
        }
    }
}
