package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.InboxThread
import com.example.ui.theme.*
import com.example.util.LocalAppStrings
import com.example.viewmodel.StarPartyUiState

@Composable
fun MessagesScreen(
    state: StarPartyUiState,
    onMarkRead: (String) -> Unit,
    onSendReply: (String, String) -> Unit,
    onOpenRoom: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    var selectedThreadId by remember { mutableStateOf<String?>(null) }
    val activeThread = state.inboxThreads.firstOrNull { it.id == selectedThreadId }

    if (activeThread != null) {
        BackHandler { selectedThreadId = null }
        ThreadDetailScreen(
            thread = activeThread,
            onBack = { selectedThreadId = null },
            onSend = { text -> onSendReply(activeThread.id, text) },
            onJoinRoom = { roomId -> onOpenRoom(roomId) },
            modifier = modifier,
        )
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 92.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = strings.inboxTitle,
                    style = MaterialTheme.typography.headlineLarge,
                    color = StarInk,
                )
                Surface(
                    color = StarMint.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(50),
                ) {
                    Text(
                        text = "${state.unreadInboxCount} ${strings.unreadLabel}",
                        color = StarTealDark,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    )
                }
            }
        }

        items(state.inboxThreads, key = { it.id }) { thread ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.White,
                shadowElevation = 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onMarkRead(thread.id)
                        selectedThreadId = thread.id
                    }
                    .testTag("inbox_thread_${thread.id}"),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(thread.color),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (thread.isOfficial) {
                            Icon(Icons.Rounded.Verified, contentDescription = null, tint = Color.White)
                        } else {
                            Text(
                                text = thread.initials,
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = thread.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = StarInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (thread.isOfficial) {
                                Surface(color = StarGold, shape = RoundedCornerShape(4.dp)) {
                                    Text(
                                        text = "OFFICIAL",
                                        color = Color(0xFF2B1A00),
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                    )
                                }
                            }
                        }
                        Text(
                            text = thread.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = StarInkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = thread.timeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = StarInkMuted,
                        )
                        if (thread.unreadCount > 0) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(StarCoral),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = thread.unreadCount.toString(),
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall,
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
private fun ThreadDetailScreen(
    thread: InboxThread,
    onBack: () -> Unit,
    onSend: (String) -> Unit,
    onJoinRoom: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var draft by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(StarSurfaceLight),
    ) {
        Surface(color = Color.White, shadowElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("inbox_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to Inbox")
                }
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(thread.color),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(thread.initials, color = Color.White, style = MaterialTheme.typography.labelLarge)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = thread.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = StarInk,
                    modifier = Modifier.weight(1f),
                )
                thread.linkedRoomId?.let { roomId ->
                    TextButton(onClick = { onJoinRoom(roomId) }) {
                        Icon(Icons.Rounded.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Join Room")
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(thread.messages) { (fromMe, text) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (fromMe) Arrangement.End else Arrangement.Start,
                ) {
                    Surface(
                        color = if (fromMe) StarMint else Color.White,
                        shape = RoundedCornerShape(16.dp),
                        shadowElevation = 1.dp,
                        modifier = Modifier.widthIn(max = 280.dp),
                    ) {
                        Text(
                            text = text,
                            color = if (fromMe) Color.White else StarInk,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        )
                    }
                }
            }
        }

        Surface(
            color = Color.White,
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Write a reply...") },
                    singleLine = true,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("inbox_reply_input"),
                )
                IconButton(
                    onClick = {
                        onSend(draft)
                        draft = ""
                    },
                    modifier = Modifier.testTag("inbox_send_button"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(StarMint),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send message",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}
