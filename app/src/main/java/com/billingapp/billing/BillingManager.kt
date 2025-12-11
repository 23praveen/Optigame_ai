package com.billingapp.billing

import android.app.Activity
import android.content.Context
import android.util.Log
import com.android.billingclient.api.*
import com.billingapp.billing.model.EntitlementState
import com.billingapp.billing.model.SubscriptionTier
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class BillingManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val entitlementStore: EntitlementStore
) : PurchasesUpdatedListener {

    private val tag = "BillingManager"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val _connectionState = MutableStateFlow(BillingConnectionState.DISCONNECTED)
    val connectionState: StateFlow<BillingConnectionState> = _connectionState.asStateFlow()

    private val _availableProducts = MutableStateFlow<List<ProductDetails>>(emptyList())
    val availableProducts: StateFlow<List<ProductDetails>> = _availableProducts.asStateFlow()

    private lateinit var billingClient: BillingClient

    init {
        initializeBillingClient()
    }

    private fun initializeBillingClient() {
        billingClient = BillingClient.newBuilder(context)
            .setListener(this)
            .enablePendingPurchases()
            .build()

        connectToBillingService()
    }

    private fun connectToBillingService() {
        if (!billingClient.isReady) {
            billingClient.startConnection(object : BillingClientStateListener {
                override fun onBillingSetupFinished(billingResult: BillingResult) {
                    if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                        Log.d(tag, "Billing client connected successfully")
                        _connectionState.value = BillingConnectionState.CONNECTED
                        scope.launch {
                            queryProducts()
                            queryPurchases()
                        }
                    } else {
                        Log.e(tag, "Billing setup failed: ${billingResult.debugMessage}")
                        _connectionState.value = BillingConnectionState.ERROR
                    }
                }

                override fun onBillingServiceDisconnected() {
                    Log.w(tag, "Billing service disconnected")
                    _connectionState.value = BillingConnectionState.DISCONNECTED
                }
            })
        }
    }

    private suspend fun queryProducts() {
        val productList = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(SubscriptionTier.PRO.productId)
                .setProductType(BillingClient.ProductType.SUBS)
                .build(),
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(SubscriptionTier.ELITE.productId)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        )

        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        suspendCancellableCoroutine { continuation ->
            billingClient.queryProductDetailsAsync(params) { billingResult, productDetailsList ->
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    _availableProducts.value = productDetailsList
                    Log.d(tag, "Queried ${productDetailsList.size} products")
                } else {
                    Log.e(tag, "Failed to query products: ${billingResult.debugMessage}")
                }
                continuation.resume(Unit)
            }
        }
    }

    suspend fun queryPurchases() {
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()

        val purchasesResult = billingClient.queryPurchasesAsync(params)
        
        if (purchasesResult.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
            val purchases = purchasesResult.purchasesList
            Log.d(tag, "Found ${purchases.size} purchases")
            
            if (purchases.isEmpty()) {
                entitlementStore.updateEntitlement(EntitlementState(tier = SubscriptionTier.FREE))
            } else {
                purchases.forEach { purchase ->
                    processPurchase(purchase)
                }
            }
        } else {
            Log.e(tag, "Failed to query purchases: ${purchasesResult.billingResult.debugMessage}")
        }
    }

    fun launchPurchaseFlow(activity: Activity, productDetails: ProductDetails) {
        val offerToken = productDetails.subscriptionOfferDetails?.firstOrNull()?.offerToken
            ?: return

        val productDetailsParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(productDetails)
            .setOfferToken(offerToken)
            .build()

        val billingFlowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productDetailsParams))
            .build()

        billingClient.launchBillingFlow(activity, billingFlowParams)
    }

    override fun onPurchasesUpdated(
        billingResult: BillingResult,
        purchases: MutableList<Purchase>?
    ) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                purchases?.forEach { purchase ->
                    scope.launch {
                        processPurchase(purchase)
                    }
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                Log.d(tag, "User canceled purchase")
            }
            else -> {
                Log.e(tag, "Purchase error: ${billingResult.debugMessage}")
            }
        }
    }

    private suspend fun processPurchase(purchase: Purchase) {
        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
            if (!purchase.isAcknowledged) {
                acknowledgePurchase(purchase)
            }

            val productId = purchase.products.firstOrNull()
            val tier = SubscriptionTier.fromProductId(productId)
            
            val entitlement = EntitlementState(
                tier = tier,
                purchaseToken = purchase.purchaseToken,
                isActive = true,
                lastVerifiedMillis = System.currentTimeMillis()
            )
            
            entitlementStore.updateEntitlement(entitlement)
            Log.d(tag, "Entitlement updated to $tier")
        }
    }

    private suspend fun acknowledgePurchase(purchase: Purchase) {
        val params = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()

        suspendCancellableCoroutine { continuation ->
            billingClient.acknowledgePurchase(params) { billingResult ->
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    Log.d(tag, "Purchase acknowledged")
                } else {
                    Log.e(tag, "Failed to acknowledge purchase: ${billingResult.debugMessage}")
                }
                continuation.resume(Unit)
            }
        }
    }

    fun endConnection() {
        if (::billingClient.isInitialized) {
            billingClient.endConnection()
        }
    }
}

enum class BillingConnectionState {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    ERROR
}
