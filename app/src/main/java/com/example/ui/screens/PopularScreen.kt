package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.OverlayScreen
import com.example.model.VoiceRoom
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.util.CountryInfo
import com.example.util.CountryPickerSheet
import com.example.util.CountryUtils
import com.example.util.LocalAppStrings
import com.example.viewmodel.StarPartyUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PopularScreen(
    state: StarPartyUiState,
    onSelectFilterTab: (Int) -> Unit,
    onSelectCountryFilter: (String?) -> Unit,
    onToggleSearch: () -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenRoom: (String) -> Unit,
    onOpenOverlay: (OverlayScreen) -> Unit,
    onCreateRoom: (String, String, CountryInfo) -> Unit,
    onClaimDailyBonus: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    var showCreateSheet by remember { mutableStateOf(false) }
    var showFilterCountryPicker by remember { mutableStateOf(false) }

    val userCountry = remember(state.user.countryCode, state.detectedCountry) {
        CountryUtils.infoForCode(state.user.countryCode.ifBlank { state.detectedCountry.code })
    }

    val countryChips = remember(state.detectedCountry, userCountry, state.activeCountries) {
        buildList {
            add(userCountry)
            if (state.detectedCountry.code != userCountry.code) add(state.detectedCountry)
            state.activeCountries.forEach { c ->
                if (none { it.code == c.code }) add(c)
            }
            state.selectedCountryFilter?.let { sel ->
                if (none { it.code == sel }) add(CountryUtils.infoForCode(sel))
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar: My Boards | Popular + Search + Create Board
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    FilterTabLabel(
                        title = strings.myBoards,
                        selected = state.roomFilterTab == 0,
                        onClick = { onSelectFilterTab(0) },
                        testTag = "filter_me_tab",
                    )
                    FilterTabLabel(
                        title = strings.popular,
                        selected = state.roomFilterTab == 1,
                        onClick = { onSelectFilterTab(1) },
                        testTag = "filter_popular_tab",
                    )
                }

                IconButton(
                    onClick = onToggleSearch,
                    modifier = Modifier.testTag("search_rooms_button"),
                ) {
                    Icon(
                        imageVector = if (state.isSearchOpen) Icons.Rounded.Close else Icons.Rounded.Search,
                        contentDescription = "Search boards",
                        tint = StarInk,
                        modifier = Modifier.size(26.dp),
                    )
                }

                IconButton(
                    onClick = { showCreateSheet = true },
                    modifier = Modifier.testTag("create_room_button"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Brush.linearGradient(listOf(Color(0xFF9C7AFF), Color(0xFF6B5BFF)))),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddHome,
                            contentDescription = "Open voice board",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            AnimatedVisibility(visible = state.isSearchOpen) {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Search boards, hosts, or country...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .testTag("search_rooms_input"),
                )
            }

            // Global Country Filter Chips
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(bottom = 8.dp),
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                item {
                    FilterChip(
                        selected = state.selectedCountryFilter == null,
                        onClick = { onSelectCountryFilter(null) },
                        label = { Text("All Countries", maxLines = 1) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Public,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        modifier = Modifier.testTag("country_filter_all"),
                    )
                }
                items(countryChips, key = { it.code }) { country ->
                    FilterChip(
                        selected = state.selectedCountryFilter.equals(country.code, ignoreCase = true),
                        onClick = { onSelectCountryFilter(country.code) },
                        label = { Text("${country.flag} ${country.code}", maxLines = 1) },
                        modifier = Modifier.testTag("country_filter_${country.code}"),
                    )
                }
                item {
                    AssistChip(
                        onClick = { showFilterCountryPicker = true },
                        label = { Text("More", maxLines = 1) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.TravelExplore,
                                contentDescription = "Pick any country",
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        modifier = Modifier.testTag("country_filter_more"),
                    )
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 92.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                // Hero promo banner spanning both columns
                item(span = { GridItemSpan(2) }) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(126.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onOpenOverlay(OverlayScreen.EVENTS) }
                            .testTag("hero_banner_card"),
                    ) {
                        BundledImage(
                            resId = R.drawable.img_banner_party,
                            contentDescription = "Star Party Festival Banner",
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xBB180A36), Color(0x44180A36), Color.Transparent)
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(horizontal = 18.dp),
                        ) {
                            Text(
                                text = "SEASON EVENT",
                                color = StarGoldBright,
                                style = MaterialTheme.typography.labelSmall,
                            )
                            Text(
                                text = "Star Gala Yacht",
                                color = Color.White,
                                style = MaterialTheme.typography.headlineMedium,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                color = StarGold,
                                shape = RoundedCornerShape(50),
                            ) {
                                Text(
                                    text = "Dragon Raid • Join",
                                    color = Color(0xFF2B1900),
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                )
                            }
                        }

                        // Daily check-in badge
                        Surface(
                            onClick = {
                                if (!state.dailyCheckInClaimed) onClaimDailyBonus()
                                else onOpenOverlay(OverlayScreen.GREEDY_STAR)
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = if (!state.dailyCheckInClaimed) StarMint else Color(0xDD1A1335),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(10.dp)
                                .testTag("daily_checkin_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = if (!state.dailyCheckInClaimed) Icons.Rounded.EventAvailable else Icons.Rounded.Casino,
                                    contentDescription = "Daily reward",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = if (!state.dailyCheckInClaimed) "+50K" else "Spin",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            }
                        }
                    }
                }

                // Quick Category Tiles: Ranking / Events / SVIP
                item(span = { GridItemSpan(2) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QuickShowcaseTile(
                            title = "Ranking",
                            subtitle = "Star Honor",
                            icon = Icons.Rounded.EmojiEvents,
                            gradient = listOf(Color(0xFFFFB74D), Color(0xFFE65100)),
                            onClick = { onOpenOverlay(OverlayScreen.LEADERBOARD) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tile_ranking"),
                        )
                        QuickShowcaseTile(
                            title = "Events",
                            subtitle = "Dragon Raid",
                            icon = Icons.Rounded.LocalFireDepartment,
                            gradient = listOf(Color(0xFF26C6DA), Color(0xFF00695C)),
                            onClick = { onOpenOverlay(OverlayScreen.EVENTS) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tile_events"),
                        )
                        QuickShowcaseTile(
                            title = "SVIP",
                            subtitle = "Royal Crest",
                            icon = Icons.Rounded.WorkspacePremium,
                            gradient = listOf(Color(0xFFAB47BC), Color(0xFF4A148C)),
                            onClick = { onOpenOverlay(OverlayScreen.SVIP) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tile_svip"),
                        )
                    }
                }

                when {
                    state.isLoadingBoards -> {
                        item(span = { GridItemSpan(2) }) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 48.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                CircularProgressIndicator(color = StarMint)
                                Text(
                                    text = "Loading live boards...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = StarInkMuted,
                                )
                            }
                        }
                    }
                    state.boardsError != null -> {
                        item(span = { GridItemSpan(2) }) {
                            Surface(
                                color = Color(0xFFFFF0F3),
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CloudOff,
                                        contentDescription = null,
                                        tint = StarCoral,
                                        modifier = Modifier.size(40.dp),
                                    )
                                    Text(
                                        text = "Could not load live boards",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = StarInk,
                                    )
                                    Text(
                                        text = state.boardsError,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = StarInkMuted,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }
                    }
                    state.filteredRooms.isEmpty() -> {
                        item(span = { GridItemSpan(2) }) {
                            val hasFilters = state.roomFilterTab == 0 ||
                                state.selectedCountryFilter != null ||
                                state.searchQuery.isNotBlank()
                            Surface(
                                color = Color.White,
                                shape = RoundedCornerShape(22.dp),
                                shadowElevation = 1.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp)
                                    .testTag("empty_boards_card"),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 24.dp, vertical = 32.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(Color(0xFFE6FBF5)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.MicNone,
                                            contentDescription = null,
                                            tint = StarMint,
                                            modifier = Modifier.size(34.dp),
                                        )
                                    }
                                    Text(
                                        text = if (state.rooms.isEmpty()) "No Live Boards Yet" else "No Matching Boards",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = StarInk,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = if (state.rooms.isEmpty()) {
                                            "Only boards opened by real players appear here. Open the first live board from ${userCountry.flag} ${userCountry.name} or any country!"
                                        } else {
                                            "No active boards match this country or filter yet. Try viewing all countries or open your own board."
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = StarInkMuted,
                                        textAlign = TextAlign.Center,
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Button(
                                        onClick = { showCreateSheet = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = StarMint),
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("empty_open_board_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Open a Board")
                                    }
                                    if (hasFilters) {
                                        TextButton(
                                            onClick = {
                                                onSelectFilterTab(1)
                                                onSelectCountryFilter(null)
                                                onSearchChange("")
                                            },
                                            modifier = Modifier.heightIn(min = 48.dp),
                                        ) {
                                            Text("Show All Countries", color = StarTealDark)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        items(state.filteredRooms, key = { it.id }) { room ->
                            VoiceRoomCard(
                                room = room,
                                onClick = { onOpenRoom(room.id) },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateSheet) {
        CreateRoomSheet(
            initialCountry = userCountry,
            detectedCountry = state.detectedCountry,
            onDismiss = { showCreateSheet = false },
            onConfirm = { title, category, country ->
                showCreateSheet = false
                onCreateRoom(title, category, country)
            },
        )
    }

    if (showFilterCountryPicker) {
        CountryPickerSheet(
            selectedCode = state.selectedCountryFilter ?: "",
            detectedCountry = state.detectedCountry,
            onDismiss = { showFilterCountryPicker = false },
            onSelect = { country -> onSelectCountryFilter(country.code) },
        )
    }
}

@Composable
private fun FilterTabLabel(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    Column(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = title,
            color = if (selected) StarInk else StarInkMuted,
            style = if (selected) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleMedium,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
            maxLines = 1,
        )
        Spacer(modifier = Modifier.height(3.dp))
        Box(
            modifier = Modifier
                .width(if (selected) 26.dp else 0.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(50))
                .background(if (selected) StarMint else Color.Transparent),
        )
    }
}

@Composable
private fun QuickShowcaseTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    gradient: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        shadowElevation = 2.dp,
        modifier = modifier.heightIn(min = 66.dp),
    ) {
        Box(
            modifier = Modifier
                .background(Brush.linearGradient(gradient))
                .padding(horizontal = 10.dp, vertical = 10.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = title,
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                )
                Text(
                    text = subtitle,
                    color = Color.White.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun VoiceRoomCard(
    room: VoiceRoom,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("room_card_${room.id}"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.95f)
                .shadow(4.dp, RoundedCornerShape(18.dp))
                .clip(RoundedCornerShape(18.dp))
                .border(
                    width = if (room.badgeTop == "TOP1" || room.badgeTop == "TOP2") 2.dp else 0.dp,
                    brush = Brush.linearGradient(listOf(StarGoldBright, StarGoldDeep)),
                    shape = RoundedCornerShape(18.dp),
                ),
        ) {
            RoomCardBackdrop(room = room)

            room.badgeTop?.let { badge ->
                val badgeBrush = when (badge) {
                    "TOP1" -> listOf(Color(0xFFFFD54F), Color(0xFFFF6F00))
                    "TOP2" -> listOf(Color(0xFFFF4081), Color(0xFF7B1FA2))
                    "PK" -> listOf(PkRedStart, PkBlueStart)
                    else -> listOf(StarMint, StarTeal)
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Brush.horizontalGradient(badgeBrush))
                        .padding(horizontal = 7.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = badge,
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            // Top-right live audio bars + viewer count
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0x990C0A1B))
                    .padding(horizontal = 7.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                LiveAudioBars(color = Color.White)
                Text(
                    text = room.viewerCount.toString(),
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall,
                )
            }

            // Bottom overlay: Level + Board Title
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(9.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                LevelBadge(level = room.hostLevel)
                Text(
                    text = room.title,
                    color = Color.White,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 2.dp),
        ) {
            CountryChip(code = room.countryCode)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = room.hostName,
                    color = StarInk,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = room.countryName,
                    color = StarInkMuted,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateRoomSheet(
    initialCountry: CountryInfo,
    detectedCountry: CountryInfo,
    onDismiss: () -> Unit,
    onConfirm: (String, String, CountryInfo) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Party") }
    var selectedCountry by remember { mutableStateOf(initialCountry) }
    var showCountryPicker by remember { mutableStateOf(false) }
    val categories = listOf("Party", "PK", "CP", "Music", "Chill")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "Open a Live Board",
                style = MaterialTheme.typography.headlineMedium,
                color = StarInk,
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Board Name") },
                placeholder = { Text("e.g. Dhaka Night Adda") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_room_title_input"),
            )
            Text(
                text = "Country / Region",
                style = MaterialTheme.typography.labelLarge,
                color = StarInkMuted,
            )
            Surface(
                onClick = { showCountryPicker = true },
                color = StarSurfaceLight,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .border(1.dp, StarBorderLight, RoundedCornerShape(14.dp))
                    .testTag("create_room_country_selector"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(text = selectedCountry.flag, fontSize = 22.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${selectedCountry.name} (${selectedCountry.code})",
                            style = MaterialTheme.typography.titleSmall,
                            color = StarInk,
                        )
                        Text(
                            text = "Tap to select Bangladesh or any country",
                            style = MaterialTheme.typography.bodySmall,
                            color = StarInkMuted,
                        )
                    }
                    Icon(Icons.Rounded.Public, contentDescription = "Select country", tint = StarMint)
                }
            }
            Text(
                text = "Category",
                style = MaterialTheme.typography.labelLarge,
                color = StarInkMuted,
            )
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(categories) { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat) },
                    )
                }
            }
            Button(
                onClick = { onConfirm(title, category, selectedCountry) },
                colors = ButtonDefaults.buttonColors(containerColor = StarMint),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("confirm_create_room_button"),
            ) {
                Text("Go Live Now", style = MaterialTheme.typography.titleMedium)
            }
        }
    }

    if (showCountryPicker) {
        CountryPickerSheet(
            selectedCode = selectedCountry.code,
            detectedCountry = detectedCountry,
            onDismiss = { showCountryPicker = false },
            onSelect = { selectedCountry = it },
        )
    }
}
