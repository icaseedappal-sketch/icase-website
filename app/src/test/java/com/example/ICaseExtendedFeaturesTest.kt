package com.example

import com.example.data.CartItem
import com.example.data.CouponConfig
import com.example.data.CouponValidationResult
import com.example.data.DeviceCompatibilityHelper
import com.example.data.HomeBannerConfig
import com.example.data.JsonHelper
import com.example.data.OrderEntity
import com.example.data.PhoneModelConfig
import com.example.data.ProductEntity
import com.example.data.RepairBookingEntity
import com.example.data.StoreExtendedSettings
import com.example.data.StoreLogicHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ICaseExtendedFeaturesTest {

    @Test
    fun sortModelsNewestFirst_ordersByYearDescendingThenCreatedAtDescending() {
        val older = PhoneModelConfig(id = "m1", brand = "Apple", name = "iPhone 13", year = 2021, createdAt = 2000L)
        val mid = PhoneModelConfig(id = "m2", brand = "Apple", name = "iPhone 15", year = 2023, createdAt = 1000L)
        val newest = PhoneModelConfig(id = "m3", brand = "Apple", name = "iPhone 16 Pro", year = 2024, createdAt = 500L)
        val sameYearNewerTs = PhoneModelConfig(id = "m4", brand = "Apple", name = "iPhone 16e", year = 2024, createdAt = 9000L)

        val sorted = StoreLogicHelper.sortModelsNewestFirst(listOf(older, mid, newest, sameYearNewerTs))
        assertEquals(listOf("m4", "m3", "m2", "m1"), sorted.map { it.id })
    }

    @Test
    fun validateCoupon_enforcesRulesCapsExpiryAndUsageLimits() {
        val percentCoupon = CouponConfig(
            code = "SAVE20",
            type = "PERCENTAGE",
            value = 20.0,
            minOrderAmount = 500.0,
            maxDiscount = 150.0,
            expiryDate = "2027-12-31",
            usageLimit = 10,
            usedCount = 3,
            active = true
        )
        // Subtotal 1000 -> 20% = 200, capped at 150
        val res1 = StoreLogicHelper.validateCoupon(percentCoupon, 1000.0, todayYyyyMmDd = "2026-12-01")
        assertTrue(res1 is CouponValidationResult.Valid)
        assertEquals(150.0, (res1 as CouponValidationResult.Valid).discountAmount, 0.01)

        // Below minOrder
        val resMin = StoreLogicHelper.validateCoupon(percentCoupon, 400.0, todayYyyyMmDd = "2026-12-01")
        assertTrue(resMin is CouponValidationResult.Invalid)

        // Expired
        val resExp = StoreLogicHelper.validateCoupon(percentCoupon, 1000.0, todayYyyyMmDd = "2028-01-01")
        assertTrue(resExp is CouponValidationResult.Invalid)

        // Usage limit reached
        val exhausted = percentCoupon.copy(usedCount = 10)
        assertTrue(StoreLogicHelper.validateCoupon(exhausted, 1000.0, "2026-12-01") is CouponValidationResult.Invalid)

        // Inactive
        val off = percentCoupon.copy(active = false)
        assertTrue(StoreLogicHelper.validateCoupon(off, 1000.0, "2026-12-01") is CouponValidationResult.Invalid)

        // Flat coupon capped at subtotal
        val flat = CouponConfig(code = "FLAT300", type = "FLAT", value = 300.0, active = true)
        val resFlat = StoreLogicHelper.validateCoupon(flat, 250.0, "2026-12-01")
        assertTrue(resFlat is CouponValidationResult.Valid)
        assertEquals(250.0, (resFlat as CouponValidationResult.Valid).discountAmount, 0.01)

        // Null coupon
        assertTrue(StoreLogicHelper.validateCoupon(null, 500.0, "2026-12-01") is CouponValidationResult.Invalid)
    }

    @Test
    fun isBannerActiveToday_respectsActiveFlagAndDateWindow() {
        val scheduled = HomeBannerConfig(
            id = "b1",
            heading = "Weekend Sale",
            startDate = "2026-12-10",
            endDate = "2026-12-20",
            active = true
        )
        assertFalse(StoreLogicHelper.isBannerActiveToday(scheduled, "2026-12-09"))
        assertTrue(StoreLogicHelper.isBannerActiveToday(scheduled, "2026-12-13"))
        assertFalse(StoreLogicHelper.isBannerActiveToday(scheduled, "2026-12-21"))
        assertFalse(StoreLogicHelper.isBannerActiveToday(scheduled.copy(active = false), "2026-12-13"))
    }

    @Test
    fun feesAndInstallCapAndAreaMatch_workCorrectly() {
        val settings = StoreExtendedSettings(
            standardFee = 50.0,
            expressFee = 80.0,
            freeThreshold = 999.0,
            shopInstallCharge = 0.0,
            homeInstallCharge = 99.0,
            deliveryPickupInstallCharge = 30.0,
            allowedPincodes = listOf("679576", "Edappal"),
            dailyHomeVisitLimit = 2
        )

        assertEquals(0.0, StoreLogicHelper.calculateInstallationFee("Shop Installation", settings), 0.01)
        assertEquals(99.0, StoreLogicHelper.calculateInstallationFee("Home Installation", settings), 0.01)
        assertEquals(30.0, StoreLogicHelper.calculateInstallationFee("Delivery / Pickup", settings), 0.01)

        assertEquals(0.0, StoreLogicHelper.calculateDeliveryFee("SHOP_PICKUP", 499.0, settings), 0.01)
        assertEquals(80.0, StoreLogicHelper.calculateDeliveryFee("ONE_HOUR", 1500.0, settings), 0.01)
        assertEquals(50.0, StoreLogicHelper.calculateDeliveryFee("STANDARD", 500.0, settings), 0.01)
        assertEquals(0.0, StoreLogicHelper.calculateDeliveryFee("STANDARD", 1000.0, settings), 0.01)

        assertTrue(StoreLogicHelper.matchesAllowedArea("Main Road, Edappal", settings.allowedPincodes))
        assertTrue(StoreLogicHelper.matchesAllowedArea("679576 Malappuram", settings.allowedPincodes))
        assertFalse(StoreLogicHelper.matchesAllowedArea("MG Road, Kochi 682001", settings.allowedPincodes))

        val orders = listOf(
            sampleOrder("O1", installOpt = "Home Installation", installDay = "Today", status = "Pending"),
            sampleOrder("O2", installOpt = "Home Installation", installDay = "Today", status = "Cancelled"),
            sampleOrder("O3", installOpt = "Home Installation", installDay = "Today", status = "Confirmed")
        )
        // O2 is cancelled so only 2 active bookings exist -> limit 2 reached
        assertFalse(StoreLogicHelper.canBookHomeInstall(orders, "Today", limit = 2))
        assertTrue(StoreLogicHelper.canBookHomeInstall(orders, "Tomorrow", limit = 2))
    }

    @Test
    fun aggregateCustomersAndReportsAndCsvExports_computeAccurateTotals() {
        val now = 1_765_700_000_000L
        val items1 = JsonHelper.serializeCartItems(
            listOf(CartItem(ProductEntity("p1", "MagSafe Case", "Cases", "Desc", 500.0, 799.0, ""), 2))
        )
        val orders = listOf(
            OrderEntity(
                id = "ORD-1",
                userId = "u1",
                customerName = "Ameen",
                customerPhone = "+91 9876543210",
                whatsappNumber = "9876543210",
                deliveryAddress = "Edappal",
                deliveryType = "STANDARD",
                itemsJson = items1,
                subtotal = 1000.0,
                deliveryFee = 50.0,
                totalAmount = 950.0,
                status = "Confirmed",
                couponCode = "SAVE100",
                discountAmount = 100.0,
                createdAt = now
            ),
            OrderEntity(
                id = "ORD-2",
                userId = "u1",
                customerName = "Ameen",
                customerPhone = "9876543210",
                whatsappNumber = "9876543210",
                deliveryAddress = "Edappal",
                deliveryType = "STANDARD",
                itemsJson = items1,
                subtotal = 1000.0,
                deliveryFee = 0.0,
                totalAmount = 1000.0,
                status = "Cancelled",
                createdAt = now
            )
        )
        val repairs = listOf(
            RepairBookingEntity(
                id = "REP-1",
                userId = "u1",
                brandName = "Apple",
                modelName = "iPhone 15",
                complaintsJson = "[\"Broken Screen\"]",
                description = "Cracked",
                pickupAddress = "Edappal",
                customerName = "Ameen",
                phoneNumber = "9876543210",
                whatsappNumber = "9876543210",
                preferredDate = "Today",
                preferredTimeSlot = "10 AM - 1 PM",
                quotedPrice = 2500.0,
                status = "Ready",
                createdAt = now
            )
        )

        val customers = StoreLogicHelper.aggregateCustomers(orders, repairs)
        assertEquals(1, customers.size)
        assertEquals(2, customers.first().orderCount)
        assertEquals(1, customers.first().repairCount)
        assertEquals(3450.0, customers.first().totalSpent, 0.01)

        val report = StoreLogicHelper.buildSalesReport(orders, nowMillis = now)
        assertEquals(950.0, report.todayRevenue, 0.01)
        assertEquals(1, report.todayOrders)
        assertEquals(1, report.topProducts.size)
        assertEquals(2, report.topProducts.first().quantitySold)
        assertEquals("SAVE100", report.couponStats.first().code)

        val ordersCsv = StoreLogicHelper.buildOrdersCsv(orders)
        assertTrue(ordersCsv.contains("OrderID,Date,Customer"))
        assertTrue(ordersCsv.contains("ORD-1"))
        assertTrue(ordersCsv.contains("SAVE100"))

        val prodCsv = StoreLogicHelper.buildProductsCsv(
            listOf(
                ProductEntity("p1", "MagSafe Case", "Cases", "Desc", 500.0, 799.0, "")
            )
        )
        assertTrue(prodCsv.contains("ProductID,Name,Category"))
        assertTrue(prodCsv.contains("MagSafe Case"))
    }

    @Test
    fun whatsappMessageAndStageNormalizersAndExplicitCompatibility_workCorrectly() {
        val product = ProductEntity(
            id = "p_explicit",
            name = "Aramid Armor Case",
            category = "Cases",
            description = "Slim carbon fiber shell",
            price = 999.0,
            originalPrice = 1299.0,
            imageUrl = "",
            compatibleModelsJson = "[\"iPhone 16 Pro\",\"iPhone 16 Pro Max\"]"
        )
        assertTrue(DeviceCompatibilityHelper.doesProductFitPhone(product, "Apple", "iPhone 16 Pro"))
        assertFalse(DeviceCompatibilityHelper.doesProductFitPhone(product, "Samsung", "Galaxy S24 Ultra"))

        val msg = StoreLogicHelper.buildWhatsAppCheckoutMessage(
            items = listOf(CartItem(product, quantity = 1, selectedColor = "Matte Black")),
            phoneModel = "Apple iPhone 16 Pro",
            installOption = "Home Installation",
            installDay = "Tomorrow",
            installSlot = "10 AM - 1 PM",
            subtotal = 999.0,
            installCharge = 99.0,
            deliveryFee = 0.0,
            discountAmount = 100.0,
            total = 998.0,
            couponCode = "SAVE100"
        )
        assertTrue(msg.contains("*Home Installation* (Tomorrow, 10 AM - 1 PM)"))
        assertTrue(msg.contains("Discount (SAVE100): -₹100"))
        assertTrue(msg.contains("*Total: ₹998*"))

        assertEquals(0, StoreLogicHelper.normalizeOrderStageIndex("Pending", true))
        assertEquals(2, StoreLogicHelper.normalizeOrderStageIndex("Technician assigned", true))
        assertEquals(4, StoreLogicHelper.normalizeOrderStageIndex("Installed", true))
        assertEquals(-1, StoreLogicHelper.normalizeOrderStageIndex("Cancelled", false))

        assertEquals(0, StoreLogicHelper.normalizeRepairStageIndex("Booked"))
        assertEquals(2, StoreLogicHelper.normalizeRepairStageIndex("Diagnosing"))
        assertEquals(5, StoreLogicHelper.normalizeRepairStageIndex("Delivered"))
    }

    private fun sampleOrder(
        id: String,
        installOpt: String,
        installDay: String,
        status: String
    ): OrderEntity = OrderEntity(
        id = id,
        userId = "u1",
        customerName = "Test",
        customerPhone = "9999999999",
        whatsappNumber = "9999999999",
        deliveryAddress = "Edappal",
        deliveryType = "STANDARD",
        itemsJson = "[]",
        subtotal = 500.0,
        deliveryFee = 50.0,
        totalAmount = 550.0,
        status = status,
        installationOption = installOpt,
        installDay = installDay
    )
}
