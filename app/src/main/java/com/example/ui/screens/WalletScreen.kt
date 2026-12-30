package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.WalletRecord
import com.example.model.WalletRecordType
import com.example.ui.theme.*
import com.example.util.CountryUtils
import com.example.util.LocalAppStrings
import com.example.viewmodel.StarPartyUiState
import com.example.viewmodel.formatCoins
import com.example.viewmodel.formatDollars
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class WalletTab(val label: String) {
    COIN("Coin"),
    DIAMOND("Diamond"),
    CASH("Cash"),
}

private data class DiamondExchangePack(
    val diamondCost: Long,
    val coinsReward: Long, // Exact 50%
)

private val diamondExchangePacks = listOf(
    DiamondExchangePack(50_000L, 25_000L),
    DiamondExchangePack(100_000L, 50_000L),
    DiamondExchangePack(200_000L, 100_000L),
    DiamondExchangePack(500_000L, 250_000L),
    DiamondExchangePack(1_000_000L, 500_000L),
    DiamondExchangePack(5_000_000L, 2_500_000L),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletScreen(
    state: StarPartyUiState,
    onClose: () -> Unit,
    onExchangeDiamonds: (Long) -> Unit,
    onAddFreeCoins: (Long, String) -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onClose() }

    val user = state.user
    val strings = LocalAppStrings.current
    var selectedTab by remember { mutableStateOf(WalletTab.COIN) }
    var activeRecordSheet by remember { mutableStateOf<WalletRecordType?>(null) }
    var selectedMethodInfo by remember { mutableStateOf<String?>(null) }
    var confirmExchangePack by remember { mutableStateOf<DiamondExchangePack?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF6FBF9)),
    ) {
        // Festive Mint Header with lanterns/stars + 3 Tabs (Coin | Diamond | Cash)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF4FD0A3), Color(0xFF81E0B8), Color(0xFFE9FBF3)),
                    ),
                )
                .statusBarsPadding(),
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val starPoints = listOf(
                    0.18f to 0.25f, 0.34f to 0.14f, 0.62f to 0.20f,
                    0.82f to 0.18f, 0.48f to 0.42f, 0.90f to 0.45f,
                )
                starPoints.forEachIndexed { idx, (xf, yf) ->
                    drawCircle(
                        color = Color(0xFFFFE066).copy(alpha = if (idx % 2 == 0) 0.72f else 0.45f),
                        radius = (if (idx % 2 == 0) 4.dp else 2.5.dp).toPx(),
                        center = Offset(size.width * xf, size.height * yf),
                    )
                }
                // Subtle golden hanging lanterns
                listOf(0.14f, 0.85f).forEach { xf ->
                    val lx = size.width * xf
                    drawLine(
                        color = Color(0xFFD4AF37).copy(alpha = 0.65f),
                        start = Offset(lx, 0f),
                        end = Offset(lx, 24.dp.toPx()),
                        strokeWidth = 1.5.dp.toPx(),
                    )
                    drawCircle(
                        color = Color(0xFFFFCA28).copy(alpha = 0.55f),
                        radius = 7.dp.toPx(),
                        center = Offset(lx, 30.dp.toPx()),
                    )
                }
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                // Top Bar: <   Wallet
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .padding(horizontal = 4.dp),
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .testTag("wallet_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = Color(0xFF14352B),
                        )
                    }
                    Text(
                        text = strings.wallet,
                        color = Color(0xFF14352B),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        modifier = Modifier.align(Alignment.Center),
                    )
                }

                // 3 Tabs: Coin | Diamond | Cash
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    WalletTab.entries.forEach { tab ->
                        val active = selectedTab == tab
                        val tabLabel = when (tab) {
                            WalletTab.COIN -> strings.coin
                            WalletTab.DIAMOND -> strings.diamond
                            WalletTab.CASH -> strings.cash
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clickable { selectedTab = tab }
                                .padding(vertical = 8.dp)
                                .testTag("wallet_tab_${tab.name.lowercase()}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Text(
                                text = tabLabel,
                                color = if (active) Color(0xFF123027) else Color(0xFF456D60),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium,
                                ),
                            )
                            Box(
                                modifier = Modifier
                                    .width(if (active) 24.dp else 0.dp)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(if (active) Color(0xFF123027) else Color.Transparent),
                            )
                        }
                    }
                }
            }
        }

        // Body content per tab
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            when (selectedTab) {
                WalletTab.COIN -> CoinTabContent(
                    coins = user.coins,
                    countryCode = user.countryCode,
                    isAdmin = state.isAdmin,
                    onOpenRecords = { activeRecordSheet = WalletRecordType.RECHARGE },
                    onSelectMethod = { selectedMethodInfo = it },
                    onAdminRefill = { amt -> onAddFreeCoins(amt, "Admin Recharge") },
                )
                WalletTab.DIAMOND -> DiamondTabContent(
                    diamonds = user.diamonds,
                    onOpenRecords = { activeRecordSheet = WalletRecordType.DIAMOND },
                    onSelectPack = { confirmExchangePack = it },
                    onExchangeAll = {
                        val evenAll = if (user.diamonds % 2L == 0L) user.diamonds else user.diamonds - 1L
                        if (evenAll >= 2L) {
                            confirmExchangePack = DiamondExchangePack(evenAll, evenAll / 2L)
                        } else {
                            onShowToast("Need at least 2 diamonds to exchange.")
                        }
                    },
                )
                WalletTab.CASH -> CashTabContent(
                    pendingWeeklyCents = user.pendingWeeklyCents,
                    salaryAccountCents = user.salaryAccountCents,
                    totalGiftCoinsSent = user.totalGiftCoinsSent,
                    lastSettlementMs = user.lastSalarySettlementMs,
                    salaryRecords = state.walletRecords.filter { it.type == WalletRecordType.SALARY },
                    onOpenRecords = { activeRecordSheet = WalletRecordType.SALARY },
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // Confirm 50% Diamond -> Coin Exchange Dialog
    confirmExchangePack?.let { pack ->
        val salaryDeductionCents = pack.diamondCost / 2_000L
        val deductionLine = if (salaryDeductionCents > 0L) {
            "\n\nAuto Salary Deduction: -${formatDollars(salaryDeductionCents)} ($1.00 per 200K 💎 exchanged)."
        } else ""
        AlertDialog(
            onDismissRequest = { confirmExchangePack = null },
            title = { Text("Exchange Diamonds (50%)") },
            text = {
                Text(
                    "Exchange ${formatCoins(pack.diamondCost)} 💎 for ${formatCoins(pack.coinsReward)} Coins?$deductionLine",
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onExchangeDiamonds(pack.diamondCost)
                        confirmExchangePack = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StarMint),
                    modifier = Modifier.testTag("confirm_diamond_exchange_btn"),
                ) {
                    Text("Exchange", color = Color(0xFF0A2A20), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmExchangePack = null }) {
                    Text("Cancel")
                }
            },
        )
    }

    // Recharge Method Info Dialog
    selectedMethodInfo?.let { method ->
        AlertDialog(
            onDismissRequest = { selectedMethodInfo = null },
            title = { Text(method) },
            text = {
                Text(
                    "Contact the official STAR Party agent to top up your coins via $method.\n\n100K gift → 100K Diamonds + $0.50 weekly dollar.\n200K gift → 200K Diamonds + $1.00 weekly dollar.",
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        selectedMethodInfo = null
                        onShowToast("$method recharge request noted — contact official agent.")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StarMint),
                ) {
                    Text("OK", color = Color(0xFF0A2A20), fontWeight = FontWeight.Bold)
                }
            },
        )
    }

    // Records Bottom Sheet (Recharge / Diamond / Salary)
    activeRecordSheet?.let { recordType ->
        val filteredRecords = state.walletRecords.filter {
            when (recordType) {
                WalletRecordType.RECHARGE -> it.type == WalletRecordType.RECHARGE
                WalletRecordType.DIAMOND -> it.type == WalletRecordType.DIAMOND || it.type == WalletRecordType.EXCHANGE
                WalletRecordType.EXCHANGE -> it.type == WalletRecordType.EXCHANGE
                WalletRecordType.SALARY -> it.type == WalletRecordType.SALARY
            }
        }
        val title = when (recordType) {
            WalletRecordType.RECHARGE -> "Recharge Records"
            WalletRecordType.DIAMOND -> "Diamond Record"
            WalletRecordType.EXCHANGE -> "Exchange Records"
            WalletRecordType.SALARY -> "Salary Records"
        }
        ModalBottomSheet(
            onDismissRequest = { activeRecordSheet = null },
            containerColor = Color.White,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(title, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = StarInk)
                if (filteredRecords.isEmpty()) {
                    Text(
                        text = "No records yet. Start gifting or exchanging to see your history here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = StarInkMuted,
                        modifier = Modifier.padding(vertical = 20.dp),
                    )
                } else {
                    val fmt = remember { SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()) }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        filteredRecords.forEach { rec ->
                            WalletRecordRow(rec, fmt)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CoinTabContent(
    coins: Long,
    countryCode: String,
    isAdmin: Boolean,
    onOpenRecords: () -> Unit,
    onSelectMethod: (String) -> Unit,
    onAdminRefill: (Long) -> Unit,
) {
    val strings = LocalAppStrings.current
    // Golden Balance Card (Screenshot 4)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFFFFD84D), Color(0xFFFFE47A), Color(0xFFF6C633)),
                ),
            )
            .border(1.dp, Color(0xFFFFF3B0), RoundedCornerShape(18.dp))
            .padding(horizontal = 18.dp, vertical = 22.dp),
    ) {
        Column(modifier = Modifier.align(Alignment.CenterStart)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text("🪙", fontSize = 18.sp)
                Text(
                    text = strings.balance,
                    color = Color(0xFF423000),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = formatCoins(coins),
                color = Color(0xFF281C00),
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
            )
        }
        Surface(
            onClick = onOpenRecords,
            shape = RoundedCornerShape(50),
            color = Color(0xFFFFE37F),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .border(1.5.dp, Color(0xFFD69E00), RoundedCornerShape(50))
                .testTag("wallet_recharge_records_btn"),
        ) {
            Text(
                text = strings.rechargeRecords,
                color = Color(0xFF2B1D00),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, lineHeight = 15.sp),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }
    }

    // Event Promo Banner (Gifting -> Diamonds & Weekly Dollars)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF0A3248), Color(0xFF0D5C53), Color(0xFF12362C)),
                ),
            )
            .border(1.dp, StarGoldBright.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("🎁", fontSize = 36.sp)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "Gift & Weekly Salary Event",
                    color = StarGoldBright,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                )
                Text(
                    text = "100K gift → 100K 💎 + $0.50 weekly dollar\n200K gift → 200K 💎 + $1.00 weekly dollar",
                    color = Color.White,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }

    // Admin Refill (strictly admin-only)
    if (isAdmin) {
        Surface(
            color = Color(0xFFE9FBF3),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().border(1.dp, StarMint.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("Admin Coin Refill", color = Color(0xFF0F4A37), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(50_000L, 150_000L, 500_000L).forEach { amt ->
                        Button(
                            onClick = { onAdminRefill(amt) },
                            colors = ButtonDefaults.buttonColors(containerColor = StarMint),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("+${amt / 1000}K", color = Color(0xFF0A261D), fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
    }

    // Recharge Methods header + region flag pill
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = strings.rechargeMethods,
            color = Color(0xFF1E2B27),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
        )
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(50),
            modifier = Modifier.border(1.dp, Color(0xFFE0ECE7), RoundedCornerShape(50)),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = Color(0xFF7B8E87), modifier = Modifier.size(16.dp))
                Text(CountryUtils.flagEmoji(countryCode), fontSize = 16.sp)
            }
        }
    }

    // Method Rows (Official Agent, nagad, bkash — red-crossed item excluded!)
    RechargeMethodCard(
        badgeEmoji = "⭐",
        badgeBg = Color(0xFFFFF3CD),
        title = "STAR Official",
        subtitle = "Official agent",
        promoTag = "The best discount",
        onClick = { onSelectMethod("Official Agent") },
    )
    RechargeMethodCard(
        badgeEmoji = "ন",
        badgeBg = Color(0xFFFFECE6),
        badgeTextColor = Color(0xFFE64A19),
        title = "nagad",
        subtitle = null,
        onClick = { onSelectMethod("Nagad") },
    )
    RechargeMethodCard(
        badgeEmoji = "b",
        badgeBg = Color(0xFFFFE6F0),
        badgeTextColor = Color(0xFFD81B60),
        title = "bkash",
        subtitle = null,
        onClick = { onSelectMethod("bKash") },
    )
}

@Composable
private fun RechargeMethodCard(
    badgeEmoji: String,
    badgeBg: Color,
    title: String,
    subtitle: String?,
    badgeTextColor: Color = Color(0xFF332600),
    promoTag: String? = null,
    onClick: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        Surface(
            onClick = onClick,
            color = Color.White,
            shape = RoundedCornerShape(14.dp),
            shadowElevation = 1.dp,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .border(1.dp, Color(0xFFEDF3F0), RoundedCornerShape(14.dp)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(badgeBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = badgeEmoji,
                        color = badgeTextColor,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                Text(
                    text = title,
                    color = Color(0xFF1A2521),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        color = Color(0xFF5D726B),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        if (promoTag != null) {
            Surface(
                color = Color(0xFFFF4068),
                shape = RoundedCornerShape(topEnd = 12.dp, bottomStart = 12.dp),
                modifier = Modifier.align(Alignment.TopEnd),
            ) {
                Text(
                    text = promoTag,
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                )
            }
        }
    }
}

@Composable
private fun DiamondTabContent(
    diamonds: Long,
    onOpenRecords: () -> Unit,
    onSelectPack: (DiamondExchangePack) -> Unit,
    onExchangeAll: () -> Unit,
) {
    val strings = LocalAppStrings.current
    // Blue Crystal Diamond Balance Card (Screenshot 5)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF6B8BFF), Color(0xFF819BFF), Color(0xFF6482F7)),
                ),
            )
            .border(1.dp, Color(0xFFB5C7FF), RoundedCornerShape(18.dp))
            .padding(horizontal = 18.dp, vertical = 22.dp),
    ) {
        Column(modifier = Modifier.align(Alignment.CenterStart)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text("💎", fontSize = 18.sp)
                Text(
                    text = strings.balance,
                    color = Color(0xFF142159),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = formatCoins(diamonds),
                color = Color(0xFF0E163B),
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
            )
        }
        Surface(
            onClick = onOpenRecords,
            shape = RoundedCornerShape(50),
            color = Color(0xFFFFE57F),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .border(1.5.dp, Color(0xFFD7A000), RoundedCornerShape(50))
                .testTag("wallet_diamond_records_btn"),
        ) {
            Text(
                text = strings.diamondRecord,
                color = Color(0xFF281D00),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            )
        }
    }

    // 50% Exchange Rate Info Bar
    Surface(
        color = Color(0xFFEAF0FF),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFBACBFF), RoundedCornerShape(12.dp)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Diamond → Coin Exchange (50%)",
                    color = Color(0xFF1B2E7A),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                )
                Text(
                    text = "100K 💎 = 50K Coins • -$0.50 salary\n200K 💎 = 100K Coins • -$1.00 salary",
                    color = Color(0xFF3E52A0),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            if (diamonds >= 2L) {
                Button(
                    onClick = onExchangeAll,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B66FF)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("diamond_exchange_all_btn"),
                ) {
                    Text("Exchange All", color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    // 50% Exchange Package Rows (matching Screenshot 5 layout!)
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFE7EEEC), RoundedCornerShape(16.dp)),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            diamondExchangePacks.forEachIndexed { idx, pack ->
                val affordable = diamonds >= pack.diamondCost
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 58.dp)
                        .clickable { onSelectPack(pack) }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .testTag("diamond_pack_${pack.diamondCost}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text("🪙", fontSize = 24.sp)
                        Column {
                            Text(
                                text = formatCoins(pack.coinsReward),
                                color = Color(0xFF0A6D4C),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            )
                            Text(
                                text = "50% Coin Value",
                                color = Color(0xFF6B857C),
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                    Surface(
                        color = if (affordable) Color(0xFFE0EBFF) else Color(0xFFECEFEF),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.border(
                            1.dp,
                            if (affordable) Color(0xFF4C76FF) else Color(0xFFD5DCDA),
                            RoundedCornerShape(50),
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text("💎", fontSize = 14.sp)
                            Text(
                                text = formatCoins(pack.diamondCost),
                                color = if (affordable) Color(0xFF1A3A9E) else Color(0xFF7B8582),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                    }
                }
                if (idx < diamondExchangePacks.lastIndex) {
                    HorizontalDivider(color = Color(0xFFF0F4F2), modifier = Modifier.padding(horizontal = 16.dp))
                }
            }
        }
    }
}

@Composable
private fun CashTabContent(
    pendingWeeklyCents: Long,
    salaryAccountCents: Long,
    totalGiftCoinsSent: Long,
    lastSettlementMs: Long,
    salaryRecords: List<WalletRecord>,
    onOpenRecords: () -> Unit,
) {
    val weekMs = 7L * 24L * 60L * 60L * 1000L
    val elapsedMs = if (lastSettlementMs > 0L) (System.currentTimeMillis() - lastSettlementMs).coerceAtLeast(0L) else 0L
    val remainingMs = (weekMs - elapsedMs).coerceAtLeast(0L)
    val daysLeft = remainingMs / (24L * 60L * 60L * 1000L)
    val hoursLeft = (remainingMs % (24L * 60L * 60L * 1000L)) / (60L * 60L * 1000L)

    // Primary Current Week Dollar Balance Card
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF12B886), Color(0xFF20C997), Color(0xFF0CA678)),
                ),
            )
            .border(1.dp, Color(0xFF96F2D7), RoundedCornerShape(18.dp))
            .padding(horizontal = 18.dp, vertical = 22.dp),
    ) {
        Column(modifier = Modifier.align(Alignment.CenterStart)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text("💵", fontSize = 18.sp)
                Text(
                    text = "Dollar balance (Weekly):",
                    color = Color(0xFFE6FCF5),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = formatDollars(pendingWeeklyCents),
                color = Color.White,
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
            )
            Text(
                text = "Next salary transfer in ${daysLeft}d ${hoursLeft}h",
                color = Color(0xFFD3F9D8),
                style = MaterialTheme.typography.labelSmall,
            )
        }
        val strings = LocalAppStrings.current
        Surface(
            onClick = onOpenRecords,
            shape = RoundedCornerShape(50),
            color = Color(0xFFFFE57F),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .border(1.5.dp, Color(0xFFD7A000), RoundedCornerShape(50))
                .testTag("wallet_salary_records_btn"),
        ) {
            Text(
                text = strings.salaryRecords,
                color = Color(0xFF2B1D00),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, lineHeight = 15.sp),
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            )
        }
    }

    // Weekly Salary Account Card
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFE1F2EC), RoundedCornerShape(16.dp)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = Color(0xFF0A8F6A))
                    Text(
                        text = LocalAppStrings.current.salaryAccount,
                        color = Color(0xFF14352B),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    )
                }
                Text(
                    text = formatDollars(salaryAccountCents),
                    color = Color(0xFF0A8F6A),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                )
            }
            Text(
                text = "Dollars earned this week show above first, then automatically transfer to your Salary Account every week (7-day cycle).",
                color = Color(0xFF56736A),
                style = MaterialTheme.typography.bodySmall,
            )
            HorizontalDivider(color = Color(0xFFEAF4F0))
            val remToNextDollar = 200_000L - (totalGiftCoinsSent % 200_000L)
            val progress = ((totalGiftCoinsSent % 200_000L).toFloat() / 200_000f).coerceIn(0f, 1f)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Progress to next $1.00", color = Color(0xFF28483E), style = MaterialTheme.typography.labelMedium)
                Text("${formatCoins(remToNextDollar)} gift left", color = Color(0xFF0A8F6A), style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
            }
            LinearProgressIndicator(
                progress = { progress },
                color = Color(0xFF12B886),
                trackColor = Color(0xFFE3F5EE),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
            )
        }
    }

    // Conversion Rate Reference Card
    Surface(
        color = Color(0xFFF0FBF7),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFBDEBD9), RoundedCornerShape(16.dp)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Gift → Diamond & Dollar Rate",
                color = Color(0xFF0F3D2F),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
            )
            RateInfoRow("100,000 Gift Sent", "100,000 💎  •  +$0.50 Dollar")
            RateInfoRow("200,000 Gift Sent", "200,000 💎  •  +$1.00 Dollar")
            RateInfoRow("Diamond Exchange", "50% returned as Coins")
            RateInfoRow("Total Gifts Sent", "${formatCoins(totalGiftCoinsSent)} Coins")
        }
    }

    if (salaryRecords.isNotEmpty()) {
        val fmt = remember { SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()) }
        Text(
            text = "Recent Weekly Payouts",
            color = Color(0xFF1A352C),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            salaryRecords.take(5).forEach { rec ->
                WalletRecordRow(rec, fmt)
            }
        }
    }
}

@Composable
private fun RateInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, color = Color(0xFF45665B), style = MaterialTheme.typography.bodySmall)
        Text(value, color = Color(0xFF0D5C43), style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
    }
}

@Composable
private fun WalletRecordRow(rec: WalletRecord, fmt: SimpleDateFormat) {
    Surface(
        color = Color(0xFFF6FAF8),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFE3EEEA), RoundedCornerShape(12.dp)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(rec.title, color = StarInk, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                Text(
                    text = "${rec.subtitle} • ${fmt.format(Date(rec.timestampMs))}",
                    color = StarInkMuted,
                    style = MaterialTheme.typography.labelSmall,
                )
            }
            Text(
                text = rec.amountText,
                color = when (rec.type) {
                    WalletRecordType.SALARY -> Color(0xFF0A8F6A)
                    WalletRecordType.DIAMOND -> Color(0xFF2B5BFF)
                    WalletRecordType.EXCHANGE -> Color(0xFF0D7C57)
                    WalletRecordType.RECHARGE -> Color(0xFFB37400)
                },
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
            )
        }
    }
}
