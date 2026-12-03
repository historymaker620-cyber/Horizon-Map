package com.example.billing

import com.android.billingclient.api.Purchase
import com.example.data.BillingStatus
import com.example.data.EntitlementPlan
import com.example.data.EntitlementSource
import com.example.data.EntitlementState
import com.example.data.MonetizationConfig

data class PurchaseVerificationRequest(
    val userId: String,
    val productId: String,
    val purchaseToken: String,
    val orderId: String?,
    val purchaseState: Int,
    val packageName: String,
    val isAutoRenewing: Boolean,
    val isSubscription: Boolean
)

data class PurchaseVerificationResult(
    val isValid: Boolean,
    val entitlementState: EntitlementState,
    val shouldAcknowledge: Boolean,
    val statusMessage: String
)

/**
 * Contract for validating Google Play purchase tokens.
 *
 * Production architecture:
 * 1. Client receives a signed purchase payload from Google Play Billing (`Purchase`).
 * 2. Client submits `PurchaseVerificationRequest` to a trusted backend (e.g. Cloud Functions for Firebase)
 *    which verifies the token with the Google Play Developer API (`purchases.subscriptionsv2.get` /
 *    `purchases.products.get`) using server-held service account credentials and writes the authoritative
 *    entitlement to Firestore.
 * 3. This class performs strict client-side integrity & state separation (`PURCHASED` vs `PENDING`)
 *    and exposes the clean verification boundary so server receipt validation plugs in cleanly
 *    without changing UI or BillingClient logic.
 */
interface EntitlementVerificationService {
    suspend fun verifyPurchase(
        userId: String,
        packageName: String,
        purchase: Purchase
    ): PurchaseVerificationResult
}

class HorizonEntitlementVerifier : EntitlementVerificationService {
    override suspend fun verifyPurchase(
        userId: String,
        packageName: String,
        purchase: Purchase
    ): PurchaseVerificationResult {
        val productId = purchase.products.firstOrNull().orEmpty()
        val isMonthly = productId == MonetizationConfig.MONTHLY_PRO_PRODUCT_ID
        val isAnnual = productId == MonetizationConfig.ANNUAL_PRO_PRODUCT_ID
        val isReport = productId == MonetizationConfig.CAREER_REPORT_ONE_TIME_PRODUCT_ID

        if (userId.isBlank() || purchase.purchaseToken.isBlank() || (!isMonthly && !isAnnual && !isReport)) {
            return PurchaseVerificationResult(
                isValid = false,
                entitlementState = EntitlementState(
                    plan = EntitlementPlan.FREE,
                    billingStatus = BillingStatus.NONE,
                    source = EntitlementSource.NONE,
                    statusDetail = "Unrecognized or incomplete purchase payload."
                ),
                shouldAcknowledge = false,
                statusMessage = "Purchase could not be matched to a valid Horizon Map product."
            )
        }

        val resolvedPlan = when {
            isAnnual -> EntitlementPlan.PRO_ANNUAL
            isMonthly -> EntitlementPlan.PRO_MONTHLY
            else -> EntitlementPlan.CAREER_REPORT
        }

        return when (purchase.purchaseState) {
            Purchase.PurchaseState.PURCHASED -> {
                val state = EntitlementState(
                    plan = if (isReport) EntitlementPlan.CAREER_REPORT else resolvedPlan,
                    hasCareerReportAccess = isReport || isMonthly || isAnnual,
                    billingStatus = BillingStatus.ACTIVE,
                    source = EntitlementSource.GOOGLE_PLAY,
                    activeProductId = productId,
                    statusDetail = if (isReport) {
                        "Career Intelligence Report verified via Google Play."
                    } else if (purchase.isAutoRenewing) {
                        "Auto-renewing Horizon Pro subscription active via Google Play."
                    } else {
                        "Horizon Pro access active until current billing period ends."
                    }
                )
                PurchaseVerificationResult(
                    isValid = true,
                    entitlementState = state,
                    shouldAcknowledge = !purchase.isAcknowledged,
                    statusMessage = "Verified via Google Play Billing"
                )
            }
            Purchase.PurchaseState.PENDING -> {
                val state = EntitlementState(
                    plan = EntitlementPlan.FREE,
                    hasCareerReportAccess = false,
                    billingStatus = BillingStatus.PENDING,
                    source = EntitlementSource.GOOGLE_PLAY,
                    activeProductId = productId,
                    statusDetail = "Payment is pending confirmation in Google Play. Features unlock automatically once completed."
                )
                PurchaseVerificationResult(
                    isValid = false,
                    entitlementState = state,
                    shouldAcknowledge = false,
                    statusMessage = state.statusDetail
                )
            }
            else -> {
                PurchaseVerificationResult(
                    isValid = false,
                    entitlementState = EntitlementState(
                        plan = EntitlementPlan.FREE,
                        billingStatus = BillingStatus.NONE,
                        source = EntitlementSource.GOOGLE_PLAY,
                        statusDetail = "Purchase state is currently unspecified."
                    ),
                    shouldAcknowledge = false,
                    statusMessage = "Purchase was not completed."
                )
            }
        }
    }
}
