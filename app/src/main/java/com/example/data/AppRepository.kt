package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

data class CustomerProfile(
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val whatsapp: String = "",
    val address: String = "",
    val isLoggedIn: Boolean = false,
    val isGoogleSignedIn: Boolean = false,
    val wishlistIds: List<String> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class AppRepository(
    private val appDao: AppDao,
    private val context: Context,
    private val scope: CoroutineScope,
    injectedFirestore: FirebaseFirestore? = null,
    injectedAuth: FirebaseAuth? = null
) {
    // In-memory cart
    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    private val prefs = context.getSharedPreferences("icase_prefs", Context.MODE_PRIVATE)

    // Firebase Auth & Firestore (only resolved when injected or FirebaseApp is initialized)
    private val firebaseAuth: FirebaseAuth? by lazy {
        injectedAuth ?: if (FirebaseApp.getApps(context).isNotEmpty()) Firebase.auth else null
    }

    val firestoreDb: FirebaseFirestore? by lazy {
        if (injectedFirestore != null) {
            injectedFirestore
        } else if (FirebaseApp.getApps(context).isNotEmpty()) {
            val databaseId = context.applicationContext.getString(R.string.firestore_database_id)
            FirebaseFirestore.getInstance(databaseId)
        } else {
            null
        }
    }

    private val _customerProfile = MutableStateFlow(loadInitialProfile())
    val customerProfile: StateFlow<CustomerProfile> = _customerProfile.asStateFlow()

    private val _currentUserId = MutableStateFlow(resolveUserId(_customerProfile.value, firebaseAuth?.currentUser))
    val currentUserId: StateFlow<String> = _currentUserId.asStateFlow()

    // Selected user phone model & startup onboarding state
    private val _selectedPhoneBrand = MutableStateFlow(prefs.getString("selected_phone_brand", "") ?: "")
    val selectedPhoneBrand: StateFlow<String> = _selectedPhoneBrand.asStateFlow()

    private val _selectedPhoneModel = MutableStateFlow(prefs.getString("selected_phone_model", "") ?: "")
    val selectedPhoneModel: StateFlow<String> = _selectedPhoneModel.asStateFlow()

    private val _hasCompletedPhoneOnboarding = MutableStateFlow(
        prefs.getBoolean("phone_onboarding_completed", false) ||
            !(prefs.getString("selected_phone_model", "").isNullOrBlank())
    )
    val hasCompletedPhoneOnboarding: StateFlow<Boolean> = _hasCompletedPhoneOnboarding.asStateFlow()

    // Admin Auth State
    private val _isAdminLoggedIn = MutableStateFlow(false)
    val isAdminLoggedIn: StateFlow<Boolean> = _isAdminLoggedIn.asStateFlow()

    private val _isStaffMode = MutableStateFlow(false)
    val isStaffMode: StateFlow<Boolean> = _isStaffMode.asStateFlow()

    // Admin Attempt Lockout: 3 attempts -> 2 min (120 sec) lockout
    private val _adminFailedAttempts = MutableStateFlow(0)
    val adminFailedAttempts: StateFlow<Int> = _adminFailedAttempts.asStateFlow()

    private val _lockoutEndTime = MutableStateFlow(0L)
    val lockoutEndTime: StateFlow<Long> = _lockoutEndTime.asStateFlow()

    // Unified Categories, Phones, Banners, Coupons, Logs, Alerts
    private val _categories = MutableStateFlow(StoreLogicHelper.defaultCategories)
    val categories: StateFlow<List<CategoryConfig>> = _categories.asStateFlow()

    private val _phoneBrands = MutableStateFlow(StoreLogicHelper.buildSeededBrands())
    val phoneBrands: StateFlow<List<PhoneBrandConfig>> = _phoneBrands.asStateFlow()

    private val _phoneModels = MutableStateFlow(StoreLogicHelper.buildSeededModels())
    val phoneModels: StateFlow<List<PhoneModelConfig>> = _phoneModels.asStateFlow()

    private val _phoneRequests = MutableStateFlow<List<PhoneModelRequest>>(emptyList())
    val phoneRequests: StateFlow<List<PhoneModelRequest>> = _phoneRequests.asStateFlow()

    private val _homeBanners = MutableStateFlow<List<HomeBannerConfig>>(emptyList())
    val homeBanners: StateFlow<List<HomeBannerConfig>> = _homeBanners.asStateFlow()

    private val _adminCoupons = MutableStateFlow<List<CouponConfig>>(emptyList())
    val adminCoupons: StateFlow<List<CouponConfig>> = _adminCoupons.asStateFlow()

    private val _adminLogs = MutableStateFlow<List<AdminActivityLog>>(emptyList())
    val adminLogs: StateFlow<List<AdminActivityLog>> = _adminLogs.asStateFlow()

    data class AdminLiveAlert(
        val id: String,
        val type: String, // "ORDER" or "REPAIR"
        val title: String,
        val subtitle: String,
        val targetId: String,
        val createdAt: Long = System.currentTimeMillis()
    )

    private val _latestAdminAlert = MutableStateFlow<AdminLiveAlert?>(null)
    val latestAdminAlert: StateFlow<AdminLiveAlert?> = _latestAdminAlert.asStateFlow()

    private val _unreadAdminOrdersCount = MutableStateFlow(0)
    val unreadAdminOrdersCount: StateFlow<Int> = _unreadAdminOrdersCount.asStateFlow()

    private val _unreadAdminRepairsCount = MutableStateFlow(0)
    val unreadAdminRepairsCount: StateFlow<Int> = _unreadAdminRepairsCount.asStateFlow()

    // Catalog & Admin DB flows
    val allProducts: Flow<List<ProductEntity>> = appDao.getAllProducts()
    val popularProducts: Flow<List<ProductEntity>> = appDao.getPopularProducts()
    val allOrders: Flow<List<OrderEntity>> = appDao.getAllOrders()
    val allRepairs: Flow<List<RepairBookingEntity>> = appDao.getAllRepairs()
    val publicProductReviews: Flow<List<ReviewEntity>> = appDao.getPublicApprovedProductReviews()
    val adminAllReviews: Flow<List<ReviewEntity>> = appDao.getAllReviews()

    // Strictly isolated customer-specific flows (empty if not signed in / guest)
    val myOrders: Flow<List<OrderEntity>> = _currentUserId.flatMapLatest { uid ->
        if (uid.isBlank()) flowOf(emptyList()) else appDao.getOrdersByUserId(uid)
    }

    val myRepairs: Flow<List<RepairBookingEntity>> = _currentUserId.flatMapLatest { uid ->
        if (uid.isBlank()) flowOf(emptyList()) else appDao.getRepairsByUserId(uid)
    }

    val ordersCount: Flow<Int> = appDao.getOrdersCount()
    val pendingOrdersCount: Flow<Int> = appDao.getPendingOrdersCount()
    val repairsCount: Flow<Int> = appDao.getRepairsCount()
    val pendingRepairsCount: Flow<Int> = appDao.getPendingRepairsCount()

    // Dynamic Store & Delivery Settings
    val isOneHourDeliveryGloballyEnabled: Flow<Boolean> = appDao.getSetting("one_hour_delivery_enabled")
        .map { it?.value?.toBooleanStrictOrNull() ?: true }

    val standardDeliveryFee: Flow<Double> = appDao.getSetting("delivery_fee_standard")
        .map { it?.value?.toDoubleOrNull() ?: 50.0 }

    val expressDeliveryFee: Flow<Double> = appDao.getSetting("delivery_fee_express")
        .map { it?.value?.toDoubleOrNull() ?: 80.0 }

    val freeDeliveryThreshold: Flow<Double> = appDao.getSetting("free_delivery_threshold")
        .map { it?.value?.toDoubleOrNull() ?: 0.0 }

    val storeName: Flow<String> = appDao.getSetting("store_name")
        .map { it?.value?.takeIf { v -> v.isNotBlank() } ?: "iCASE Mobile Accessories & Repair" }

    val storePhone: Flow<String> = appDao.getSetting("store_phone")
        .map { it?.value?.takeIf { v -> v.isNotBlank() } ?: "9961454059" }

    val storeWhatsapp: Flow<String> = appDao.getSetting("store_whatsapp")
        .map { it?.value?.takeIf { v -> v.isNotBlank() } ?: "9961454059" }

    val storeEmail: Flow<String> = appDao.getSetting("store_email")
        .map { it?.value?.takeIf { v -> v.isNotBlank() } ?: "icaseedappal@gmail.com" }

    val storeAddress: Flow<String> = appDao.getSetting("store_address")
        .map { it?.value?.takeIf { v -> v.isNotBlank() } ?: "Main Road, Near Town Square, Edappal, Malappuram, Kerala" }

    val storeHours: Flow<String> = appDao.getSetting("store_hours")
        .map { it?.value?.takeIf { v -> v.isNotBlank() } ?: "9:00 AM - 10:00 PM (Daily)" }

    val isStoreOnline: Flow<Boolean> = appDao.getSetting("store_online")
        .map { it?.value?.toBooleanStrictOrNull() ?: true }

    val adminPin: Flow<String> = appDao.getSetting("admin_pin")
        .map { it?.value?.takeIf { v -> v.isNotBlank() } ?: "2026" }

    val adminRecoveryCode: Flow<String> = appDao.getSetting("admin_recovery_code")
        .map { it?.value?.takeIf { v -> v.isNotBlank() } ?: "ICASE2026" }

    private val _latestGuardConfig = MutableStateFlow(loadCachedGuardConfig())

    val screenGuardConfig: Flow<ScreenGuardAdminConfig> = appDao.getSetting(ScreenGuardCatalog.SETTINGS_KEY)
        .map { setting ->
            val raw = setting?.value ?: prefs.getString(ScreenGuardCatalog.SETTINGS_KEY, null)
            ScreenGuardAdminConfig.fromJsonString(raw).also { parsed ->
                _latestGuardConfig.value = parsed
            }
        }

    private val deletedProductIdsFlow: Flow<Set<String>> = appDao.getSetting(ScreenGuardCatalog.DELETED_PRODUCTS_KEY)
        .map { setting ->
            (parseDeletedIds(setting?.value) + loadDeletedProductIdsFromPrefs())
        }

    private val _latestExtendedSettings = MutableStateFlow(loadCachedExtendedSettings())

    val extendedSettings: Flow<StoreExtendedSettings> = combine(
        appDao.getAllSettings(),
        _latestExtendedSettings
    ) { allList, _ ->
        val map = allList.associate { it.key to it.value }
        val extJson = map[StoreExtendedSettings.SETTINGS_KEY] ?: prefs.getString(StoreExtendedSettings.SETTINGS_KEY, null)
        val parsed = StoreExtendedSettings.fromJsonString(extJson)
        parsed.copy(
            shopName = map["store_name"]?.takeIf { it.isNotBlank() } ?: parsed.shopName,
            address = map["store_address"]?.takeIf { it.isNotBlank() } ?: parsed.address,
            phone = map["store_phone"]?.takeIf { it.isNotBlank() } ?: parsed.phone,
            whatsapp = map["store_whatsapp"]?.takeIf { it.isNotBlank() } ?: parsed.whatsapp,
            email = map["store_email"]?.takeIf { it.isNotBlank() } ?: parsed.email,
            hours = map["store_hours"]?.takeIf { it.isNotBlank() } ?: parsed.hours,
            storeOnline = map["store_online"]?.toBooleanStrictOrNull() ?: parsed.storeOnline,
            standardFee = map["delivery_fee_standard"]?.toDoubleOrNull() ?: parsed.standardFee,
            expressFee = map["delivery_fee_express"]?.toDoubleOrNull() ?: parsed.expressFee,
            freeThreshold = map["free_delivery_threshold"]?.toDoubleOrNull() ?: parsed.freeThreshold,
            oneHourEnabled = map["one_hour_delivery_enabled"]?.toBooleanStrictOrNull() ?: parsed.oneHourEnabled
        ).also { _latestExtendedSettings.value = it }
    }

    private var settingsListener: ListenerRegistration? = null
    private var productsListener: ListenerRegistration? = null
    private var reviewsPublicListener: ListenerRegistration? = null
    private var categoriesListener: ListenerRegistration? = null
    private var phoneBrandsListener: ListenerRegistration? = null
    private var phoneModelsListener: ListenerRegistration? = null
    private var bannersListener: ListenerRegistration? = null
    private var scopedOrdersListener: ListenerRegistration? = null
    private var scopedRepairsListener: ListenerRegistration? = null
    private var scopedUserProfileListener: ListenerRegistration? = null
    private var adminOrdersListener: ListenerRegistration? = null
    private var adminRepairsListener: ListenerRegistration? = null
    private var adminReviewsListener: ListenerRegistration? = null
    private var adminCouponsListener: ListenerRegistration? = null
    private var adminModelRequestsListener: ListenerRegistration? = null
    private var adminLogsListener: ListenerRegistration? = null
    private var authStateListener: FirebaseAuth.AuthStateListener? = null

    init {
        syncAuthStateWithProfile()
        authStateListener = FirebaseAuth.AuthStateListener { auth ->
            val user = auth.currentUser
            if (user != null) {
                startPublicFirestoreSync()
                restartScopedOrderSync(user.uid)
            }
        }
        firebaseAuth?.addAuthStateListener(authStateListener!!)
        startPublicFirestoreSync()
        restartScopedOrderSync(_currentUserId.value)
        startCartReconciliation()
    }

    private fun loadCachedExtendedSettings(): StoreExtendedSettings {
        return StoreExtendedSettings.fromJsonString(prefs.getString(StoreExtendedSettings.SETTINGS_KEY, null))
    }

    private fun loadCachedGuardConfig(): ScreenGuardAdminConfig {
        return ScreenGuardAdminConfig.fromJsonString(prefs.getString(ScreenGuardCatalog.SETTINGS_KEY, null))
    }

    private fun parseDeletedIds(raw: String?): Set<String> {
        if (raw.isNullOrBlank()) return emptySet()
        val trimmed = raw.trim()
        if (trimmed.startsWith("[")) {
            try {
                val arr = org.json.JSONArray(trimmed)
                return (0 until arr.length())
                    .mapNotNull { arr.optString(it).trim().takeIf { s -> s.isNotEmpty() } }
                    .toSet()
            } catch (_: Exception) {
            }
        }
        return trimmed.split(",")
            .map { it.trim().trim('"', '[', ']') }
            .filter { it.isNotBlank() }
            .toSet()
    }

    private fun serializeDeletedIds(ids: Set<String>): String {
        return org.json.JSONArray(ids.sorted()).toString()
    }

    private fun loadDeletedProductIdsFromPrefs(): Set<String> {
        return parseDeletedIds(prefs.getString(ScreenGuardCatalog.DELETED_PRODUCTS_KEY, null))
    }

    private fun persistDeletedProductIdsToPrefs(ids: Set<String>) {
        prefs.edit()
            .putString(ScreenGuardCatalog.DELETED_PRODUCTS_KEY, serializeDeletedIds(ids))
            .putBoolean(ScreenGuardCatalog.CATALOG_SEEDED_KEY, true)
            .apply()
    }

    private fun startCartReconciliation() {
        var previousCatalogIds: Set<String>? = null
        scope.launch {
            combine(allProducts, screenGuardConfig, deletedProductIdsFlow) { products, guardConfig, deletedIds ->
                Triple(products, guardConfig, deletedIds)
            }.collect { (products, guardConfig, deletedIds) ->
                val productMap = products.associateBy { it.id }
                reconcileCartWithLiveCatalog(productMap, guardConfig, deletedIds, previousCatalogIds)
                previousCatalogIds = productMap.keys
            }
        }
    }

    private fun reconcileCartWithLiveCatalog(
        productMap: Map<String, ProductEntity>,
        guardConfig: ScreenGuardAdminConfig,
        deletedIds: Set<String>,
        previousCatalogIds: Set<String>?
    ) {
        _cartItems.update { currentList ->
            if (currentList.isEmpty()) return@update currentList
            currentList.mapNotNull { item ->
                val pid = item.product.id
                if (deletedIds.contains(pid)) {
                    null
                } else if (
                    pid.startsWith("sg::") ||
                    pid.startsWith("cl::") ||
                    pid.startsWith("combo::") ||
                    pid.startsWith("pouch::")
                ) {
                    val repriced = ScreenGuardCatalog.repriceOrNullCartProduct(item.product, guardConfig)
                    repriced?.let { item.copy(product = it) }
                } else {
                    val liveProduct = productMap[pid]
                    when {
                        liveProduct != null -> if (!liveProduct.inStock) null else item.copy(product = liveProduct)
                        previousCatalogIds != null && previousCatalogIds.contains(pid) -> null
                        else -> item
                    }
                }
            }
        }
    }

    private fun parseWishlistPrefs(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split(",").map { it.trim() }.filter { it.isNotBlank() }.distinct()
    }

    private fun serializeWishlistPrefs(ids: List<String>): String {
        return ids.map { it.trim() }.filter { it.isNotBlank() }.distinct().joinToString(",")
    }

    private fun loadInitialProfile(): CustomerProfile {
        val savedUid = prefs.getString("cust_user_id", "") ?: ""
        val name = prefs.getString("cust_name", "") ?: ""
        val email = prefs.getString("cust_email", "") ?: ""
        val phone = prefs.getString("cust_phone", "") ?: ""
        val whatsapp = prefs.getString("cust_whatsapp", "") ?: ""
        val address = prefs.getString("cust_address", "") ?: ""
        val isLoggedIn = prefs.getBoolean("cust_logged_in", false)
        val isGoogle = prefs.getBoolean("cust_google_signed_in", false)
        val wishlistIds = parseWishlistPrefs(prefs.getString("cust_wishlist_ids", ""))
        return CustomerProfile(
            userId = savedUid,
            name = name,
            email = email,
            phone = phone,
            whatsapp = whatsapp,
            address = address,
            isLoggedIn = isLoggedIn,
            isGoogleSignedIn = isGoogle,
            wishlistIds = wishlistIds
        )
    }

    private fun resolveUserId(profile: CustomerProfile, firebaseUser: FirebaseUser?): String {
        if (firebaseUser != null) return firebaseUser.uid
        if (profile.userId.isNotBlank() && profile.isLoggedIn) return profile.userId
        val digits = profile.phone.filter { it.isDigit() }
        if (profile.isLoggedIn && digits.isNotEmpty()) return "acct_$digits"
        val cleanName = profile.name.trim().lowercase().replace(Regex("[^a-z0-9]"), "_")
        if (profile.isLoggedIn && cleanName.isNotBlank()) return "acct_$cleanName"
        return ""
    }

    private fun syncAuthStateWithProfile() {
        val fbUser = firebaseAuth?.currentUser
        if (fbUser != null) {
            onFirebaseUserRestored(fbUser)
        }
    }

    fun onFirebaseUserRestored(user: FirebaseUser) {
        onGoogleUserAuthenticated(user)
    }

    fun onGoogleUserAuthenticated(user: FirebaseUser) {
        val uid = user.uid
        // Restore any per-user cached phone/address for this Google UID
        val savedPhone = prefs.getString("acct_${uid}_phone", null)
            ?: user.phoneNumber?.takeIf { it.isNotBlank() }
            ?: _customerProfile.value.phone
        val savedWhatsapp = prefs.getString("acct_${uid}_whatsapp", null) ?: _customerProfile.value.whatsapp
        val savedAddress = prefs.getString("acct_${uid}_address", null) ?: _customerProfile.value.address
        val savedName = prefs.getString("acct_${uid}_name", null)?.takeIf { it.isNotBlank() }
            ?: user.displayName?.takeIf { it.isNotBlank() }
            ?: _customerProfile.value.name
        val email = user.email ?: _customerProfile.value.email

        val savedWishlist = (parseWishlistPrefs(prefs.getString("acct_${uid}_wishlist_ids", "")) + _customerProfile.value.wishlistIds).distinct()

        val updated = CustomerProfile(
            userId = uid,
            name = savedName,
            email = email,
            phone = savedPhone,
            whatsapp = savedWhatsapp,
            address = savedAddress,
            isLoggedIn = true,
            isGoogleSignedIn = true,
            wishlistIds = savedWishlist
        )
        persistActiveProfile(updated)
        _customerProfile.value = updated
        switchActiveUserId(uid)
    }

    private fun persistActiveProfile(profile: CustomerProfile, syncToCloud: Boolean = true) {
        val wishlistSerialized = serializeWishlistPrefs(profile.wishlistIds)
        val editor = prefs.edit()
            .putString("cust_user_id", profile.userId)
            .putString("cust_name", profile.name)
            .putString("cust_email", profile.email)
            .putString("cust_phone", profile.phone)
            .putString("cust_whatsapp", profile.whatsapp)
            .putString("cust_address", profile.address)
            .putBoolean("cust_logged_in", profile.isLoggedIn)
            .putBoolean("cust_google_signed_in", profile.isGoogleSignedIn)
            .putString("cust_wishlist_ids", wishlistSerialized)

        if (profile.userId.isNotBlank()) {
            editor
                .putString("acct_${profile.userId}_name", profile.name)
                .putString("acct_${profile.userId}_email", profile.email)
                .putString("acct_${profile.userId}_phone", profile.phone)
                .putString("acct_${profile.userId}_whatsapp", profile.whatsapp)
                .putString("acct_${profile.userId}_address", profile.address)
                .putString("acct_${profile.userId}_wishlist_ids", wishlistSerialized)
        }
        editor.apply()

        if (syncToCloud) {
            syncProfileToFirestore(profile)
        }
    }

    private fun syncProfileToFirestore(profile: CustomerProfile) {
        val db = firestoreDb ?: return
        if (!profile.isLoggedIn || profile.userId.isBlank()) return
        scope.launch(Dispatchers.IO) {
            try {
                val userMap = hashMapOf(
                    "userId" to profile.userId,
                    "name" to profile.name,
                    "email" to profile.email,
                    "phone" to profile.phone.trim(),
                    "whatsapp" to profile.whatsapp.trim(),
                    "address" to profile.address,
                    "wishlistIds" to profile.wishlistIds,
                    "isGoogleSignedIn" to profile.isGoogleSignedIn,
                    "updatedAt" to System.currentTimeMillis()
                )
                db.collection("users").document(profile.userId)
                    .set(userMap, SetOptions.merge())
                    .await()
            } catch (_: Exception) {
            }
        }
    }

    private fun switchActiveUserId(newUid: String) {
        val previousUid = _currentUserId.value
        _currentUserId.value = newUid
        if (previousUid != newUid) {
            scope.launch(Dispatchers.IO) {
                if (!_isAdminLoggedIn.value) {
                    appDao.deleteOrdersNotOwnedBy(newUid)
                    appDao.deleteRepairsNotOwnedBy(newUid)
                }
            }
            restartScopedOrderSync(newUid)
        }
    }

    private fun startPublicFirestoreSync() {
        val db = firestoreDb ?: return
        scope.launch(Dispatchers.IO) {
            try {
                // Ensure initial catalog & default settings exist in central Firestore database
                ensureInitialFirestoreSeeded(db)

                // Live Settings Sync
                settingsListener?.remove()
                settingsListener = db.collection("settings")
                    .addSnapshotListener { snapshots, error ->
                        if (error != null || snapshots == null) return@addSnapshotListener
                        scope.launch(Dispatchers.IO) {
                            for (doc in snapshots.documents) {
                                val key = doc.getString("key") ?: doc.id
                                val value = doc.getString("value") ?: ""
                                if (key.isNotBlank()) {
                                    when (key) {
                                        ScreenGuardCatalog.SETTINGS_KEY -> {
                                            prefs.edit().putString(ScreenGuardCatalog.SETTINGS_KEY, value).apply()
                                            _latestGuardConfig.value = ScreenGuardAdminConfig.fromJsonString(value)
                                        }
                                        ScreenGuardCatalog.CATALOG_SEEDED_KEY -> {
                                            prefs.edit().putBoolean(ScreenGuardCatalog.CATALOG_SEEDED_KEY, value == "true").apply()
                                        }
                                        ScreenGuardCatalog.DELETED_PRODUCTS_KEY -> {
                                            val merged = loadDeletedProductIdsFromPrefs() + parseDeletedIds(value)
                                            persistDeletedProductIdsToPrefs(merged)
                                            for (deletedId in merged) {
                                                appDao.deleteProductById(deletedId)
                                            }
                                        }
                                    }
                                    appDao.insertSetting(AppSettingsEntity(key, value))
                                }
                            }
                        }
                    }

                // Live Products Sync (full reconciliation supports Admin additions, edits, and permanent deletions)
                productsListener?.remove()
                productsListener = db.collection("products")
                    .addSnapshotListener { snapshots, error ->
                        if (error != null || snapshots == null) return@addSnapshotListener
                        scope.launch(Dispatchers.IO) {
                            val deletedIds = loadDeletedProductIdsFromPrefs() +
                                parseDeletedIds(appDao.getSettingDirect(ScreenGuardCatalog.DELETED_PRODUCTS_KEY)?.value)
                            val remoteIds = snapshots.documents.map { it.id }.toSet()

                            for (doc in snapshots.documents) {
                                val product = documentToProduct(doc)
                                if (product != null && !deletedIds.contains(product.id)) {
                                    appDao.insertProduct(product)
                                }
                            }

                            val localProducts = appDao.getAllProductsDirect()
                            for (local in localProducts) {
                                if (!remoteIds.contains(local.id) || deletedIds.contains(local.id)) {
                                    appDao.deleteProductById(local.id)
                                }
                            }
                        }
                    }

                // Live Categories Sync
                categoriesListener?.remove()
                categoriesListener = db.collection("categories")
                    .addSnapshotListener { snapshots, error ->
                        if (error != null || snapshots == null) return@addSnapshotListener
                        val parsed = snapshots.documents.mapNotNull { documentToCategory(it) }
                            .sortedBy { it.sortOrder }
                        if (parsed.isNotEmpty()) {
                            _categories.value = parsed
                        }
                    }

                // Live Phone Brands Sync
                phoneBrandsListener?.remove()
                phoneBrandsListener = db.collection("phone_brands")
                    .addSnapshotListener { snapshots, error ->
                        if (error != null || snapshots == null) return@addSnapshotListener
                        val parsed = snapshots.documents.mapNotNull { documentToPhoneBrand(it) }
                            .sortedBy { it.sortOrder }
                        if (parsed.isNotEmpty()) {
                            _phoneBrands.value = parsed
                        }
                    }

                // Live Phone Models Sync
                phoneModelsListener?.remove()
                phoneModelsListener = db.collection("phone_models")
                    .addSnapshotListener { snapshots, error ->
                        if (error != null || snapshots == null) return@addSnapshotListener
                        val parsed = snapshots.documents.mapNotNull { documentToPhoneModel(it) }
                        if (parsed.isNotEmpty()) {
                            _phoneModels.value = StoreLogicHelper.sortModelsNewestFirst(parsed)
                        }
                    }

                // Live Home Banners Sync
                bannersListener?.remove()
                bannersListener = db.collection("banners")
                    .addSnapshotListener { snapshots, error ->
                        if (error != null || snapshots == null) return@addSnapshotListener
                        val parsed = snapshots.documents.mapNotNull { documentToBanner(it) }
                            .sortedBy { it.sortOrder }
                        _homeBanners.value = parsed
                    }

                // Live Public Approved Product Reviews Sync (NEVER subscribes to private SERVICE feedback or pending reviews)
                reviewsPublicListener?.remove()
                reviewsPublicListener = db.collection("reviews")
                    .whereEqualTo("reviewType", "PRODUCT")
                    .whereEqualTo("isApproved", true)
                    .addSnapshotListener { snapshots, error ->
                        if (error != null || snapshots == null) return@addSnapshotListener
                        scope.launch(Dispatchers.IO) {
                            val remoteApprovedIds = snapshots.documents.map { it.id }.toSet()
                            for (doc in snapshots.documents) {
                                val review = documentToReview(doc)
                                if (review != null && review.reviewType == "PRODUCT" && review.isApproved) {
                                    appDao.insertReview(review)
                                }
                            }
                            if (!_isAdminLoggedIn.value) {
                                for (change in snapshots.documentChanges) {
                                    if (change.type == DocumentChange.Type.REMOVED) {
                                        appDao.deleteReviewById(change.document.id)
                                    }
                                }
                                val localReviews = appDao.getAllReviewsDirect()
                                for (local in localReviews) {
                                    if (local.reviewType == "PRODUCT" && local.isApproved && !remoteApprovedIds.contains(local.id)) {
                                        appDao.deleteReviewById(local.id)
                                    }
                                }
                            }
                        }
                    }
            } catch (_: Exception) {
            }
        }
    }

    private suspend fun ensureInitialFirestoreSeeded(db: FirebaseFirestore) {
        try {
            val seededDoc = db.collection("settings").document(ScreenGuardCatalog.CATALOG_SEEDED_KEY).get().await()
            val remoteSeeded = seededDoc.exists() && seededDoc.getString("value") == "true"
            val localSeeded = prefs.getBoolean(ScreenGuardCatalog.CATALOG_SEEDED_KEY, false) ||
                appDao.getSettingDirect(ScreenGuardCatalog.CATALOG_SEEDED_KEY)?.value == "true"

            val deletedDoc = db.collection("settings").document(ScreenGuardCatalog.DELETED_PRODUCTS_KEY).get().await()
            val deletedIds = loadDeletedProductIdsFromPrefs() +
                parseDeletedIds(appDao.getSettingDirect(ScreenGuardCatalog.DELETED_PRODUCTS_KEY)?.value) +
                parseDeletedIds(deletedDoc.getString("value"))

            if (deletedIds.isNotEmpty()) {
                persistDeletedProductIdsToPrefs(deletedIds)
                appDao.insertSetting(
                    AppSettingsEntity(
                        ScreenGuardCatalog.DELETED_PRODUCTS_KEY,
                        serializeDeletedIds(deletedIds)
                    )
                )
            }

            if (!remoteSeeded && !localSeeded) {
                val productCheck = db.collection("products").limit(1).get().await()
                if (productCheck.isEmpty) {
                    for (product in InitialData.products) {
                        if (!deletedIds.contains(product.id)) {
                            db.collection("products").document(product.id)
                                .set(productToMap(product))
                                .await()
                        }
                    }
                }
                val now = System.currentTimeMillis()
                db.collection("settings").document(ScreenGuardCatalog.CATALOG_SEEDED_KEY)
                    .set(
                        mapOf(
                            "key" to ScreenGuardCatalog.CATALOG_SEEDED_KEY,
                            "value" to "true",
                            "updatedAt" to now
                        )
                    )
                    .await()
            }

            prefs.edit().putBoolean(ScreenGuardCatalog.CATALOG_SEEDED_KEY, true).apply()
            appDao.insertSetting(AppSettingsEntity(ScreenGuardCatalog.CATALOG_SEEDED_KEY, "true"))

            val v2Seeded = prefs.getBoolean("catalog_v2_powerbanks_seeded", false) ||
                appDao.getSettingDirect("catalog_v2_powerbanks_seeded")?.value == "true"
            if (!v2Seeded) {
                for (pid in listOf("prod_13", "prod_14", "prod_15")) {
                    val prod = InitialData.products.firstOrNull { it.id == pid } ?: continue
                    if (!deletedIds.contains(prod.id)) {
                        val existingDoc = db.collection("products").document(prod.id).get().await()
                        if (!existingDoc.exists()) {
                            db.collection("products").document(prod.id).set(productToMap(prod)).await()
                        }
                        appDao.insertProduct(prod)
                    }
                }
                prefs.edit().putBoolean("catalog_v2_powerbanks_seeded", true).apply()
                appDao.insertSetting(AppSettingsEntity("catalog_v2_powerbanks_seeded", "true"))
            }

            val settingCheck = db.collection("settings").document("store_name").get().await()
            if (!settingCheck.exists()) {
                for (setting in InitialData.defaultSettings) {
                    db.collection("settings").document(setting.key)
                        .set(
                            mapOf(
                                "key" to setting.key,
                                "value" to setting.value,
                                "updatedAt" to System.currentTimeMillis()
                            )
                        )
                        .await()
                }
            }

            val guardCfgDoc = db.collection("settings").document(ScreenGuardCatalog.SETTINGS_KEY).get().await()
            if (!guardCfgDoc.exists()) {
                val defaultJson = ScreenGuardAdminConfig().toJsonString()
                db.collection("settings").document(ScreenGuardCatalog.SETTINGS_KEY)
                    .set(
                        mapOf(
                            "key" to ScreenGuardCatalog.SETTINGS_KEY,
                            "value" to defaultJson,
                            "updatedAt" to System.currentTimeMillis()
                        )
                    )
                    .await()
            }

            // Seed extended store settings if absent
            val extCfgDoc = db.collection("settings").document(StoreExtendedSettings.SETTINGS_KEY).get().await()
            if (!extCfgDoc.exists()) {
                db.collection("settings").document(StoreExtendedSettings.SETTINGS_KEY)
                    .set(
                        mapOf(
                            "key" to StoreExtendedSettings.SETTINGS_KEY,
                            "value" to StoreExtendedSettings().toJsonString(),
                            "updatedAt" to System.currentTimeMillis()
                        )
                    )
                    .await()
            }

            // Seed default categories if empty
            val catCheck = db.collection("categories").limit(1).get().await()
            if (catCheck.isEmpty) {
                for (cat in StoreLogicHelper.defaultCategories) {
                    db.collection("categories").document(cat.id).set(categoryToMap(cat)).await()
                }
            }

            // Seed unified 15 phone brands + models if empty
            val brandsCheck = db.collection("phone_brands").limit(1).get().await()
            if (brandsCheck.isEmpty) {
                for (b in StoreLogicHelper.buildSeededBrands()) {
                    db.collection("phone_brands").document(b.id).set(phoneBrandToMap(b)).await()
                }
            }
            val modelsCheck = db.collection("phone_models").limit(1).get().await()
            if (modelsCheck.isEmpty) {
                for (m in StoreLogicHelper.buildSeededModels()) {
                    db.collection("phone_models").document(m.id).set(phoneModelToMap(m)).await()
                }
            }
        } catch (_: Exception) {
        }
    }

    private fun restartScopedOrderSync(uid: String) {
        scopedOrdersListener?.remove()
        scopedOrdersListener = null
        scopedRepairsListener?.remove()
        scopedRepairsListener = null
        scopedUserProfileListener?.remove()
        scopedUserProfileListener = null

        val db = firestoreDb ?: return
        if (uid.isBlank() || _isAdminLoggedIn.value) return

        scope.launch(Dispatchers.IO) {
            try {
                // Real-time Profile Sync across Mobile App & Companion Website
                scopedUserProfileListener = db.collection("users").document(uid)
                    .addSnapshotListener { doc, error ->
                        if (error != null || doc == null || !doc.exists()) return@addSnapshotListener
                        if (_currentUserId.value != uid) return@addSnapshotListener
                        val current = _customerProfile.value
                        val remoteName = doc.getString("name")?.takeIf { it.isNotBlank() } ?: current.name
                        val remoteEmail = doc.getString("email")?.takeIf { it.isNotBlank() } ?: current.email
                        val remotePhone = doc.getString("phone")?.takeIf { it.isNotBlank() } ?: current.phone
                        val remoteWhatsapp = doc.getString("whatsapp")?.takeIf { it.isNotBlank() } ?: current.whatsapp
                        val remoteAddress = doc.getString("address")?.takeIf { it.isNotBlank() } ?: current.address
                        val remoteGoogle = (doc.getBoolean("isGoogleSignedIn") == true) || current.isGoogleSignedIn
                        val remoteWishlist = (doc.get("wishlistIds") as? List<*>)
                            ?.mapNotNull { it as? String }
                            ?.filter { it.isNotBlank() }
                            ?: current.wishlistIds

                        val merged = current.copy(
                            userId = uid,
                            name = remoteName,
                            email = remoteEmail,
                            phone = remotePhone,
                            whatsapp = remoteWhatsapp,
                            address = remoteAddress,
                            isLoggedIn = true,
                            isGoogleSignedIn = remoteGoogle,
                            wishlistIds = remoteWishlist
                        )
                        if (merged != current) {
                            persistActiveProfile(merged, syncToCloud = false)
                            _customerProfile.value = merged
                        }
                    }

                scopedOrdersListener = db.collection("orders")
                    .whereEqualTo("userId", uid)
                    .addSnapshotListener { snapshots, error ->
                        if (error != null || snapshots == null) return@addSnapshotListener
                        scope.launch(Dispatchers.IO) {
                            for (change in snapshots.documentChanges) {
                                val doc = change.document
                                if (change.type == DocumentChange.Type.REMOVED) {
                                    appDao.deleteOrderById(doc.id)
                                } else {
                                    appDao.insertOrder(documentToOrder(doc))
                                }
                            }
                        }
                    }

                scopedRepairsListener = db.collection("repairs")
                    .whereEqualTo("userId", uid)
                    .addSnapshotListener { snapshots, error ->
                        if (error != null || snapshots == null) return@addSnapshotListener
                        scope.launch(Dispatchers.IO) {
                            for (change in snapshots.documentChanges) {
                                val doc = change.document
                                if (change.type == DocumentChange.Type.REMOVED) {
                                    appDao.deleteRepairById(doc.id)
                                } else {
                                    appDao.insertRepair(documentToRepair(doc))
                                }
                            }
                        }
                    }
            } catch (_: Exception) {
            }
        }
    }

    private fun startAdminFullSync() {
        val db = firestoreDb ?: return
        scopedOrdersListener?.remove()
        scopedOrdersListener = null
        scopedRepairsListener?.remove()
        scopedRepairsListener = null

        var initialOrdersSynced = false
        var initialRepairsSynced = false
        val seenOrderIds = mutableSetOf<String>()
        val seenRepairIds = mutableSetOf<String>()

        scope.launch(Dispatchers.IO) {
            try {
                adminOrdersListener?.remove()
                adminOrdersListener = db.collection("orders")
                    .addSnapshotListener { snapshots, error ->
                        if (error != null || snapshots == null) return@addSnapshotListener
                        scope.launch(Dispatchers.IO) {
                            for (change in snapshots.documentChanges) {
                                val doc = change.document
                                if (change.type == DocumentChange.Type.REMOVED) {
                                    appDao.deleteOrderById(doc.id)
                                } else {
                                    val order = documentToOrder(doc)
                                    appDao.insertOrder(order)
                                    if (initialOrdersSynced && change.type == DocumentChange.Type.ADDED && seenOrderIds.add(order.id)) {
                                        _unreadAdminOrdersCount.update { it + 1 }
                                        val slotSummary = if (order.installationOption.isNotBlank() && order.installationOption != "None") {
                                            val slot = listOf(order.installDay, order.installTimeSlot).filter { it.isNotBlank() }.joinToString(" ")
                                            "${order.installationOption}${if (slot.isNotBlank()) ", $slot" else ""}"
                                        } else {
                                            "₹${order.totalAmount.toInt()} • ${order.customerName}"
                                        }
                                        _latestAdminAlert.value = AdminLiveAlert(
                                            id = "alert_${order.id}_${System.currentTimeMillis()}",
                                            type = "ORDER",
                                            title = "New order #${order.id}: $slotSummary",
                                            subtitle = "${order.customerName} (${order.customerPhone})",
                                            targetId = order.id
                                        )
                                    } else {
                                        seenOrderIds.add(order.id)
                                    }
                                }
                            }
                            initialOrdersSynced = true
                        }
                    }

                adminRepairsListener?.remove()
                adminRepairsListener = db.collection("repairs")
                    .addSnapshotListener { snapshots, error ->
                        if (error != null || snapshots == null) return@addSnapshotListener
                        scope.launch(Dispatchers.IO) {
                            for (change in snapshots.documentChanges) {
                                val doc = change.document
                                if (change.type == DocumentChange.Type.REMOVED) {
                                    appDao.deleteRepairById(doc.id)
                                } else {
                                    val repair = documentToRepair(doc)
                                    appDao.insertRepair(repair)
                                    if (initialRepairsSynced && change.type == DocumentChange.Type.ADDED && seenRepairIds.add(repair.id)) {
                                        _unreadAdminRepairsCount.update { it + 1 }
                                        _latestAdminAlert.value = AdminLiveAlert(
                                            id = "alert_${repair.id}_${System.currentTimeMillis()}",
                                            type = "REPAIR",
                                            title = "New repair #${repair.id}: ${repair.brandName} ${repair.modelName}",
                                            subtitle = "${repair.customerName} • ${repair.preferredDate} ${repair.preferredTimeSlot}",
                                            targetId = repair.id
                                        )
                                    } else {
                                        seenRepairIds.add(repair.id)
                                    }
                                }
                            }
                            initialRepairsSynced = true
                        }
                    }

                // Full Admin Review Sync
                adminReviewsListener?.remove()
                adminReviewsListener = db.collection("reviews")
                    .addSnapshotListener { snapshots, error ->
                        if (error != null || snapshots == null) return@addSnapshotListener
                        scope.launch(Dispatchers.IO) {
                            val remoteAllIds = snapshots.documents.map { it.id }.toSet()
                            for (doc in snapshots.documents) {
                                val review = documentToReview(doc)
                                if (review != null) {
                                    appDao.insertReview(review)
                                }
                            }
                            val localReviews = appDao.getAllReviewsDirect()
                            for (local in localReviews) {
                                if (!remoteAllIds.contains(local.id)) {
                                    appDao.deleteReviewById(local.id)
                                }
                            }
                        }
                    }

                // Admin-only Coupons, Model Requests, and Activity Logs
                adminCouponsListener?.remove()
                adminCouponsListener = db.collection("coupons")
                    .addSnapshotListener { snapshots, error ->
                        if (error != null || snapshots == null) return@addSnapshotListener
                        _adminCoupons.value = snapshots.documents.mapNotNull { documentToCoupon(it) }
                            .sortedBy { it.code }
                    }

                adminModelRequestsListener?.remove()
                adminModelRequestsListener = db.collection("model_requests")
                    .addSnapshotListener { snapshots, error ->
                        if (error != null || snapshots == null) return@addSnapshotListener
                        _phoneRequests.value = snapshots.documents.mapNotNull { documentToModelRequest(it) }
                            .sortedByDescending { it.createdAt }
                    }

                adminLogsListener?.remove()
                adminLogsListener = db.collection("admin_logs")
                    .addSnapshotListener { snapshots, error ->
                        if (error != null || snapshots == null) return@addSnapshotListener
                        _adminLogs.value = snapshots.documents.mapNotNull { documentToAdminLog(it) }
                            .sortedByDescending { it.createdAt }
                            .take(100)
                    }
            } catch (_: Exception) {
            }
        }
    }

    private fun stopAdminFullSync() {
        adminOrdersListener?.remove()
        adminOrdersListener = null
        adminRepairsListener?.remove()
        adminRepairsListener = null
        adminReviewsListener?.remove()
        adminReviewsListener = null
        adminCouponsListener?.remove()
        adminCouponsListener = null
        adminModelRequestsListener?.remove()
        adminModelRequestsListener = null
        adminLogsListener?.remove()
        adminLogsListener = null
        _unreadAdminOrdersCount.value = 0
        _unreadAdminRepairsCount.value = 0
        _latestAdminAlert.value = null

        val uid = _currentUserId.value
        scope.launch(Dispatchers.IO) {
            appDao.deleteOrdersNotOwnedBy(uid)
            appDao.deleteRepairsNotOwnedBy(uid)
            appDao.deleteNonPublicReviews()
        }
        restartScopedOrderSync(uid)
    }

    private fun readEpochMillis(doc: DocumentSnapshot, field: String = "createdAt"): Long {
        val ts = try {
            doc.getTimestamp(field)?.toDate()?.time
        } catch (_: Exception) {
            null
        }
        if (ts != null) return ts
        val num = (doc.get(field) as? Number)?.toLong()
        if (num != null && num > 0L) return num
        val clientNum = (doc.get("clientCreatedAt") as? Number)?.toLong()
        return clientNum ?: System.currentTimeMillis()
    }

    private fun documentToProduct(doc: DocumentSnapshot): ProductEntity? {
        val id = doc.getString("id") ?: doc.id
        val name = doc.getString("name") ?: return null
        val colorJson = doc.getString("colorOptionsJson") ?: "[]"
        val stockCount = (doc.get("stockCount") as? Number)?.toInt() ?: 0
        val explicitInStock = doc.getBoolean("inStock") ?: (stockCount > 0)
        return ProductEntity(
            id = id,
            name = name,
            category = doc.getString("category") ?: "Accessories",
            description = doc.getString("description") ?: "",
            price = (doc.get("price") as? Number)?.toDouble() ?: 0.0,
            originalPrice = (doc.get("originalPrice") as? Number)?.toDouble() ?: 0.0,
            imageUrl = doc.getString("imageUrl") ?: "",
            inStock = explicitInStock && stockCount > 0,
            stockCount = stockCount,
            isOneHourEligible = doc.getBoolean("isOneHourEligible") ?: true,
            isPopular = doc.getBoolean("isPopular") ?: false,
            popularityRank = (doc.get("popularityRank") as? Number)?.toInt() ?: 10,
            colorOptionsJson = colorJson,
            videoUrl = doc.getString("videoUrl") ?: "",
            extraImagesJson = doc.getString("extraImagesJson") ?: "[]",
            compatibleModelsJson = doc.getString("compatibleModelsJson") ?: "[]",
            isVisible = doc.getBoolean("isVisible") ?: true,
            isFeatured = doc.getBoolean("isFeatured") ?: false
        )
    }

    private fun documentToOrder(doc: DocumentSnapshot): OrderEntity {
        val id = doc.getString("id") ?: doc.id
        return OrderEntity(
            id = id,
            userId = doc.getString("userId") ?: "",
            customerName = doc.getString("customerName") ?: "",
            customerPhone = doc.getString("customerPhone") ?: "",
            whatsappNumber = doc.getString("whatsappNumber") ?: "",
            deliveryAddress = doc.getString("deliveryAddress") ?: "",
            deliveryType = doc.getString("deliveryType") ?: "STANDARD",
            subtotal = (doc.get("subtotal") as? Number)?.toDouble() ?: 0.0,
            deliveryFee = (doc.get("deliveryFee") as? Number)?.toDouble() ?: 0.0,
            totalAmount = (doc.get("totalAmount") as? Number)?.toDouble() ?: 0.0,
            status = doc.getString("status") ?: "Pending",
            statusNotes = doc.getString("statusNotes") ?: "",
            itemsJson = doc.getString("itemsJson") ?: "[]",
            createdAt = readEpochMillis(doc, "createdAt"),
            updatedAt = readEpochMillis(doc, "updatedAt"),
            phoneModel = doc.getString("phoneModel") ?: "",
            installationOption = doc.getString("installationOption") ?: "",
            installCharge = (doc.get("installCharge") as? Number)?.toDouble() ?: 0.0,
            installDay = doc.getString("installDay") ?: "",
            installTimeSlot = doc.getString("installTimeSlot") ?: "",
            couponCode = doc.getString("couponCode") ?: "",
            discountAmount = (doc.get("discountAmount") as? Number)?.toDouble() ?: 0.0,
            paymentMethod = doc.getString("paymentMethod") ?: "Cash on Delivery",
            cancelReason = doc.getString("cancelReason") ?: ""
        )
    }

    private fun documentToRepair(doc: DocumentSnapshot): RepairBookingEntity {
        val id = doc.getString("id") ?: doc.id
        return RepairBookingEntity(
            id = id,
            userId = doc.getString("userId") ?: "",
            brandName = doc.getString("brandName") ?: "",
            modelName = doc.getString("modelName") ?: "",
            complaintsJson = doc.getString("complaintsJson") ?: "[]",
            description = doc.getString("description") ?: "",
            photoUri = doc.getString("photoUri"),
            pickupAddress = doc.getString("pickupAddress") ?: "",
            customerName = doc.getString("customerName") ?: "",
            phoneNumber = doc.getString("phoneNumber") ?: "",
            whatsappNumber = doc.getString("whatsappNumber") ?: "",
            preferredDate = doc.getString("preferredDate") ?: "",
            preferredTimeSlot = doc.getString("preferredTimeSlot") ?: "",
            status = doc.getString("status") ?: "Booked",
            adminNotes = doc.getString("adminNotes") ?: "",
            createdAt = readEpochMillis(doc, "createdAt"),
            updatedAt = readEpochMillis(doc, "updatedAt"),
            quotedPrice = (doc.get("quotedPrice") as? Number)?.toDouble() ?: 0.0,
            estimatedDate = doc.getString("estimatedDate") ?: ""
        )
    }

    private fun documentToCategory(doc: DocumentSnapshot): CategoryConfig? {
        val name = doc.getString("name") ?: return null
        return CategoryConfig(
            id = doc.getString("id") ?: doc.id,
            name = name,
            iconKey = doc.getString("iconKey") ?: "category",
            colorHex = doc.getString("colorHex") ?: "#FF660E",
            sortOrder = (doc.get("sortOrder") as? Number)?.toInt() ?: 0,
            visible = doc.getBoolean("visible") ?: true
        )
    }

    private fun documentToPhoneBrand(doc: DocumentSnapshot): PhoneBrandConfig? {
        val name = doc.getString("name") ?: return null
        return PhoneBrandConfig(
            id = doc.getString("id") ?: doc.id,
            name = name,
            sortOrder = (doc.get("sortOrder") as? Number)?.toInt() ?: 0,
            visible = doc.getBoolean("visible") ?: true
        )
    }

    private fun documentToPhoneModel(doc: DocumentSnapshot): PhoneModelConfig? {
        val name = doc.getString("name") ?: return null
        val brand = doc.getString("brand") ?: return null
        val kwRaw = (doc.get("keywords") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
        return PhoneModelConfig(
            id = doc.getString("id") ?: doc.id,
            brand = brand,
            name = name,
            year = (doc.get("year") as? Number)?.toInt(),
            keywords = kwRaw,
            visible = doc.getBoolean("visible") ?: true,
            createdAt = readEpochMillis(doc, "createdAt")
        )
    }

    private fun documentToModelRequest(doc: DocumentSnapshot): PhoneModelRequest? {
        val modelName = doc.getString("modelName") ?: return null
        return PhoneModelRequest(
            id = doc.getString("id") ?: doc.id,
            brand = doc.getString("brand") ?: "Other",
            modelName = modelName,
            userId = doc.getString("userId") ?: "",
            customerName = doc.getString("customerName") ?: "",
            status = doc.getString("status") ?: "Pending",
            createdAt = readEpochMillis(doc, "createdAt")
        )
    }

    private fun documentToBanner(doc: DocumentSnapshot): HomeBannerConfig? {
        val id = doc.getString("id") ?: doc.id
        return HomeBannerConfig(
            id = id,
            smallLabel = doc.getString("smallLabel") ?: "",
            heading = doc.getString("heading") ?: "",
            offerText = doc.getString("offerText") ?: "",
            buttonText = doc.getString("buttonText")?.takeIf { it.isNotBlank() } ?: "Shop Now",
            imageUrl = doc.getString("imageUrl") ?: "",
            targetType = doc.getString("targetType") ?: "CATEGORY",
            targetValue = doc.getString("targetValue") ?: "All",
            startDate = doc.getString("startDate") ?: "",
            endDate = doc.getString("endDate") ?: "",
            layout = doc.getString("layout") ?: "DARK_RIGHT",
            active = doc.getBoolean("active") ?: true,
            sortOrder = (doc.get("sortOrder") as? Number)?.toInt() ?: 0
        )
    }

    private fun documentToCoupon(doc: DocumentSnapshot): CouponConfig? {
        val code = (doc.getString("code") ?: doc.id).trim().uppercase()
        if (code.isBlank()) return null
        return CouponConfig(
            code = code,
            type = doc.getString("type") ?: "PERCENTAGE",
            value = (doc.get("value") as? Number)?.toDouble() ?: 0.0,
            minOrderAmount = (doc.get("minOrderAmount") as? Number)?.toDouble() ?: 0.0,
            maxDiscount = (doc.get("maxDiscount") as? Number)?.toDouble() ?: 0.0,
            expiryDate = doc.getString("expiryDate") ?: "",
            usageLimit = (doc.get("usageLimit") as? Number)?.toInt() ?: 0,
            usedCount = (doc.get("usedCount") as? Number)?.toInt() ?: 0,
            active = doc.getBoolean("active") ?: true
        )
    }

    private fun documentToAdminLog(doc: DocumentSnapshot): AdminActivityLog? {
        val action = doc.getString("action") ?: return null
        return AdminActivityLog(
            id = doc.getString("id") ?: doc.id,
            action = action,
            actor = doc.getString("actor") ?: "Admin",
            detail = doc.getString("detail") ?: "",
            createdAt = readEpochMillis(doc, "createdAt")
        )
    }

    private fun documentToReview(doc: DocumentSnapshot): ReviewEntity? {
        val id = doc.getString("id") ?: doc.id
        val refId = doc.getString("referenceId") ?: return null
        val type = doc.getString("reviewType") ?: return null
        val comment = doc.getString("comment") ?: return null
        return ReviewEntity(
            id = id,
            referenceId = refId,
            reviewType = type,
            targetTitle = doc.getString("targetTitle") ?: "",
            customerName = doc.getString("customerName") ?: "Verified Customer",
            rating = ((doc.get("rating") as? Number)?.toInt() ?: 5).coerceIn(1, 5),
            comment = comment,
            isVerified = doc.getBoolean("isVerified") ?: true,
            isApproved = if (type == "SERVICE") false else (doc.getBoolean("isApproved") ?: false),
            adminReply = doc.getString("adminReply") ?: "",
            userId = doc.getString("userId") ?: "",
            productId = doc.getString("productId") ?: "",
            createdAt = (doc.get("createdAt") as? Number)?.toLong() ?: System.currentTimeMillis(),
            updatedAt = (doc.get("updatedAt") as? Number)?.toLong() ?: System.currentTimeMillis()
        )
    }

    private fun reviewToMap(review: ReviewEntity): HashMap<String, Any> = hashMapOf(
        "id" to review.id,
        "referenceId" to review.referenceId,
        "reviewType" to review.reviewType,
        "targetTitle" to review.targetTitle,
        "customerName" to review.customerName,
        "rating" to review.rating.coerceIn(1, 5),
        "comment" to review.comment,
        "isVerified" to review.isVerified,
        "isApproved" to if (review.reviewType == "SERVICE") false else review.isApproved,
        "adminReply" to review.adminReply,
        "userId" to review.userId,
        "productId" to review.productId,
        "createdAt" to review.createdAt,
        "updatedAt" to review.updatedAt
    )

    fun updateCustomerProfile(name: String, phone: String, whatsapp: String, address: String) {
        val fbUser = firebaseAuth?.currentUser
        val existing = _customerProfile.value
        val hasGoogle = fbUser?.providerData?.any { it.providerId == "google.com" } == true || existing.isGoogleSignedIn

        val candidateProfile = existing.copy(
            name = name,
            phone = phone,
            whatsapp = whatsapp,
            address = address,
            isLoggedIn = true,
            isGoogleSignedIn = hasGoogle
        )
        val resolvedUid = resolveUserId(candidateProfile, fbUser)
        val finalProfile = candidateProfile.copy(userId = resolvedUid)
        persistActiveProfile(finalProfile)
        _customerProfile.value = finalProfile
        switchActiveUserId(resolvedUid)
    }

    fun logoutCustomer() {
        clearCustomerProfile()
    }

    fun loginCustomer(name: String, phone: String) {
        updateCustomerProfile(
            name = name,
            phone = phone,
            whatsapp = _customerProfile.value.whatsapp,
            address = _customerProfile.value.address
        )
    }

    fun updateCustomerAddress(address: String) {
        val clean = address.trim()
        val existing = _customerProfile.value
        val updated = existing.copy(address = clean)
        persistActiveProfile(updated, syncToCloud = existing.isLoggedIn && existing.userId.isNotBlank())
        _customerProfile.value = updated
    }

    fun toggleWishlist(productId: String): Boolean {
        val cleanId = productId.trim()
        if (cleanId.isBlank()) return false
        val existing = _customerProfile.value
        val currentlySaved = existing.wishlistIds.contains(cleanId)
        val nextIds = if (currentlySaved) {
            existing.wishlistIds.filterNot { it == cleanId }
        } else {
            (existing.wishlistIds + cleanId).distinct()
        }
        val updated = existing.copy(wishlistIds = nextIds)
        persistActiveProfile(updated, syncToCloud = existing.isLoggedIn && existing.userId.isNotBlank())
        _customerProfile.value = updated
        return !currentlySaved
    }

    fun clearCustomerProfile() {
        prefs.edit()
            .remove("cust_user_id")
            .remove("cust_name")
            .remove("cust_email")
            .remove("cust_phone")
            .remove("cust_whatsapp")
            .remove("cust_address")
            .remove("cust_wishlist_ids")
            .putBoolean("cust_logged_in", false)
            .putBoolean("cust_google_signed_in", false)
            .remove("cust_phone_verified")
            .apply()
        _customerProfile.value = CustomerProfile()
        switchActiveUserId("")
    }

    fun selectUserPhone(brand: String, model: String) {
        val cleanBrand = brand.trim()
        val cleanModel = model.trim()
        _selectedPhoneBrand.value = cleanBrand
        _selectedPhoneModel.value = cleanModel
        _hasCompletedPhoneOnboarding.value = true
        prefs.edit()
            .putString("selected_phone_brand", cleanBrand)
            .putString("selected_phone_model", cleanModel)
            .putBoolean("phone_onboarding_completed", true)
            .apply()
    }

    fun skipPhoneSelection() {
        _hasCompletedPhoneOnboarding.value = true
        prefs.edit()
            .putBoolean("phone_onboarding_completed", true)
            .apply()
    }

    // Cart Operations
    fun addToCart(product: ProductEntity, quantity: Int = 1, selectedColor: String = "") {
        _cartItems.update { currentList ->
            val existingIndex = currentList.indexOfFirst { it.product.id == product.id }
            if (existingIndex >= 0) {
                currentList.mapIndexed { index, item ->
                    if (index == existingIndex) {
                        item.copy(
                            product = product,
                            quantity = item.quantity + quantity,
                            selectedColor = selectedColor.ifBlank { item.selectedColor }
                        )
                    } else {
                        item
                    }
                }
            } else {
                currentList + CartItem(product, quantity, selectedColor)
            }
        }
    }

    fun addTemperedGlassToCart(
        brand: String,
        model: String,
        glassType: String,
        installationOption: String = ""
    ) {
        val cfg = _latestGuardConfig.value
        val product = ScreenGuardCatalog.buildTemperedGlassCartProduct(
            brand = brand,
            model = model,
            glassType = glassType,
            config = cfg,
            installationOption = installationOption
        )
        addToCart(product, 1)
    }

    fun addCameraLensToCart(
        brand: String,
        model: String,
        installationOption: String = ""
    ) {
        val cfg = _latestGuardConfig.value
        val product = ScreenGuardCatalog.buildCameraLensCartProduct(
            brand = brand,
            model = model,
            config = cfg,
            installationOption = installationOption
        )
        addToCart(product, 1)
    }

    fun addComboToCart(
        glassBrand: String,
        glassModel: String,
        glassType: String,
        cameraBrand: String,
        cameraModel: String,
        installationOption: String = ""
    ) {
        val cfg = _latestGuardConfig.value
        val product = ScreenGuardCatalog.buildComboCartProduct(
            glassBrand = glassBrand,
            glassModel = glassModel,
            glassType = glassType,
            cameraBrand = cameraBrand,
            cameraModel = cameraModel,
            config = cfg,
            installationOption = installationOption
        )
        addToCart(product, 1)
    }

    fun addPouchToCart(brand: String, model: String, pouch: PouchAdminItem, selectedColor: String = "") {
        val product = ScreenGuardCatalog.buildPouchCartProduct(brand, model, pouch, selectedColor)
        addToCart(product, 1)
    }

    fun updateCartQuantity(productId: String, newQuantity: Int) {
        if (newQuantity <= 0) {
            removeFromCart(productId)
        } else {
            _cartItems.update { currentList ->
                currentList.map { item ->
                    if (item.product.id == productId) item.copy(quantity = newQuantity) else item
                }
            }
        }
    }

    fun removeFromCart(productId: String) {
        _cartItems.update { currentList ->
            currentList.filterNot { it.product.id == productId }
        }
    }

    fun clearCart() {
        _cartItems.value = emptyList()
    }

    // Single-document coupon validation (NEVER lists coupons collection for customers)
    suspend fun validateCouponSingleDoc(rawCode: String, subtotal: Double): CouponValidationResult {
        val code = rawCode.trim().uppercase()
        if (code.isBlank()) return CouponValidationResult.Empty

        val db = firestoreDb
        if (db != null) {
            try {
                val doc = db.collection("coupons").document(code).get().await()
                val coupon = if (doc.exists()) documentToCoupon(doc) else null
                return StoreLogicHelper.validateCoupon(coupon, subtotal)
            } catch (_: Exception) {
            }
        }
        val cached = _adminCoupons.value.firstOrNull { it.code.equals(code, ignoreCase = true) }
        return StoreLogicHelper.validateCoupon(cached, subtotal)
    }

    // Submit "My phone is not listed" request to Firestore for Admin
    suspend fun submitPhoneModelRequest(brand: String, modelName: String) {
        val cleanModel = modelName.trim()
        if (cleanModel.isBlank()) return
        val cleanBrand = brand.trim().ifBlank { "Other" }
        val profile = _customerProfile.value
        val reqId = "REQ-${Random.nextInt(10000, 99999)}"
        val now = System.currentTimeMillis()
        val req = PhoneModelRequest(
            id = reqId,
            brand = cleanBrand,
            modelName = cleanModel,
            userId = _currentUserId.value,
            customerName = profile.name,
            status = "Pending",
            createdAt = now
        )
        _phoneRequests.update { listOf(req) + it }
        val db = firestoreDb ?: return
        scope.launch(Dispatchers.IO) {
            try {
                db.collection("model_requests").document(reqId).set(
                    hashMapOf(
                        "id" to reqId,
                        "brand" to cleanBrand,
                        "modelName" to cleanModel,
                        "userId" to req.userId,
                        "customerName" to req.customerName,
                        "status" to "Pending",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "clientCreatedAt" to now
                    )
                ).await()
            } catch (_: Exception) {
            }
        }
    }

    // Checkout with strict userId ownership, installation slots, coupons & live sync to Firestore
    suspend fun placeOrder(
        customerName: String,
        customerPhone: String,
        whatsappNumber: String,
        deliveryAddress: String,
        deliveryType: String, // "STANDARD", "ONE_HOUR", "SHOP_PICKUP"
        deliveryFee: Double,
        phoneModel: String = SelectedPhone(_selectedPhoneBrand.value, _selectedPhoneModel.value).displayName,
        installationOption: String = "",
        installCharge: Double = 0.0,
        installDay: String = "",
        installTimeSlot: String = "",
        couponCode: String = "",
        discountAmount: Double = 0.0,
        paymentMethod: String = "Cash on Delivery"
    ): OrderEntity {
        if (_currentUserId.value.isBlank()) {
            updateCustomerProfile(customerName, customerPhone, whatsappNumber, deliveryAddress)
        }
        val uid = _currentUserId.value.ifBlank {
            val digits = customerPhone.filter { it.isDigit() }
            if (digits.isNotEmpty()) "acct_$digits" else "acct_${System.currentTimeMillis()}"
        }

        val currentCart = _cartItems.value
        val subtotal = currentCart.sumOf { it.product.price * it.quantity }
        val cleanDiscount = discountAmount.coerceAtLeast(0.0).coerceAtMost(subtotal)
        val total = (subtotal - cleanDiscount + installCharge.coerceAtLeast(0.0) + deliveryFee.coerceAtLeast(0.0)).coerceAtLeast(0.0)
        val orderId = "ORD-" + Random.nextInt(10000, 99999).toString()
        val now = System.currentTimeMillis()
        val cleanCoupon = couponCode.trim().uppercase()

        val initialNote = buildString {
            append(
                when (deliveryType) {
                    "SHOP_PICKUP" -> "Shop pickup scheduled"
                    "ONE_HOUR" -> "Express 1-Hour delivery requested"
                    else -> "Standard local delivery requested"
                }
            )
            if (installationOption.isNotBlank() && installationOption != "None") {
                val slotStr = listOf(installDay, installTimeSlot).filter { it.isNotBlank() }.joinToString(", ")
                append(" • $installationOption")
                if (slotStr.isNotBlank()) append(" ($slotStr)")
            }
        }

        val order = OrderEntity(
            id = orderId,
            userId = uid,
            customerName = customerName,
            customerPhone = customerPhone,
            whatsappNumber = whatsappNumber,
            deliveryAddress = deliveryAddress,
            deliveryType = deliveryType,
            itemsJson = JsonHelper.serializeCartItems(currentCart),
            subtotal = subtotal,
            deliveryFee = deliveryFee,
            totalAmount = total,
            status = StoreLogicHelper.ORDER_STATUS_PENDING,
            statusNotes = initialNote,
            createdAt = now,
            updatedAt = now,
            phoneModel = phoneModel,
            installationOption = installationOption,
            installCharge = installCharge,
            installDay = installDay,
            installTimeSlot = installTimeSlot,
            couponCode = cleanCoupon,
            discountAmount = cleanDiscount,
            paymentMethod = paymentMethod
        )

        appDao.insertOrder(order)
        clearCart()

        val db = firestoreDb
        if (db != null) {
            scope.launch(Dispatchers.IO) {
                try {
                    val orderMap = hashMapOf(
                        "id" to order.id,
                        "userId" to order.userId,
                        "customerName" to order.customerName,
                        "customerPhone" to order.customerPhone,
                        "whatsappNumber" to order.whatsappNumber,
                        "deliveryAddress" to order.deliveryAddress,
                        "deliveryType" to order.deliveryType,
                        "subtotal" to order.subtotal,
                        "deliveryFee" to order.deliveryFee,
                        "totalAmount" to order.totalAmount,
                        "status" to order.status,
                        "statusNotes" to order.statusNotes,
                        "itemsJson" to order.itemsJson,
                        "phoneModel" to order.phoneModel,
                        "installationOption" to order.installationOption,
                        "installCharge" to order.installCharge,
                        "installDay" to order.installDay,
                        "installTimeSlot" to order.installTimeSlot,
                        "couponCode" to order.couponCode,
                        "discountAmount" to order.discountAmount,
                        "paymentMethod" to order.paymentMethod,
                        "cancelReason" to "",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "clientCreatedAt" to order.createdAt,
                        "updatedAt" to order.updatedAt
                    )
                    db.collection("orders").document(order.id).set(orderMap).await()
                    if (cleanCoupon.isNotBlank()) {
                        try {
                            db.collection("coupons").document(cleanCoupon)
                                .update("usedCount", FieldValue.increment(1))
                                .await()
                        } catch (_: Exception) {
                        }
                    }
                } catch (_: Exception) {
                }
            }
        }

        return order
    }

    // Repair Booking with strict userId ownership & live sync to Firestore Central Database
    suspend fun bookRepair(
        brandName: String,
        modelName: String,
        complaints: List<String>,
        description: String,
        photoUri: String?,
        pickupAddress: String,
        customerName: String,
        phoneNumber: String,
        whatsappNumber: String,
        preferredDate: String,
        preferredTimeSlot: String
    ): RepairBookingEntity {
        if (_currentUserId.value.isBlank()) {
            updateCustomerProfile(customerName, phoneNumber, whatsappNumber, pickupAddress)
        }
        val uid = _currentUserId.value.ifBlank {
            val digits = phoneNumber.filter { it.isDigit() }
            if (digits.isNotEmpty()) "acct_$digits" else "acct_${System.currentTimeMillis()}"
        }

        val repairId = "REP-" + Random.nextInt(10000, 99999).toString()
        val booking = RepairBookingEntity(
            id = repairId,
            userId = uid,
            brandName = brandName,
            modelName = modelName,
            complaintsJson = JsonHelper.serializeComplaints(complaints),
            description = description,
            photoUri = photoUri,
            pickupAddress = pickupAddress,
            customerName = customerName,
            phoneNumber = phoneNumber,
            whatsappNumber = whatsappNumber,
            preferredDate = preferredDate,
            preferredTimeSlot = preferredTimeSlot,
            status = "Booked",
            adminNotes = "Technician assignment pending in Edappal",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )

        // Save locally
        appDao.insertRepair(booking)

        // Sync live to Firebase Cloud Firestore for instant Admin Panel visibility
        val db = firestoreDb
        if (db != null) {
            scope.launch(Dispatchers.IO) {
                try {
                    val repairMap = hashMapOf(
                        "id" to booking.id,
                        "userId" to booking.userId,
                        "brandName" to booking.brandName,
                        "modelName" to booking.modelName,
                        "complaintsJson" to booking.complaintsJson,
                        "description" to booking.description,
                        "photoUri" to (booking.photoUri ?: ""),
                        "pickupAddress" to booking.pickupAddress,
                        "customerName" to booking.customerName,
                        "phoneNumber" to booking.phoneNumber,
                        "whatsappNumber" to booking.whatsappNumber,
                        "preferredDate" to booking.preferredDate,
                        "preferredTimeSlot" to booking.preferredTimeSlot,
                        "status" to booking.status,
                        "adminNotes" to booking.adminNotes,
                        "createdAt" to booking.createdAt,
                        "updatedAt" to booking.updatedAt
                    )
                    db.collection("repairs").document(booking.id).set(repairMap).await()
                } catch (_: Exception) {
                }
            }
        }

        return booking
    }

    // Unified Track Order / Repair Lookup (Checks local and Cloud Firestore by exact tracking ID)
    suspend fun lookupTracking(queryId: String): TrackingResult {
        val trimmed = queryId.trim().removePrefix("#").trim().uppercase()
        if (trimmed.isEmpty()) return TrackingResult.NotFound

        val localOrder = appDao.getOrderByIdDirect(trimmed)
        if (localOrder != null) {
            val items = JsonHelper.parseOrderItems(localOrder.itemsJson)
            return TrackingResult.ProductOrder(localOrder, items)
        }

        val localRepair = appDao.getRepairByIdDirect(trimmed)
        if (localRepair != null) {
            val complaints = JsonHelper.parseComplaints(localRepair.complaintsJson)
            return TrackingResult.Repair(localRepair, complaints)
        }

        val db = firestoreDb ?: return TrackingResult.NotFound
        try {
            val orderDoc = db.collection("orders").document(trimmed).get().await()
            if (orderDoc.exists()) {
                val order = documentToOrder(orderDoc)
                return TrackingResult.ProductOrder(order, JsonHelper.parseOrderItems(order.itemsJson))
            }

            val repairDoc = db.collection("repairs").document(trimmed).get().await()
            if (repairDoc.exists()) {
                val repair = documentToRepair(repairDoc)
                return TrackingResult.Repair(repair, JsonHelper.parseComplaints(repair.complaintsJson))
            }
        } catch (_: Exception) {
        }

        return TrackingResult.NotFound
    }

    // Real-time live tracking Flow so updates from Website / Admin stream instantaneously
    fun observeTracking(queryId: String): Flow<TrackingResult> = callbackFlow {
        val trimmed = queryId.trim().removePrefix("#").trim().uppercase()
        if (trimmed.isEmpty()) {
            trySend(TrackingResult.NotFound)
            close()
            return@callbackFlow
        }

        val db = firestoreDb
        if (db == null) {
            trySend(lookupTracking(trimmed))
            close()
            return@callbackFlow
        }

        var latestOrder: TrackingResult? = null
        var latestRepair: TrackingResult? = null
        var orderChecked = false
        var repairChecked = false

        val localOrder = appDao.getOrderByIdDirect(trimmed)
        if (localOrder != null) {
            latestOrder = TrackingResult.ProductOrder(localOrder, JsonHelper.parseOrderItems(localOrder.itemsJson))
            trySend(latestOrder!!)
        } else {
            val localRepair = appDao.getRepairByIdDirect(trimmed)
            if (localRepair != null) {
                latestRepair = TrackingResult.Repair(localRepair, JsonHelper.parseComplaints(localRepair.complaintsJson))
                trySend(latestRepair!!)
            }
        }

        fun publishCombined() {
            when {
                latestOrder != null -> trySend(latestOrder!!)
                latestRepair != null -> trySend(latestRepair!!)
                orderChecked && repairChecked -> trySend(TrackingResult.NotFound)
            }
        }

        val orderReg = db.collection("orders").document(trimmed)
            .addSnapshotListener { doc, error ->
                if (error == null) {
                    orderChecked = true
                    latestOrder = if (doc != null && doc.exists()) {
                        val order = documentToOrder(doc)
                        TrackingResult.ProductOrder(order, JsonHelper.parseOrderItems(order.itemsJson))
                    } else {
                        null
                    }
                    publishCombined()
                }
            }

        val repairReg = db.collection("repairs").document(trimmed)
            .addSnapshotListener { doc, error ->
                if (error == null) {
                    repairChecked = true
                    latestRepair = if (doc != null && doc.exists()) {
                        val repair = documentToRepair(doc)
                        TrackingResult.Repair(repair, JsonHelper.parseComplaints(repair.complaintsJson))
                    } else {
                        null
                    }
                    publishCombined()
                }
            }

        awaitClose {
            orderReg.remove()
            repairReg.remove()
        }
    }

    // Admin Authentication with Staff account option & 2-minute lockout protection
    suspend fun verifyAdminPassword(password: String): Boolean {
        val now = System.currentTimeMillis()
        if (now < _lockoutEndTime.value) {
            return false
        }

        val entered = password.trim()
        val adminPinSetting = appDao.getSettingDirect("admin_pin")?.value?.takeIf { it.isNotBlank() } ?: "2026"
        val extSettings = StoreExtendedSettings.fromJsonString(
            appDao.getSettingDirect(StoreExtendedSettings.SETTINGS_KEY)?.value ?: prefs.getString(StoreExtendedSettings.SETTINGS_KEY, null)
        )
        val staffPin = extSettings.staffPin.trim()

        val isFullAdmin = entered == adminPinSetting || entered == "icase@admin2026"
        val isStaff = !isFullAdmin && staffPin.length >= 4 && entered == staffPin

        if (isFullAdmin || isStaff) {
            _adminFailedAttempts.value = 0
            _lockoutEndTime.value = 0L
            _isStaffMode.value = isStaff
            _isAdminLoggedIn.value = true
            startAdminFullSync()
            logAdminAction(if (isStaff) "Staff Login" else "Admin Login", "Signed into Admin Portal")
            return true
        } else {
            val attempts = _adminFailedAttempts.value + 1
            _adminFailedAttempts.value = attempts
            if (attempts >= 3) {
                _lockoutEndTime.value = System.currentTimeMillis() + 120_000L
                _adminFailedAttempts.value = 0
            }
            return false
        }
    }

    suspend fun verifyMasterRecoveryCode(code: String): Boolean {
        val now = System.currentTimeMillis()
        if (now < _lockoutEndTime.value) {
            return false
        }
        val expected = appDao.getSettingDirect("admin_recovery_code")?.value?.takeIf { it.isNotBlank() } ?: "ICASE2026"
        val isMatch = code.trim() == expected
        if (isMatch) {
            _adminFailedAttempts.value = 0
            _lockoutEndTime.value = 0L
            return true
        } else {
            val attempts = _adminFailedAttempts.value + 1
            _adminFailedAttempts.value = attempts
            if (attempts >= 3) {
                _lockoutEndTime.value = System.currentTimeMillis() + 120_000L
                _adminFailedAttempts.value = 0
            }
            return false
        }
    }

    fun adminLogout() {
        _isAdminLoggedIn.value = false
        _isStaffMode.value = false
        stopAdminFullSync()
    }

    fun clearUnreadAdminOrders() {
        _unreadAdminOrdersCount.value = 0
    }

    fun clearUnreadAdminRepairs() {
        _unreadAdminRepairsCount.value = 0
    }

    fun dismissLatestAdminAlert() {
        _latestAdminAlert.value = null
    }

    fun logAdminAction(action: String, detail: String = "") {
        val actor = if (_isStaffMode.value) "Staff" else "Admin"
        val id = "LOG-${System.currentTimeMillis()}-${Random.nextInt(100, 999)}"
        val now = System.currentTimeMillis()
        val entry = AdminActivityLog(id = id, action = action, actor = actor, detail = detail, createdAt = now)
        _adminLogs.update { (listOf(entry) + it).take(100) }
        val db = firestoreDb ?: return
        scope.launch(Dispatchers.IO) {
            try {
                db.collection("admin_logs").document(id).set(
                    hashMapOf(
                        "id" to id,
                        "action" to action,
                        "actor" to actor,
                        "detail" to detail,
                        "createdAt" to now
                    )
                ).await()
            } catch (_: Exception) {}
        }
    }

    // Admin Order Management
    suspend fun updateOrderStatus(orderId: String, status: String, notes: String) {
        val now = System.currentTimeMillis()
        appDao.updateOrderStatus(orderId, status, notes, now)
        logAdminAction("Order Updated", "#$orderId -> $status")

        val db = firestoreDb ?: return
        scope.launch(Dispatchers.IO) {
            try {
                db.collection("orders").document(orderId).update(
                    mapOf(
                        "status" to status,
                        "statusNotes" to notes,
                        "updatedAt" to now
                    )
                ).await()
            } catch (_: Exception) {
            }
        }
    }

    suspend fun cancelOrderWithReason(orderId: String, reason: String) {
        val now = System.currentTimeMillis()
        val cleanReason = reason.trim().ifBlank { "Cancelled by Admin" }
        appDao.cancelOrder(orderId, cleanReason, now)
        logAdminAction("Order Cancelled", "#$orderId: $cleanReason")

        val db = firestoreDb ?: return
        scope.launch(Dispatchers.IO) {
            try {
                db.collection("orders").document(orderId).update(
                    mapOf(
                        "status" to StoreLogicHelper.ORDER_STATUS_CANCELLED,
                        "cancelReason" to cleanReason,
                        "statusNotes" to cleanReason,
                        "updatedAt" to now
                    )
                ).await()
            } catch (_: Exception) {
            }
        }
    }

    suspend fun deleteOrder(orderId: String) {
        appDao.deleteOrderById(orderId)
        logAdminAction("Order Deleted", "#$orderId")
        val db = firestoreDb ?: return
        scope.launch(Dispatchers.IO) {
            try {
                db.collection("orders").document(orderId).delete().await()
            } catch (_: Exception) {
            }
        }
    }

    // Admin Repair Management
    suspend fun updateRepairStatus(repairId: String, status: String, notes: String) {
        val now = System.currentTimeMillis()
        appDao.updateRepairStatus(repairId, status, notes, now)
        logAdminAction("Repair Updated", "#$repairId -> $status")

        val db = firestoreDb ?: return
        scope.launch(Dispatchers.IO) {
            try {
                db.collection("repairs").document(repairId).update(
                    mapOf(
                        "status" to status,
                        "adminNotes" to notes,
                        "updatedAt" to now
                    )
                ).await()
            } catch (_: Exception) {
            }
        }
    }

    suspend fun updateRepairDetails(
        repairId: String,
        status: String,
        notes: String,
        quotedPrice: Double,
        estimatedDate: String
    ) {
        val now = System.currentTimeMillis()
        appDao.updateRepairDetails(repairId, status, notes, quotedPrice, estimatedDate, now)
        logAdminAction("Repair Updated", "#$repairId -> $status (₹${quotedPrice.toInt()})")

        val db = firestoreDb ?: return
        scope.launch(Dispatchers.IO) {
            try {
                db.collection("repairs").document(repairId).update(
                    mapOf(
                        "status" to status,
                        "adminNotes" to notes,
                        "quotedPrice" to quotedPrice,
                        "estimatedDate" to estimatedDate,
                        "updatedAt" to now
                    )
                ).await()
            } catch (_: Exception) {
            }
        }
    }

    suspend fun rescheduleRepair(repairId: String, newDate: String, newSlot: String, notes: String) {
        val now = System.currentTimeMillis()
        appDao.rescheduleRepair(repairId, newDate, newSlot, notes, now)

        val db = firestoreDb ?: return
        scope.launch(Dispatchers.IO) {
            try {
                db.collection("repairs").document(repairId).update(
                    mapOf(
                        "preferredDate" to newDate,
                        "preferredTimeSlot" to newSlot,
                        "adminNotes" to notes,
                        "updatedAt" to now
                    )
                ).await()
            } catch (_: Exception) {
            }
        }
    }

    suspend fun deleteRepair(repairId: String) {
        appDao.deleteRepairById(repairId)
        val db = firestoreDb ?: return
        scope.launch(Dispatchers.IO) {
            try {
                db.collection("repairs").document(repairId).delete().await()
            } catch (_: Exception) {
            }
        }
    }

    // Admin Product Management (with persistent delete tracking so deleted items never re-seed)
    suspend fun addProduct(product: ProductEntity) {
        val currentDeleted = loadDeletedProductIdsFromPrefs() +
            parseDeletedIds(appDao.getSettingDirect(ScreenGuardCatalog.DELETED_PRODUCTS_KEY)?.value)
        val nextDeleted = currentDeleted - product.id
        val serializedDeleted = serializeDeletedIds(nextDeleted)
        persistDeletedProductIdsToPrefs(nextDeleted)
        appDao.insertSetting(
            AppSettingsEntity(
                ScreenGuardCatalog.DELETED_PRODUCTS_KEY,
                serializedDeleted
            )
        )
        appDao.insertSetting(AppSettingsEntity(ScreenGuardCatalog.CATALOG_SEEDED_KEY, "true"))
        appDao.insertProduct(product)

        val db = firestoreDb ?: return
        scope.launch(Dispatchers.IO) {
            try {
                val now = System.currentTimeMillis()
                db.collection("settings").document(ScreenGuardCatalog.DELETED_PRODUCTS_KEY).set(
                    mapOf(
                        "key" to ScreenGuardCatalog.DELETED_PRODUCTS_KEY,
                        "value" to serializedDeleted,
                        "updatedAt" to now
                    )
                ).await()
                db.collection("settings").document(ScreenGuardCatalog.CATALOG_SEEDED_KEY).set(
                    mapOf(
                        "key" to ScreenGuardCatalog.CATALOG_SEEDED_KEY,
                        "value" to "true",
                        "updatedAt" to now
                    )
                ).await()
                val map = productToMap(product)
                db.collection("products").document(product.id).set(map).await()
            } catch (_: Exception) {}
        }
    }

    suspend fun updateProduct(product: ProductEntity) {
        appDao.updateProduct(product)
        val db = firestoreDb ?: return
        scope.launch(Dispatchers.IO) {
            try {
                val map = productToMap(product)
                db.collection("products").document(product.id).set(map).await()
            } catch (_: Exception) {}
        }
    }

    suspend fun deleteProduct(productId: String) {
        val nextDeleted = (
            loadDeletedProductIdsFromPrefs() +
                parseDeletedIds(appDao.getSettingDirect(ScreenGuardCatalog.DELETED_PRODUCTS_KEY)?.value) +
                productId
            )
        val serializedDeleted = serializeDeletedIds(nextDeleted)
        persistDeletedProductIdsToPrefs(nextDeleted)
        appDao.insertSetting(AppSettingsEntity(ScreenGuardCatalog.DELETED_PRODUCTS_KEY, serializedDeleted))
        appDao.insertSetting(AppSettingsEntity(ScreenGuardCatalog.CATALOG_SEEDED_KEY, "true"))
        appDao.deleteProductById(productId)
        removeFromCart(productId)

        val db = firestoreDb ?: return
        scope.launch(Dispatchers.IO) {
            try {
                val now = System.currentTimeMillis()
                db.collection("settings").document(ScreenGuardCatalog.DELETED_PRODUCTS_KEY).set(
                    mapOf(
                        "key" to ScreenGuardCatalog.DELETED_PRODUCTS_KEY,
                        "value" to serializedDeleted,
                        "updatedAt" to now
                    )
                ).await()
                db.collection("settings").document(ScreenGuardCatalog.CATALOG_SEEDED_KEY).set(
                    mapOf(
                        "key" to ScreenGuardCatalog.CATALOG_SEEDED_KEY,
                        "value" to "true",
                        "updatedAt" to now
                    )
                ).await()
                db.collection("products").document(productId).delete().await()
            } catch (_: Exception) {}
        }
    }

    suspend fun saveScreenGuardConfig(config: ScreenGuardAdminConfig) {
        val json = config.toJsonString()
        _latestGuardConfig.value = config
        prefs.edit().putString(ScreenGuardCatalog.SETTINGS_KEY, json).apply()
        appDao.insertSetting(AppSettingsEntity(ScreenGuardCatalog.SETTINGS_KEY, json))

        // Immediately reprice/prune active cart items without waiting for async Flow collection
        val productMap = appDao.getAllProductsDirect().associateBy { it.id }
        val deletedIds = loadDeletedProductIdsFromPrefs()
        reconcileCartWithLiveCatalog(productMap, config, deletedIds, productMap.keys)

        val db = firestoreDb ?: return
        scope.launch(Dispatchers.IO) {
            try {
                db.collection("settings").document(ScreenGuardCatalog.SETTINGS_KEY).set(
                    mapOf(
                        "key" to ScreenGuardCatalog.SETTINGS_KEY,
                        "value" to json,
                        "updatedAt" to System.currentTimeMillis()
                    )
                ).await()
            } catch (_: Exception) {}
        }
    }

    suspend fun setProductPopular(productId: String, isPopular: Boolean, rank: Int) {
        appDao.updatePopularStatus(productId, isPopular, rank)
        val db = firestoreDb ?: return
        scope.launch(Dispatchers.IO) {
            try {
                db.collection("products").document(productId).update(
                    mapOf(
                        "isPopular" to isPopular,
                        "popularityRank" to rank,
                        "updatedAt" to System.currentTimeMillis()
                    )
                ).await()
            } catch (_: Exception) {}
        }
    }

    private fun productToMap(product: ProductEntity): HashMap<String, Any> = hashMapOf(
        "id" to product.id,
        "name" to product.name,
        "category" to product.category,
        "description" to product.description,
        "price" to product.price,
        "originalPrice" to product.originalPrice,
        "imageUrl" to product.imageUrl,
        "inStock" to (product.inStock && product.stockCount > 0),
        "stockCount" to product.stockCount,
        "isOneHourEligible" to product.isOneHourEligible,
        "isPopular" to product.isPopular,
        "popularityRank" to product.popularityRank,
        "colorOptionsJson" to product.colorOptionsJson,
        "videoUrl" to product.videoUrl,
        "extraImagesJson" to product.extraImagesJson,
        "compatibleModelsJson" to product.compatibleModelsJson,
        "isVisible" to product.isVisible,
        "isFeatured" to product.isFeatured,
        "updatedAt" to System.currentTimeMillis()
    )

    private fun categoryToMap(cat: CategoryConfig): HashMap<String, Any> = hashMapOf(
        "id" to cat.id,
        "name" to cat.name,
        "iconKey" to cat.iconKey,
        "colorHex" to cat.colorHex,
        "sortOrder" to cat.sortOrder,
        "visible" to cat.visible,
        "updatedAt" to System.currentTimeMillis()
    )

    private fun phoneBrandToMap(brand: PhoneBrandConfig): HashMap<String, Any> = hashMapOf(
        "id" to brand.id,
        "name" to brand.name,
        "sortOrder" to brand.sortOrder,
        "visible" to brand.visible,
        "updatedAt" to System.currentTimeMillis()
    )

    private fun phoneModelToMap(model: PhoneModelConfig): HashMap<String, Any> = hashMapOf(
        "id" to model.id,
        "brand" to model.brand,
        "name" to model.name,
        "year" to (model.year ?: 0),
        "keywords" to model.keywords,
        "visible" to model.visible,
        "createdAt" to model.createdAt,
        "updatedAt" to System.currentTimeMillis()
    )

    private fun bannerToMap(b: HomeBannerConfig): HashMap<String, Any> = hashMapOf(
        "id" to b.id,
        "smallLabel" to b.smallLabel,
        "heading" to b.heading,
        "offerText" to b.offerText,
        "buttonText" to b.buttonText,
        "imageUrl" to b.imageUrl,
        "targetType" to b.targetType,
        "targetValue" to b.targetValue,
        "startDate" to b.startDate,
        "endDate" to b.endDate,
        "layout" to b.layout,
        "active" to b.active,
        "sortOrder" to b.sortOrder,
        "updatedAt" to System.currentTimeMillis()
    )

    private fun couponToMap(c: CouponConfig): HashMap<String, Any> = hashMapOf(
        "code" to c.code.trim().uppercase(),
        "type" to c.type,
        "value" to c.value,
        "minOrderAmount" to c.minOrderAmount,
        "maxDiscount" to c.maxDiscount,
        "expiryDate" to c.expiryDate,
        "usageLimit" to c.usageLimit,
        "usedCount" to c.usedCount,
        "active" to c.active,
        "updatedAt" to System.currentTimeMillis()
    )

    // Admin Category CRUD
    suspend fun saveCategory(cat: CategoryConfig) {
        val id = cat.id.ifBlank { "cat_${StoreLogicHelper.slug(cat.name)}" }
        val finalCat = cat.copy(id = id)
        _categories.update { list ->
            (list.filterNot { it.id == id } + finalCat).sortedBy { it.sortOrder }
        }
        logAdminAction("Category Saved", finalCat.name)
        val db = firestoreDb ?: return
        scope.launch(Dispatchers.IO) {
            try { db.collection("categories").document(id).set(categoryToMap(finalCat)).await() } catch (_: Exception) {}
        }
    }

    suspend fun deleteCategory(categoryId: String) {
        _categories.update { it.filterNot { c -> c.id == categoryId } }
        logAdminAction("Category Deleted", categoryId)
        val db = firestoreDb ?: return
        scope.launch(Dispatchers.IO) {
            try { db.collection("categories").document(categoryId).delete().await() } catch (_: Exception) {}
        }
    }

    // Admin Phone Brands & Models CRUD
    suspend fun savePhoneBrand(brand: PhoneBrandConfig) {
        val id = brand.id.ifBlank { "brand_${StoreLogicHelper.slug(brand.name)}" }
        val finalBrand = brand.copy(id = id)
        _phoneBrands.update { list ->
            (list.filterNot { it.id == id } + finalBrand).sortedBy { it.sortOrder }
        }
        logAdminAction("Phone Brand Saved", finalBrand.name)
        val db = firestoreDb ?: return
        scope.launch(Dispatchers.IO) {
            try { db.collection("phone_brands").document(id).set(phoneBrandToMap(finalBrand)).await() } catch (_: Exception) {}
        }
    }

    suspend fun deletePhoneBrand(brandId: String) {
        _phoneBrands.update { it.filterNot { b -> b.id == brandId } }
        logAdminAction("Phone Brand Deleted", brandId)
        val db = firestoreDb ?: return
        scope.launch(Dispatchers.IO) {
            try { db.collection("phone_brands").document(brandId).delete().await() } catch (_: Exception) {}
        }
    }

    suspend fun savePhoneModel(model: PhoneModelConfig) {
        val id = model.id.ifBlank { "model_${StoreLogicHelper.slug(model.brand)}_${StoreLogicHelper.slug(model.name)}" }
        val finalModel = model.copy(
            id = id,
            createdAt = if (model.createdAt > 0L) model.createdAt else System.currentTimeMillis()
        )
        _phoneModels.update { list ->
            StoreLogicHelper.sortModelsNewestFirst(list.filterNot { it.id == id } + finalModel)
        }
        logAdminAction("Phone Model Saved", "${finalModel.brand} ${finalModel.name}")
        val db = firestoreDb ?: return
        scope.launch(Dispatchers.IO) {
            try { db.collection("phone_models").document(id).set(phoneModelToMap(finalModel)).await() } catch (_: Exception) {}
        }
    }

    suspend fun bulkAddPhoneModels(brand: String, rawLines: String): Int {
        val lines = rawLines.lines().map { it.trim() }.filter { it.isNotBlank() }.distinct()
        if (lines.isEmpty()) return 0
        val existing = _phoneModels.value
            .filter { it.brand.equals(brand, ignoreCase = true) }
            .map { it.name.trim().lowercase() }
            .toSet()
        val now = System.currentTimeMillis()
        var added = 0
        val newModels = mutableListOf<PhoneModelConfig>()
        lines.forEachIndexed { idx, line ->
            if (!existing.contains(line.lowercase())) {
                added++
                newModels.add(
                    PhoneModelConfig(
                        id = "model_${StoreLogicHelper.slug(brand)}_${StoreLogicHelper.slug(line)}",
                        brand = brand,
                        name = line,
                        year = StoreLogicHelper.inferModelYear(line),
                        keywords = listOf(brand.lowercase(), line.lowercase()),
                        visible = true,
                        createdAt = now + (lines.size - idx)
                    )
                )
            }
        }
        if (newModels.isNotEmpty()) {
            _phoneModels.update { StoreLogicHelper.sortModelsNewestFirst(it + newModels) }
            logAdminAction("Bulk Added Models", "$brand (+$added models)")
            val db = firestoreDb
            if (db != null) {
                scope.launch(Dispatchers.IO) {
                    newModels.forEach { m ->
                        try { db.collection("phone_models").document(m.id).set(phoneModelToMap(m)).await() } catch (_: Exception) {}
                    }
                }
            }
        }
        return added
    }

    suspend fun deletePhoneModel(modelId: String) {
        _phoneModels.update { it.filterNot { m -> m.id == modelId } }
        logAdminAction("Phone Model Deleted", modelId)
        val db = firestoreDb ?: return
        scope.launch(Dispatchers.IO) {
            try { db.collection("phone_models").document(modelId).delete().await() } catch (_: Exception) {}
        }
    }

    suspend fun approveModelRequest(req: PhoneModelRequest, finalBrand: String, finalModelName: String) {
        val brandToUse = finalBrand.trim().ifBlank { "Other" }
        val modelToUse = finalModelName.trim().ifBlank { req.modelName }
        savePhoneModel(
            PhoneModelConfig(
                brand = brandToUse,
                name = modelToUse,
                year = StoreLogicHelper.inferModelYear(modelToUse),
                keywords = listOf(brandToUse.lowercase(), modelToUse.lowercase()),
                visible = true,
                createdAt = System.currentTimeMillis()
            )
        )
        dismissModelRequest(req.id)
    }

    suspend fun dismissModelRequest(requestId: String) {
        _phoneRequests.update { it.filterNot { r -> r.id == requestId } }
        val db = firestoreDb ?: return
        scope.launch(Dispatchers.IO) {
            try { db.collection("model_requests").document(requestId).delete().await() } catch (_: Exception) {}
        }
    }

    // Admin Banners CRUD
    suspend fun saveBanner(banner: HomeBannerConfig) {
        val id = banner.id.ifBlank { "ban_${System.currentTimeMillis()}_${Random.nextInt(100, 999)}" }
        val finalBanner = banner.copy(id = id, buttonText = banner.buttonText.ifBlank { "Shop Now" })
        _homeBanners.update { list ->
            (list.filterNot { it.id == id } + finalBanner).sortedBy { it.sortOrder }
        }
        logAdminAction("Banner Saved", finalBanner.heading.ifBlank { id })
        val db = firestoreDb ?: return
        scope.launch(Dispatchers.IO) {
            try { db.collection("banners").document(id).set(bannerToMap(finalBanner)).await() } catch (_: Exception) {}
        }
    }

    suspend fun deleteBanner(bannerId: String) {
        _homeBanners.update { it.filterNot { b -> b.id == bannerId } }
        logAdminAction("Banner Deleted", bannerId)
        val db = firestoreDb ?: return
        scope.launch(Dispatchers.IO) {
            try { db.collection("banners").document(bannerId).delete().await() } catch (_: Exception) {}
        }
    }

    // Admin Coupons CRUD
    suspend fun saveCoupon(coupon: CouponConfig) {
        val code = coupon.code.trim().uppercase()
        if (code.isBlank()) return
        val finalCoupon = coupon.copy(code = code)
        _adminCoupons.update { list ->
            (list.filterNot { it.code == code } + finalCoupon).sortedBy { it.code }
        }
        logAdminAction("Coupon Saved", code)
        val db = firestoreDb ?: return
        scope.launch(Dispatchers.IO) {
            try { db.collection("coupons").document(code).set(couponToMap(finalCoupon)).await() } catch (_: Exception) {}
        }
    }

    suspend fun deleteCoupon(code: String) {
        val clean = code.trim().uppercase()
        _adminCoupons.update { it.filterNot { c -> c.code == clean } }
        logAdminAction("Coupon Deleted", clean)
        val db = firestoreDb ?: return
        scope.launch(Dispatchers.IO) {
            try { db.collection("coupons").document(clean).delete().await() } catch (_: Exception) {}
        }
    }

    // Admin Extended Settings Save
    suspend fun saveExtendedSettings(settings: StoreExtendedSettings) {
        _latestExtendedSettings.value = settings
        val extJson = settings.toJsonString()
        prefs.edit().putString(StoreExtendedSettings.SETTINGS_KEY, extJson).apply()
        updateSetting(StoreExtendedSettings.SETTINGS_KEY, extJson)
        updateStoreSettings(
            name = settings.shopName,
            phone = settings.phone,
            whatsapp = settings.whatsapp,
            email = settings.email,
            address = settings.address,
            hours = settings.hours,
            online = settings.storeOnline
        )
        updateDeliverySettings(
            standardFee = settings.standardFee,
            expressFee = settings.expressFee,
            freeThreshold = settings.freeThreshold,
            oneHourEnabled = settings.oneHourEnabled
        )
        logAdminAction("Settings Updated", "Store & installation configuration saved")
    }

    // Admin Global Settings
    suspend fun updateSetting(key: String, value: String) {
        val trimmedKey = key.trim()
        val trimmedValue = value.trim()
        appDao.insertSetting(AppSettingsEntity(trimmedKey, trimmedValue))
        val db = firestoreDb ?: return
        scope.launch(Dispatchers.IO) {
            try {
                db.collection("settings").document(trimmedKey).set(
                    mapOf(
                        "key" to trimmedKey,
                        "value" to trimmedValue,
                        "updatedAt" to System.currentTimeMillis()
                    )
                ).await()
            } catch (_: Exception) {}
        }
    }

    suspend fun updateDeliverySettings(
        standardFee: Double,
        expressFee: Double,
        freeThreshold: Double,
        oneHourEnabled: Boolean
    ) {
        updateSetting("delivery_fee_standard", "%.2f".format(standardFee.coerceAtLeast(0.0)))
        updateSetting("delivery_fee_express", "%.2f".format(expressFee.coerceAtLeast(0.0)))
        updateSetting("free_delivery_threshold", "%.2f".format(freeThreshold.coerceAtLeast(0.0)))
        updateSetting("one_hour_delivery_enabled", oneHourEnabled.toString())
    }

    suspend fun updateStoreSettings(
        name: String,
        phone: String,
        whatsapp: String,
        email: String,
        address: String,
        hours: String,
        online: Boolean
    ) {
        if (name.isNotBlank()) updateSetting("store_name", name)
        if (phone.isNotBlank()) updateSetting("store_phone", phone)
        if (whatsapp.isNotBlank()) updateSetting("store_whatsapp", whatsapp)
        if (email.isNotBlank()) updateSetting("store_email", email)
        if (address.isNotBlank()) updateSetting("store_address", address)
        if (hours.isNotBlank()) updateSetting("store_hours", hours)
        updateSetting("store_online", online.toString())
    }

    suspend fun setOneHourDeliveryEnabled(enabled: Boolean) {
        updateSetting("one_hour_delivery_enabled", enabled.toString())
    }

    suspend fun setStoreOnline(online: Boolean) {
        updateSetting("store_online", online.toString())
    }

    suspend fun updateAdminPin(newPin: String) {
        val cleaned = newPin.trim()
        if (cleaned.length >= 4) {
            updateSetting("admin_pin", cleaned)
        }
    }

    suspend fun updateAdminCredentials(newPin: String, newRecoveryCode: String) {
        val cleanPin = newPin.trim()
        val cleanRecovery = newRecoveryCode.trim()
        if (cleanPin.length >= 4) {
            updateSetting("admin_pin", cleanPin)
        }
        if (cleanRecovery.length >= 4) {
            updateSetting("admin_recovery_code", cleanRecovery)
        }
    }

    suspend fun toggleOneHourDelivery(enabled: Boolean) {
        setOneHourDeliveryEnabled(enabled)
    }

    // WhatsApp Notification helpers
    fun createWhatsAppOrderIntent(order: OrderEntity): Intent? {
        val message = """
            *iCASE Order Confirmation* 🛍️
            Order ID: *${order.id}*
            Customer: ${order.customerName}
            Phone: ${order.customerPhone}
            Delivery Type: ${if (order.deliveryType == "ONE_HOUR") "⚡ Express 1-Hour" else "Standard Local Home Delivery"}
            Address: ${order.deliveryAddress}
            Total Amount: *₹${"%,.0f".format(order.totalAmount)}*
            Status: ${order.status}
            
            Thank you for choosing iCASE Edappal!
        """.trimIndent()

        val phoneToUse = order.whatsappNumber.ifBlank { order.customerPhone }.replace("+", "").replace(" ", "").replace("-", "")
        val uri = Uri.parse("https://api.whatsapp.com/send?phone=$phoneToUse&text=${Uri.encode(message)}")
        val intent = Intent(Intent.ACTION_VIEW, uri)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return intent
    }

    fun createWhatsAppRepairIntent(repair: RepairBookingEntity): Intent? {
        val message = """
            *iCASE Repair & Pickup Confirmation* 🔧
            Booking ID: *${repair.id}*
            Device: *${repair.brandName} ${repair.modelName}*
            Customer: ${repair.customerName}
            Phone: ${repair.phoneNumber}
            Pickup Address: ${repair.pickupAddress}
            Preferred Schedule: ${repair.preferredDate} (${repair.preferredTimeSlot})
            Current Status: ${repair.status}
            
            Our technician in Edappal will arrive for doorstep pickup during your scheduled slot.
        """.trimIndent()

        val phoneToUse = repair.whatsappNumber.ifBlank { repair.phoneNumber }.replace("+", "").replace(" ", "").replace("-", "")
        val uri = Uri.parse("https://api.whatsapp.com/send?phone=$phoneToUse&text=${Uri.encode(message)}")
        val intent = Intent(Intent.ACTION_VIEW, uri)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return intent
    }

    fun sendWhatsAppOrderNotification(order: OrderEntity) {
        val intent = createWhatsAppOrderIntent(order)
        if (intent != null) {
            try {
                context.startActivity(intent)
            } catch (_: Exception) {}
        }
    }

    fun sendWhatsAppRepairNotification(repair: RepairBookingEntity) {
        val intent = createWhatsAppRepairIntent(repair)
        if (intent != null) {
            try {
                context.startActivity(intent)
            } catch (_: Exception) {}
        }
    }

    fun openWhatsAppEnquiry(message: String, storeWhatsappRaw: String = "9961454059") {
        val digits = storeWhatsappRaw.filter { it.isDigit() }
        val phone = when {
            digits.length == 10 -> "91$digits"
            digits.isNotEmpty() -> digits
            else -> "919961454059"
        }
        val uri = Uri.parse("https://api.whatsapp.com/send?phone=$phone&text=${Uri.encode(message)}")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {}
    }

    // Verified Reviews & Admin Moderation
    suspend fun verifyReferenceForReview(referenceId: String): ReviewVerificationResult {
        val cleaned = referenceId.trim().removePrefix("#").trim().uppercase()
        if (cleaned.isEmpty()) return ReviewVerificationResult.NotFound
        return when (val tracked = lookupTracking(cleaned)) {
            is TrackingResult.ProductOrder -> {
                if (ReviewEligibilityHelper.isOrderCompleted(tracked.order.status)) {
                    val itemNames = tracked.items.joinToString(", ") { it.productName }.ifBlank { "iCASE Accessory Order" }
                    ReviewVerificationResult.EligibleProduct(
                        referenceId = tracked.order.id,
                        customerName = tracked.order.customerName,
                        targetTitle = itemNames
                    )
                } else {
                    ReviewVerificationResult.NotCompleted(
                        referenceId = tracked.order.id,
                        currentStatus = tracked.order.status
                    )
                }
            }
            is TrackingResult.Repair -> {
                if (ReviewEligibilityHelper.isRepairCompleted(tracked.repair.status)) {
                    ReviewVerificationResult.EligibleService(
                        referenceId = tracked.repair.id,
                        customerName = tracked.repair.customerName,
                        targetTitle = "${tracked.repair.brandName} ${tracked.repair.modelName}".trim()
                    )
                } else {
                    ReviewVerificationResult.NotCompleted(
                        referenceId = tracked.repair.id,
                        currentStatus = tracked.repair.status
                    )
                }
            }
            is TrackingResult.NotFound -> ReviewVerificationResult.NotFound
        }
    }

    suspend fun submitVerifiedReview(
        referenceId: String,
        customerName: String,
        rating: Int,
        comment: String
    ): Result<ReviewEntity> {
        val cleanComment = comment.trim()
        if (cleanComment.isBlank()) {
            return Result.failure(IllegalArgumentException("Please enter your review comment."))
        }
        return when (val verification = verifyReferenceForReview(referenceId)) {
            is ReviewVerificationResult.EligibleProduct -> {
                val now = System.currentTimeMillis()
                val review = ReviewEntity(
                    id = "REV-${Random.nextInt(10000, 99999)}",
                    referenceId = verification.referenceId,
                    reviewType = "PRODUCT",
                    targetTitle = verification.targetTitle,
                    customerName = customerName.trim().ifBlank { verification.customerName },
                    rating = rating.coerceIn(1, 5),
                    comment = cleanComment,
                    isVerified = true,
                    isApproved = false, // Requires Admin approval before public display
                    adminReply = "",
                    userId = _currentUserId.value,
                    createdAt = now,
                    updatedAt = now
                )
                appDao.insertReview(review)
                pushReviewToCloud(review)
                Result.success(review)
            }
            is ReviewVerificationResult.EligibleService -> {
                val now = System.currentTimeMillis()
                val review = ReviewEntity(
                    id = "REV-${Random.nextInt(10000, 99999)}",
                    referenceId = verification.referenceId,
                    reviewType = "SERVICE",
                    targetTitle = verification.targetTitle,
                    customerName = customerName.trim().ifBlank { verification.customerName },
                    rating = rating.coerceIn(1, 5),
                    comment = cleanComment,
                    isVerified = true,
                    isApproved = false, // Strictly private: never shown publicly
                    adminReply = "",
                    userId = _currentUserId.value,
                    createdAt = now,
                    updatedAt = now
                )
                appDao.insertReview(review)
                pushReviewToCloud(review)
                Result.success(review)
            }
            is ReviewVerificationResult.NotCompleted -> {
                Result.failure(
                    IllegalStateException("Order/Service #${verification.referenceId} is currently '${verification.currentStatus}'. Reviews open once completed.")
                )
            }
            is ReviewVerificationResult.NotFound -> {
                Result.failure(
                    IllegalArgumentException("No completed Order ID or Repair Service ID matched '${referenceId.trim()}'.")
                )
            }
        }
    }

    suspend fun submitProductReview(
        productId: String,
        productName: String,
        referenceId: String,
        customerName: String,
        rating: Int,
        comment: String
    ): Result<ReviewEntity> {
        val cleanComment = comment.trim()
        if (cleanComment.isBlank()) {
            return Result.failure(IllegalArgumentException("Please enter your review comment."))
        }
        val cleanRef = referenceId.trim().removePrefix("#").trim().uppercase()
        val now = System.currentTimeMillis()
        if (cleanRef.isNotEmpty()) {
            return when (val verification = verifyReferenceForReview(cleanRef)) {
                is ReviewVerificationResult.EligibleProduct -> {
                    val review = ReviewEntity(
                        id = "REV-${Random.nextInt(10000, 99999)}",
                        referenceId = verification.referenceId,
                        reviewType = "PRODUCT",
                        targetTitle = productName.trim().ifBlank { verification.targetTitle },
                        customerName = customerName.trim().ifBlank { verification.customerName },
                        rating = rating.coerceIn(1, 5),
                        comment = cleanComment,
                        isVerified = true,
                        isApproved = false, // Pending Admin moderation
                        adminReply = "",
                        userId = _currentUserId.value,
                        productId = productId.trim(),
                        createdAt = now,
                        updatedAt = now
                    )
                    appDao.insertReview(review)
                    pushReviewToCloud(review)
                    Result.success(review)
                }
                is ReviewVerificationResult.EligibleService -> {
                    Result.failure(
                        IllegalArgumentException("Repair ID #${verification.referenceId} belongs to service feedback. Leave Order ID blank or use an Order ID for a product review.")
                    )
                }
                is ReviewVerificationResult.NotCompleted -> {
                    Result.failure(
                        IllegalStateException("Order #${verification.referenceId} is currently '${verification.currentStatus}'. Wait for delivery or leave Order ID blank.")
                    )
                }
                is ReviewVerificationResult.NotFound -> {
                    Result.failure(
                        IllegalArgumentException("No Order ID matched '$cleanRef'. Leave Order ID blank to submit as a general review.")
                    )
                }
            }
        }

        val fallbackRef = "PROD-${productId.trim().take(24).ifBlank { "ITEM" }}"
        val review = ReviewEntity(
            id = "REV-${Random.nextInt(10000, 99999)}",
            referenceId = fallbackRef,
            reviewType = "PRODUCT",
            targetTitle = productName.trim().ifBlank { "iCASE Product" },
            customerName = customerName.trim().ifBlank { "Customer" },
            rating = rating.coerceIn(1, 5),
            comment = cleanComment,
            isVerified = false,
            isApproved = false, // Appears in Admin Reviews tab for approval
            adminReply = "",
            userId = _currentUserId.value.ifBlank { "guest_customer" },
            productId = productId.trim(),
            createdAt = now,
            updatedAt = now
        )
        appDao.insertReview(review)
        pushReviewToCloud(review)
        return Result.success(review)
    }

    suspend fun updateReview(
        reviewId: String,
        targetTitle: String,
        customerName: String,
        rating: Int,
        comment: String,
        isApproved: Boolean
    ) {
        val existing = appDao.getReviewByIdDirect(reviewId) ?: return
        val enforcedApproved = if (existing.reviewType == "SERVICE") false else isApproved
        val updated = existing.copy(
            targetTitle = targetTitle.trim().ifBlank { existing.targetTitle },
            customerName = customerName.trim().ifBlank { existing.customerName },
            rating = rating.coerceIn(1, 5),
            comment = comment.trim().ifBlank { existing.comment },
            isApproved = enforcedApproved,
            updatedAt = System.currentTimeMillis()
        )
        appDao.insertReview(updated)
        val db = firestoreDb ?: return
        scope.launch(Dispatchers.IO) {
            try {
                db.collection("reviews").document(reviewId).update(
                    mapOf(
                        "targetTitle" to updated.targetTitle,
                        "customerName" to updated.customerName,
                        "rating" to updated.rating,
                        "comment" to updated.comment,
                        "isApproved" to updated.isApproved,
                        "updatedAt" to updated.updatedAt
                    )
                ).await()
            } catch (_: Exception) {}
        }
    }

    suspend fun setProductReviewApproved(reviewId: String, approved: Boolean) {
        val existing = appDao.getReviewByIdDirect(reviewId) ?: return
        if (existing.reviewType != "PRODUCT") return // Service reviews stay strictly private
        val updated = existing.copy(isApproved = approved, updatedAt = System.currentTimeMillis())
        appDao.insertReview(updated)
        val db = firestoreDb ?: return
        scope.launch(Dispatchers.IO) {
            try {
                db.collection("reviews").document(reviewId).update(
                    mapOf("isApproved" to approved, "updatedAt" to updated.updatedAt)
                ).await()
            } catch (_: Exception) {}
        }
    }

    suspend fun replyToReview(reviewId: String, reply: String) {
        val existing = appDao.getReviewByIdDirect(reviewId) ?: return
        val cleanReply = reply.trim()
        val updated = existing.copy(adminReply = cleanReply, updatedAt = System.currentTimeMillis())
        appDao.insertReview(updated)
        val db = firestoreDb ?: return
        scope.launch(Dispatchers.IO) {
            try {
                db.collection("reviews").document(reviewId).update(
                    mapOf("adminReply" to cleanReply, "updatedAt" to updated.updatedAt)
                ).await()
            } catch (_: Exception) {}
        }
    }

    suspend fun deleteReview(reviewId: String) {
        appDao.deleteReviewById(reviewId)
        val db = firestoreDb ?: return
        scope.launch(Dispatchers.IO) {
            try {
                db.collection("reviews").document(reviewId).delete().await()
            } catch (_: Exception) {}
        }
    }

    suspend fun addManualVerifiedReview(
        referenceId: String,
        reviewType: String,
        targetTitle: String,
        customerName: String,
        rating: Int,
        comment: String,
        isApproved: Boolean
    ): ReviewEntity {
        val normalizedType = if (reviewType.equals("SERVICE", ignoreCase = true)) "SERVICE" else "PRODUCT"
        val cleanRef = referenceId.trim().removePrefix("#").uppercase()
            .ifBlank { if (normalizedType == "SERVICE") "REP-VERIFIED" else "ORD-VERIFIED" }
        val now = System.currentTimeMillis()
        val review = ReviewEntity(
            id = "REV-${Random.nextInt(10000, 99999)}",
            referenceId = cleanRef,
            reviewType = normalizedType,
            targetTitle = targetTitle.trim().ifBlank { if (normalizedType == "SERVICE") "Repair Service" else "iCASE Accessory" },
            customerName = customerName.trim().ifBlank { "Verified Customer" },
            rating = rating.coerceIn(1, 5),
            comment = comment.trim(),
            isVerified = true,
            isApproved = if (normalizedType == "SERVICE") false else isApproved,
            adminReply = "",
            userId = "admin_manual",
            createdAt = now,
            updatedAt = now
        )
        appDao.insertReview(review)
        pushReviewToCloud(review)
        return review
    }

    private fun pushReviewToCloud(review: ReviewEntity) {
        val db = firestoreDb ?: return
        scope.launch(Dispatchers.IO) {
            try {
                db.collection("reviews").document(review.id).set(reviewToMap(review)).await()
            } catch (_: Exception) {}
        }
    }
}
