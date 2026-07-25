package com.example.telegramkeyboard.keyboard

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import com.example.telegramkeyboard.database.QuickItemEntity
import com.example.telegramkeyboard.language.LanguageEngine
import com.example.telegramkeyboard.media.VoicePreset
import com.example.telegramkeyboard.vision.VideoPreset

@Composable
fun KeyboardMainView(
    activeChatTitle: String,
    quickItems: List<QuickItemEntity>,
    languageEngine: LanguageEngine,
    onKeyPress: (String) -> Unit,
    onDelete: () -> Unit,
    onEnter: () -> Unit,
    onSpace: () -> Unit,
    onCursorSwipe: (Int) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onMediaSend: (QuickItemEntity) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isQuickPanelOpen by remember { mutableStateOf(false) }
    var isShiftActive by remember { mutableStateOf(false) }
    var currentQuery by remember { mutableStateOf("") }
    var activeVoicePreset by remember { mutableStateOf(VoicePreset.NONE) }
    var activeVideoPreset by remember { mutableStateOf(VideoPreset.NORMAL) }

    val currentLangCode by languageEngine.currentLanguage.collectAsState()
    val currentLayout = remember(currentLangCode) { languageEngine.getLayoutForLanguage(currentLangCode) }
    val suggestions = remember(currentQuery, currentLangCode) { languageEngine.getSuggestions(currentQuery, currentLangCode) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF0F172A))
    ) {
        // Top Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .background(Color(0xFF1E293B))
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Quick Panel Toggle
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { isQuickPanelOpen = !isQuickPanelOpen },
                color = if (isQuickPanelOpen) Color(0xFF0284C7) else Color(0xFF334155)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.GridView,
                        contentDescription = "Quick Panel",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Text("Quick Panel", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Word Suggestions
            if (suggestions.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp)
                ) {
                    items(suggestions) { word ->
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onKeyPress(word + " ")
                                    currentQuery = ""
                                },
                            color = Color(0xFF334155)
                        ) {
                            Text(
                                text = word,
                                color = Color(0xFF38BDF8),
                                fontSize = 13.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            } else {
                // Chat Title Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = null,
                        tint = Color(0xFF38BDF8),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = activeChatTitle,
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Settings Button
            IconButton(onClick = onOpenSettings, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = Color(0xFF94A3B8),
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Quick Panel Drawer or Keypad
        AnimatedVisibility(
            visible = isQuickPanelOpen,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            QuickPanel(
                items = quickItems,
                onMediaSelected = { media ->
                    onMediaSend(media)
                    isQuickPanelOpen = false
                },
                onClose = { isQuickPanelOpen = false }
            )
        }

        AnimatedVisibility(
            visible = !isQuickPanelOpen,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            QwerkyKeypad(
                layout = currentLayout,
                isShiftActive = isShiftActive,
                enableNumberRow = true,
                onKeyPress = { key ->
                    onKeyPress(key)
                    currentQuery += key
                },
                onDelete = {
                    onDelete()
                    if (currentQuery.isNotEmpty()) currentQuery = currentQuery.dropLast(1)
                },
                onEnter = {
                    onEnter()
                    currentQuery = ""
                },
                onSpace = {
                    onSpace()
                    currentQuery = ""
                },
                onShiftToggle = { isShiftActive = !isShiftActive },
                onLanguageSwitch = { languageEngine.switchLanguageNext() },
                onCursorSwipe = onCursorSwipe,
                onUndo = onUndo,
                onRedo = onRedo
            )
        }
    }
}
