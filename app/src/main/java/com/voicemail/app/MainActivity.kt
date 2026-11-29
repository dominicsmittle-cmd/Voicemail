package com.voicemail.app

import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File
import java.io.FileOutputStream

private data class ImportedVoicemail(
    val name: String,
    val file: File
)

class MainActivity : ComponentActivity() {
    private var mediaPlayer: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val bg = Color(0xFF101114)
            val panel = Color(0xFF1B1D22)
            val accent = Color(0xFF9BE15D)
            var number by remember { mutableStateOf("") }
            var tab by remember { mutableIntStateOf(0) }
            var status by remember { mutableStateOf("Import an audio voicemail file you have saved on your phone.") }
            var imported by remember { mutableStateOf(emptyList<ImportedVoicemail>()) }

            val importLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenDocument()
            ) { uri: Uri? ->
                if (uri != null) {
                    try {
                        val displayName = contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                            if (cursor.moveToFirst() && nameIndex >= 0) cursor.getString(nameIndex) else null
                        } ?: "Voicemail audio"

                        val safeName = displayName.replace(Regex("[^A-Za-z0-9._-]"), "_")
                        val destination = File(filesDir, "${System.currentTimeMillis()}_$safeName")
                        contentResolver.openInputStream(uri)?.use { input ->
                            FileOutputStream(destination).use { output -> input.copyTo(output) }
                        } ?: throw IllegalStateException("Could not open selected audio file")

                        imported = imported + ImportedVoicemail(displayName, destination)
                        status = "Imported: $displayName"
                    } catch (error: Exception) {
                        status = "Import failed. Please try another audio file."
                    }
                }
            }

            MaterialTheme(colorScheme = darkColorScheme(
                background = bg, surface = panel, primary = accent,
                onBackground = Color.White, onSurface = Color.White
            )) {
                Scaffold(containerColor = bg) { padding ->
                    Column(
                        Modifier.fillMaxSize().padding(padding).padding(20.dp)
                    ) {
                        Text("Voicemail √", fontSize = 28.sp, color = Color.White)
                        Text("Your messages, in one place", color = Color.LightGray)
                        Spacer(Modifier.height(22.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FilterChip(selected = tab == 0, onClick = { tab = 0 }, label = { Text("Inbox") })
                            FilterChip(selected = tab == 1, onClick = { tab = 1 }, label = { Text("Setup") })
                        }
                        Spacer(Modifier.height(18.dp))

                        if (tab == 0) {
                            Button(
                                onClick = { importLauncher.launch(arrayOf("audio/*")) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Import saved voicemail")
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(status, color = Color.LightGray, fontSize = 13.sp)
                            Spacer(Modifier.height(12.dp))

                            if (imported.isEmpty()) {
                                Box(
                                    Modifier.fillMaxWidth().weight(1f)
                                        .background(panel, RoundedCornerShape(20.dp)).padding(20.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Your inbox is empty", fontSize = 20.sp)
                                        Spacer(Modifier.height(8.dp))
                                        Text("Import an audio file saved from your phone's voicemail app.", color = Color.LightGray)
                                        Spacer(Modifier.height(6.dp))
                                        Text("Automatic carrier syncing is not connected yet.", color = Color.LightGray)
                                    }
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(imported) { message ->
                                        Row(
                                            Modifier.fillMaxWidth()
                                                .background(panel, RoundedCornerShape(16.dp))
                                                .padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(Modifier.weight(1f)) {
                                                Text(message.name, color = Color.White)
                                                Text("Saved on this device", color = Color.LightGray, fontSize = 12.sp)
                                            }
                                            IconButton(onClick = {
                                                try {
                                                    mediaPlayer?.release()
                                                    mediaPlayer = MediaPlayer().apply {
                                                        setDataSource(message.file.absolutePath)
                                                        setOnCompletionListener { player ->
                                                            player.release()
                                                            if (mediaPlayer === player) mediaPlayer = null
                                                        }
                                                        prepare()
                                                        start()
                                                    }
                                                    status = "Playing: ${message.name}"
                                                } catch (error: Exception) {
                                                    mediaPlayer?.release()
                                                    mediaPlayer = null
                                                    status = "Couldn't play this file. Try a different audio format."
                                                }
                                            }) {
                                                Icon(Icons.Default.PlayArrow, contentDescription = "Play voicemail", tint = accent)
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            Text("Carrier setup", fontSize = 20.sp)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Voicemail √ stays separate from your default Phone app. Enter a voicemail dial-in number if you want a shortcut to call your mailbox.",
                                color = Color.LightGray
                            )
                            Spacer(Modifier.height(16.dp))
                            OutlinedTextField(
                                value = number,
                                onValueChange = { number = it },
                                label = { Text("Voicemail number") },
                                singleLine = true
                            )
                            Spacer(Modifier.height(14.dp))
                            Button(
                                onClick = {
                                    if (number.isNotBlank()) {
                                        startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode(number))))
                                    }
                                },
                                enabled = number.isNotBlank()
                            ) {
                                Icon(Icons.Default.Call, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Open phone dialer")
                            }
                            Spacer(Modifier.height(14.dp))
                            Text(
                                "For now, import audio recordings that your carrier or phone app lets you save. Direct carrier syncing is still being researched.",
                                color = Color.LightGray
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        mediaPlayer?.release()
        mediaPlayer = null
        super.onDestroy()
    }
}
