package com.example.telegramkeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.telegramkeyboard.language.KeyLayout
import com.example.telegramkeyboard.language.KeyboardKeyModel

@Composable
fun QwerkyKeypad(
    layout: KeyLayout,
    isShiftActive: Boolean,
    enableNumberRow: Boolean,
    onKeyPress: (String) -> Unit,
    onDelete: () -> Unit,
    onEnter: () -> Unit,
    onSpace: () -> Unit,
    onShiftToggle: () -> Unit,
    onLanguageSwitch: () -> Unit,
    onCursorSwipe: (Int) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF0F172A))
            .padding(vertical = 4.dp, horizontal = 2.dp)
    ) {
        // Optional Top Number Row
        if (enableNumberRow) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0").forEach { num ->
                    KeyTile(
                        label = num,
                        onClick = { onKeyPress(num) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Layout Letter Rows
        layout.rows.forEachIndexed { rowIndex, row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                if (rowIndex == 2) {
                    // Shift Key
                    IconButtonTile(
                        icon = Icons.Default.KeyboardCapslock,
                        isActive = isShiftActive,
                        onClick = onShiftToggle,
                        modifier = Modifier.weight(1.3f)
                    )
                }

                row.forEach { keyModel ->
                    val displayLabel = if (isShiftActive) keyModel.primaryLabel.uppercase() else keyModel.primaryLabel
                    KeyTile(
                        label = displayLabel,
                        onClick = { onKeyPress(displayLabel) },
                        modifier = Modifier.weight(1f)
                    )
                }

                if (rowIndex == 2) {
                    // Delete / Backspace Key
                    IconButtonTile(
                        icon = Icons.Default.Backspace,
                        isActive = false,
                        onClick = onDelete,
                        modifier = Modifier.weight(1.3f)
                    )
                }
            }
        }

        // Bottom Navigation Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Language Toggle Globe Key
            IconButtonTile(
                icon = Icons.Default.Language,
                isActive = false,
                onClick = onLanguageSwitch,
                modifier = Modifier.weight(1.2f)
            )

            // Undo Key
            IconButtonTile(
                icon = Icons.Default.Undo,
                isActive = false,
                onClick = onUndo,
                modifier = Modifier.weight(1f)
            )

            // Spacebar Key with Cursor Swipe Gesture
            var totalDragAmount by remember { mutableFloatStateOf(0f) }
            Surface(
                modifier = Modifier
                    .weight(4.5f)
                    .height(42.dp)
                    .padding(horizontal = 4.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures(
                            onDragEnd = { totalDragAmount = 0f },
                            onHorizontalDrag = { _, dragAmount ->
                                totalDragAmount += dragAmount
                                if (totalDragAmount > 40f) {
                                    onCursorSwipe(1) // Move cursor right
                                    totalDragAmount = 0f
                                } else if (totalDragAmount < -40f) {
                                    onCursorSwipe(-1) // Move cursor left
                                    totalDragAmount = 0f
                                }
                            }
                        )
                    }
                    .clickable { onSpace() },
                color = Color(0xFF1E293B)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = layout.languageName,
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Redo Key
            IconButtonTile(
                icon = Icons.Default.Redo,
                isActive = false,
                onClick = onRedo,
                modifier = Modifier.weight(1f)
            )

            // Enter / Send Key
            IconButtonTile(
                icon = Icons.Default.Send,
                isActive = true,
                onClick = onEnter,
                modifier = Modifier.weight(1.4f)
            )
        }
    }
}

@Composable
fun KeyTile(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(42.dp)
            .padding(horizontal = 2.dp)
            .clip(RoundedCornerShape(6.dp))
            .clickable { onClick() },
        color = Color(0xFF1E293B)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun IconButtonTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(42.dp)
            .padding(horizontal = 2.dp)
            .clip(RoundedCornerShape(6.dp))
            .clickable { onClick() },
        color = if (isActive) Color(0xFF0284C7) else Color(0xFF334155)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isActive) Color.White else Color(0xFFCBD5E1),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
