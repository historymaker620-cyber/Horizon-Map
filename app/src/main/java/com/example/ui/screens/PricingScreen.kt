package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.EntitlementPlan
import com.example.data.LocalizedProductOffer
import com.example.data.MonetizationConfig
import com.example.data.SubscriptionTierManager
import com.example.ui.components.ExpandableDetailSection
import com.example.ui.modifiers.saharaCardSurface
import com.example.ui.theme.*
import com.example.ui.viewmodel.HorizonMapViewModel
import com.example.ui.viewmodel.Screen

@Composable
fun PricingScreen(
    viewModel: HorizonMapViewModel,
    onPurchaseProduct: (String) -> Unit,
    onRestorePurchases: () -> Unit,
    onClearBillingBanner: () -> Unit,
    modifier: Modifier = Modifier
) {
    val entitlement by viewModel.entitlementState.collectAsStateWithLifecycle()
    val billingSnapshot by viewModel.billingSnapshot.collectAsStateWithLifecycle()
    val monthlyUsage by viewModel.monthlyUsage.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    val normalizedQuota = monthlyUsage.normalizedForCurrentMonth()
    val annualOffer = billingSnapshot.offers[MonetizationConfig.ANNUAL_PRO_PRODUCT_ID]
    val monthlyOffer = billingSnapshot.offers[MonetizationConfig.MONTHLY_PRO_PRODUCT_ID]
    val reportOffer = billingSnapshot.offers[MonetizationConfig.CAREER_REPORT_ONE_TIME_PRODUCT_ID]
    val isBusy = billingSnapshot.isPurchaseInProgress

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = {
                    if (!viewModel.navigateBack()) viewModel.setScreen(Screen.Profile)
                },
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("pricing_back_button")
            ) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = AccentMutedBlue, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Back", color = AccentMutedBlue, fontWeight = FontWeight.SemiBold)
            }

            TextButton(
                onClick = onRestorePurchases,
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("pricing_restore_button")
            ) {
                Icon(Icons.Outlined.Refresh, contentDescription = "Restore Purchases", tint = StatusPositive, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Restore Purchases", color = StatusPositive, fontWeight = FontWeight.SemiBold)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "HORIZON MAP PLANS",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 1.4.sp),
                color = AccentMutedBlue
            )
            Text(
                text = "Unlock Deeper Career Intelligence",
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimaryInk
            )
            Text(
                text = "Discover your career path for free. Upgrade anytime through Google Play in your local Play Store currency.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondaryMutedSlate
            )
        }

        // Current Active Entitlement & Quota Summary
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .saharaCardSurface(RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CURRENT PLAN",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = TextSecondaryMutedSlate
                )
                Text(
                    text = entitlement.displayBadge,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (entitlement.hasAnyPaidUnlock) StatusPositive else TextPrimaryInk
                )
            }
            if (entitlement.statusDetail.isNotBlank()) {
                Text(entitlement.statusDetail, style = MaterialTheme.typography.bodySmall, color = TextSecondaryMutedSlate)
            } else {
                Text(
                    text = if (entitlement.hasProSubscription) {
                        "All Horizon Pro intelligence tools and unlimited analyses are unlocked."
                    } else {
                        "This month (${normalizedQuota.periodKey}): ${normalizedQuota.careerAnalysesUsed}/${MonetizationConfig.FREE_CAREER_ANALYSES_PER_MONTH} career analyses • ${normalizedQuota.aiAdvisorUsed}/${MonetizationConfig.FREE_AI_ADVISOR_REQUESTS_PER_MONTH} AI advisor • ${normalizedQuota.jobAnalysesUsed}/${MonetizationConfig.FREE_JOB_ANALYSES_PER_MONTH} job matches."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondaryMutedSlate
                )
            }
        }

        if (!billingSnapshot.bannerMessage.isNullOrBlank()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SurfaceSecondary)
                    .border(BorderStroke(1.5.dp, AccentMutedBlue), RoundedCornerShape(14.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = billingSnapshot.bannerMessage.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimaryInk,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onClearBillingBanner) {
                    Text("Dismiss", color = AccentMutedBlue, fontWeight = FontWeight.SemiBold)
                }
            }
        } else if (billingSnapshot.offers.isEmpty() && !billingSnapshot.lastCatalogError.isNullOrBlank()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardWhite)
                    .border(BorderStroke(1.dp, StatusError.copy(alpha = 0.80f)), RoundedCornerShape(14.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = billingSnapshot.lastCatalogError.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = StatusError
                )
                OutlinedButton(
                    onClick = onRestorePurchases,
                    border = BorderStroke(1.dp, AccentMutedBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Retry Google Play Pricing", color = AccentMutedBlue, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Pro Annual Card
        PricingPlanCard(
            title = "Horizon Pro Annual",
            subtitle = "Full AI coaching, unlimited analyses, resume rewrites & multi-role comparison.",
            badge = "BEST VALUE",
            accent = StatusPositive,
            offer = annualOffer,
            fallbackPriceLabel = "Localized annual price unavailable (Google Play unavailable)",
            features = SubscriptionTierManager.PRO_CAPABILITIES,
            isActivePlan = entitlement.plan == EntitlementPlan.PRO_ANNUAL && entitlement.hasProSubscription,
            buttonText = if (entitlement.plan == EntitlementPlan.PRO_ANNUAL && entitlement.hasProSubscription) "Active Annual Plan" else "Subscribe Annual via Google Play",
            enabled = !isBusy && !(entitlement.plan == EntitlementPlan.PRO_ANNUAL && entitlement.hasProSubscription),
            testTag = "pricing_subscribe_annual",
            onClick = { onPurchaseProduct(MonetizationConfig.ANNUAL_PRO_PRODUCT_ID) }
        )

        // Pro Monthly Card
        PricingPlanCard(
            title = "Horizon Pro Monthly",
            subtitle = "Flexible month-to-month access to every Pro career tool.",
            badge = "FLEXIBLE",
            accent = AccentMutedBlue,
            offer = monthlyOffer,
            fallbackPriceLabel = "Localized monthly price unavailable (Google Play unavailable)",
            features = SubscriptionTierManager.PRO_CAPABILITIES.take(4),
            isActivePlan = entitlement.plan == EntitlementPlan.PRO_MONTHLY && entitlement.hasProSubscription,
            buttonText = if (entitlement.plan == EntitlementPlan.PRO_MONTHLY && entitlement.hasProSubscription) "Active Monthly Plan" else "Subscribe Monthly via Google Play",
            enabled = !isBusy && !(entitlement.plan == EntitlementPlan.PRO_MONTHLY && entitlement.hasProSubscription),
            testTag = "pricing_subscribe_monthly",
            onClick = { onPurchaseProduct(MonetizationConfig.MONTHLY_PRO_PRODUCT_ID) }
        )

        // One-Time Career Intelligence Report Card
        PricingPlanCard(
            title = "Career Intelligence Report",
            subtitle = "One-time purchase to permanently unlock deep job match & career reports.",
            badge = "ONE-TIME UNLOCK",
            accent = AccentMutedBlue,
            offer = reportOffer,
            fallbackPriceLabel = "Localized one-time price unavailable (Google Play unavailable)",
            features = SubscriptionTierManager.CAREER_REPORT_CAPABILITIES,
            isActivePlan = entitlement.hasCareerReportAccess,
            buttonText = if (entitlement.hasCareerReportAccess) "Career Report Unlocked" else "Unlock One-Time Report",
            enabled = !isBusy && !entitlement.hasCareerReportAccess,
            testTag = "pricing_buy_report",
            onClick = { onPurchaseProduct(MonetizationConfig.CAREER_REPORT_ONE_TIME_PRODUCT_ID) }
        )

        // Free Tier Included Reference (Progressive Disclosure)
        var showFreeFeatures by remember { mutableStateOf(false) }
        ExpandableDetailSection(
            title = "What's already included for free",
            subtitle = "${SubscriptionTierManager.FREE_CAPABILITIES.size} core Horizon Map features at no cost",
            expanded = showFreeFeatures,
            onToggle = { showFreeFeatures = !showFreeFeatures }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SubscriptionTierManager.FREE_CAPABILITIES.forEach { cap ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Outlined.Check, contentDescription = null, tint = AccentMutedBlue, modifier = Modifier.size(16.dp))
                        Text(cap, style = MaterialTheme.typography.bodySmall, color = TextPrimaryInk)
                    }
                }
            }
        }

        // Billing & Cancellation Transparency
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(SurfaceSecondary)
                .border(BorderStroke(1.dp, BorderHairline), RoundedCornerShape(14.dp))
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(Icons.Outlined.VerifiedUser, contentDescription = null, tint = StatusPositive, modifier = Modifier.size(18.dp))
            Text(
                text = SubscriptionTierManager.GOOGLE_PLAY_BILLING_NOTICE,
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                color = TextSecondaryMutedSlate
            )
        }

        Spacer(modifier = Modifier.height(72.dp))
    }
}

@Composable
private fun PricingPlanCard(
    title: String,
    subtitle: String,
    badge: String,
    accent: Color,
    offer: LocalizedProductOffer?,
    fallbackPriceLabel: String,
    features: List<String>,
    isActivePlan: Boolean,
    buttonText: String,
    enabled: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .saharaCardSurface(RoundedCornerShape(16.dp))
            .border(
                BorderStroke(
                    width = if (isActivePlan) 1.5.dp else 1.dp,
                    color = if (isActivePlan) StatusPositive else BorderHairline
                ),
                RoundedCornerShape(16.dp)
            )
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimaryInk,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = if (isActivePlan) "ACTIVE" else badge,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = accent
            )
        }

        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondaryMutedSlate
        )

        val priceLine = offer?.formattedPrice?.let { price ->
            if (offer.billingPeriodLabel.isNotBlank()) "$price ${offer.billingPeriodLabel}" else price
        } ?: fallbackPriceLabel

        Text(
            text = priceLine,
            style = if (offer?.formattedPrice != null) {
                MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold)
            } else {
                MaterialTheme.typography.bodySmall
            },
            color = if (offer?.formattedPrice != null) TextPrimaryInk else StatusError
        )

        features.forEach { feature ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                Icon(Icons.Outlined.Check, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                Text(feature, style = MaterialTheme.typography.bodySmall, color = TextPrimaryInk)
            }
        }

        Button(
            onClick = onClick,
            enabled = enabled,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isActivePlan) SurfaceSecondary else AccentMutedBlue,
                contentColor = if (isActivePlan) StatusPositive else Color.White,
                disabledContainerColor = SurfaceSecondary,
                disabledContentColor = if (isActivePlan) StatusPositive else DisabledControl
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 50.dp)
                .testTag(testTag)
        ) {
            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text(buttonText, fontWeight = FontWeight.SemiBold)
        }
    }
}
