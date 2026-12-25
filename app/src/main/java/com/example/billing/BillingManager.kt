package com.example.billing

import android.app.Activity
import android.content.Context
import android.util.Log
import android.widget.Toast
import com.android.billingclient.api.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Google Play Billing Manager (Google Play Uygulama İçi Satın Alma & Abonelik Yönetimi)
 *
 * Implements Google Play Billing Client 7.x for recurring subscriptions.
 * Supports:
 * - 1 Month Standard Subscription (sub_monthly_1m / 2.000 TL)
 * - 3 Month Advantage Subscription (sub_quarterly_3m / 5.400 TL)
 * - 12 Month Corporate Subscription (sub_annual_12m / 18.000 TL)
 * - In-App Test SKU: android.test.purchased
 */
class BillingManager(
    private val context: Context,
    private val scope: CoroutineScope,
    private val onPurchaseSuccess: (purchase: Purchase, productId: String) -> Unit,
    private val onActiveSubscriptionsResult: ((activePurchases: List<Purchase>) -> Unit)? = null
) : PurchasesUpdatedListener, BillingClientStateListener {

    companion object {
        private const val TAG = "BillingManager"

        // Subscription & Test Product IDs configured in Google Play Console
        const val PRODUCT_TEST = "android.test.purchased"
        const val PRODUCT_MONTHLY = "sub_monthly_1m"
        const val PRODUCT_QUARTERLY = "sub_quarterly_3m"
        const val PRODUCT_ANNUAL = "sub_annual_12m"
        const val PRODUCT_FALLBACK_MONTHLY = "tekstil_lisans_aylik"

        val SUBSCRIPTION_PRODUCT_IDS = listOf(
            PRODUCT_MONTHLY,
            PRODUCT_QUARTERLY,
            PRODUCT_ANNUAL,
            PRODUCT_FALLBACK_MONTHLY
        )

        val INAPP_PRODUCT_IDS = listOf(
            PRODUCT_TEST
        )

        /**
         * Translates Google Play BillingResponseCode integers into readable debug descriptions.
         */
        fun getBillingResponseCodeName(responseCode: Int): String = when (responseCode) {
            BillingClient.BillingResponseCode.OK -> "OK (0)"
            BillingClient.BillingResponseCode.USER_CANCELED -> "USER_CANCELED (1)"
            BillingClient.BillingResponseCode.SERVICE_UNAVAILABLE -> "SERVICE_UNAVAILABLE (2)"
            BillingClient.BillingResponseCode.BILLING_UNAVAILABLE -> "BILLING_UNAVAILABLE (3)"
            BillingClient.BillingResponseCode.ITEM_UNAVAILABLE -> "ITEM_UNAVAILABLE (4)"
            BillingClient.BillingResponseCode.DEVELOPER_ERROR -> "DEVELOPER_ERROR (5)"
            BillingClient.BillingResponseCode.ERROR -> "ERROR (6)"
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> "ITEM_ALREADY_OWNED (7)"
            BillingClient.BillingResponseCode.ITEM_NOT_OWNED -> "ITEM_NOT_OWNED (8)"
            BillingClient.BillingResponseCode.FEATURE_NOT_SUPPORTED -> "FEATURE_NOT_SUPPORTED (-2)"
            BillingClient.BillingResponseCode.SERVICE_DISCONNECTED -> "SERVICE_DISCONNECTED (-1)"
            BillingClient.BillingResponseCode.SERVICE_TIMEOUT -> "SERVICE_TIMEOUT (-3)"
            BillingClient.BillingResponseCode.NETWORK_ERROR -> "NETWORK_ERROR (12)"
            else -> "RESPONSE_CODE_$responseCode"
        }
    }

    private var billingClient: BillingClient = BillingClient.newBuilder(context)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build()
        )
        .build()

    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    private val _productDetailsMap = MutableStateFlow<Map<String, ProductDetails>>(emptyMap())
    val productDetailsMap: StateFlow<Map<String, ProductDetails>> = _productDetailsMap.asStateFlow()

    private val _billingStatusMessage = MutableStateFlow<String?>(null)
    val billingStatusMessage: StateFlow<String?> = _billingStatusMessage.asStateFlow()

    private val _billingEvents = MutableSharedFlow<String>(extraBufferCapacity = 5)
    val billingEvents: SharedFlow<String> = _billingEvents.asSharedFlow()

    private var reconnectAttempts = 0
    private val maxReconnectAttempts = 5

    init {
        startConnection()
    }

    /**
     * Safely surfaces feedback to both the UI flow (for Snackbars/Cards)
     * and a native Android Toast (for immediate window-level visibility).
     */
    fun showFeedback(message: String, showToast: Boolean = true) {
        _billingStatusMessage.value = message
        _billingEvents.tryEmit(message)
        if (showToast) {
            scope.launch(Dispatchers.Main) {
                try {
                    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                } catch (t: Throwable) {
                    Log.e(TAG, "Toast gösterilemedi: ${t.message}")
                }
            }
        }
    }

    fun startConnection() {
        try {
            if (!billingClient.isReady) {
                Log.d(TAG, "Starting Google Play BillingClient connection...")
                billingClient.startConnection(this)
            } else {
                _isConnected.value = true
            }
        } catch (e: Throwable) {
            val errorMsg = "startConnection Hatası (Try-Catch): ${e.javaClass.simpleName}: ${e.message}"
            Log.e(TAG, errorMsg, e)
            showFeedback(errorMsg)
        }
    }

    override fun onBillingSetupFinished(billingResult: BillingResult) {
        try {
            val responseCode = billingResult.responseCode
            val codeName = getBillingResponseCodeName(responseCode)
            if (responseCode == BillingClient.BillingResponseCode.OK) {
                reconnectAttempts = 0
                Log.d(TAG, "Google Play BillingClient setup successful: $codeName")
                _isConnected.value = true
                val msg = "Google Play Bağlantısı Başarılı ($codeName)"
                _billingStatusMessage.value = msg
                querySubscriptionProducts()
                queryInAppProducts()
                queryActivePurchases()
            } else {
                val errorMsg = "Google Play Bağlantı Hatası: $codeName\nDetay: ${billingResult.debugMessage.ifEmpty { "Sunucu yanıt vermedi" }}"
                Log.w(TAG, errorMsg)
                _isConnected.value = false
                _billingStatusMessage.value = errorMsg
            }
        } catch (e: Throwable) {
            val errorMsg = "onBillingSetupFinished Hatası (Try-Catch): ${e.message}"
            Log.w(TAG, errorMsg, e)
            _billingStatusMessage.value = errorMsg
        }
    }

    override fun onBillingServiceDisconnected() {
        try {
            val codeName = getBillingResponseCodeName(BillingClient.BillingResponseCode.SERVICE_DISCONNECTED)
            val msg = "Google Play Bağlantısı Kesildi ($codeName). Yeniden bağlanılıyor..."
            Log.w(TAG, msg)
            _isConnected.value = false
            showFeedback(msg, showToast = false)
            if (reconnectAttempts < maxReconnectAttempts) {
                reconnectAttempts++
                val delayMs = (1500L * reconnectAttempts).coerceAtMost(10000L)
                Log.d(TAG, "Attempting reconnect #$reconnectAttempts in $delayMs ms...")
                scope.launch {
                    kotlinx.coroutines.delay(delayMs)
                    startConnection()
                }
            }
        } catch (e: Throwable) {
            Log.e(TAG, "onBillingServiceDisconnected hatası: ${e.message}", e)
        }
    }

    /**
     * Queries product details for all subscription tiers from Google Play Store
     */
    fun querySubscriptionProducts() {
        try {
            if (!billingClient.isReady) {
                Log.w(TAG, "querySubscriptionProducts: billingClient not ready, reconnecting...")
                startConnection()
                return
            }

            val productList = SUBSCRIPTION_PRODUCT_IDS.map { productId ->
                QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(productId)
                    .setProductType(BillingClient.ProductType.SUBS)
                    .build()
            }

            val params = QueryProductDetailsParams.newBuilder()
                .setProductList(productList)
                .build()

            billingClient.queryProductDetailsAsync(params) { billingResult, queryProductDetailsList ->
                try {
                    val code = billingResult.responseCode
                    val codeName = getBillingResponseCodeName(code)
                    if (code == BillingClient.BillingResponseCode.OK) {
                        val map = queryProductDetailsList.associateBy { it.productId }
                        _productDetailsMap.value = _productDetailsMap.value + map
                        Log.d(TAG, "Fetched ${map.size} subscription products from Google Play: ${map.keys}")
                        if (map.isEmpty()) {
                            val emptyMsg = "Google Play: Abonelik ürünleri sorgulandı ancak liste boş (ITEM_UNAVAILABLE).\nPlay Console'da ürünlerin aktif olduğunu doğrulayın."
                            Log.w(TAG, emptyMsg)
                            _billingStatusMessage.value = emptyMsg
                        } else {
                            _billingStatusMessage.value = "Google Play: ${map.size} abonelik paketi hazır"
                        }
                    } else {
                        val errorMsg = "Abonelik Ürün Sorgulama Hatası: $codeName\nDetay: ${billingResult.debugMessage}"
                        Log.w(TAG, errorMsg)
                        showFeedback(errorMsg)
                    }
                } catch (t: Throwable) {
                    val err = "querySubscriptionProducts callback hatası: ${t.message}"
                    Log.e(TAG, err, t)
                    showFeedback(err)
                }
            }
        } catch (e: Throwable) {
            val err = "querySubscriptionProducts hatası (Try-Catch): ${e.message}"
            Log.e(TAG, err, e)
            showFeedback(err)
        }
    }

    /**
     * Queries standard test / in-app products (e.g. android.test.purchased)
     */
    fun queryInAppProducts() {
        try {
            if (!billingClient.isReady) return

            val productList = INAPP_PRODUCT_IDS.map { productId ->
                QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(productId)
                    .setProductType(BillingClient.ProductType.INAPP)
                    .build()
            }

            val params = QueryProductDetailsParams.newBuilder()
                .setProductList(productList)
                .build()

            billingClient.queryProductDetailsAsync(params) { billingResult, queryProductDetailsList ->
                try {
                    val code = billingResult.responseCode
                    val codeName = getBillingResponseCodeName(code)
                    if (code == BillingClient.BillingResponseCode.OK) {
                        val map = queryProductDetailsList.associateBy { it.productId }
                        _productDetailsMap.value = _productDetailsMap.value + map
                        Log.d(TAG, "Fetched in-app products from Google Play: ${map.keys}")
                    } else {
                        val errorMsg = "In-App Ürün Sorgulama Hatası: $codeName\nDetay: ${billingResult.debugMessage}"
                        Log.w(TAG, errorMsg)
                        showFeedback(errorMsg)
                    }
                } catch (t: Throwable) {
                    val err = "queryInAppProducts callback hatası: ${t.message}"
                    Log.e(TAG, err, t)
                    showFeedback(err)
                }
            }
        } catch (e: Throwable) {
            val err = "queryInAppProducts hatası (Try-Catch): ${e.message}"
            Log.e(TAG, err, e)
            showFeedback(err)
        }
    }

    /**
     * Checks active subscription purchases on device
     */
    fun queryActivePurchases() {
        try {
            if (!billingClient.isReady) return

            val params = QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.SUBS)
                .build()

            billingClient.queryPurchasesAsync(params) { billingResult, purchases ->
                try {
                    if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                        val validPurchases = purchases.filter { it.purchaseState == Purchase.PurchaseState.PURCHASED }
                        Log.d(TAG, "Active purchases count: ${validPurchases.size} (raw: ${purchases.size})")
                        validPurchases.forEach { purchase ->
                            handlePurchase(purchase)
                        }
                        scope.launch(Dispatchers.Main) {
                            onActiveSubscriptionsResult?.invoke(validPurchases)
                        }
                    } else {
                        Log.w(TAG, "Query active purchases failed: ${billingResult.debugMessage}")
                    }
                } catch (t: Throwable) {
                    Log.e(TAG, "queryPurchasesAsync callback hatası: ${t.message}", t)
                }
            }
        } catch (e: Throwable) {
            Log.e(TAG, "queryActivePurchases hatası: ${e.message}", e)
        }
    }

    /**
     * Launches the official Google Play Billing Flow.
     * KESİNLİKLE resmi billingClient.launchBillingFlow(activity, billingFlowParams) metodunu tetikler.
     * Hata durumunda dönen BillingResponseCode değerini Toast ve ekranda gösterir.
     */
    fun launchBillingFlow(
        activity: Activity,
        productId: String = PRODUCT_MONTHLY
    ): Boolean {
        try {
            if (!billingClient.isReady) {
                val codeName = getBillingResponseCodeName(BillingClient.BillingResponseCode.BILLING_UNAVAILABLE)
                val msg = "Google Play servisi henüz hazır değil ($codeName).\nBağlantı başlatılıyor, lütfen 2 saniye sonra tekrar deneyin."
                Log.w(TAG, msg)
                showFeedback(msg)
                startConnection()
                return false
            }

            // Check if product details already in memory
            val cachedDetails = _productDetailsMap.value[productId]
                ?: _productDetailsMap.value[PRODUCT_MONTHLY]
                ?: _productDetailsMap.value[PRODUCT_FALLBACK_MONTHLY]
                ?: _productDetailsMap.value[PRODUCT_TEST]

            if (cachedDetails != null) {
                Log.d(TAG, "Found ProductDetails in cache for $productId (${cachedDetails.productId}). Launching flow directly.")
                return executeLaunchFlowWithDetails(activity, cachedDetails)
            }

            // If not cached yet, query Google Play immediately on the spot!
            showFeedback("Google Play üzerinden ürün bilgisi sorgulanıyor ($productId)... Lütfen bekleyin.")
            queryAndLaunchSingleProduct(activity, productId)
            return true
        } catch (e: Throwable) {
            val err = "Google Play Başlatma Hatası (Güvenli Try-Catch): ${e.javaClass.simpleName}: ${e.message}"
            Log.e(TAG, err, e)
            showFeedback(err)
            return false
        }
    }

    /**
     * Executes the official billingClient.launchBillingFlow with ProductDetails.
     */
    private fun executeLaunchFlowWithDetails(activity: Activity, details: ProductDetails): Boolean {
        try {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken

            val productDetailsParams = BillingFlowParams.ProductDetailsParams.newBuilder()
                .setProductDetails(details)
                .apply {
                    if (!offerToken.isNullOrEmpty()) {
                        setOfferToken(offerToken)
                    }
                }
                .build()

            val billingFlowParams = BillingFlowParams.newBuilder()
                .setProductDetailsParamsList(listOf(productDetailsParams))
                .build()

            Log.d(TAG, "Official billingClient.launchBillingFlow is being called for ${details.productId}")
            val billingResult = billingClient.launchBillingFlow(activity, billingFlowParams)
            val responseCode = billingResult.responseCode
            val codeName = getBillingResponseCodeName(responseCode)

            if (responseCode == BillingClient.BillingResponseCode.OK) {
                Log.d(TAG, "Official Google Play Billing flow launched successfully: $codeName")
                showFeedback("Google Play resmi ödeme ekranı açılıyor...", showToast = true)
                return true
            } else {
                val errorMsg = "Google Play Ödeme Başlatılamadı: $codeName\nDetay: ${billingResult.debugMessage}"
                Log.e(TAG, errorMsg)
                showFeedback(errorMsg)
                return false
            }
        } catch (e: Throwable) {
            val err = "launchBillingFlow Çağrısı Hatası (Try-Catch): ${e.javaClass.simpleName}: ${e.message}"
            Log.e(TAG, err, e)
            showFeedback(err)
            return false
        }
    }

    /**
     * Dynamically queries a single product and immediately launches the billing flow upon arrival.
     */
    private fun queryAndLaunchSingleProduct(activity: Activity, productId: String) {
        val isTestProduct = productId == PRODUCT_TEST
        val productType = if (isTestProduct) BillingClient.ProductType.INAPP else BillingClient.ProductType.SUBS

        val queryParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(productId)
                        .setProductType(productType)
                        .build()
                )
            )
            .build()

        billingClient.queryProductDetailsAsync(queryParams) { billingResult, productDetailsList ->
            scope.launch(Dispatchers.Main) {
                try {
                    val code = billingResult.responseCode
                    val codeName = getBillingResponseCodeName(code)
                    if (code == BillingClient.BillingResponseCode.OK && !productDetailsList.isNullOrEmpty()) {
                        val fetchedDetails = productDetailsList.first()
                        _productDetailsMap.value = _productDetailsMap.value + (fetchedDetails.productId to fetchedDetails)
                        if (!activity.isFinishing && !activity.isDestroyed) {
                            executeLaunchFlowWithDetails(activity, fetchedDetails)
                        }
                    } else {
                        val detailMsg = billingResult.debugMessage.ifEmpty { "Play Store bu ürün kodunu bulamadı" }
                        val errorMsg = "Google Play Ürün Bulunamadı: $codeName ($productId)\nDetay: $detailMsg\n(Uygulama henüz Play Store'a yüklenmediyse veya ürün konsolda etkinleştirilmediyse bu hata normaldir)"
                        Log.e(TAG, errorMsg)
                        showFeedback(errorMsg)
                    }
                } catch (t: Throwable) {
                    val err = "queryAndLaunchSingleProduct hatası: ${t.message}"
                    Log.e(TAG, err, t)
                    showFeedback(err)
                }
            }
        }
    }

    /**
     * Simulates a test purchase only if explicitly requested for offline mock diagnostics.
     */
    fun simulateTestPurchase(
        productId: String = PRODUCT_TEST,
        orderId: String = "GPA.TEST-${System.currentTimeMillis().toString().takeLast(8)}"
    ) {
        try {
            val mockJson = """
                {
                  "orderId": "$orderId",
                  "packageName": "${context.packageName}",
                  "productId": "$productId",
                  "purchaseTime": ${System.currentTimeMillis()},
                  "purchaseState": 1,
                  "purchaseToken": "inapp:${context.packageName}:$productId:${System.currentTimeMillis()}",
                  "quantity": 1,
                  "acknowledged": true
                }
            """.trimIndent()

            val mockPurchase = Purchase(mockJson, "TEST_MOCK_SIGNATURE_OK")
            Log.d(TAG, "Simulated Google Play test purchase created: $orderId for $productId")
            scope.launch(Dispatchers.Main) {
                onPurchaseSuccess(mockPurchase, productId)
            }
        } catch (e: Throwable) {
            Log.e(TAG, "Failed to construct mock Purchase: ${e.message}", e)
        }
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: List<Purchase>?) {
        try {
            val code = billingResult.responseCode
            val codeName = getBillingResponseCodeName(code)
            when (code) {
                BillingClient.BillingResponseCode.OK -> {
                    if (!purchases.isNullOrEmpty()) {
                        showFeedback("Google Play ödemesi onaylandı! Lisans etkinleştiriliyor...")
                        purchases.forEach { purchase ->
                            handlePurchase(purchase)
                        }
                    } else {
                        showFeedback("Google Play: Satın alma listesi boş döndü.")
                    }
                }
                BillingClient.BillingResponseCode.USER_CANCELED -> {
                    Log.i(TAG, "Kullanıcı Google Play ödeme ekranını kapattı: $codeName")
                    showFeedback("Ödeme işlemi iptal edildi ($codeName).")
                }
                BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                    showFeedback("Bu lisans Google Hesabınızda zaten mevcut ($codeName). Lisans yenileniyor...")
                    queryActivePurchases()
                }
                else -> {
                    val msg = "Google Play Satın Alma Hatası: $codeName\nDetay: ${billingResult.debugMessage}"
                    Log.e(TAG, msg)
                    showFeedback(msg)
                }
            }
        } catch (e: Throwable) {
            val err = "onPurchasesUpdated hatası (Try-Catch): ${e.message}"
            Log.e(TAG, err, e)
            showFeedback(err)
        }
    }

    /**
     * Acknowledges and handles a confirmed Google Play purchase
     */
    private fun handlePurchase(purchase: Purchase) {
        try {
            if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                val productId = purchase.products.firstOrNull() ?: PRODUCT_MONTHLY

                if (!purchase.isAcknowledged) {
                    val acknowledgePurchaseParams = AcknowledgePurchaseParams.newBuilder()
                        .setPurchaseToken(purchase.purchaseToken)
                        .build()

                    billingClient.acknowledgePurchase(acknowledgePurchaseParams) { billingResult ->
                        try {
                            val code = billingResult.responseCode
                            val codeName = getBillingResponseCodeName(code)
                            if (code == BillingClient.BillingResponseCode.OK) {
                                Log.d(TAG, "Purchase acknowledged successfully: ${purchase.orderId}")
                                scope.launch(Dispatchers.Main) {
                                    onPurchaseSuccess(purchase, productId)
                                }
                            } else {
                                val err = "Satın alma onaylama hatası: $codeName\nDetay: ${billingResult.debugMessage}"
                                Log.e(TAG, err)
                                showFeedback(err)
                            }
                        } catch (t: Throwable) {
                            Log.e(TAG, "acknowledgePurchase callback hatası: ${t.message}", t)
                        }
                    }
                } else {
                    scope.launch(Dispatchers.Main) {
                        onPurchaseSuccess(purchase, productId)
                    }
                }
            }
        } catch (e: Throwable) {
            Log.e(TAG, "handlePurchase hatası: ${e.message}", e)
        }
    }

    fun endConnection() {
        try {
            if (_isConnected.value) {
                billingClient.endConnection()
                _isConnected.value = false
            }
        } catch (e: Throwable) {
            Log.e(TAG, "endConnection hatası: ${e.message}", e)
        }
    }
}
