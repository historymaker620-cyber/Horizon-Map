package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.billing.BillingSnapshot
import com.example.data.GatedFeature
import com.example.data.LocalizedProductOffer
import com.example.data.MonetizationConfig
import com.example.data.SubscriptionTierManager
import com.example.ui.modifiers.saharaCardSurface
import com.example.ui.theme.*

@Composable
fun UpgradePaywallDialog(
    feature: GatedFeature,
    billingSnapshot: BillingSnapshot,
    onDismiss: () -> Unit,
    onPurchaseProduct: (String) -> Unit,
    onViewFullPlans: () -> Unit,
    onRestorePurchases: () -> Unit
) {
    val annualOffer = billingSnapshot.offers[MonetizationConfig.ANNUAL_PRO_PRODUCT_ID]
    val monthlyOffer = billingSnapshot.offers[MonetizationConfig.MONTHLY_PRO_PRODUCT_ID]
    val reportOffer = billingSnapshot.offers[MonetizationConfig.CAREER_REPORT_ONE_TIME_PRODUCT_ID]
    val isBusy = billingSnapshot.isPurchaseInProgress || billingSnapshot.isLoadingCatalog

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .saharaCardSurface(RoundedCornerShape(18.dp))
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
                .testTag("upgrade_paywall_dialog"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(SurfaceSecondary)
                        .border(BorderStroke(1.dp, BorderHairline), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LockOpen,
                        contentDescription = "Unlock Horizon Pro",
                        tint = AccentMutedBlue,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "HORIZON PRO",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.sp
                        ),
                        color = AccentMutedBlue
                    )
                    Text(
                        text = feature.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = TextPrimaryInk
                    )
                }
            }

            Text(
                text = feature.subtitle,
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                color = TextSecondaryMutedSlate
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SurfaceSecondary)
                    .border(BorderStroke(1.dp, BorderHairline), RoundedCornerShape(14.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = feature.proBenefit,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimaryInk
                )
                SubscriptionTierManager.PRO_CAPABILITIES.take(3).forEach { benefit ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Check,
                            contentDescription = null,
                            tint = StatusPositive,
                            modifier = Modifier.size(14.dp).padding(top = 2.dp)
                        )
                        Text(
                            text = benefit,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondaryMutedSlate
                        )
                    }
                }
            }

            if (!billingSnapshot.bannerMessage.isNullOrBlank()) {
                Text(
                    text = billingSnapshot.bannerMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = AccentMutedBlue
                )
            } else if (billingSnapshot.offers.isEmpty() && !billingSnapshot.lastCatalogError.isNullOrBlank()) {
                Text(
                    text = billingSnapshot.lastCatalogError,
                    style = MaterialTheme.typography.bodySmall,
                    color = StatusError
                )
            }

            PlanOptionButton(
                title = "Horizon Pro Annual",
                badge = "BEST VALUE",
                offer = annualOffer,
                isPrimary = true,
                enabled = !isBusy,
                testTag = "paywall_buy_annual",
                onClick = { onPurchaseProduct(MonetizationConfig.ANNUAL_PRO_PRODUCT_ID) }
            )

            PlanOptionButton(
                title = "Horizon Pro Monthly",
                badge = null,
                offer = monthlyOffer,
                isPrimary = false,
                enabled = !isBusy,
                testTag = "paywall_buy_monthly",
                onClick = { onPurchaseProduct(MonetizationConfig.MONTHLY_PRO_PRODUCT_ID) }
            )

            if (feature.supportsOneTimeReport) {
                PlanOptionButton(
                    title = "Career Intelligence Report (One-Time)",
                    badge = "NO SUBSCRIPTION",
                    offer = reportOffer,
                    isPrimary = false,
                    enabled = !isBusy,
                    testTag = "paywall_buy_report",
                    onClick = { onPurchaseProduct(MonetizationConfig.CAREER_REPORT_ONE_TIME_PRODUCT_ID) }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onViewFullPlans,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Compare All Plans", color = AccentMutedBlue, fontWeight = FontWeight.SemiBold)
                }

                TextButton(
                    onClick = onRestorePurchases,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Icon(Icons.Outlined.Refresh, contentDescription = null, tint = TextSecondaryMutedSlate, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Restore", color = TextSecondaryMutedSlate, fontWeight = FontWeight.Medium)
                }
            }

            Text(
                text = SubscriptionTierManager.GOOGLE_PLAY_BILLING_NOTICE,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                color = TextSecondaryMutedSlate
            )

            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("paywall_dismiss_button")
            ) {
                Text("Continue on Free Plan", color = TextSecondaryMutedSlate)
            }
        }
    }
}

@Composable
private fun PlanOptionButton(
    title: String,
    badge: String?,
    offer: LocalizedProductOffer?,
    isPrimary: Boolean,
    enabled: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val priceDisplay = offer?.formattedPrice?.let { price ->
        if (offer.billingPeriodLabel.isNotBlank()) "$price • ${offer.billingPeriodLabel}" else price
    } ?: "Localized Play price unavailable"

    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        color = if (isPrimary) CardWhite else SurfaceSecondary,
        border = BorderStroke(
            width = if (isPrimary) 1.5.dp else 1.dp,
            color = if (!enabled) DisabledControl else if (isPrimary) AccentMutedBlue else BorderHairline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = if (enabled) TextPrimaryInk else DisabledControl
                    )
                    if (badge != null) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = StatusPositive
                        )
                    }
                }
                Text(
                    text = priceDisplay,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (offer?.isAvailableInPlay == true) StatusPositive else TextSecondaryMutedSlate
                )
            }
            Icon(
                imageVector = Icons.Outlined.AutoAwesome,
                contentDescription = title,
                tint = if (!enabled) DisabledControl else if (isPrimary) AccentMutedBlue else TextSecondaryMutedSlate,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
