package com.example.data

import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.min
import kotlin.math.roundToInt

data class CategoryConfig(
    val id: String = "",
    val name: String = "",
    val iconKey: String = "category",
    val colorHex: String = "#FF660E",
    val sortOrder: Int = 0,
    val visible: Boolean = true
)

data class PhoneBrandConfig(
    val id: String = "",
    val name: String = "",
    val sortOrder: Int = 0,
    val visible: Boolean = true
)

data class PhoneModelConfig(
    val id: String = "",
    val brand: String = "",
    val name: String = "",
    val year: Int? = null,
    val keywords: List<String> = emptyList(),
    val visible: Boolean = true,
    val createdAt: Long = 0L
)

data class PhoneModelRequest(
    val id: String = "",
    val brand: String = "",
    val modelName: String = "",
    val userId: String = "",
    val customerName: String = "",
    val status: String = "Pending",
    val createdAt: Long = 0L
)

data class HomeBannerConfig(
    val id: String = "",
    val smallLabel: String = "",
    val heading: String = "",
    val offerText: String = "",
    val buttonText: String = "Shop Now",
    val imageUrl: String = "",
    val targetType: String = "CATEGORY", // "CATEGORY" or "PRODUCT"
    val targetValue: String = "All",
    val startDate: String = "", // yyyy-MM-dd or empty
    val endDate: String = "",   // yyyy-MM-dd or empty
    val layout: String = "DARK_RIGHT", // "DARK_RIGHT" or "FULL_IMAGE"
    val active: Boolean = true,
    val sortOrder: Int = 0
)

data class CouponConfig(
    val code: String = "",
    val type: String = "PERCENTAGE", // "PERCENTAGE" or "FLAT"
    val value: Double = 0.0,
    val minOrderAmount: Double = 0.0,
    val maxDiscount: Double = 0.0,
    val expiryDate: String = "", // yyyy-MM-dd or empty
    val usageLimit: Int = 0,     // 0 = unlimited
    val usedCount: Int = 0,
    val active: Boolean = true
)

sealed class CouponValidationResult {
    data class Valid(val coupon: CouponConfig, val discountAmount: Double) : CouponValidationResult()
    data class Invalid(val message: String) : CouponValidationResult()
    object Empty : CouponValidationResult()
}

data class StoreExtendedSettings(
    val shopName: String = "iCASE Mobile Accessories & Repair",
    val address: String = "Main Road, Near Town Square, Edappal, Malappuram, Kerala",
    val phone: String = "9961454059",
    val whatsapp: String = "9961454059",
    val email: String = "icaseedappal@gmail.com",
    val hours: String = "9:00 AM - 10:00 PM (Daily)",
    val storeOnline: Boolean = true,
    val standardFee: Double = 50.0,
    val expressFee: Double = 80.0,
    val freeThreshold: Double = 0.0,
    val oneHourEnabled: Boolean = true,
    val announcementText: String = "",
    val shopInstallEnabled: Boolean = true,
    val shopInstallCharge: Double = 0.0,
    val homeInstallEnabled: Boolean = true,
    val homeInstallCharge: Double = 0.0,
    val deliveryPickupInstallEnabled: Boolean = true,
    val deliveryPickupInstallCharge: Double = 0.0,
    val allowedPincodes: List<String> = listOf("679576", "Edappal", "679577", "679578", "679585", "679591"),
    val timeSlots: List<String> = listOf("10 AM - 1 PM", "2 PM - 5 PM", "5 PM - 8 PM"),
    val dailyHomeVisitLimit: Int = 5,
    val demoVideoUrl: String = "",
    val alertsSoundEnabled: Boolean = true,
    val staffPin: String = ""
) {
    fun toJsonString(): String {
        val obj = JSONObject()
        obj.put("announcementText", announcementText)
        obj.put("shopInstallEnabled", shopInstallEnabled)
        obj.put("shopInstallCharge", shopInstallCharge)
        obj.put("homeInstallEnabled", homeInstallEnabled)
        obj.put("homeInstallCharge", homeInstallCharge)
        obj.put("deliveryPickupInstallEnabled", deliveryPickupInstallEnabled)
        obj.put("deliveryPickupInstallCharge", deliveryPickupInstallCharge)
        obj.put("allowedPincodes", JSONArray(allowedPincodes))
        obj.put("timeSlots", JSONArray(timeSlots))
        obj.put("dailyHomeVisitLimit", dailyHomeVisitLimit)
        obj.put("demoVideoUrl", demoVideoUrl)
        obj.put("alertsSoundEnabled", alertsSoundEnabled)
        obj.put("staffPin", staffPin)
        return obj.toString()
    }

    companion object {
        const val SETTINGS_KEY = "store_extended_config"

        fun fromJsonString(raw: String?): StoreExtendedSettings {
            val defaults = StoreExtendedSettings()
            if (raw.isNullOrBlank()) return defaults
            return try {
                val obj = JSONObject(raw)
                val pincodesArr = obj.optJSONArray("allowedPincodes")
                val pincodes = if (pincodesArr != null) {
                    (0 until pincodesArr.length())
                        .mapNotNull { pincodesArr.optString(it).trim().takeIf { s -> s.isNotEmpty() } }
                } else defaults.allowedPincodes

                val slotsArr = obj.optJSONArray("timeSlots")
                val slots = if (slotsArr != null) {
                    (0 until slotsArr.length())
                        .mapNotNull { slotsArr.optString(it).trim().takeIf { s -> s.isNotEmpty() } }
                        .ifEmpty { defaults.timeSlots }
                } else defaults.timeSlots

                defaults.copy(
                    announcementText = obj.optString("announcementText", defaults.announcementText),
                    shopInstallEnabled = obj.optBoolean("shopInstallEnabled", defaults.shopInstallEnabled),
                    shopInstallCharge = obj.optDouble("shopInstallCharge", defaults.shopInstallCharge),
                    homeInstallEnabled = obj.optBoolean("homeInstallEnabled", defaults.homeInstallEnabled),
                    homeInstallCharge = obj.optDouble("homeInstallCharge", defaults.homeInstallCharge),
                    deliveryPickupInstallEnabled = obj.optBoolean("deliveryPickupInstallEnabled", defaults.deliveryPickupInstallEnabled),
                    deliveryPickupInstallCharge = obj.optDouble("deliveryPickupInstallCharge", defaults.deliveryPickupInstallCharge),
                    allowedPincodes = pincodes,
                    timeSlots = slots,
                    dailyHomeVisitLimit = obj.optInt("dailyHomeVisitLimit", defaults.dailyHomeVisitLimit).coerceAtLeast(1),
                    demoVideoUrl = obj.optString("demoVideoUrl", defaults.demoVideoUrl),
                    alertsSoundEnabled = obj.optBoolean("alertsSoundEnabled", defaults.alertsSoundEnabled),
                    staffPin = obj.optString("staffPin", defaults.staffPin)
                )
            } catch (_: Exception) {
                defaults
            }
        }
    }
}

data class AdminActivityLog(
    val id: String = "",
    val action: String = "",
    val actor: String = "Admin",
    val detail: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class CustomerAggregateSummary(
    val key: String,
    val name: String,
    val phone: String,
    val whatsapp: String,
    val address: String,
    val orderCount: Int,
    val repairCount: Int,
    val totalSpent: Double,
    val lastActivityAt: Long
)

data class DailySalesBucket(
    val label: String,
    val revenue: Double,
    val orderCount: Int
)

data class TopProductStat(
    val name: String,
    val quantitySold: Int,
    val revenue: Double
)

data class CouponUsageStat(
    val code: String,
    val orderCount: Int,
    val totalDiscount: Double
)

data class SalesReportSummary(
    val todayRevenue: Double,
    val todayOrders: Int,
    val weekRevenue: Double,
    val weekOrders: Int,
    val monthRevenue: Double,
    val monthOrders: Int,
    val dailyBuckets: List<DailySalesBucket>,
    val topProducts: List<TopProductStat>,
    val couponStats: List<CouponUsageStat>
)

object StoreLogicHelper {
    const val ORDER_STATUS_PENDING = "Pending"
    const val ORDER_STATUS_CONFIRMED = "Confirmed"
    const val ORDER_STATUS_TECH_ASSIGNED = "Technician assigned"
    const val ORDER_STATUS_ON_THE_WAY = "On the way"
    const val ORDER_STATUS_OUT_FOR_DELIVERY = "Out for delivery"
    const val ORDER_STATUS_INSTALLED = "Installed"
    const val ORDER_STATUS_DELIVERED = "Delivered"
    const val ORDER_STATUS_CANCELLED = "Cancelled"

    val allOrderStatuses = listOf(
        ORDER_STATUS_PENDING,
        ORDER_STATUS_CONFIRMED,
        ORDER_STATUS_TECH_ASSIGNED,
        ORDER_STATUS_ON_THE_WAY,
        ORDER_STATUS_OUT_FOR_DELIVERY,
        ORDER_STATUS_INSTALLED,
        ORDER_STATUS_DELIVERED,
        ORDER_STATUS_CANCELLED
    )

    val allRepairStatuses = listOf(
        "Booked",
        "Received",
        "Diagnosing",
        "Repairing",
        "Ready",
        "Delivered"
    )

    val defaultCategories: List<CategoryConfig> = listOf(
        CategoryConfig("cat_cases", "Cases", "cases", "#FF660E", 0, true),
        CategoryConfig("cat_screen", "Screen Protectors", "glass", "#0F172A", 1, true),
        CategoryConfig("cat_chargers", "Fast Chargers", "chargers", "#2563EB", 2, true),
        CategoryConfig("cat_audio", "Audio", "audio", "#7C3AED", 3, true),
        CategoryConfig("cat_cables", "Cables", "cables", "#059669", 4, true),
        CategoryConfig("cat_powerbanks", "Power banks", "powerbank", "#DC2626", 5, true),
        CategoryConfig("cat_accessories", "Accessories", "accessories", "#D97706", 6, true)
    )

    val seeded15Brands: List<String> = listOf(
        "Apple",
        "Samsung",
        "OnePlus",
        "Xiaomi",
        "Realme",
        "Vivo",
        "Oppo",
        "Motorola",
        "Google",
        "Nothing",
        "iQOO",
        "Poco",
        "Tecno",
        "Infinix",
        "Lava"
    )

    private val extraBrandModels: Map<String, List<String>> = mapOf(
        "Google" to listOf(
            "Pixel 9 Pro XL", "Pixel 9 Pro", "Pixel 9",
            "Pixel 8a", "Pixel 8 Pro", "Pixel 8",
            "Pixel 7a", "Pixel 7 Pro", "Pixel 7", "Pixel 6a"
        ),
        "Nothing" to listOf(
            "Nothing Phone (3a) Pro", "Nothing Phone (3a)",
            "Nothing Phone (2a) Plus", "Nothing Phone (2a)",
            "Nothing Phone (2)", "Nothing Phone (1)", "CMF Phone 1"
        ),
        "iQOO" to listOf(
            "iQOO 13", "iQOO 12 5G", "iQOO Neo 10R", "iQOO Neo 9 Pro",
            "iQOO Z9s Pro 5G", "iQOO Z9 5G", "iQOO Z9x 5G", "iQOO Z7 Pro 5G"
        ),
        "Poco" to listOf(
            "POCO X7 Pro 5G", "POCO X7 5G", "POCO F6 5G",
            "POCO X6 Pro 5G", "POCO X6 5G", "POCO M6 Pro 5G", "POCO C65"
        ),
        "Tecno" to listOf(
            "Tecno Phantom V Fold 2", "Tecno Camon 30 Premier", "Tecno Camon 30 5G",
            "Tecno Pova 6 Pro 5G", "Tecno Spark 30C 5G", "Tecno Spark 20 Pro"
        ),
        "Infinix" to listOf(
            "Infinix GT 20 Pro", "Infinix Note 40 Pro+ 5G", "Infinix Note 40 Pro 5G",
            "Infinix Zero 40 5G", "Infinix Hot 50 5G", "Infinix Smart 8 HD"
        ),
        "Lava" to listOf(
            "Lava Agni 3 5G", "Lava Blaze X 5G", "Lava Blaze Curve 5G",
            "Lava Storm 5G", "Lava Yuva 5G"
        )
    )

    fun buildSeededBrands(): List<PhoneBrandConfig> = seeded15Brands.mapIndexed { idx, name ->
        PhoneBrandConfig(
            id = "brand_${slug(name)}",
            name = name,
            sortOrder = idx,
            visible = true
        )
    }

    fun buildSeededModels(): List<PhoneModelConfig> {
        val baseTime = 1_735_000_000_000L
        val out = mutableListOf<PhoneModelConfig>()
        var seq = 0
        for (brand in seeded15Brands) {
            val existingModels = DeviceCatalog.modelsForBrand(brand)
            val combined = (existingModels + (extraBrandModels[brand] ?: emptyList())).distinct()
            combined.forEachIndexed { idx, modelName ->
                seq++
                // Give earliest items in list (which are newest flagships) higher implicit recency
                out.add(
                    PhoneModelConfig(
                        id = "model_${slug(brand)}_${slug(modelName)}",
                        brand = brand,
                        name = modelName,
                        year = inferModelYear(modelName),
                        keywords = listOf(brand.lowercase(), modelName.lowercase()),
                        visible = true,
                        createdAt = baseTime + ((combined.size - idx) * 1000L)
                    )
                )
            }
        }
        return out
    }

    fun inferModelYear(modelName: String): Int? {
        val lower = modelName.lowercase()
        return when {
            lower.contains("s25") || lower.contains("16e") || lower.contains("x7") || lower.contains("(3a)") || lower.contains("neo 10") -> 2025
            lower.contains("iphone 16") || lower.contains("s24") || lower.contains("pixel 9") || lower.contains("oneplus 13") || lower.contains("reno 13") || lower.contains("note 14") || lower.contains("14 pro") || lower.contains("x200") || lower.contains("iqoo 13") -> 2024
            lower.contains("iphone 15") || lower.contains("s23") || lower.contains("pixel 8") || lower.contains("oneplus 12") || lower.contains("note 13") -> 2023
            lower.contains("iphone 14") || lower.contains("s22") || lower.contains("pixel 7") -> 2022
            lower.contains("iphone 13") || lower.contains("s21") -> 2021
            lower.contains("iphone 12") -> 2020
            lower.contains("iphone 11") -> 2019
            else -> null
        }
    }

    fun slug(value: String): String =
        value.trim().lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').ifBlank { "item" }

    fun sortModelsNewestFirst(models: List<PhoneModelConfig>): List<PhoneModelConfig> =
        models.sortedWith(
            compareByDescending<PhoneModelConfig> { it.year ?: 0 }
                .thenByDescending { it.createdAt }
                .thenBy { it.name.lowercase() }
        )

    fun parseStringListJson(raw: String): List<String> {
        val trimmed = raw.trim()
        if (trimmed.isBlank() || trimmed == "[]") return emptyList()
        return try {
            val arr = JSONArray(trimmed)
            (0 until arr.length()).mapNotNull { arr.optString(it).trim().takeIf { s -> s.isNotEmpty() } }
        } catch (_: Exception) {
            trimmed
                .removePrefix("[")
                .removeSuffix("]")
                .split(",")
                .map { it.trim().trim('"', '\'') }
                .filter { it.isNotBlank() }
        }
    }

    fun serializeStringListJson(items: List<String>): String =
        JSONArray(items.map { it.trim() }.filter { it.isNotBlank() }.distinct()).toString()

    fun todayDateString(nowMillis: Long = System.currentTimeMillis()): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(nowMillis))

    fun isBannerActiveToday(banner: HomeBannerConfig, todayYyyyMmDd: String = todayDateString()): Boolean {
        if (!banner.active) return false
        val start = banner.startDate.trim()
        val end = banner.endDate.trim()
        if (start.isNotBlank() && todayYyyyMmDd < start) return false
        if (end.isNotBlank() && todayYyyyMmDd > end) return false
        return true
    }

    fun couponStatusLabel(coupon: CouponConfig, todayYyyyMmDd: String = todayDateString()): String {
        if (!coupon.active) return "Off"
        val expiry = coupon.expiryDate.trim()
        if (expiry.isNotBlank() && todayYyyyMmDd > expiry) return "Expired"
        if (coupon.usageLimit > 0 && coupon.usedCount >= coupon.usageLimit) return "Used up"
        return "Active"
    }

    fun validateCoupon(
        coupon: CouponConfig?,
        subtotal: Double,
        todayYyyyMmDd: String = todayDateString()
    ): CouponValidationResult {
        if (coupon == null) {
            return CouponValidationResult.Invalid("Coupon code not found")
        }
        if (!coupon.active) {
            return CouponValidationResult.Invalid("This coupon is currently turned off")
        }
        val expiry = coupon.expiryDate.trim()
        if (expiry.isNotBlank() && todayYyyyMmDd > expiry) {
            return CouponValidationResult.Invalid("Coupon expired on $expiry")
        }
        if (coupon.usageLimit > 0 && coupon.usedCount >= coupon.usageLimit) {
            return CouponValidationResult.Invalid("Coupon usage limit has been reached")
        }
        if (coupon.minOrderAmount > 0.0 && subtotal < coupon.minOrderAmount) {
            return CouponValidationResult.Invalid("Minimum order ₹${coupon.minOrderAmount.roundToInt()} required")
        }
        val rawDiscount = if (coupon.type.equals("FLAT", ignoreCase = true)) {
            coupon.value
        } else {
            subtotal * (coupon.value / 100.0)
        }
        val cappedByMax = if (coupon.maxDiscount > 0.0) min(rawDiscount, coupon.maxDiscount) else rawDiscount
        val finalDiscount = min(subtotal, cappedByMax.coerceAtLeast(0.0)).roundToInt().toDouble()
        if (finalDiscount <= 0.0) {
            return CouponValidationResult.Invalid("Coupon does not apply to this subtotal")
        }
        return CouponValidationResult.Valid(coupon = coupon, discountAmount = finalDiscount)
    }

    fun cartRequiresInstallation(items: List<CartItem>): Boolean {
        return items.any { item ->
            val id = item.product.id.lowercase()
            val cat = item.product.category.lowercase()
            val name = item.product.name.lowercase()
            id.startsWith("sg::") ||
                id.startsWith("cl::") ||
                id.startsWith("combo::") ||
                cat.contains("glass") ||
                cat.contains("screen") ||
                cat.contains("lens") ||
                name.contains("tempered glass") ||
                name.contains("camera lens")
        }
    }

    fun matchesAllowedArea(address: String, allowedPincodes: List<String>): Boolean {
        if (allowedPincodes.isEmpty()) return true
        val cleanAddr = address.trim().lowercase()
        if (cleanAddr.isBlank()) return false
        return allowedPincodes.any { token ->
            val t = token.trim().lowercase()
            t.isNotBlank() && cleanAddr.contains(t)
        }
    }

    fun countHomeInstallsForDay(orders: List<OrderEntity>, day: String): Int {
        return orders.count { order ->
            order.installationOption.equals("Home Installation", ignoreCase = true) &&
                order.installDay.equals(day, ignoreCase = true) &&
                !order.status.equals(ORDER_STATUS_CANCELLED, ignoreCase = true)
        }
    }

    fun canBookHomeInstall(orders: List<OrderEntity>, day: String, limit: Int): Boolean {
        if (limit <= 0) return true
        return countHomeInstallsForDay(orders, day) < limit
    }

    fun calculateInstallationFee(installOption: String, settings: StoreExtendedSettings): Double {
        return when (installOption) {
            "Shop Installation" -> settings.shopInstallCharge.coerceAtLeast(0.0)
            "Home Installation" -> settings.homeInstallCharge.coerceAtLeast(0.0)
            "Delivery / Pickup" -> settings.deliveryPickupInstallCharge.coerceAtLeast(0.0)
            else -> 0.0
        }
    }

    fun calculateDeliveryFee(
        deliveryType: String,
        subtotal: Double,
        settings: StoreExtendedSettings
    ): Double {
        return when (deliveryType) {
            "SHOP_PICKUP" -> 0.0
            "ONE_HOUR" -> settings.expressFee.coerceAtLeast(0.0)
            else -> if (settings.freeThreshold > 0.0 && subtotal >= settings.freeThreshold) {
                0.0
            } else {
                settings.standardFee.coerceAtLeast(0.0)
            }
        }
    }

    fun isOrderActive(status: String): Boolean {
        val s = status.trim().lowercase()
        return s != "delivered" && s != "installed" && s != "cancelled" && s != "completed"
    }

    fun isRepairActive(status: String): Boolean {
        val s = status.trim().lowercase()
        return s != "delivered" && s != "cancelled" && s != "completed"
    }

    fun normalizeRepairStageIndex(status: String): Int {
        val s = status.trim().lowercase()
        return when {
            s == "delivered" || s == "completed" -> 5
            s == "ready" || s == "repair completed" || s == "out for delivery" -> 4
            s == "repairing" -> 3
            s == "diagnosing" -> 2
            s == "received" || s == "device received" -> 1
            else -> 0 // Booked / Booking Received / Pickup Scheduled
        }
    }

    fun normalizeOrderStageIndex(status: String, hasInstallation: Boolean): Int {
        val s = status.trim().lowercase()
        if (s == "cancelled") return -1
        return when {
            s == "delivered" -> 5
            s == "installed" -> 4
            s == "out for delivery" -> 3
            s == "on the way" -> 3
            s == "technician assigned" || s == "processing" -> 2
            s == "confirmed" -> 1
            else -> 0 // Pending / Order Received
        }
    }

    fun aggregateCustomers(
        orders: List<OrderEntity>,
        repairs: List<RepairBookingEntity>
    ): List<CustomerAggregateSummary> {
        data class MutableAgg(
            val key: String,
            var name: String,
            var phone: String,
            var whatsapp: String,
            var address: String,
            var orderCount: Int = 0,
            var repairCount: Int = 0,
            var totalSpent: Double = 0.0,
            var lastActivityAt: Long = 0L
        )
        val map = linkedMapOf<String, MutableAgg>()

        fun keyFor(phone: String, uid: String, name: String): String {
            val digits = phone.filter { it.isDigit() }.takeLast(10)
            if (digits.isNotBlank()) return digits
            if (uid.isNotBlank()) return uid
            return name.trim().lowercase().ifBlank { "unknown" }
        }

        for (order in orders) {
            val k = keyFor(order.customerPhone, order.userId, order.customerName)
            val entry = map.getOrPut(k) {
                MutableAgg(
                    key = k,
                    name = order.customerName,
                    phone = order.customerPhone,
                    whatsapp = order.whatsappNumber.ifBlank { order.customerPhone },
                    address = order.deliveryAddress
                )
            }
            if (order.customerName.isNotBlank()) entry.name = order.customerName
            if (order.deliveryAddress.isNotBlank()) entry.address = order.deliveryAddress
            entry.orderCount += 1
            if (!order.status.equals(ORDER_STATUS_CANCELLED, ignoreCase = true)) {
                entry.totalSpent += order.totalAmount
            }
            if (order.createdAt > entry.lastActivityAt) entry.lastActivityAt = order.createdAt
        }

        for (repair in repairs) {
            val k = keyFor(repair.phoneNumber, repair.userId, repair.customerName)
            val entry = map.getOrPut(k) {
                MutableAgg(
                    key = k,
                    name = repair.customerName,
                    phone = repair.phoneNumber,
                    whatsapp = repair.whatsappNumber.ifBlank { repair.phoneNumber },
                    address = repair.pickupAddress
                )
            }
            if (repair.customerName.isNotBlank()) entry.name = repair.customerName
            if (repair.pickupAddress.isNotBlank() && entry.address.isBlank()) entry.address = repair.pickupAddress
            entry.repairCount += 1
            entry.totalSpent += repair.quotedPrice.coerceAtLeast(0.0)
            if (repair.createdAt > entry.lastActivityAt) entry.lastActivityAt = repair.createdAt
        }

        return map.values
            .sortedByDescending { it.lastActivityAt }
            .map {
                CustomerAggregateSummary(
                    key = it.key,
                    name = it.name.ifBlank { "Customer" },
                    phone = it.phone,
                    whatsapp = it.whatsapp,
                    address = it.address,
                    orderCount = it.orderCount,
                    repairCount = it.repairCount,
                    totalSpent = it.totalSpent,
                    lastActivityAt = it.lastActivityAt
                )
            }
    }

    fun buildSalesReport(orders: List<OrderEntity>, nowMillis: Long = System.currentTimeMillis()): SalesReportSummary {
        val validOrders = orders.filterNot { it.status.equals(ORDER_STATUS_CANCELLED, ignoreCase = true) }
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val todayStart = cal.timeInMillis
        val weekStart = todayStart - 6L * 86_400_000L
        val monthStart = todayStart - 29L * 86_400_000L

        val todayList = validOrders.filter { it.createdAt >= todayStart }
        val weekList = validOrders.filter { it.createdAt >= weekStart }
        val monthList = validOrders.filter { it.createdAt >= monthStart }

        val fmt = SimpleDateFormat("dd MMM", Locale.US)
        val buckets = (6 downTo 0).map { daysAgo ->
            val dayStart = todayStart - daysAgo * 86_400_000L
            val dayEnd = dayStart + 86_400_000L
            val dayOrders = validOrders.filter { it.createdAt in dayStart until dayEnd }
            DailySalesBucket(
                label = fmt.format(Date(dayStart)),
                revenue = dayOrders.sumOf { it.totalAmount },
                orderCount = dayOrders.size
            )
        }

        val productQtyMap = mutableMapOf<String, Pair<Int, Double>>()
        for (order in validOrders) {
            for (item in JsonHelper.parseOrderItems(order.itemsJson)) {
                val cur = productQtyMap[item.productName] ?: (0 to 0.0)
                productQtyMap[item.productName] = (cur.first + item.quantity) to (cur.second + item.price * item.quantity)
            }
        }
        val topProducts = productQtyMap.entries
            .sortedByDescending { it.value.first }
            .take(6)
            .map { TopProductStat(it.key, it.value.first, it.value.second) }

        val couponMap = mutableMapOf<String, Pair<Int, Double>>()
        for (order in validOrders) {
            val code = order.couponCode.trim().uppercase()
            if (code.isNotBlank()) {
                val cur = couponMap[code] ?: (0 to 0.0)
                couponMap[code] = (cur.first + 1) to (cur.second + order.discountAmount)
            }
        }
        val couponStats = couponMap.entries
            .sortedByDescending { it.value.first }
            .map { CouponUsageStat(it.key, it.value.first, it.value.second) }

        return SalesReportSummary(
            todayRevenue = todayList.sumOf { it.totalAmount },
            todayOrders = todayList.size,
            weekRevenue = weekList.sumOf { it.totalAmount },
            weekOrders = weekList.size,
            monthRevenue = monthList.sumOf { it.totalAmount },
            monthOrders = monthList.size,
            dailyBuckets = buckets,
            topProducts = topProducts,
            couponStats = couponStats
        )
    }

    private fun csvEscape(value: String): String {
        val clean = value.replace("\n", " ").replace("\r", " ")
        return if (clean.contains(",") || clean.contains("\"")) {
            "\"${clean.replace("\"", "\"\"")}\""
        } else {
            clean
        }
    }

    fun buildOrdersCsv(orders: List<OrderEntity>): String {
        val header = "OrderID,Date,Customer,Phone,PhoneModel,Installation,Day,Slot,DeliveryType,Coupon,Discount,Subtotal,InstallFee,DeliveryFee,Total,Payment,Status"
        val dateFmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        val rows = orders.map { o ->
            listOf(
                o.id,
                dateFmt.format(Date(o.createdAt)),
                o.customerName,
                o.customerPhone,
                o.phoneModel,
                o.installationOption,
                o.installDay,
                o.installTimeSlot,
                o.deliveryType,
                o.couponCode,
                o.discountAmount.toString(),
                o.subtotal.toString(),
                o.installCharge.toString(),
                o.deliveryFee.toString(),
                o.totalAmount.toString(),
                o.paymentMethod,
                o.status
            ).joinToString(",") { csvEscape(it) }
        }
        return (listOf(header) + rows).joinToString("\n")
    }

    fun buildProductsCsv(products: List<ProductEntity>): String {
        val header = "ProductID,Name,Category,Price,OriginalPrice,StockCount,InStock,Visible,Featured"
        val rows = products.map { p ->
            listOf(
                p.id,
                p.name,
                p.category,
                p.price.toString(),
                p.originalPrice.toString(),
                p.stockCount.toString(),
                p.inStock.toString(),
                p.isVisible.toString(),
                p.isFeatured.toString()
            ).joinToString(",") { csvEscape(it) }
        }
        return (listOf(header) + rows).joinToString("\n")
    }

    fun buildFullBackupJson(
        products: List<ProductEntity>,
        orders: List<OrderEntity>,
        repairs: List<RepairBookingEntity>,
        categories: List<CategoryConfig>,
        brands: List<PhoneBrandConfig>,
        models: List<PhoneModelConfig>,
        banners: List<HomeBannerConfig>,
        coupons: List<CouponConfig>,
        settings: StoreExtendedSettings
    ): String {
        val root = JSONObject()
        root.put("exportedAt", System.currentTimeMillis())
        root.put("shopName", settings.shopName)

        val prodArr = JSONArray()
        products.forEach { p ->
            prodArr.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("name", p.name)
                    put("category", p.category)
                    put("price", p.price)
                    put("originalPrice", p.originalPrice)
                    put("stockCount", p.stockCount)
                    put("inStock", p.inStock)
                    put("isVisible", p.isVisible)
                    put("isFeatured", p.isFeatured)
                }
            )
        }
        root.put("products", prodArr)

        val ordArr = JSONArray()
        orders.forEach { o ->
            ordArr.put(
                JSONObject().apply {
                    put("id", o.id)
                    put("customerName", o.customerName)
                    put("customerPhone", o.customerPhone)
                    put("phoneModel", o.phoneModel)
                    put("installationOption", o.installationOption)
                    put("totalAmount", o.totalAmount)
                    put("status", o.status)
                    put("createdAt", o.createdAt)
                }
            )
        }
        root.put("orders", ordArr)

        val repArr = JSONArray()
        repairs.forEach { r ->
            repArr.put(
                JSONObject().apply {
                    put("id", r.id)
                    put("customerName", r.customerName)
                    put("brandName", r.brandName)
                    put("modelName", r.modelName)
                    put("quotedPrice", r.quotedPrice)
                    put("status", r.status)
                    put("createdAt", r.createdAt)
                }
            )
        }
        root.put("repairs", repArr)

        root.put("categoriesCount", categories.size)
        root.put("brandsCount", brands.size)
        root.put("modelsCount", models.size)
        root.put("bannersCount", banners.size)
        root.put("couponsCount", coupons.size)
        return root.toString(2)
    }

    fun buildWhatsAppCheckoutMessage(
        items: List<CartItem>,
        phoneModel: String,
        installOption: String,
        installDay: String,
        installSlot: String,
        subtotal: Double,
        installCharge: Double,
        deliveryFee: Double,
        discountAmount: Double,
        total: Double,
        couponCode: String = "",
        customerName: String = "",
        address: String = ""
    ): String {
        val lines = mutableListOf<String>()
        lines.add("*iCASE Order Request*")
        lines.add("Phone Model: *${phoneModel.ifBlank { "Not selected" }}*")
        if (installOption.isNotBlank() && installOption != "None") {
            val slotDetail = listOf(installDay, installSlot).filter { it.isNotBlank() }.joinToString(", ")
            val suffix = if (slotDetail.isNotBlank()) " ($slotDetail)" else ""
            lines.add("Installation: *$installOption*$suffix")
        }
        if (customerName.isNotBlank()) lines.add("Customer: ${customerName.trim()}")
        if (address.isNotBlank()) lines.add("Address: ${address.trim()}")
        lines.add("")
        lines.add("*Items:*")
        items.forEachIndexed { idx, item ->
            val col = if (item.selectedColor.isNotBlank()) " (${item.selectedColor})" else ""
            lines.add("${idx + 1}. ${item.product.name}$col x ${item.quantity} = ₹${(item.product.price * item.quantity).roundToInt()}")
        }
        lines.add("")
        lines.add("Subtotal: ₹${subtotal.roundToInt()}")
        if (installCharge > 0.0) lines.add("Installation Charge: ₹${installCharge.roundToInt()}")
        if (deliveryFee > 0.0) lines.add("Delivery Charge: ₹${deliveryFee.roundToInt()}")
        if (discountAmount > 0.0) {
            val tag = if (couponCode.isNotBlank()) " ($couponCode)" else ""
            lines.add("Discount$tag: -₹${discountAmount.roundToInt()}")
        }
        lines.add("*Total: ₹${total.roundToInt()}*")
        return lines.joinToString("\n")
    }
}
