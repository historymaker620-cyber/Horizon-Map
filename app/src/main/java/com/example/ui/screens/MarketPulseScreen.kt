package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.MarketNewsItem
import com.example.data.MarketPulseCategory
import com.example.data.MarketPulseService
import com.example.data.MarketPulseState
import com.example.ui.modifiers.saharaCardSurface
import com.example.ui.theme.*
import com.example.ui.viewmodel.HorizonMapViewModel

@Composable
fun MarketPulseScreen(
    viewModel: HorizonMapViewModel,
    modifier: Modifier = Modifier
) {
    MarketSignalsPanel(
        viewModel = viewModel,
        modifier = modifier.padding(horizontal = 20.dp, vertical = 16.dp)
    )
}

@Composable
fun MarketSignalsPanel(
    viewModel: HorizonMapViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val pulseState by viewModel.marketPulseState.collectAsStateWithLifecycle()
    val targetCareer by viewModel.targetCareer.collectAsStateWithLifecycle()
    var selectedCategory by remember { mutableStateOf(MarketPulseCategory.ALL) }

    LaunchedEffect(Unit) {
        if (pulseState is MarketPulseState.Checking || pulseState is MarketPulseState.Offline) {
            viewModel.refreshMarketPulse(context)
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val current = viewModel.marketPulseState.value
                if ((current is MarketPulseState.Offline || current is MarketPulseState.Error) &&
                    MarketPulseService.isInternetAvailable(context)
                ) {
                    viewModel.refreshMarketPulse(context)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val openInternetSettings: () -> Unit = {
        try {
            val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
            } else {
                Intent(Settings.ACTION_WIFI_SETTINGS)
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (_: Exception) {
            try {
                context.startActivity(
                    Intent(Settings.ACTION_WIRELESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            } catch (_: Exception) {
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Live Signal Header Card
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .saharaCardSurface(RoundedCornerShape(16.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.TrendingUp,
                            contentDescription = "Market Signals",
                            tint = AccentMutedBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "LIVE MARKET SIGNALS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 1.1.sp
                            ),
                            color = AccentMutedBlue,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = { viewModel.refreshMarketPulse(context) },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(SurfaceSecondary)
                            .border(BorderStroke(1.dp, BorderHairline), CircleShape)
                            .testTag("pulse_refresh_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Refresh live market signals",
                            tint = AccentMutedBlue
                        )
                    }
                }

                Text(
                    text = "AI, Hiring & Layoffs Tracker",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = TextPrimaryInk,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                val dotColor = when (pulseState) {
                    is MarketPulseState.Loaded -> StatusPositive
                    is MarketPulseState.Offline, is MarketPulseState.Error -> StatusError
                    else -> AccentMutedBlue
                }
                val statusText = when (val s = pulseState) {
                    is MarketPulseState.Loaded -> "LIVE ONLINE • UPDATED ${s.fetchedAtLabel.uppercase()}"
                    is MarketPulseState.Loading, MarketPulseState.Checking -> "CONNECTING TO LIVE FEEDS..."
                    is MarketPulseState.Offline -> "INTERNET OFF • TURN ON WI-FI OR DATA"
                    is MarketPulseState.Error -> "CONNECTION ISSUE • RETRY REQUIRED"
                }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(dotColor))
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                            color = dotColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

        when (val state = pulseState) {
            is MarketPulseState.Checking, is MarketPulseState.Loading -> {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .saharaCardSurface(RoundedCornerShape(16.dp))
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = AccentMutedBlue, trackColor = SurfaceSecondary)
                        Text(
                            text = "Fetching live AI, hiring & layoff signals...",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimaryInk,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            is MarketPulseState.Offline -> {
                item {
                    OfflineRequiredCard(
                        title = "Turn On Internet Connection",
                        message = state.reason,
                        onOpenSettings = openInternetSettings,
                        onRetry = { viewModel.refreshMarketPulse(context) }
                    )
                }
            }

            is MarketPulseState.Error -> {
                item {
                    OfflineRequiredCard(
                        title = "Unable to Reach Live News",
                        message = state.message,
                        onOpenSettings = openInternetSettings,
                        onRetry = { viewModel.refreshMarketPulse(context) }
                    )
                }
            }

            is MarketPulseState.Loaded -> {
                item {
                    var showBriefing by remember { mutableStateOf(false) }
                    com.example.ui.components.ExpandableDetailSection(
                        title = if (state.usedAiBriefing) "AI Signal Summary for $targetCareer" else "Market Summary",
                        expanded = showBriefing,
                        onToggle = { showBriefing = !showBriefing },
                        leadingIcon = if (state.usedAiBriefing) Icons.Outlined.AutoAwesome else Icons.Outlined.Public
                    ) {
                        Text(
                            text = state.briefing,
                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                            color = TextPrimaryInk
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MarketPulseCategory.entries.forEach { category ->
                            val count = if (category == MarketPulseCategory.ALL) {
                                state.items.size
                            } else {
                                state.items.count { it.category == category }
                            }
                            val selected = selectedCategory == category
                            Surface(
                                onClick = { selectedCategory = category },
                                shape = CircleShape,
                                color = if (selected) AccentMutedBlue else CardWhite,
                                border = BorderStroke(1.dp, if (selected) AccentMutedBlue else BorderHairline),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("pulse_cat_${category.name.lowercase()}")
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${category.label} ($count)",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                        ),
                                        color = if (selected) Color.White else TextSecondaryMutedSlate
                                    )
                                }
                            }
                        }
                    }
                }

                val filteredItems = if (selectedCategory == MarketPulseCategory.ALL) {
                    state.items
                } else {
                    state.items.filter { it.category == selectedCategory }
                }

                if (filteredItems.isEmpty()) {
                    item {
                        com.example.ui.components.ActionableEmptyStateCard(
                            icon = Icons.Outlined.Public,
                            title = "No matching stories",
                            description = "No live articles matched this category filter right now.",
                            actionLabel = "Show All Categories",
                            onAction = { selectedCategory = MarketPulseCategory.ALL }
                        )
                    }
                } else {
                    items(filteredItems, key = { it.id }) { article ->
                        MarketNewsCard(
                            article = article,
                            careerInsight = MarketPulseService.buildCareerSignalInsight(article, targetCareer),
                            onOpenArticle = {
                                try {
                                    val parsed = Uri.parse(article.url.trim())
                                    if (parsed.scheme.equals("https", ignoreCase = true)) {
                                        val intent = Intent(Intent.ACTION_VIEW, parsed).apply {
                                            addCategory(Intent.CATEGORY_BROWSABLE)
                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        }
                                        context.startActivity(intent)
                                    }
                                } catch (_: Exception) {
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OfflineRequiredCard(
    title: String,
    message: String,
    onOpenSettings: () -> Unit,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .saharaCardSurface(RoundedCornerShape(16.dp))
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(SurfaceSecondary)
                .border(BorderStroke(1.5.dp, StatusError), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Outlined.WifiOff, contentDescription = "Internet Required", tint = StatusError, modifier = Modifier.size(26.dp))
        }

        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
            color = TextPrimaryInk,
            textAlign = TextAlign.Center
        )

        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondaryMutedSlate,
            textAlign = TextAlign.Center
        )

        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(containerColor = AccentMutedBlue, contentColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp).testTag("pulse_retry_button")
        ) {
            Icon(Icons.Outlined.Refresh, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Check Internet & Retry", fontWeight = FontWeight.SemiBold, color = Color.White)
        }

        OutlinedButton(
            onClick = onOpenSettings,
            border = BorderStroke(1.dp, AccentMutedBlue),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp).testTag("pulse_open_settings_button")
        ) {
            Icon(Icons.Outlined.Settings, contentDescription = null, tint = AccentMutedBlue, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Open Internet Settings", color = AccentMutedBlue, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun MarketNewsCard(
    article: MarketNewsItem,
    careerInsight: String,
    onOpenArticle: () -> Unit
) {
    val badgeColor = when (article.category) {
        MarketPulseCategory.LAYOFFS -> StatusError
        MarketPulseCategory.AI -> AccentMutedBlue
        else -> StatusPositive
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .saharaCardSurface(RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .clickable { onOpenArticle() }
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = article.category.label.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                color = badgeColor,
                maxLines = 1,
                softWrap = false
            )

            Text(
                text = "${article.source} • ${article.publishedLabel}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondaryMutedSlate,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f)
            )
        }

        Text(
            text = article.title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold, lineHeight = 22.sp),
            color = TextPrimaryInk
        )

        Text(
            text = article.summary,
            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
            color = TextSecondaryMutedSlate,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )

        // "What This Means For Your Career" Callout
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(SurfaceSecondary)
                .border(BorderStroke(1.dp, BorderHairline), RoundedCornerShape(12.dp))
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(Icons.Outlined.Lightbulb, contentDescription = null, tint = StatusPositive, modifier = Modifier.size(16.dp))
            Text(
                text = careerInsight,
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
                color = StatusPositive
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Read Online",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = AccentMutedBlue
            )
            Spacer(Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                contentDescription = "Read Full Story",
                tint = AccentMutedBlue,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}
