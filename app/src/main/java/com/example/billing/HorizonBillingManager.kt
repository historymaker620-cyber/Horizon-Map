package com.example.billing

import android.app.Activity
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.example.data.BillingStatus
import com.example.data.EntitlementPlan
import com.example.data.EntitlementSource
import com.example.data.EntitlementState
import com.example.data.LocalizedProductOffer
import com.example.data.MonetizationConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class BillingConnectionStatus {
    IDLE,
    CONNECTING,
    CONNECTED,
    UNAVAILABLE,
    OFFLINE
}

data class BillingSnapshot(
    val connectionStatus: BillingConnectionStatus = BillingConnectionStatus.IDLE,
    val isLoadingCatalog: Boolean = false,
    val isPurchaseInProgress: Boolean = false,
    val offers: Map<String, LocalizedProductOffer> = emptyMap(),
    val verifiedEntitlement: EntitlementState? = null,
    val didCompletePurchaseQuery: Boolean = false,
    val hasActivePlaySubscription: Boolean = false,
    val hasPlayReportPurchase: Boolean = false,
    val bannerMessage: String? = null,
    val lastCatalogError: String? = null
)

class HorizonBillingManager(
    context: Context,
    private val userId: String,
    private val verifier: EntitlementVerificationService = HorizonEntitlementVerifier()
) : PurchasesUpdatedListener {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _snapshot = MutableStateFlow(BillingSnapshot())
    val snapshot: StateFlow<BillingSnapshot> = _snapshot.asStateFlow()

    private val productDetailsCache = mutableMapOf<String, ProductDetails>()

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build()
        )
        .build()

    fun startConnectionAndSync() {
        if (!isNetworkAvailable()) {
            _snapshot.value = _snapshot.value.copy(
                connectionStatus = BillingConnectionStatus.OFFLINE,
                isLoadingCatalog = false,
                lastCatalogError = "Offline — connect to internet to retrieve localized Google Play pricing."
            )
            return
        }

        if (billingClient.isReady) {
            queryCatalogAndRestore()
            return
        }

        if (_snapshot.value.connectionStatus == BillingConnectionStatus.CONNECTING) return

        _snapshot.value = _snapshot.value.copy(
            connectionStatus = BillingConnectionStatus.CONNECTING,
            isLoadingCatalog = true,
            lastCatalogError = null
        )

        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    _snapshot.value = _snapshot.value.copy(
                        connectionStatus = BillingConnectionStatus.CONNECTED,
                        lastCatalogError = null
                    )
                    queryCatalogAndRestore()
                } else {
                    Log.w(TAG, "Billing setup unavailable (${billingResult.responseCode}): ${billingResult.debugMessage}")
                    _snapshot.value = _snapshot.value.copy(
                        connectionStatus = BillingConnectionStatus.UNAVAILABLE,
                        isLoadingCatalog = false,
                        lastCatalogError = mapBillingError(
                            billingResult,
                            fallback = "Google Play Billing is unavailable on this device. Localized prices cannot be displayed right now."
                        )
                    )
                }
            }

            override fun onBillingServiceDisconnected() {
                _snapshot.value = _snapshot.value.copy(
                    connectionStatus = BillingConnectionStatus.IDLE
                )
            }
        })
    }

    fun refreshPurchasesAndCatalog(explicitUserRestore: Boolean = false) {
        if (!isNetworkAvailable()) {
            _snapshot.value = _snapshot.value.copy(
                connectionStatus = BillingConnectionStatus.OFFLINE,
                bannerMessage = if (explicitUserRestore) {
                    "You are offline. Reconnect to the internet to restore Google Play purchases."
                } else {
                    _snapshot.value.bannerMessage
                }
            )
            return
        }
        if (!billingClient.isReady) {
            if (explicitUserRestore) {
                _snapshot.value = _snapshot.value.copy(
                    bannerMessage = "Connecting to Google Play to check your purchases..."
                )
            }
            startConnectionAndSync()
            return
        }
        queryCatalogAndRestore(explicitUserRestore = explicitUserRestore)
    }

    fun launchPurchase(activity: Activity?, productId: String) {
        if (activity == null) {
            _snapshot.value = _snapshot.value.copy(
                bannerMessage = "Unable to open Google Play Billing without an active screen."
            )
            return
        }
        if (!isNetworkAvailable()) {
            _snapshot.value = _snapshot.value.copy(
                bannerMessage = "Internet connection required to complete a Google Play purchase."
            )
            return
        }
        if (!billingClient.isReady) {
            _snapshot.value = _snapshot.value.copy(
                bannerMessage = "Google Play Billing is currently unavailable on this device."
            )
            startConnectionAndSync()
            return
        }

        val details = productDetailsCache[productId]
        if (details == null) {
            _snapshot.value = _snapshot.value.copy(
                bannerMessage = "Localized pricing for this plan could not be loaded from Google Play yet. Tap Refresh Plans to retry."
            )
            queryCatalogAndRestore()
            return
        }

        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)

        if (details.productType == BillingClient.ProductType.SUBS) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken.isNullOrBlank()) {
                _snapshot.value = _snapshot.value.copy(
                    bannerMessage = "No active Google Play subscription offer found for this region."
                )
                return
            }
            productParamsBuilder.setOfferToken(offerToken)
        }

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()

        _snapshot.value = _snapshot.value.copy(
            isPurchaseInProgress = true,
            bannerMessage = null
        )

        val result = billingClient.launchBillingFlow(activity, flowParams)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            _snapshot.value = _snapshot.value.copy(
                isPurchaseInProgress = false,
                bannerMessage = mapBillingError(result, "Could not start Google Play checkout.")
            )
        }
    }

    fun clearBanner() {
        _snapshot.value = _snapshot.value.copy(bannerMessage = null)
    }

    fun endConnection() {
        runCatching { billingClient.endConnection() }
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: MutableList<Purchase>?) {
        _snapshot.value = _snapshot.value.copy(isPurchaseInProgress = false)
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (purchases.isNullOrEmpty()) {
                    queryExistingPurchases(explicitUserRestore = false)
                } else {
                    scope.launch {
                        processPurchases(purchases, fromRestore = false)
                    }
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _snapshot.value = _snapshot.value.copy(
                    bannerMessage = "Purchase cancelled. You can continue using Horizon Map Free anytime."
                )
            }
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                _snapshot.value = _snapshot.value.copy(
                    bannerMessage = "You already own this product on Google Play. Restoring your access..."
                )
                queryExistingPurchases(explicitUserRestore = true)
            }
            BillingClient.BillingResponseCode.SERVICE_UNAVAILABLE,
            BillingClient.BillingResponseCode.NETWORK_ERROR -> {
                _snapshot.value = _snapshot.value.copy(
                    bannerMessage = "Google Play could not be reached. Please check your internet connection and retry."
                )
            }
            else -> {
                _snapshot.value = _snapshot.value.copy(
                    bannerMessage = mapBillingError(billingResult, "Purchase could not be completed.")
                )
            }
        }
    }

    private fun queryCatalogAndRestore(explicitUserRestore: Boolean = false) {
        _snapshot.value = _snapshot.value.copy(isLoadingCatalog = true, lastCatalogError = null)
        queryProductDetails(BillingClient.ProductType.SUBS, MonetizationConfig.SUBSCRIPTION_PRODUCT_IDS) {
            queryProductDetails(BillingClient.ProductType.INAPP, MonetizationConfig.INAPP_PRODUCT_IDS) {
                _snapshot.value = _snapshot.value.copy(isLoadingCatalog = false)
                queryExistingPurchases(explicitUserRestore = explicitUserRestore)
            }
        }
    }

    private fun queryProductDetails(
        productType: String,
        productIds: List<String>,
        onComplete: () -> Unit
    ) {
        if (productIds.isEmpty()) {
            onComplete()
            return
        }
        val products = productIds.map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(productType)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(products)
            .build()

        billingClient.queryProductDetailsAsync(params) { billingResult, productDetailsList ->
            scope.launch {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    val updatedOffers = _snapshot.value.offers.toMutableMap()
                    productDetailsList.forEach { details ->
                        productDetailsCache[details.productId] = details
                        updatedOffers[details.productId] = toLocalizedOffer(details)
                    }
                    val catalogMsg = if (updatedOffers.isEmpty() && productDetailsCache.isEmpty()) {
                        "Localized Play pricing is currently unavailable (products not returned by Google Play)."
                    } else null
                    _snapshot.value = _snapshot.value.copy(
                        offers = updatedOffers,
                        lastCatalogError = catalogMsg
                    )
                } else {
                    Log.w(TAG, "Product details query failed ($productType): ${billingResult.debugMessage}")
                    _snapshot.value = _snapshot.value.copy(
                        lastCatalogError = mapBillingError(
                            billingResult,
                            "Localized pricing unavailable from Google Play."
                        )
                    )
                }
                onComplete()
            }
        }
    }

    private fun queryExistingPurchases(explicitUserRestore: Boolean) {
        val allPurchases = mutableListOf<Purchase>()
        var subsOk = false
        var inAppOk = false

        val subsParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        val inAppParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        billingClient.queryPurchasesAsync(subsParams) { subsResult, subsPurchases ->
            if (subsResult.responseCode == BillingClient.BillingResponseCode.OK) {
                subsOk = true
                allPurchases.addAll(subsPurchases)
            }
            billingClient.queryPurchasesAsync(inAppParams) { inAppResult, inAppPurchases ->
                if (inAppResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    inAppOk = true
                    allPurchases.addAll(inAppPurchases)
                }
                scope.launch {
                    if (subsOk || inAppOk) {
                        processPurchases(allPurchases, fromRestore = explicitUserRestore)
                    } else if (explicitUserRestore) {
                        _snapshot.value = _snapshot.value.copy(
                            bannerMessage = "Could not query Google Play purchases right now."
                        )
                    }
                }
            }
        }
    }

    private suspend fun processPurchases(purchases: List<Purchase>, fromRestore: Boolean) {
        var activeSubEntitlement: EntitlementState? = null
        var hasReportPurchase = false
        var pendingStatusMessage: String? = null

        for (purchase in purchases) {
            val verification = verifier.verifyPurchase(
                userId = userId,
                packageName = appContext.packageName,
                purchase = purchase
            )

            if (verification.shouldAcknowledge) {
                val ackParams = AcknowledgePurchaseParams.newBuilder()
                    .setPurchaseToken(purchase.purchaseToken)
                    .build()
                billingClient.acknowledgePurchase(ackParams) { ackResult ->
                    if (ackResult.responseCode != BillingClient.BillingResponseCode.OK) {
                        Log.w(TAG, "Acknowledge failed: ${ackResult.debugMessage}")
                    }
                }
            }

            val state = verification.entitlementState
            if (state.billingStatus == BillingStatus.PENDING) {
                pendingStatusMessage = verification.statusMessage
            } else if (verification.isValid) {
                if (state.plan.isProSubscription) {
                    // Prefer Annual if both somehow present
                    if (activeSubEntitlement == null || state.plan == EntitlementPlan.PRO_ANNUAL) {
                        activeSubEntitlement = state
                    }
                    hasReportPurchase = true
                } else if (state.plan == EntitlementPlan.CAREER_REPORT) {
                    hasReportPurchase = true
                }
            }
        }

        val resolvedEntitlement = when {
            activeSubEntitlement != null -> activeSubEntitlement.copy(hasCareerReportAccess = true)
            hasReportPurchase -> EntitlementState(
                plan = EntitlementPlan.CAREER_REPORT,
                hasCareerReportAccess = true,
                billingStatus = BillingStatus.ACTIVE,
                source = EntitlementSource.GOOGLE_PLAY,
                activeProductId = MonetizationConfig.CAREER_REPORT_ONE_TIME_PRODUCT_ID,
                statusDetail = "Career Intelligence Report unlocked via Google Play."
            )
            pendingStatusMessage != null -> EntitlementState(
                plan = EntitlementPlan.FREE,
                hasCareerReportAccess = false,
                billingStatus = BillingStatus.PENDING,
                source = EntitlementSource.GOOGLE_PLAY,
                statusDetail = pendingStatusMessage
            )
            else -> null
        }

        val restoreFeedback = when {
            pendingStatusMessage != null -> pendingStatusMessage
            fromRestore && resolvedEntitlement != null ->
                "Restored ${resolvedEntitlement.plan.label} from Google Play."
            fromRestore && resolvedEntitlement == null ->
                "No active Horizon Pro subscriptions or Career Report purchases found for this Google Play account."
            !fromRestore && resolvedEntitlement != null && activeSubEntitlement != null ->
                "${resolvedEntitlement.plan.label} is now active."
            !fromRestore && resolvedEntitlement != null && hasReportPurchase ->
                "Career Intelligence Report unlocked."
            else -> null
        }

        _snapshot.value = _snapshot.value.copy(
            verifiedEntitlement = resolvedEntitlement,
            didCompletePurchaseQuery = true,
            hasActivePlaySubscription = activeSubEntitlement != null,
            hasPlayReportPurchase = hasReportPurchase,
            bannerMessage = restoreFeedback ?: _snapshot.value.bannerMessage
        )
    }

    private fun toLocalizedOffer(details: ProductDetails): LocalizedProductOffer {
        return if (details.productType == BillingClient.ProductType.SUBS) {
            val offer = details.subscriptionOfferDetails?.firstOrNull()
            val phase = offer?.pricingPhases?.pricingPhaseList?.firstOrNull()
            LocalizedProductOffer(
                productId = details.productId,
                title = details.name.ifBlank { details.title },
                description = details.description,
                formattedPrice = phase?.formattedPrice,
                priceAmountMicros = phase?.priceAmountMicros ?: 0L,
                priceCurrencyCode = phase?.priceCurrencyCode.orEmpty(),
                billingPeriodLabel = formatIsoPeriod(phase?.billingPeriod),
                offerToken = offer?.offerToken,
                isSubscription = true,
                isAvailableInPlay = !phase?.formattedPrice.isNullOrBlank()
            )
        } else {
            val oneTime = details.oneTimePurchaseOfferDetails
            LocalizedProductOffer(
                productId = details.productId,
                title = details.name.ifBlank { details.title },
                description = details.description,
                formattedPrice = oneTime?.formattedPrice,
                priceAmountMicros = oneTime?.priceAmountMicros ?: 0L,
                priceCurrencyCode = oneTime?.priceCurrencyCode.orEmpty(),
                billingPeriodLabel = "One-time purchase",
                offerToken = null,
                isSubscription = false,
                isAvailableInPlay = !oneTime?.formattedPrice.isNullOrBlank()
            )
        }
    }

    private fun formatIsoPeriod(iso: String?): String {
        return when (iso) {
            "P1M" -> "per month"
            "P1Y" -> "per year"
            "P3M" -> "per 3 months"
            "P6M" -> "per 6 months"
            "P1W" -> "per week"
            else -> ""
        }
    }

    private fun isNetworkAvailable(): Boolean {
        return runCatching {
            val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return false
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        }.getOrDefault(false)
    }

    private fun mapBillingError(result: BillingResult, fallback: String): String {
        return when (result.responseCode) {
            BillingClient.BillingResponseCode.BILLING_UNAVAILABLE ->
                "Google Play Billing is unavailable on this device or Play Store is not signed in."
            BillingClient.BillingResponseCode.SERVICE_UNAVAILABLE,
            BillingClient.BillingResponseCode.NETWORK_ERROR ->
                "Could not connect to Google Play Store. Please check your connection."
            BillingClient.BillingResponseCode.ITEM_UNAVAILABLE ->
                "This plan is not yet configured or published in Google Play Console for this region."
            else -> fallback
        }
    }

    private companion object {
        const val TAG = "HorizonBillingManager"
    }
}
