package com.example

import com.example.data.CartItem
import com.example.data.DeviceCompatibilityHelper
import com.example.data.ProductEntity
import com.example.data.SelectedPhone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ICaseRebuildTest {

    private val iphone16Case = ProductEntity(
        id = "prod_15",
        name = "Liquid Silicone MagSafe Case — iPhone 16 Pro",
        category = "Cases",
        description = "Soft-touch microfiber-lined MagSafe case for iPhone 16 Pro.",
        price = 799.0,
        originalPrice = 1199.0,
        imageUrl = "https://example.com/iphone16_case.jpg"
    )

    private val samsungS24Case = ProductEntity(
        id = "prod_1",
        name = "Clear MagSafe Matte Case — Galaxy S24 Ultra",
        category = "Cases",
        description = "Crystal-clear shockproof TPU case for Samsung Galaxy S24 Ultra.",
        price = 599.0,
        originalPrice = 899.0,
        imageUrl = "https://example.com/s24_case.jpg"
    )

    private val typecEarphones = ProductEntity(
        id = "prod_5",
        name = "Tactile Bass Type-C Wired Earphones",
        category = "Audio",
        description = "Hi-Res DAC Type-C wired earphones with in-line mic.",
        price = 499.0,
        originalPrice = 799.0,
        imageUrl = "https://example.com/earphones.jpg"
    )

    private val lightningCable = ProductEntity(
        id = "prod_cable_lt",
        name = "Braided Fast Lightning Cable 1.5m",
        category = "Cables",
        description = "MFi-certified fast charging Lightning cable for iPhone.",
        price = 449.0,
        originalPrice = 699.0,
        imageUrl = "https://example.com/cable.jpg"
    )

    private val usbcPowerBank = ProductEntity(
        id = "prod_13",
        name = "20000mAh 22.5W Fast Charging Power Bank",
        category = "Power banks",
        description = "Dual USB-C PD + Quick Charge portable power bank.",
        price = 1899.0,
        originalPrice = 2499.0,
        imageUrl = "https://example.com/powerbank.jpg"
    )

    @Test
    fun selectedPhone_formatsDisplayNameCorrectly() {
        assertFalse(SelectedPhone("", "").isSelected)
        val iphone = SelectedPhone("Apple", "iPhone 16 Pro")
        assertTrue(iphone.isSelected)
        assertEquals("Apple iPhone 16 Pro", iphone.displayName)
    }

    @Test
    fun doesProductFitPhone_matchesModelSpecificCasesAndPortsAccurately() {
        assertFalse(DeviceCompatibilityHelper.doesProductFitPhone(iphone16Case, "", ""))

        // Model-specific case matching
        assertTrue(DeviceCompatibilityHelper.doesProductFitPhone(iphone16Case, "Apple", "iPhone 16 Pro"))
        assertFalse(DeviceCompatibilityHelper.doesProductFitPhone(iphone16Case, "Samsung", "Galaxy S24 Ultra"))
        assertFalse(DeviceCompatibilityHelper.doesProductFitPhone(iphone16Case, "Apple", "iPhone 13"))

        assertTrue(DeviceCompatibilityHelper.doesProductFitPhone(samsungS24Case, "Samsung", "Galaxy S24 Ultra"))
        assertFalse(DeviceCompatibilityHelper.doesProductFitPhone(samsungS24Case, "Apple", "iPhone 16 Pro"))

        // Type-C earphones fit iPhone 16 Pro and Samsung, NOT legacy Lightning iPhone 13
        assertTrue(DeviceCompatibilityHelper.doesProductFitPhone(typecEarphones, "Apple", "iPhone 16 Pro"))
        assertTrue(DeviceCompatibilityHelper.doesProductFitPhone(typecEarphones, "Samsung", "Galaxy S24 Ultra"))
        assertFalse(DeviceCompatibilityHelper.doesProductFitPhone(typecEarphones, "Apple", "iPhone 13"))

        // Lightning cable fits legacy Lightning iPhone 13, NOT iPhone 16 Pro or Samsung
        assertTrue(DeviceCompatibilityHelper.doesProductFitPhone(lightningCable, "Apple", "iPhone 13"))
        assertFalse(DeviceCompatibilityHelper.doesProductFitPhone(lightningCable, "Apple", "iPhone 16 Pro"))
        assertFalse(DeviceCompatibilityHelper.doesProductFitPhone(lightningCable, "Samsung", "Galaxy S24 Ultra"))

        // Dual USB-C power bank fits all smartphones
        assertTrue(DeviceCompatibilityHelper.doesProductFitPhone(usbcPowerBank, "Apple", "iPhone 16 Pro"))
        assertTrue(DeviceCompatibilityHelper.doesProductFitPhone(usbcPowerBank, "Samsung", "Galaxy S24 Ultra"))
    }

    @Test
    fun matchesHomeCategory_handlesReferenceAndCanonicalCategories() {
        assertTrue(DeviceCompatibilityHelper.matchesHomeCategory(iphone16Case, "Cases"))
        assertTrue(DeviceCompatibilityHelper.matchesHomeCategory(typecEarphones, "Earphones"))
        assertTrue(DeviceCompatibilityHelper.matchesHomeCategory(typecEarphones, "Audio"))
        assertTrue(DeviceCompatibilityHelper.matchesHomeCategory(usbcPowerBank, "Power banks"))
        assertTrue(DeviceCompatibilityHelper.matchesHomeCategory(lightningCable, "Cables"))
        assertTrue(DeviceCompatibilityHelper.matchesHomeCategory(usbcPowerBank, "All"))
        assertFalse(DeviceCompatibilityHelper.matchesHomeCategory(iphone16Case, "Power banks"))
    }

    @Test
    fun buildWhatsAppCartOrderMessage_includesItemsColorPhoneAndTotal() {
        val message = DeviceCompatibilityHelper.buildWhatsAppCartOrderMessage(
            items = listOf(
                CartItem(product = iphone16Case, quantity = 2, selectedColor = "Orange"),
                CartItem(product = usbcPowerBank, quantity = 1, selectedColor = "Space Black")
            ),
            selectedBrand = "Apple",
            selectedModel = "iPhone 16 Pro",
            subtotal = 3497.0,
            discountAmount = 350.0,
            total = 3147.0,
            promoCode = "ICASE10"
        )

        assertTrue(message.contains("Apple iPhone 16 Pro"))
        assertTrue(message.contains("Liquid Silicone MagSafe Case"))
        assertTrue(message.contains("(Orange) x 2 = ₹1598"))
        assertTrue(message.contains("20000mAh 22.5W Fast Charging Power Bank (Space Black) x 1 = ₹1899"))
        assertTrue(message.contains("Discount (ICASE10): -₹350"))
        assertTrue(message.contains("*Total: ₹3147*"))
    }
}
