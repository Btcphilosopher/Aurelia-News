package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AccessLogEntity
import com.example.data.NewsEntity
import com.example.data.PublisherEntity
import com.example.data.VaultEntity
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AureliaDashboard(
    viewModel: AureliaViewModel,
    modifier: Modifier = Modifier
) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val walletBalance by viewModel.walletBalance.collectAsState()
    val userIdentity by viewModel.userIdentity.collectAsState()
    val newsList by viewModel.newsList.collectAsState()
    val systemLogs by viewModel.systemLogs.collectAsState()

    // Real-time ticking time state
    var tickingTime by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        val sdf = SimpleDateFormat("HH:mm:ss 'UTC'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        while (true) {
            tickingTime = sdf.format(Date())
            delay(1000)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = TerminalDarkBg,
        topBar = {
            Column {
                // Main High-Tech Bloomberg Header
                TopTerminalBar(
                    did = userIdentity["did"] ?: "0x0000...0000",
                    nickname = userIdentity["nickname"] ?: "PROV_NODE_0",
                    balance = walletBalance,
                    utcTime = tickingTime,
                    onFaucetClick = { viewModel.requestFaucetCredits() }
                )
                // Real-time marquee news ticker
                WireMarqueeTicker(
                    newsList = newsList,
                    onArticleSelect = { viewModel.selectArticle(it) }
                )
            }
        },
        bottomBar = {
            // Elegant Terminal Console Tab Bar
            ConsoleNavigationBar(
                activeScreen = currentScreen,
                onTabSelected = { viewModel.navigateTo(it) }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(Color(0xFF02040A))
        ) {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "ScreenTransition"
            ) { screen ->
                when (screen) {
                    AureliaScreen.Feed -> FeedScreenView(viewModel)
                    AureliaScreen.Vault -> VaultScreenView(viewModel)
                    AureliaScreen.Registry -> RegistryScreenView(viewModel)
                    AureliaScreen.PublishSuite -> PublishSuiteScreenView(viewModel)
                    AureliaScreen.SystemLogs -> SystemLogsView(viewModel)
                    AureliaScreen.ArticleDetail -> ArticleDetailScreenView(viewModel)
                }
            }
        }
    }
}

// --- CORE SUB-COMPONENTS ---

@Composable
fun TopTerminalBar(
    did: String,
    nickname: String,
    balance: Double,
    utcTime: String,
    onFaucetClick: () -> Unit
) {
    Surface(
        color = TerminalSurface,
        border = BorderStroke(1.dp, TerminalBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // System Brand Indicator
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(TerminalGreen, RoundedCornerShape(50))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "AURELIA // WIRE-API v2.4",
                        color = AureliaGold,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                // Clock State
                Text(
                    text = utcTime,
                    color = TerminalCyan,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Wallet and Decentralized Identity details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = "DID Lock",
                        tint = TerminalMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$nickname [${did.take(16)}...]",
                        color = Color(0xFFC5CBD3),
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 200.dp)
                    )
                }

                // Balance Tracker tag with Quick Faucet Refill
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(TerminalSubSurface, RoundedCornerShape(4.dp))
                        .border(1.dp, AureliaBrass.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                        .clickable { onFaucetClick() }
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                        .testTag("faucet_refill")
                ) {
                    Text(
                        text = String.format("%.2f AURA", balance),
                        color = AureliaGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add funds",
                        tint = TerminalGreen,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun WireMarqueeTicker(
    newsList: List<NewsEntity>,
    onArticleSelect: (String) -> Unit
) {
    var activeTickerIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(newsList) {
        if (newsList.isNotEmpty()) {
            while (true) {
                delay(4000)
                activeTickerIndex = (activeTickerIndex + 1) % newsList.size
            }
        }
    }

    val activeNews = newsList.getOrNull(activeTickerIndex)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(28.dp)
            .background(Color(0xFF0F172A))
            .border(BorderStroke(1.dp, TerminalBorder))
            .clickable { activeNews?.let { onArticleSelect(it.newsId) } }
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .background(TerminalAmber, RoundedCornerShape(3.dp))
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            ) {
                Text(
                    text = "FLASH WIRE",
                    color = Color.Black,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            AnimatedContent(
                targetState = activeNews,
                transitionSpec = {
                    slideInVertically { height -> height } + fadeIn() togetherWith
                            slideOutVertically { height -> -height } + fadeOut()
                },
                label = "TickerTransition",
                modifier = Modifier.weight(1f)
            ) { news ->
                if (news != null) {
                    Text(
                        text = "[${news.category}] ${news.headline}",
                        color = TerminalCyan,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Text(
                        text = "SYNCHRONIZING SECURE PEER ROUTING VECTOR SHEETS...",
                        color = TerminalMuted,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "Open Alert",
                tint = TerminalMuted,
                modifier = Modifier.size(12.dp)
            )
        }
    }
}

@Composable
fun ConsoleNavigationBar(
    activeScreen: AureliaScreen,
    onTabSelected: (AureliaScreen) -> Unit
) {
    Surface(
        color = TerminalSurface,
        border = BorderStroke(1.dp, TerminalBorder),
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            TabItem(
                label = "FEED",
                icon = Icons.Default.Receipt,
                isActive = activeScreen == AureliaScreen.Feed || activeScreen == AureliaScreen.ArticleDetail,
                testTag = "tab_feed",
                onClick = { onTabSelected(AureliaScreen.Feed) }
            )
            TabItem(
                label = "VAULT",
                icon = Icons.Default.Folder,
                isActive = activeScreen == AureliaScreen.Vault,
                testTag = "tab_vault",
                onClick = { onTabSelected(AureliaScreen.Vault) }
            )
            TabItem(
                label = "REGISTRY",
                icon = Icons.Default.Star,
                isActive = activeScreen == AureliaScreen.Registry,
                testTag = "tab_registry",
                onClick = { onTabSelected(AureliaScreen.Registry) }
            )
            TabItem(
                label = "PUBLISH",
                icon = Icons.Default.Create,
                isActive = activeScreen == AureliaScreen.PublishSuite,
                testTag = "tab_publish",
                onClick = { onTabSelected(AureliaScreen.PublishSuite) }
            )
            TabItem(
                label = "LOGS",
                icon = Icons.Default.Warning,
                isActive = activeScreen == AureliaScreen.SystemLogs,
                testTag = "tab_logs",
                onClick = { onTabSelected(AureliaScreen.SystemLogs) }
            )
        }
    }
}

@Composable
fun RowScope.TabItem(
    label: String,
    icon: ImageVector,
    isActive: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .weight(1f)
            .testTag(testTag)
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isActive) AureliaGold else TerminalMuted,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                color = if (isActive) AureliaGold else TerminalMuted,
                fontSize = 9.sp,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                fontFamily = FontFamily.Monospace
            )
            if (isActive) {
                Spacer(modifier = Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .width(20.dp)
                        .height(2.dp)
                        .background(AureliaGold)
                )
            }
        }
    }
}

// --- VIEW 1: NEWS WIRE FEED ---

@Composable
fun FeedScreenView(viewModel: AureliaViewModel) {
    val newsList by viewModel.filteredNews.collectAsState()
    val vaultEntries by viewModel.vaultEntries.collectAsState()
    val selectedCat by viewModel.selectedCategory.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        // High density visual console search box
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.setSearchQuery(it) },
            prefix = {
                Text(
                    text = "> ",
                    color = AureliaGold,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            },
            placeholder = {
                Text(
                    text = "SEARCH WIRE FACT GRAPH DATABASE...",
                    color = TerminalMuted,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = TerminalSurface,
                unfocusedContainerColor = TerminalDarkBg,
                focusedBorderColor = AureliaGold,
                unfocusedBorderColor = TerminalBorder,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .testTag("feed_search_input"),
            shape = RoundedCornerShape(4.dp),
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.setSearchQuery("") }) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Clear search", tint = TerminalMuted)
                    }
                } else {
                    Icon(imageVector = Icons.Default.Search, contentDescription = "Search icon", tint = TerminalMuted)
                }
            }
        )

        // Terminal Wire Category Tabs
        val categories = listOf("ALL", "FINANCE", "TECH", "POLITICS")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { cat ->
                val selected = selectedCat == cat
                Box(
                    modifier = Modifier
                        .background(
                            if (selected) AureliaBrass.copy(alpha = 0.15f) else Color.Transparent,
                            RoundedCornerShape(4.dp)
                        )
                        .border(
                            1.dp,
                            if (selected) AureliaBrass else TerminalBorder,
                            RoundedCornerShape(4.dp)
                        )
                        .clickable { viewModel.setCategory(cat) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("cat_tab_$cat")
                ) {
                    Text(
                        text = "[ $cat ]",
                        color = if (selected) AureliaGold else TerminalMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Document feed lists
        if (newsList.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Empty",
                        tint = TerminalBorder,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "NO VERIFIABLE ASSET MATCHES FILTER CRITERIA.",
                        color = TerminalMuted,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(newsList, key = { it.newsId }) { news ->
                    val vault = vaultEntries.find { it.newsId == news.newsId }
                    val unlocked = vault?.isUnlocked ?: false
                    
                    WireFeedCard(
                        news = news,
                        unlocked = unlocked,
                        onUnlockClick = { viewModel.unlockArticle(news.newsId) },
                        onCardClick = { viewModel.selectArticle(news.newsId) }
                    )
                }
            }
        }
    }
}

@Composable
fun WireFeedCard(
    news: NewsEntity,
    unlocked: Boolean,
    onUnlockClick: () -> Unit,
    onCardClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = TerminalSurface),
        border = BorderStroke(
            1.dp,
            if (news.isCorrection) TerminalAmber.copy(alpha = 0.6f) else TerminalBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onCardClick)
            .testTag("wire_card_${news.newsId}"),
        shape = RoundedCornerShape(4.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            // Document Meta Block
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .background(
                                color = if (news.isCorrection) TerminalAmber else TerminalCyan,
                                shape = RoundedCornerShape(2.dp)
                            )
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = if (news.isCorrection) "CORRECTION" else news.category,
                            color = Color.Black,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "TRUST: ${String.format("%.1f%%", news.credibilityScore * 100)}",
                        color = TerminalGreen,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                // Pricing model indicators
                Text(
                    text = if (news.priceAmount == 0.0) "FREE ACCESS" else "COST: ${String.format("%.2f", news.priceAmount)} AURA",
                    color = if (news.priceAmount == 0.0) TerminalGreen else AureliaGold,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Headline
            Text(
                text = news.headline,
                color = if (news.isCorrection) TerminalAmber else AureliaGold,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Teletype summary
            Text(
                text = news.summary,
                color = Color(0xFFC5CBD3),
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                lineHeight = 15.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))

            Divider(color = TerminalBorder, thickness = 1.dp)

            Spacer(modifier = Modifier.height(8.dp))

            // Encryption and access models
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (unlocked) Icons.Default.LockOpen else Icons.Default.Lock,
                        contentDescription = "Cryptographic Lock State",
                        tint = if (unlocked) TerminalGreen else TerminalAmber,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (unlocked) "STATE: UNLOCKED / LOCAL ARCHIVE" else "STATE: COLD DEPOSIT SEALED",
                        color = if (unlocked) TerminalGreen else TerminalAmber,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                if (!unlocked) {
                    Button(
                        onClick = onUnlockClick,
                        colors = ButtonDefaults.buttonColors(containerColor = AureliaBrass),
                        shape = RoundedCornerShape(2.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier
                            .height(24.dp)
                            .testTag("unlock_btn_${news.newsId}")
                    ) {
                        Text(
                            text = "UNLOCK [-${news.priceAmount} AURA]",
                            color = Color.Black,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { onCardClick() }
                    ) {
                        Text(
                            text = "READ CONTENT",
                            color = TerminalCyan,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Read Content",
                            tint = TerminalCyan,
                            modifier = Modifier.size(10.dp)
                        )
                    }
                }
            }
        }
    }
}

// --- VIEW 2: PERSONAL NEWS VAULT ---

@Composable
fun VaultScreenView(viewModel: AureliaViewModel) {
    val savedItems by viewModel.savedNewsItems.collectAsState()
    var searchVaultQuery by remember { mutableStateOf("") }

    val filteredSavedItems = savedItems.filter { pair ->
        searchVaultQuery.isEmpty() ||
                pair.first.headline.contains(searchVaultQuery, ignoreCase = true) ||
                (pair.second.collectionTags.contains(searchVaultQuery, ignoreCase = true))
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Vault Index Search
        OutlinedTextField(
            value = searchVaultQuery,
            onValueChange = { searchVaultQuery = it },
            prefix = {
                Text(
                    text = "VAULT_IDX> ",
                    color = TerminalCyan,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            },
            placeholder = {
                Text(
                    text = "SEARCH LOCAL ENCRYPTED ASSETS...",
                    color = TerminalMuted,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = TerminalSurface,
                unfocusedContainerColor = TerminalDarkBg,
                focusedBorderColor = TerminalCyan,
                unfocusedBorderColor = TerminalBorder,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .testTag("vault_search_input"),
            shape = RoundedCornerShape(4.dp),
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace)
        )

        // General Stats block of Sovereign Vault
        Surface(
            color = TerminalSurface,
            border = BorderStroke(1.dp, TerminalBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "SOVEREIGN ENCRYPTED HDD",
                        color = TerminalCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "TOTAL ARCHIVED: ${savedItems.size} ARTICLES // VERIFIED INTEGRITY",
                        color = TerminalMuted,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Icon(
                    imageVector = Icons.Default.Folder,
                    contentDescription = "Offline Cache Storage",
                    tint = TerminalCyan,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (filteredSavedItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Folder,
                        contentDescription = "Empty Vault",
                        tint = TerminalBorder,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (savedItems.isEmpty()) "YOUR PRIVATE DATABASE IS EMPTY." else "NO VAULTED MATCHES FOUND.",
                        color = TerminalMuted,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    if (savedItems.isEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Unlock paid wire articles to store them forever.",
                            color = TerminalMuted,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredSavedItems, key = { it.first.newsId }) { (news, vault) ->
                    VaultArticleItem(
                        news = news,
                        vault = vault,
                        onCardClick = { viewModel.selectArticle(news.newsId) },
                        onRemoveClick = { viewModel.toggleVaultSaved(news.newsId, vault.isSavedPermanently) }
                    )
                }
            }
        }
    }
}

@Composable
fun VaultArticleItem(
    news: NewsEntity,
    vault: VaultEntity,
    onCardClick: () -> Unit,
    onRemoveClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = TerminalSurface),
        border = BorderStroke(1.dp, TerminalCyan.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onCardClick)
            .testTag("vault_card_${news.newsId}"),
        shape = RoundedCornerShape(4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row {
                    Box(
                        modifier = Modifier
                            .background(TerminalCyan, RoundedCornerShape(2.dp))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = news.category,
                            color = Color.Black,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    if (vault.collectionTags.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "COLLECTION: ${vault.collectionTags}",
                            color = AureliaGold,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                IconButton(
                    onClick = onRemoveClick,
                    modifier = Modifier.size(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Remove permanent archive",
                        tint = TerminalRed,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = news.headline,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )

            if (!vault.annotations.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(TerminalSubSurface, RoundedCornerShape(2.dp))
                        .border(BorderStroke(1.dp, TerminalBorder), RoundedCornerShape(2.dp))
                        .padding(6.dp)
                ) {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Annotation icon",
                            tint = AureliaGold,
                            modifier = Modifier
                                .size(12.dp)
                                .padding(top = 2.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = vault.annotations,
                            color = AureliaGold,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SHA-256 HASH: ${news.contentHash.take(16)}...",
                    color = TerminalMuted,
                    fontSize = 8.sp,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "RETRIEVABLE OFFLINE",
                    color = TerminalGreen,
                    fontSize = 8.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// --- VIEW 3: REGISTRY & TRUST MODEL & TIPPING ---

@Composable
fun RegistryScreenView(viewModel: AureliaViewModel) {
    val publishers by viewModel.publisherList.collectAsState()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        Text(
            text = "AURELIA REPUTATION & SIGNING LEDGER",
            color = AureliaGold,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Active cryptographic peer publishers are subject to continuous algorithmic trust validation scoring.",
            color = TerminalMuted,
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            lineHeight = 14.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(publishers) { pub ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = TerminalSurface),
                    border = BorderStroke(1.dp, TerminalBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pub_card_${pub.publisherId}"),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = pub.name,
                                color = AureliaGold,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )

                            // Star Trust rating rating
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "Reputation rating",
                                    tint = AureliaGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "${pub.reputationScore} / 5.0",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "IDENTITY DID: did:aurelia:pub:${pub.publisherId.take(12)}...",
                            color = TerminalMuted,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        // High fidelity data terminal matrix grid
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(TerminalSubSurface, RoundedCornerShape(2.dp))
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "ACCURACY RATE", color = TerminalMuted, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                                Text(text = "${pub.accuracyRate}%", color = TerminalGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "CORRECTIONS", color = TerminalMuted, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                                Text(text = "${pub.correctionCount}", color = TerminalAmber, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "REFUND RATES", color = TerminalMuted, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                                Text(text = "${pub.refundRate}%", color = TerminalRed, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Tip actions
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "AUTH KEY SECURED",
                                color = TerminalCyan,
                                fontSize = 8.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Button(
                                    onClick = { viewModel.tipPublisher(pub.publisherId, 1.0) },
                                    colors = ButtonDefaults.buttonColors(containerColor = TerminalSubSurface),
                                    border = BorderStroke(1.dp, AureliaBrass),
                                    shape = RoundedCornerShape(2.dp),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                    modifier = Modifier
                                        .height(24.dp)
                                        .testTag("tip_1_btn_${pub.publisherId}")
                                ) {
                                    Text(text = "TIP 1 AURA", color = AureliaGold, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                                }
                                Button(
                                    onClick = { viewModel.tipPublisher(pub.publisherId, 5.0) },
                                    colors = ButtonDefaults.buttonColors(containerColor = TerminalSubSurface),
                                    border = BorderStroke(1.dp, AureliaBrass),
                                    shape = RoundedCornerShape(2.dp),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                    modifier = Modifier
                                        .height(24.dp)
                                        .testTag("tip_5_btn_${pub.publisherId}")
                                ) {
                                    Text(text = "TIP 5 AURA", color = AureliaGold, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- VIEW 4: CREATOR PUBLISHING SUITE ---

@Composable
fun PublishSuiteScreenView(viewModel: AureliaViewModel) {
    val newsList by viewModel.newsList.collectAsState()
    val publishers by viewModel.publisherList.collectAsState()

    var headline by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("TECH") }
    var priceModel by remember { mutableStateOf("FREE") }
    var priceAmountText by remember { mutableStateOf("0.00") }
    var sourcesText by remember { mutableStateOf("Autonomous Node Diagnostics") }

    // Correction parameters
    var isCorrection by remember { mutableStateOf(false) }
    var parentNewsId by remember { mutableStateOf<String?>(null) }
    var expandedParentDropdown by remember { mutableStateOf(false) }

    val activePublisher = publishers.firstOrNull { it.publisherId == "pub-citizen-zero" } ?: publishers.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "SOVEREIGN WEb3 PUBLISHING SUITE",
            color = AureliaGold,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "All outgoing documents will be cryptographically hashed (SHA-256) and signed using your local Aurelia Vault authority private key.",
            color = TerminalMuted,
            fontSize = 9.sp,
            fontFamily = FontFamily.Monospace,
            lineHeight = 13.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Headline Form
        Text(text = "HEADLINE / DISPATCH ALERT", color = TerminalCyan, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = headline,
            onValueChange = { headline = it },
            placeholder = { Text("E.g., SYSTEM DISRUPTIONS: Sovereign Grid Relays Offline", color = TerminalMuted, fontSize = 11.sp, fontFamily = FontFamily.Monospace) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = TerminalSurface,
                unfocusedContainerColor = TerminalDarkBg,
                focusedBorderColor = AureliaGold,
                unfocusedBorderColor = TerminalBorder,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("publish_headline_field"),
            shape = RoundedCornerShape(4.dp),
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Body Form
        Text(text = "FULL VERIFIABLE DOSSIER BODY", color = TerminalCyan, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = body,
            onValueChange = { body = it },
            placeholder = { Text("Write full technical reporting content, verified ledger references, and hashes here...", color = TerminalMuted, fontSize = 11.sp, fontFamily = FontFamily.Monospace) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = TerminalSurface,
                unfocusedContainerColor = TerminalDarkBg,
                focusedBorderColor = AureliaGold,
                unfocusedBorderColor = TerminalBorder,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .testTag("publish_body_field"),
            shape = RoundedCornerShape(4.dp),
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Category & Pricing Rows
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "CATEGORY", color = TerminalCyan, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("TECH", "FINANCE", "POLITICS").forEach { cat ->
                        val sel = category == cat
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(if (sel) AureliaBrass.copy(alpha = 0.2f) else TerminalSurface, RoundedCornerShape(2.dp))
                                .border(1.dp, if (sel) AureliaBrass else TerminalBorder, RoundedCornerShape(2.dp))
                                .clickable { category = cat }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = cat, color = if (sel) AureliaGold else Color.White, fontSize = 9.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(text = "PRICING (AURA)", color = TerminalCyan, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = priceAmountText,
                    onValueChange = { priceAmountText = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = TerminalSurface,
                        unfocusedContainerColor = TerminalDarkBg,
                        focusedBorderColor = AureliaGold,
                        unfocusedBorderColor = TerminalBorder,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("publish_price_field"),
                    shape = RoundedCornerShape(4.dp),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Sources Verification list
        Text(text = "CITATIONS / CO-SOURCES (COMMA SEPARATED)", color = TerminalCyan, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = sourcesText,
            onValueChange = { sourcesText = it },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = TerminalSurface,
                unfocusedContainerColor = TerminalDarkBg,
                focusedBorderColor = AureliaGold,
                unfocusedBorderColor = TerminalBorder,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("publish_sources_field"),
            shape = RoundedCornerShape(4.dp),
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Narrative Chaining & Correction Toggle (The living Fact Graph mechanism)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(TerminalSurface, RoundedCornerShape(4.dp))
                .border(1.dp, TerminalBorder, RoundedCornerShape(4.dp))
                .padding(8.dp)
        ) {
            Checkbox(
                checked = isCorrection,
                onCheckedChange = { isCorrection = it },
                colors = CheckboxDefaults.colors(checkedColor = TerminalAmber)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Column {
                Text(
                    text = "ATTACH AS EDITORIAL CORRECTION TO LIVING GRAPH",
                    color = if (isCorrection) TerminalAmber else Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "Marks this document as a verified amendment to a past report.",
                    color = TerminalMuted,
                    fontSize = 8.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        if (isCorrection) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "SELECT PARENT EVENT IN GRAPH TO RECTIFY", color = TerminalAmber, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Box {
                Button(
                    onClick = { expandedParentDropdown = true },
                    colors = ButtonDefaults.buttonColors(containerColor = TerminalSubSurface),
                    border = BorderStroke(1.dp, TerminalAmber),
                    shape = RoundedCornerShape(2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val matching = newsList.find { it.newsId == parentNewsId }
                    Text(
                        text = matching?.let { "[${it.newsId.take(8)}] ${it.headline.take(25)}..." } ?: "CHOOSE REPORT TARGET...",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                DropdownMenu(
                    expanded = expandedParentDropdown,
                    onDismissRequest = { expandedParentDropdown = false },
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .background(TerminalSurface)
                ) {
                    newsList.forEach { news ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "[${news.newsId.take(8)}] ${news.headline}",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            onClick = {
                                parentNewsId = news.newsId
                                expandedParentDropdown = false
                            },
                            modifier = Modifier.background(TerminalSurface)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // SIGN & VERIFY ACTION BUTTON
        Button(
            onClick = {
                if (headline.isNotBlank() && body.isNotBlank()) {
                    val amount = priceAmountText.toDoubleOrNull() ?: 0.0
                    viewModel.publishCustomNews(
                        headline = headline,
                        body = body,
                        category = category,
                        publisherId = activePublisher?.publisherId ?: "pub-unregistered",
                        priceModel = if (amount > 0.0) "PAY_PER_ARTICLE" else "FREE",
                        priceAmount = amount,
                        sources = sourcesText.split(",").map { it.trim() },
                        parentNewsId = parentNewsId,
                        isCorrection = isCorrection,
                        onPublished = { newId ->
                            // Reset inputs
                            headline = ""
                            body = ""
                            sourcesText = "Node Diagnostic"
                            isCorrection = false
                            parentNewsId = null
                            // Navigate directly to show it off
                            viewModel.selectArticle(newId)
                        }
                    )
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = AureliaBrass),
            enabled = headline.isNotBlank() && body.isNotBlank(),
            shape = RoundedCornerShape(4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("publish_submit_btn")
        ) {
            Icon(imageVector = Icons.Default.Security, contentDescription = "Sovereign dispatch", tint = Color.Black)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "SIGN DISPATCH & BROADCAST",
                color = Color.Black,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

// --- VIEW 5: P2P NETWORK LOGS / SYSTEMS SCREEN ---

@Composable
fun SystemLogsView(viewModel: AureliaViewModel) {
    val logs by viewModel.systemLogs.collectAsState()
    val sdf = remember { SimpleDateFormat("HH:mm:ss.SSS", Locale.US) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "AURELIA // DECEN-SEC P2P SYSTEMS DIAGNOSTICS",
                    color = AureliaGold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "Verifying cryptographic proof blocks & mesh cache routes.",
                    color = TerminalMuted,
                    fontSize = 8.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            // Database Wipe Action for debugging/reset testing
            IconButton(
                onClick = { viewModel.fullResetDatabase() },
                modifier = Modifier
                    .background(TerminalSubSurface, RoundedCornerShape(4.dp))
                    .size(24.dp)
                    .testTag("wipe_db_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Full reset database",
                    tint = TerminalRed,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Matrix scrolling logs screen
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color.Black)
                .border(BorderStroke(1.dp, TerminalBorder))
                .padding(8.dp)
        ) {
            if (logs.isEmpty()) {
                Text(
                    text = "WAITING FOR BLOCK CHAIN INGRESS EVENTS...",
                    color = TerminalMuted,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    reverseLayout = false
                ) {
                    items(logs) { log ->
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "[${sdf.format(Date(log.timestamp))}] SYS_INGRESS_PROT",
                                    color = TerminalCyan,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = "ACTION: ${log.action}",
                                    color = if (log.action == "UNLOCK") AureliaGold else TerminalGreen,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = log.details,
                                color = Color(0xFFA6E22E), // Classic hacky green
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                lineHeight = 15.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Divider(color = Color(0xFF111827))
                        }
                    }
                }
            }
        }
    }
}

// --- VIEW 6: ARTICLE READ ROOM & NARRATIVE GRAPHS ---

@Composable
fun ArticleDetailScreenView(viewModel: AureliaViewModel) {
    val articleDetails by viewModel.selectedArticleDetails.collectAsState()
    val allNews by viewModel.newsList.collectAsState()
    val publishers by viewModel.publisherList.collectAsState()

    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    var noteText by remember { mutableStateOf("") }
    var tagText by remember { mutableStateOf("") }

    if (articleDetails == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = "LOADING WIRE SECURE ENVELOPE...", color = AureliaGold, fontFamily = FontFamily.Monospace)
        }
        return
    }

    val (news, vault) = articleDetails!!
    val unlocked = vault?.isUnlocked ?: false
    val saved = vault?.isSavedPermanently ?: false

    val publisherObj = publishers.find { it.publisherId == news.publisherId }

    // Synchronize editing variables upon loading
    LaunchedEffect(vault) {
        noteText = vault?.annotations ?: ""
        tagText = vault?.collectionTags ?: ""
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Back toolbar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.navigateTo(AureliaScreen.Feed) },
                modifier = Modifier.testTag("back_to_feed")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to wire",
                    tint = AureliaGold
                )
            }

            // Secure action buttons (Save / Export)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Save to encrypted vault toggler
                Button(
                    onClick = { viewModel.toggleVaultSaved(news.newsId, saved) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (saved) TerminalSubSurface else AureliaBrass
                    ),
                    border = if (saved) BorderStroke(1.dp, AureliaBrass) else null,
                    shape = RoundedCornerShape(2.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    modifier = Modifier
                        .height(28.dp)
                        .testTag("vault_toggle_btn")
                ) {
                    Icon(
                        imageVector = if (saved) Icons.Default.Folder else Icons.Default.Add,
                        contentDescription = "Save state",
                        tint = if (saved) AureliaGold else Color.Black,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (saved) "SAVED IN VAULT" else "SAVE TO VAULT",
                        color = if (saved) AureliaGold else Color.Black,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Big Display Header Status Box
        Surface(
            color = TerminalSurface,
            border = BorderStroke(
                1.dp,
                if (news.isCorrection) TerminalAmber.copy(alpha = 0.6f) else TerminalBorder
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "SECURE ENVELOPE: ${news.newsId.uppercase()}",
                        color = TerminalMuted,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "TRUST VERIFIED: ${String.format("%.1f%%", news.credibilityScore * 100)}",
                        color = TerminalGreen,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = news.headline,
                    color = if (news.isCorrection) TerminalAmber else AureliaGold,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    lineHeight = 22.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "DISPATCH TIME: ${SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date(news.timestamp))} UTC",
                    color = TerminalMuted,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // LIVING FACT GRAPH VISUALIZER (Editorial revision chains & connections)
        FactGraphNarrativeWidget(
            news = news,
            allNews = allNews,
            onInspectLink = { viewModel.selectArticle(it) }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // ARTICLE BODY (Subject to access restrictions!)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(TerminalSurface)
                .border(BorderStroke(1.dp, TerminalBorder))
                .padding(12.dp)
        ) {
            Text(
                text = "DOCUMENT BRIEFING TEXT",
                color = TerminalCyan,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Divider(color = TerminalBorder, thickness = 1.dp)
            Spacer(modifier = Modifier.height(8.dp))

            if (unlocked) {
                // Full content unlocked!
                Text(
                    text = news.body,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(14.dp))
                Divider(color = TerminalBorder, thickness = 1.dp)
                Spacer(modifier = Modifier.height(8.dp))

                // Verification specs & citations
                Text(
                    text = "VERIFIED INGRESS CITATIONS / DATA SOURCES:",
                    color = TerminalCyan,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                news.sources.split(",").forEach { src ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 2.dp)
                    ) {
                        Box(modifier = Modifier.size(4.dp).background(TerminalCyan))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = src,
                            color = Color(0xFFECEFF1),
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            } else {
                // Restricted content!
                Text(
                    text = news.summary,
                    color = Color(0xFFECEFF1).copy(alpha = 0.5f),
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Glowing warning trigger for paid unlock
                Card(
                    colors = CardDefaults.cardColors(containerColor = TerminalSubSurface),
                    border = BorderStroke(1.dp, TerminalAmber),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Secured Content Warning",
                            tint = TerminalAmber,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "AURELIA CRYPTOGRAPHIC ACCESS SHIELD",
                            color = TerminalAmber,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "This report contains security-classified dynamic web3 analysis. Unlock rights must be certified.",
                            color = TerminalMuted,
                            fontSize = 8.sp,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 12.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = { viewModel.unlockArticle(news.newsId) },
                            colors = ButtonDefaults.buttonColors(containerColor = AureliaBrass),
                            shape = RoundedCornerShape(2.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("detail_unlock_btn")
                        ) {
                            Text(
                                text = "DISPATCH MICROPAYMENT [-${news.priceAmount} AURA]",
                                color = Color.Black,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // CRYPTOGRAPHIC PROOFS ENVELOPE
        val proofString = "HASH: ${news.contentHash}\nSIGNATURE: ${news.signature}\nAUTHORITY: did:aurelia:pub:${news.publisherId}"
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black)
                .border(BorderStroke(1.dp, TerminalBorder))
                .padding(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CRYPTOGRAPHIC PROOFS ENVELOPE",
                    color = TerminalCyan,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "COPY",
                    color = TerminalCyan,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable { clipboard.setText(AnnotatedString(proofString)) }
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "SHA-256 BLOCK: ${news.contentHash}",
                color = Color(0xFFA6E22E),
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = "SIGNATURE: ${news.signature}",
                color = Color(0xFFA6E22E),
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = "VERSION INDEX: ${news.versionHistory}",
                color = TerminalMuted,
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace
            )
        }

        // Vault Options: Highlights Annotations and Tags (Only available if unlocked!)
        if (unlocked) {
            Spacer(modifier = Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TerminalSurface)
                    .border(BorderStroke(1.dp, TerminalCyan.copy(alpha = 0.5f)))
                    .padding(12.dp)
            ) {
                Text(
                    text = "SOVEREIGN MARGIN ANALYSIS & ARCHIVING",
                    color = TerminalCyan,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Annotate highlights and store them inside your local encrypted folder.",
                    color = TerminalMuted,
                    fontSize = 8.sp,
                    fontFamily = FontFamily.Monospace
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Thematic Collection input
                Text(text = "CLASSIFY INTEL COLLECTION", color = AureliaGold, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = tagText,
                    onValueChange = {
                        tagText = it
                        viewModel.updateArticleTags(news.newsId, it)
                    },
                    placeholder = { Text("E.g., Forex, Sovereign Shocks, Hack Logs", color = TerminalMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = TerminalDarkBg,
                        unfocusedContainerColor = TerminalDarkBg,
                        focusedBorderColor = TerminalCyan,
                        unfocusedBorderColor = TerminalBorder,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("collection_tags_field"),
                    shape = RoundedCornerShape(2.dp),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Annotations margin editor
                Text(text = "MARGIN NOTES / INSIGHT VECTOR", color = AureliaGold, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = noteText,
                    onValueChange = {
                        noteText = it
                        viewModel.saveAnnotations(news.newsId, it)
                    },
                    placeholder = { Text("Add personal notes or analytical correlations here...", color = TerminalMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = TerminalDarkBg,
                        unfocusedContainerColor = TerminalDarkBg,
                        focusedBorderColor = TerminalCyan,
                        unfocusedBorderColor = TerminalBorder,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .testTag("annotations_note_field"),
                    shape = RoundedCornerShape(2.dp),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace)
                )
            }
        }
        Spacer(modifier = Modifier.height(30.dp))
    }
}

/**
 * Renders parent connection narrative and correction chains maps
 */
@Composable
fun FactGraphNarrativeWidget(
    news: NewsEntity,
    allNews: List<NewsEntity>,
    onInspectLink: (String) -> Unit
) {
    if (news.parentEventId == null && !news.isCorrection) return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(TerminalSurface)
            .border(BorderStroke(1.dp, TerminalBorder))
            .padding(10.dp)
    ) {
        Text(
            text = "VERIFIABLE FACT GRAPH TIMELINE",
            color = TerminalAmber,
            fontSize = 9.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))

        if (news.isCorrection && news.correctedNewsId != null) {
            val parentNews = allNews.find { it.newsId == news.correctedNewsId }
            Text(
                text = "▲ This dispatch officially amends and corrects errors in:",
                color = TerminalMuted,
                fontSize = 8.sp,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.height(3.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TerminalSubSurface, RoundedCornerShape(2.dp))
                    .border(BorderStroke(1.dp, TerminalBorder), RoundedCornerShape(2.dp))
                    .clickable { onInspectLink(news.correctedNewsId) }
                    .padding(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = parentNews?.headline ?: "UNAVAILABLE DISPATCH Block: ${news.correctedNewsId}",
                    color = AureliaGold,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "[ VIEW TARGET ]",
                    color = TerminalCyan,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        // Follow up correction items if this article itself was corrected in the future!
        val correctionsToThis = allNews.filter { it.correctedNewsId == news.newsId }
        if (correctionsToThis.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "▼ Future Amendments appended to this dispatch:",
                color = TerminalAmber,
                fontSize = 8.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
            correctionsToThis.forEach { corr ->
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(TerminalSubSurface, RoundedCornerShape(2.dp))
                        .border(BorderStroke(1.dp, TerminalAmber.copy(alpha = 0.5f)), RoundedCornerShape(2.dp))
                        .clickable { onInspectLink(corr.newsId) }
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = corr.headline,
                        color = TerminalAmber,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "[ LOAD AMENDMENT ]",
                        color = TerminalAmber,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}
