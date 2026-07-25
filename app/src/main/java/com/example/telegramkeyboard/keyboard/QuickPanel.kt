package com.example.telegramkeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.telegramkeyboard.database.QuickItemEntity
import com.example.telegramkeyboard.database.QuickItemType

enum class QuickPanelTab(val title: String, val icon: ImageVector) {
    EMOJI("Emoji", Icons.Default.SentimentSatisfiedAlt),
    STICKER("Stickers", Icons.Default.StickyNote2),
    GIF("GIFs", Icons.Default.Gif),
    VOICE("Voice Mod", Icons.Default.Mic),
    VIDEO("Video Note", Icons.Default.Videocam),
    FAVORITES("Favorites", Icons.Default.Star),
    RECENT("Recent", Icons.Default.History)
}

@Composable
fun QuickPanel(
    items: List<QuickItemEntity>,
    onMediaSelected: (QuickItemEntity) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(QuickPanelTab.EMOJI) }

    val filteredItems = remember(selectedTab, items) {
        when (selectedTab) {
            QuickPanelTab.EMOJI -> items.filter { it.type == QuickItemType.EMOJI }
            QuickPanelTab.STICKER -> items.filter { it.type == QuickItemType.STICKER }
            QuickPanelTab.GIF -> items.filter { it.type == QuickItemType.GIF }
            QuickPanelTab.VOICE -> items.filter { it.type == QuickItemType.VOICE }
            QuickPanelTab.VIDEO -> items.filter { it.type == QuickItemType.VIDEO_NOTE }
            QuickPanelTab.FAVORITES -> items.filter { it.isFavorite }
            QuickPanelTab.RECENT -> items.sortedByDescending { it.lastUsedTimestamp }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(280.dp)
            .background(Color(0xFF0F172A))
            .padding(8.dp)
    ) {
        // Tab Header Bar
        ScrollableTabRow(
            selectedTabIndex = selectedTab.ordinal,
            edgePadding = 4.dp,
            containerColor = Color.Transparent,
            contentColor = Color(0xFF0284C7),
            divider = {}
        ) {
            QuickPanelTab.values().forEach { tab ->
                Tab(
                    selected = selectedTab == tab,
                    onClick = { selectedTab = tab },
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.title,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(text = tab.title, fontSize = 12.sp, fontWeight = if (selectedTab == tab) FontWeight.Bold else FontWeight.Normal)
                        }
                    },
                    selectedContentColor = Color(0xFF38BDF8),
                    unselectedContentColor = Color(0xFF94A3B8)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Content Grid
        if (filteredItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No items in ${selectedTab.title}",
                    color = Color(0xFF64748B),
                    fontSize = 14.sp
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = if (selectedTab == QuickPanelTab.EMOJI) 44.dp else 72.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(filteredItems, key = { it.id }) { item ->
                    QuickItemCard(item = item, onClick = { onMediaSelected(item) })
                }
            }
        }
    }
}

@Composable
fun QuickItemCard(
    item: QuickItemEntity,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() },
        color = Color(0xFF1E293B),
        tonalElevation = 2.dp
    ) {
        Box(
            modifier = Modifier.padding(6.dp),
            contentAlignment = Alignment.Center
        ) {
            when (item.type) {
                QuickItemType.EMOJI -> {
                    Text(
                        text = item.contentUrl,
                        fontSize = 26.sp
                    )
                }
                QuickItemType.STICKER, QuickItemType.GIF -> {
                    AsyncImage(
                        model = item.thumbnailUrl.ifEmpty { item.contentUrl },
                        contentDescription = item.title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )
                }
                QuickItemType.VOICE -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = "Voice Note",
                            tint = Color(0xFF38BDF8),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(item.title.ifEmpty { "Voice Mod" }, fontSize = 11.sp, color = Color.White)
                    }
                }
                QuickItemType.VIDEO_NOTE -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.SlowMotionVideo,
                            contentDescription = "Video Note",
                            tint = Color(0xFF38BDF8),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(item.title.ifEmpty { "Video Note" }, fontSize = 11.sp, color = Color.White)
                    }
                }
            }
        }
    }
}
