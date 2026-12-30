package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.OverlayScreen
import com.example.ui.components.BundledImage
import com.example.ui.theme.*
import com.example.util.LocalAppStrings
import com.example.viewmodel.StarPartyUiState
import com.example.viewmodel.formatCoins

@Composable
fun GamesHubScreen(
    state: StarPartyUiState,
    onOpenOverlay: (OverlayScreen) -> Unit,
    onAddFreeCoins: (Long, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 92.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Branded App Logo Header + Coin Balance
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    BundledImage(
                        resId = R.drawable.ic_star_party_fg,
                        contentDescription = "STAR Party logo",
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .border(2.dp, StarGold, CircleShape),
                    )
                    Column {
                        Text(
                            text = strings.starGames,
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = StarInk,
                        )
                        Text(
                            text = strings.gamesSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = StarInkMuted,
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFFFF4D1),
                    modifier = Modifier
                        .border(1.dp, StarGold, RoundedCornerShape(50))
                        .then(
                            if (state.isAdmin) Modifier.clickable { onAddFreeCoins(50_000L, "Admin Refill") }
                            else Modifier
                        ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MonetizationOn,
                            contentDescription = "Coins",
                            tint = StarGoldDeep,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = formatCoins(state.user.coins),
                            color = Color(0xFF4A2E00),
                            style = MaterialTheme.typography.labelLarge,
                        )
                        if (state.isAdmin) {
                            Icon(
                                imageVector = Icons.Rounded.AddCircle,
                                contentDescription = "Admin add coins",
                                tint = StarMint,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }

        // Game 1: Greedy Star (Featured Hero Banner)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(178.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF0E1B40), Color(0xFF1A2963), Color(0xFF0C3B47))
                        )
                    )
                    .border(2.dp, StarGold.copy(alpha = 0.85f), RoundedCornerShape(24.dp))
                    .clickable { onOpenOverlay(OverlayScreen.GREEDY_STAR) }
                    .testTag("games_greedy_star_card"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Surface(
                            color = StarGold,
                            shape = RoundedCornerShape(50),
                        ) {
                            Text(
                                text = "20S • UP TO x45",
                                color = Color(0xFF2B1A00),
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                        Text(
                            text = "Greedy Star",
                            color = Color.White,
                            style = MaterialTheme.typography.headlineLarge,
                        )
                        Text(
                            text = "Auto-spin treasures every 20 seconds",
                            color = StageTextSecondary,
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = { onOpenOverlay(OverlayScreen.GREEDY_STAR) },
                            colors = ButtonDefaults.buttonColors(containerColor = StarGold),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.testTag("play_greedy_button"),
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color(0xFF2B1A00))
                            Text(
                                text = "PLAY",
                                color = Color(0xFF2B1A00),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                    BundledImage(
                        resId = R.drawable.img_greedy_mascot,
                        contentDescription = "Greedy Star logo",
                        modifier = Modifier
                            .size(122.dp)
                            .clip(CircleShape)
                            .border(2.5.dp, StarGoldBright, CircleShape),
                    )
                }
            }
        }

        // Game 2: FruitParty2
        item {
            GameShowcaseCard(
                title = "FruitParty2",
                subtitle = "Jackpot Cabinet • Lemon, Kiwi, Cherry x40",
                badge = "20S • AUTO",
                imageRes = R.drawable.img_fruit_party,
                colors = listOf(Color(0xFF311B5C), Color(0xFF6B3AA8)),
                accent = StarGoldBright,
                onClick = { onOpenOverlay(OverlayScreen.FRUIT_PARTY) },
                testTag = "games_fruit_party",
            )
        }

        // Game 3: Dragon vs Tiger
        item {
            GameShowcaseCard(
                title = "Dragon vs Tiger",
                subtitle = "Dragon (x3) • Tie (x45) • Tiger (x3)",
                badge = "20S • AUTO",
                imageRes = R.drawable.img_dragon_tiger,
                colors = listOf(Color(0xFF4F0E16), Color(0xFF8F4506)),
                accent = StarCoral,
                onClick = { onOpenOverlay(OverlayScreen.DRAGON_TIGER) },
                testTag = "games_dragon_tiger",
            )
        }

        // Game 4: Luck77 (3-slice wheel: 77 x8 in center, Melon x2 & Cherry x2)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFF24145C), Color(0xFF6B2D8A))))
                    .border(1.5.dp, StarGoldBright.copy(alpha = 0.85f), RoundedCornerShape(22.dp))
                    .clickable { onOpenOverlay(OverlayScreen.LUCKY_WHEEL) }
                    .padding(14.dp)
                    .testTag("games_lucky_wheel"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Luck77EmblemLogo(size = 76.dp)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(
                        color = StarGoldBright.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.border(1.dp, StarGoldBright.copy(alpha = 0.65f), RoundedCornerShape(50)),
                    ) {
                        Text(
                            text = "20S • AUTO",
                            color = StarGoldBright,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                    Text(
                        text = "Luck77",
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    )
                    Text(
                        text = "3-Slice Wheel • Melon (x2) • 77 (x8) • Cherry (x2)",
                        color = Color.White.copy(alpha = 0.82f),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }

        // Game 5: Greedy Elephant (Food Ferris Wheel matching reference screenshot)
        item {
            GameShowcaseCard(
                title = "Greedy Elephant",
                subtitle = "Steak x50 • Chicken x24 • Combos • 1K–5M",
                badge = "20S • AUTO",
                imageRes = R.drawable.img_greedy_elephant_1798618793645,
                colors = listOf(Color(0xFF193C16), Color(0xFF8E2416)),
                accent = Color(0xFFFFB74D),
                onClick = { onOpenOverlay(OverlayScreen.GREEDY_ELEPHANT) },
                testTag = "games_greedy_elephant",
            )
        }

        // Game 6: Roulette (European 37-pocket wheel matching waterfall screenshot)
        item {
            GameShowcaseCard(
                title = "Roulette",
                subtitle = "0 (x36) • Dozens (x3) • Red/Black (x2)",
                badge = "20S • AUTO",
                imageRes = R.drawable.img_lucky_wheel,
                colors = listOf(Color(0xFF0B5D42), Color(0xFF9C6615)),
                accent = Color(0xFF69F0AE),
                onClick = { onOpenOverlay(OverlayScreen.ROULETTE) },
                testTag = "games_roulette",
            )
        }
    }
}

@Composable
private fun GameShowcaseCard(
    title: String,
    subtitle: String,
    badge: String,
    imageRes: Int,
    colors: List<Color>,
    accent: Color,
    onClick: () -> Unit,
    testTag: String,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(134.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(colors))
            .border(1.8.dp, accent.copy(alpha = 0.8f), RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(2.dp, StarGoldBright.copy(alpha = 0.9f), RoundedCornerShape(18.dp)),
            ) {
                BundledImage(
                    resId = imageRes,
                    contentDescription = "$title artwork",
                    modifier = Modifier.fillMaxSize(),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Surface(
                    color = accent.copy(alpha = 0.24f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.border(1.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(50)),
                ) {
                    Text(
                        text = badge,
                        color = StarGoldBright,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
                Text(
                    text = title,
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    maxLines = 1,
                )
                Text(
                    text = subtitle,
                    color = Color.White.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                )
            }

            Surface(
                color = StarGoldBright,
                shape = CircleShape,
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Play $title",
                        tint = StarInk,
                    )
                }
            }
        }
    }
}
