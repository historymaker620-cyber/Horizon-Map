package com.example.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class EntitlementPlan(val key: String, val label: String) {
    FREE("FREE", "Horizon Free"),
    PRO_MONTHLY("PRO_MONTHLY", "Horizon Pro Monthly"),
    PRO_ANNUAL("PRO_ANNUAL", "Horizon Pro Annual"),
    CAREER_REPORT("CAREER_REPORT", "Career Intelligence Report");

    val isProSubscription: Boolean
        get() = this == PRO_MONTHLY || this == PRO_ANNUAL

    val firestorePlanKey: String
        get() = when (this) {
            PRO_MONTHLY -> "PRO_MONTHLY"
            PRO_ANNUAL -> "PRO_ANNUAL"
            else -> "FREE"
        }

    companion object {
        fun fromString(raw: String?, hasCareerReportAccess: Boolean = false): EntitlementPlan {
            val matched = entries.firstOrNull { it.key.equals(raw?.trim(), ignoreCase = true) }
            return when {
                matched != null && matched != FREE -> matched
                hasCareerReportAccess -> CAREER_REPORT
                else -> FREE
            }
        }
    }
}

enum class BillingStatus(val key: String, val label: String) {
    NONE("NONE", "Free Plan"),
    ACTIVE("ACTIVE", "Active"),
    PENDING("PENDING", "Payment Pending"),
    RESTORED("RESTORED", "Restored"),
    EXPIRED("EXPIRED", "Expired"),
    UNAVAILABLE("UNAVAILABLE", "Play Store Unavailable"),
    ERROR("ERROR", "Billing Error");

    companion object {
        fun fromString(raw: String?): BillingStatus {
            return entries.firstOrNull { it.key.equals(raw?.trim(), ignoreCase = true) } ?: NONE
        }
    }
}

enum class EntitlementSource(val key: String) {
    NONE("NONE"),
    GOOGLE_PLAY("GOOGLE_PLAY"),
    BACKEND_VERIFIED("BACKEND_VERIFIED");

    companion object {
        fun fromString(raw: String?): EntitlementSource {
            return entries.firstOrNull { it.key.equals(raw?.trim(), ignoreCase = true) } ?: NONE
        }
    }
}

enum class GatedFeature(
    val title: String,
    val subtitle: String,
    val proBenefit: String,
    val supportsOneTimeReport: Boolean = false
) {
    CAREER_ANALYSIS_QUOTA(
        title = "Monthly Skill Gap Limit Reached",
        subtitle = "You have used your 3 free full career analyses for this month.",
        proBenefit = "Horizon Pro unlocks unlimited full Skill Gap, Career Discovery, and Deep Gap Reasoning analyses."
    ),
    AI_ADVISOR_QUOTA(
        title = "Monthly AI Advisor & Interview Limit Reached",
        subtitle = "You have used your 5 free AI Advisor & Mock Interview requests this month.",
        proBenefit = "Horizon Pro unlocks unlimited Ask Horizon guidance and full multi-turn Mock Technical Interviews."
    ),
    JOB_ANALYSIS_QUOTA(
        title = "Monthly Job Description Limit Reached",
        subtitle = "You have used your 1 free Job Description match this month.",
        proBenefit = "Horizon Pro unlocks unlimited JD alignment scoring, tailored prep plans, and readiness checks.",
        supportsOneTimeReport = true
    ),
    COMPARE_CAREERS(
        title = "Side-by-Side Career Comparison",
        subtitle = "Compare two technical career paths across skill overlap, transition difficulty, prep range, and market posture.",
        proBenefit = "Unlock interactive Compare Careers intelligence with Horizon Pro."
    ),
    APPLICATION_READINESS(
        title = "Am I Ready to Apply? Check",
        subtitle = "Evaluate your live readiness signal, strongest proof area, biggest blocker gap, and next action before applying.",
        proBenefit = "Unlock unlimited Application Readiness checks with Horizon Pro or the one-time Career Intelligence Report.",
        supportsOneTimeReport = true
    ),
    GOAL_SIMULATOR(
        title = "Career Goal Impact Simulator",
        subtitle = "Preview how learning specific skills could move your internal Readiness Score and unlock Roadmap milestones.",
        proBenefit = "Simulate unlimited upskilling scenarios with Horizon Pro."
    ),
    DEEP_SKILL_GAP(
        title = "Deep Skill Gap Intelligence",
        subtitle = "Reveal priority rationale, prerequisites, difficulty tiers, and sequence dependencies for every missing skill.",
        proBenefit = "Unlock full gap explanations with Horizon Pro or the Career Intelligence Report.",
        supportsOneTimeReport = true
    ),
    DYNAMIC_ROADMAP(
        title = "Dynamic Roadmap Optimization",
        subtitle = "Automatically compress already-mastered verified steps and surface Pro-optimized milestone sequencing.",
        proBenefit = "Unlock Dynamic Personalized Roadmap optimization with Horizon Pro."
    ),
    RESUME_INTELLIGENCE(
        title = "Full Career Intelligence Report",
        subtitle = "Get full resume & gap intelligence, bullet optimization, and application readiness evaluation.",
        proBenefit = "Available with Horizon Pro subscriptions or the one-time Career Intelligence Report.",
        supportsOneTimeReport = true
    ),
    WEEKLY_CHECK_IN(
        title = "Weekly Horizon Progress Check-In",
        subtitle = "Track weekly readiness deltas, skill velocity, and automated progress timeline insights.",
        proBenefit = "Unlock automated Weekly Horizon Updates & full progress trends with Horizon Pro."
    )
}

object MonetizationConfig {
    // Master toggle: true = all features unlocked free; flip to false to re-enable Google Play billing & quotas
    const val FREE_FULL_ACCESS_MODE = true

    // Configurable Google Play Console Product IDs
    const val MONTHLY_PRO_PRODUCT_ID = "horizon_pro_monthly"
    const val ANNUAL_PRO_PRODUCT_ID = "horizon_pro_annual"
    const val CAREER_REPORT_ONE_TIME_PRODUCT_ID = "horizon_career_intelligence_report"

    // Configurable Monthly Free Limits
    const val FREE_CAREER_ANALYSES_PER_MONTH = 3
    const val FREE_AI_ADVISOR_REQUESTS_PER_MONTH = 5
    const val FREE_JOB_ANALYSES_PER_MONTH = 1

    // Server verification endpoint pattern (backend validates Play Developer API receipt + writes Firestore entitlement)
    const val VERIFICATION_ARCHITECTURE_MODE = "GOOGLE_PLAY_PLUS_BACKEND_CONTRACT"

    val SUBSCRIPTION_PRODUCT_IDS = listOf(
        MONTHLY_PRO_PRODUCT_ID,
        ANNUAL_PRO_PRODUCT_ID
    )

    val INAPP_PRODUCT_IDS = listOf(
        CAREER_REPORT_ONE_TIME_PRODUCT_ID
    )
}

data class LocalizedProductOffer(
    val productId: String,
    val title: String,
    val description: String,
    val formattedPrice: String?,
    val priceAmountMicros: Long = 0L,
    val priceCurrencyCode: String = "",
    val billingPeriodLabel: String = "",
    val offerToken: String? = null,
    val isSubscription: Boolean = true,
    val isAvailableInPlay: Boolean = false
)

data class MonthlyUsageQuota(
    val periodKey: String = currentPeriodKey(),
    val careerAnalysesUsed: Int = 0,
    val aiAdvisorUsed: Int = 0,
    val jobAnalysesUsed: Int = 0
) {
    fun normalizedForCurrentMonth(nowKey: String = currentPeriodKey()): MonthlyUsageQuota {
        return if (periodKey == nowKey) {
            this
        } else {
            MonthlyUsageQuota(
                periodKey = nowKey,
                careerAnalysesUsed = 0,
                aiAdvisorUsed = 0,
                jobAnalysesUsed = 0
            )
        }
    }

    fun remainingCareerAnalyses(
        hasPro: Boolean,
        nowKey: String = currentPeriodKey(),
        enforceLimits: Boolean = !MonetizationConfig.FREE_FULL_ACCESS_MODE
    ): Int {
        if (!enforceLimits || hasPro) return Int.MAX_VALUE
        val current = normalizedForCurrentMonth(nowKey)
        return (MonetizationConfig.FREE_CAREER_ANALYSES_PER_MONTH - current.careerAnalysesUsed).coerceAtLeast(0)
    }

    fun remainingAiAdvisorRequests(
        hasPro: Boolean,
        nowKey: String = currentPeriodKey(),
        enforceLimits: Boolean = !MonetizationConfig.FREE_FULL_ACCESS_MODE
    ): Int {
        if (!enforceLimits || hasPro) return Int.MAX_VALUE
        val current = normalizedForCurrentMonth(nowKey)
        return (MonetizationConfig.FREE_AI_ADVISOR_REQUESTS_PER_MONTH - current.aiAdvisorUsed).coerceAtLeast(0)
    }

    fun remainingJobAnalyses(
        hasPro: Boolean,
        nowKey: String = currentPeriodKey(),
        enforceLimits: Boolean = !MonetizationConfig.FREE_FULL_ACCESS_MODE
    ): Int {
        if (!enforceLimits || hasPro) return Int.MAX_VALUE
        val current = normalizedForCurrentMonth(nowKey)
        return (MonetizationConfig.FREE_JOB_ANALYSES_PER_MONTH - current.jobAnalysesUsed).coerceAtLeast(0)
    }

    fun incrementCareerAnalysis(nowKey: String = currentPeriodKey()): MonthlyUsageQuota {
        val current = normalizedForCurrentMonth(nowKey)
        return current.copy(careerAnalysesUsed = current.careerAnalysesUsed + 1)
    }

    fun incrementAiAdvisor(nowKey: String = currentPeriodKey()): MonthlyUsageQuota {
        val current = normalizedForCurrentMonth(nowKey)
        return current.copy(aiAdvisorUsed = current.aiAdvisorUsed + 1)
    }

    fun incrementJobAnalysis(nowKey: String = currentPeriodKey()): MonthlyUsageQuota {
        val current = normalizedForCurrentMonth(nowKey)
        return current.copy(jobAnalysesUsed = current.jobAnalysesUsed + 1)
    }

    companion object {
        fun currentPeriodKey(date: Date = Date()): String {
            return SimpleDateFormat("yyyy-MM", Locale.US).format(date)
        }
    }
}

data class EntitlementState(
    val plan: EntitlementPlan = EntitlementPlan.FREE,
    val hasCareerReportAccess: Boolean = false,
    val billingStatus: BillingStatus = BillingStatus.NONE,
    val source: EntitlementSource = EntitlementSource.NONE,
    val activeProductId: String? = null,
    val statusDetail: String = ""
) {
    val hasProSubscription: Boolean
        get() = plan.isProSubscription && billingStatus == BillingStatus.ACTIVE

    val effectiveSubscriptionTier: SubscriptionTier
        get() = if (hasProSubscription) SubscriptionTier.PRO else SubscriptionTier.FREE

    val hasAnyPaidUnlock: Boolean
        get() = hasProSubscription || hasCareerReportAccess

    val displayBadge: String
        get() = when {
            plan == EntitlementPlan.PRO_ANNUAL && billingStatus == BillingStatus.ACTIVE -> "PRO ANNUAL"
            plan == EntitlementPlan.PRO_MONTHLY && billingStatus == BillingStatus.ACTIVE -> "PRO MONTHLY"
            billingStatus == BillingStatus.PENDING -> "PENDING"
            hasCareerReportAccess -> "REPORT UNLOCKED"
            else -> "FREE PLAN"
        }
}

data class TierFeatureAccess(
    val tier: SubscriptionTier,
    val entitlement: EntitlementState = EntitlementState(),
    val freeMonthlyAnalysesLimit: Int = MonetizationConfig.FREE_CAREER_ANALYSES_PER_MONTH,
    val freeMonthlyAdvisorLimit: Int = MonetizationConfig.FREE_AI_ADVISOR_REQUESTS_PER_MONTH,
    val freeMonthlyJobAnalysesLimit: Int = MonetizationConfig.FREE_JOB_ANALYSES_PER_MONTH,
    val isPro: Boolean = entitlement.hasProSubscription,
    val hasCareerReport: Boolean = entitlement.hasCareerReportAccess || entitlement.hasProSubscription,
    val canCompareCareers: Boolean = entitlement.hasProSubscription,
    val canRunApplicationReadiness: Boolean = entitlement.hasProSubscription || entitlement.hasCareerReportAccess,
    val canSimulateGoals: Boolean = entitlement.hasProSubscription,
    val canViewDeepSkillGaps: Boolean = entitlement.hasProSubscription || entitlement.hasCareerReportAccess,
    val canOptimizeDynamicRoadmap: Boolean = entitlement.hasProSubscription,
    val canViewWeeklyHorizonUpdate: Boolean = entitlement.hasProSubscription
)

object SubscriptionTierManager {
    fun getAccess(
        entitlement: EntitlementState,
        legacyTier: SubscriptionTier = SubscriptionTier.FREE,
        enforcePaywallGates: Boolean = !MonetizationConfig.FREE_FULL_ACCESS_MODE
    ): TierFeatureAccess {
        if (!enforcePaywallGates) {
            return TierFeatureAccess(
                tier = SubscriptionTier.PRO,
                entitlement = entitlement,
                freeMonthlyAnalysesLimit = Int.MAX_VALUE,
                freeMonthlyAdvisorLimit = Int.MAX_VALUE,
                freeMonthlyJobAnalysesLimit = Int.MAX_VALUE,
                isPro = true,
                hasCareerReport = true,
                canCompareCareers = true,
                canRunApplicationReadiness = true,
                canSimulateGoals = true,
                canViewDeepSkillGaps = true,
                canOptimizeDynamicRoadmap = true,
                canViewWeeklyHorizonUpdate = true
            )
        }
        val resolvedPro = entitlement.hasProSubscription ||
            (legacyTier == SubscriptionTier.PRO && entitlement.source != EntitlementSource.NONE && entitlement.billingStatus == BillingStatus.ACTIVE)
        val hasReport = resolvedPro || entitlement.hasCareerReportAccess
        return TierFeatureAccess(
            tier = if (resolvedPro) SubscriptionTier.PRO else SubscriptionTier.FREE,
            entitlement = entitlement,
            freeMonthlyAnalysesLimit = if (resolvedPro) Int.MAX_VALUE else MonetizationConfig.FREE_CAREER_ANALYSES_PER_MONTH,
            freeMonthlyAdvisorLimit = if (resolvedPro) Int.MAX_VALUE else MonetizationConfig.FREE_AI_ADVISOR_REQUESTS_PER_MONTH,
            freeMonthlyJobAnalysesLimit = if (resolvedPro) Int.MAX_VALUE else MonetizationConfig.FREE_JOB_ANALYSES_PER_MONTH,
            isPro = resolvedPro,
            hasCareerReport = hasReport,
            canCompareCareers = resolvedPro,
            canRunApplicationReadiness = hasReport,
            canSimulateGoals = resolvedPro,
            canViewDeepSkillGaps = hasReport,
            canOptimizeDynamicRoadmap = resolvedPro,
            canViewWeeklyHorizonUpdate = resolvedPro
        )
    }

    fun getAccess(
        tier: SubscriptionTier,
        enforcePaywallGates: Boolean = !MonetizationConfig.FREE_FULL_ACCESS_MODE
    ): TierFeatureAccess {
        val syntheticEntitlement = if (tier == SubscriptionTier.PRO) {
            EntitlementState(
                plan = EntitlementPlan.PRO_MONTHLY,
                hasCareerReportAccess = true,
                billingStatus = BillingStatus.ACTIVE,
                source = EntitlementSource.GOOGLE_PLAY
            )
        } else {
            EntitlementState()
        }
        return getAccess(syntheticEntitlement, tier, enforcePaywallGates)
    }

    val FREE_CAPABILITIES = listOf(
        "Atlas Career Command Center, Readiness Score & Skill Quizzes",
        "Basic Skill Gap Analysis (up to ${MonetizationConfig.FREE_CAREER_ANALYSES_PER_MONTH} full runs / month)",
        "What Careers Suit Me? discovery & Basic Career Roadmap",
        "Explorer Profile, Application Tracker & Market Oasis preview",
        "${MonetizationConfig.FREE_AI_ADVISOR_REQUESTS_PER_MONTH} AI Advisor / Mock Interview messages & ${MonetizationConfig.FREE_JOB_ANALYSES_PER_MONTH} JD match / month"
    )

    val PRO_CAPABILITIES = listOf(
        "Unlimited Full Career Analyses, AI Advisor & Mock Technical Interviews",
        "Unlimited Job Description Matching & Quantified Resume Bullet Rewriter",
        "Side-by-Side Compare Careers & \"Am I Ready to Apply?\" Signal Check",
        "Career Goal Impact Simulator & Deep Skill Gap Prerequisites Matrix",
        "Dynamic Roadmap Optimization, Weekly Horizon Updates & Progress History"
    )

    val CAREER_REPORT_CAPABILITIES = listOf(
        "One-Time Career Intelligence Report & Deep Skill Gap Explanations",
        "Resume Intelligence Diagnostics & Role-Tailored Improvement Plan",
        "Permanent Access to Application Readiness Evaluation for your profile"
    )

    const val GOOGLE_PLAY_BILLING_NOTICE =
        "Subscriptions and one-time purchases are processed securely through Google Play Billing using your Google Play region's currency. Manage or cancel anytime in Google Play Store."
}
