package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.UserProfile
import com.example.ui.components.PartyAvatarWithFrame
import com.example.ui.theme.*
import com.example.util.LocalImageHelper
import kotlinx.coroutines.launch

@Composable
fun ProfileEditSheetContent(
    user: UserProfile,
    onSave: (name: String, announcement: String, avatarUri: String, bgImageUri: String) -> Unit,
    onCancel: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var name by remember(user.name) { mutableStateOf(user.name) }
    var announcement by remember(user.announcement) { mutableStateOf(user.announcement) }
    var avatarUri by remember(user.avatarUri) { mutableStateOf(user.avatarUri) }
    var bgImageUri by remember(user.bgImageUri) { mutableStateOf(user.bgImageUri) }
    var isCopyingMedia by remember { mutableStateOf(false) }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isCopyingMedia = true
                val saved = LocalImageHelper.copyPickedImageToInternal(context, uri, "avatar_${user.uid}")
                if (saved != null) avatarUri = saved
                isCopyingMedia = false
            }
        }
    }

    val bgPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isCopyingMedia = true
                val saved = LocalImageHelper.copyPickedImageToInternal(context, uri, "bg_${user.uid}")
                if (saved != null) bgImageUri = saved
                isCopyingMedia = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = "Edit Profile",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = StarInk,
        )

        // Background Picture Picker Preview
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(142.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.horizontalGradient(listOf(StarMint, Color(0xFF1AD1B8), Color(0xFF00796B))))
                .border(1.2.dp, StarMint.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                .clickable {
                    bgPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
                .testTag("edit_profile_bg_picker"),
        ) {
            if (bgImageUri.isNotBlank()) {
                AsyncImage(
                    model = bgImageUri,
                    contentDescription = "Profile background",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.25f)),
                )
            }

            // Avatar Preview sitting inside the background
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .clickable {
                        avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                    .testTag("edit_profile_avatar_picker"),
            ) {
                PartyAvatarWithFrame(
                    initials = name.take(2).uppercase().ifBlank { "ST" },
                    avatarColor = Color(0xFF263238),
                    frameStyle = user.equippedFrame,
                    size = 76.dp,
                    avatarUri = avatarUri.ifBlank { null },
                    showCrown = true,
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-2).dp, y = (-4).dp)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(StarMint)
                        .border(2.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CameraAlt,
                        contentDescription = "Change avatar photo",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            // Change Background pill
            Surface(
                color = Color.Black.copy(alpha = 0.55f),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Image,
                        contentDescription = "Change background",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp),
                    )
                    Text("Change BG", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Photo Action Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = {
                    avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            ) {
                Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Photo", maxLines = 1)
            }
            OutlinedButton(
                onClick = {
                    bgPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            ) {
                Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Background", maxLines = 1)
            }
        }

        // User ID Readout
        Surface(
            color = StarSurfaceLight,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("User ID", color = StarInkMuted, style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = "ID: ${user.uid}",
                    color = StarTealDark,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                )
            }
        }

        // Display Name
        OutlinedTextField(
            value = name,
            onValueChange = { if (it.length <= 30) name = it },
            label = { Text("Display Name") },
            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("edit_profile_name_input"),
        )

        // Announcement / Bio
        OutlinedTextField(
            value = announcement,
            onValueChange = { if (it.length <= 180) announcement = it },
            label = { Text("Announcement / Bio") },
            placeholder = { Text("Write a short announcement for your profile...") },
            leadingIcon = { Icon(Icons.Rounded.Campaign, contentDescription = null) },
            minLines = 2,
            maxLines = 4,
            supportingText = { Text("${announcement.length}/180") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("edit_profile_announcement_input"),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            ) {
                Text("Cancel")
            }
            Button(
                onClick = { onSave(name, announcement, avatarUri, bgImageUri) },
                enabled = !isCopyingMedia && name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = StarMint),
                modifier = Modifier
                    .weight(1.4f)
                    .heightIn(min = 48.dp)
                    .testTag("edit_profile_save_button"),
            ) {
                Text(if (isCopyingMedia) "Saving..." else "Save Changes", fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}
