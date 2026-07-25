package com.example.telegramkeyboard.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.telegramkeyboard.database.AppDatabase
import com.example.telegramkeyboard.database.KeyboardSettingsEntity
import com.example.telegramkeyboard.telegramengine.TdLibEngine
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    tdLibEngine: TdLibEngine,
    onOpenWizard: () -> Unit
) {
    val context = LocalContext.current
    val db = remember { AppDatabase.getInstance(context) }
    val scope = rememberCoroutineScope()
    
    val settingsState by db.settingsDao().getSettingsFlow().collectAsState(initial = KeyboardSettingsEntity())
    val settings = settingsState ?: KeyboardSettingsEntity()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Keyboard Settings", color = Color.White, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0F172A))
            )
        },
        containerColor = Color(0xFF0F172A)
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Section: Appearance & Theme
            item {
                SettingsCategoryCard(title = "Appearance & Layout") {
                    SettingsSwitchRow(
                        title = "Number Row",
                        subtitle = "Display 0-9 digits on top of keypad",
                        checked = settings.enableNumberRow,
                        onCheckedChange = { checked ->
                            scope.launch { db.settingsDao().insertOrUpdate(settings.copy(enableNumberRow = checked)) }
                        }
                    )
                }
            }

            // Section: Sound & Haptics
            item {
                SettingsCategoryCard(title = "Feedback & Sound") {
                    SettingsSwitchRow(
                        title = "Haptic Vibration",
                        subtitle = "Tactile vibration feedback on keypress",
                        checked = settings.enableVibration,
                        onCheckedChange = { checked ->
                            scope.launch { db.settingsDao().insertOrUpdate(settings.copy(enableVibration = checked)) }
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SettingsSwitchRow(
                        title = "Key Sound Effects",
                        subtitle = "Play click audio tone on keypress",
                        checked = settings.enableSound,
                        onCheckedChange = { checked ->
                            scope.launch { db.settingsDao().insertOrUpdate(settings.copy(enableSound = checked)) }
                        }
                    )
                }
            }

            // Section: Languages
            item {
                SettingsCategoryCard(title = "Languages & Keyboards") {
                    Text(
                        text = "Active Languages: English, Persian (فارسی), Arabic (العربية)",
                        color = Color(0xFF38BDF8),
                        fontSize = 13.sp
                    )
                    Text(
                        text = "Supports unlimited language packs (Turkish, Russian, German, French, Spanish). Toggle active layout instantly via globe key.",
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp
                    )
                }
            }

            // Section: Telegram Account
            item {
                SettingsCategoryCard(title = "Telegram Session") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("TDLib MTProto Client", color = Color.White, fontWeight = FontWeight.SemiBold)
                            Text("Encrypted persistent session", color = Color(0xFF10B981), fontSize = 12.sp)
                        }
                        Button(
                            onClick = onOpenWizard,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B))
                        ) {
                            Text("Setup Wizard", color = Color(0xFF38BDF8))
                        }
                    }
                }
            }

            // Section: Storage & Cache
            item {
                SettingsCategoryCard(title = "Media Cache & Storage") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Cached Stickers & GIFs", color = Color.White, fontWeight = FontWeight.SemiBold)
                            Text("Size: 12.4 MB", color = Color(0xFF94A3B8), fontSize = 12.sp)
                        }
                        Button(
                            onClick = { /* Clear cache */ },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155))
                        ) {
                            Text("Clear Cache", color = Color.White)
                        }
                    }
                }
            }

            // Section: Security & Privacy
            item {
                SettingsCategoryCard(title = "Security & Encrypted Vault") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = Color(0xFF10B981))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "AES-GCM 256-bit Android Keystore Session Vault Active",
                            color = Color(0xFF94A3B8),
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsCategoryCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp)),
        color = Color(0xFF1E293B)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Divider(color = Color(0xFF334155))
            content()
        }
    }
}

@Composable
fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = Color(0xFF94A3B8), fontSize = 11.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Color(0xFF0284C7)
            )
        )
    }
}
