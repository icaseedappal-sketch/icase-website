package com.example.data

import kotlin.math.roundToInt

data class SelectedPhone(
    val brand: String = "",
    val model: String = ""
) {
    val isSelected: Boolean
        get() = brand.isNotBlank() || model.isNotBlank()

    val displayName: String
        get() = listOf(brand.trim(), model.trim())
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString(" ")
}

object DeviceCompatibilityHelper {

    fun isLegacyLightningIphone(brand: String, model: String): Boolean {
        val b = brand.trim().lowercase()
        val m = model.trim().lowercase()
        val isApple = b == "apple" || m.contains("iphone")
        if (!isApple) return false
        return m.contains("iphone 14") ||
            m.contains("iphone 13") ||
            m.contains("iphone 12") ||
            m.contains("iphone 11") ||
            m.contains("iphone se") ||
            m.contains("iphone x")
    }

    fun parseCompatibleModels(product: ProductEntity): List<String> =
        StoreLogicHelper.parseStringListJson(product.compatibleModelsJson)

    fun parseProductImages(product: ProductEntity): List<String> {
        val extras = StoreLogicHelper.parseStringListJson(product.extraImagesJson)
        return (listOf(product.imageUrl) + extras).filter { it.isNotBlank() }.distinct()
    }

    /**
     * Determines whether a phone accessory product fits the user's selected phone brand & model.
     * Returns false if no phone is selected yet.
     */
    fun doesProductFitPhone(
        product: ProductEntity,
        phoneBrand: String,
        phoneModel: String
    ): Boolean {
        val brand = phoneBrand.trim().lowercase()
        val model = phoneModel.trim().lowercase()
        if (brand.isBlank() && model.isBlank()) return false

        val explicitModels = parseCompatibleModels(product)
        if (explicitModels.isNotEmpty()) {
            val fullUser = listOf(brand, model).filter { it.isNotBlank() }.joinToString(" ")
            return explicitModels.any { entry ->
                val e = entry.trim().lowercase()
                e == "universal" ||
                    e == "all" ||
                    e == "all phones" ||
                    (model.isNotBlank() && (e == model || e.contains(model) || model.contains(e))) ||
                    (fullUser.isNotBlank() && e == fullUser) ||
                    (brand.isNotBlank() && e == brand)
            }
        }

        val name = product.name.lowercase()
        val desc = product.description.lowercase()
        val category = product.category.lowercase()
        val combined = "$name $desc"

        val isUserApple = brand == "apple" || model.contains("iphone")
        val isUserSamsung = brand == "samsung" || model.contains("galaxy")

        // Model-specific cases & pouches
        if (category.contains("case") || category.contains("pouch")) {
            val specificModels = listOf(
                "s25 ultra", "s25+", "s25",
                "s24 ultra", "s24+", "s24 fe", "s24",
                "s23 ultra", "s23+", "s23 fe", "s23",
                "s22 ultra", "s22",
                "iphone 16 pro max", "iphone 16 pro", "iphone 16 plus", "iphone 16",
                "iphone 15 pro max", "iphone 15 pro", "iphone 15 plus", "iphone 15",
                "iphone 14 pro max", "iphone 14 pro", "iphone 14",
                "iphone 13", "iphone 12", "iphone 11"
            )
            val mentionedSpecific = specificModels.filter { name.contains(it) || desc.contains(it) }
            if (mentionedSpecific.isNotEmpty()) {
                return mentionedSpecific.any { token -> model.contains(token) }
            }

            if (combined.contains("iphone") || combined.contains("magsafe")) {
                if (combined.contains("android") || combined.contains("universal")) return true
                return isUserApple
            }
            if (combined.contains("galaxy") || combined.contains("samsung")) {
                return isUserSamsung
            }
            return true
        }

        // Tempered glass & screen protectors (iCASE custom-cuts or carries all models unless locked to a model)
        if (category.contains("screen") || category.contains("glass") || category.contains("tempered")) {
            if (name.contains("iphone") && !isUserApple) return false
            if ((name.contains("galaxy") || name.contains("samsung")) && !isUserSamsung) return false
            return true
        }

        // Type-C exclusive audio accessories require USB-C (Android or iPhone 15/16 series)
        if (category.contains("audio") || category.contains("earphone")) {
            if (name.contains("type-c") || name.contains("usb-c")) {
                return !isLegacyLightningIphone(brand, model)
            }
            return true
        }

        // Cables: Type-C only vs Lightning vs 3-in-1 Universal
        if (category.contains("cable")) {
            if (combined.contains("3-in-1") || combined.contains("universal")) return true
            if (name.contains("lightning") && !name.contains("type-c")) {
                return isLegacyLightningIphone(brand, model)
            }
            if (combined.contains("usb-c") || combined.contains("type-c")) {
                return !isLegacyLightningIphone(brand, model)
            }
            return true
        }

        // Power banks: MagSafe magnetic pads fit iPhone 12+ and MagSafe-enabled devices cleanly; standard wired power banks fit all
        if (category.contains("power bank")) {
            if (name.contains("magsafe") && desc.contains("magnetic") && !desc.contains("usb-c")) {
                return isUserApple
            }
            return true
        }

        // Fast Chargers & General Accessories (Car mounts, desk stands) fit all smartphones
        return true
    }

    fun matchesHomeCategory(product: ProductEntity, homeCategory: String): Boolean {
        val cat = homeCategory.trim().lowercase()
        val prodCat = product.category.trim().lowercase()
        val prodName = product.name.trim().lowercase()
        return when (cat) {
            "all" -> true
            "cases" -> prodCat == "cases" || prodCat.contains("case") || prodCat.contains("pouch")
            "tempered glass", "screen protectors" ->
                prodCat.contains("screen") || prodCat.contains("glass") || prodCat.contains("tempered")
            "chargers", "fast chargers" ->
                prodCat.contains("charger") || prodName.contains("charger") || prodName.contains("adapter")
            "earphones", "audio" ->
                prodCat.contains("audio") || prodCat.contains("earphone") || prodName.contains("earbud") || prodName.contains("earphone")
            "cables" -> prodCat.contains("cable")
            "power banks" -> prodCat.contains("power bank") || prodName.contains("power bank")
            "accessories" -> prodCat == "accessories"
            else -> prodCat.equals(cat, ignoreCase = true)
        }
    }

    fun buildWhatsAppCartOrderMessage(
        items: List<CartItem>,
        selectedBrand: String,
        selectedModel: String,
        subtotal: Double,
        discountAmount: Double = 0.0,
        deliveryFee: Double = 0.0,
        total: Double,
        promoCode: String = "",
        customerName: String = "",
        deliveryAddress: String = ""
    ): String {
        val phoneDisplay = SelectedPhone(selectedBrand, selectedModel).displayName.ifBlank { "Not selected" }
        val lines = mutableListOf<String>()
        lines.add("*iCASE Order Request*")
        lines.add("Phone Model: *$phoneDisplay*")
        if (customerName.isNotBlank()) {
            lines.add("Customer: ${customerName.trim()}")
        }
        if (deliveryAddress.isNotBlank()) {
            lines.add("Address: ${deliveryAddress.trim()}")
        }
        lines.add("")
        lines.add("*Order Items:*")
        items.forEachIndexed { index, item ->
            val colorSuffix = if (item.selectedColor.isNotBlank()) " (${item.selectedColor})" else ""
            val lineTotal = (item.product.price * item.quantity).roundToInt()
            lines.add("${index + 1}. ${item.product.name}$colorSuffix x ${item.quantity} = ₹$lineTotal")
        }
        lines.add("")
        lines.add("Subtotal: ₹${subtotal.roundToInt()}")
        if (discountAmount > 0.0) {
            val promoTag = if (promoCode.isNotBlank()) " (${promoCode.trim().uppercase()})" else ""
            lines.add("Discount$promoTag: -₹${discountAmount.roundToInt()}")
        }
        if (deliveryFee > 0.0) {
            lines.add("Delivery: ₹${deliveryFee.roundToInt()}")
        }
        lines.add("*Total: ₹${total.roundToInt()}*")
        lines.add("")
        lines.add("Please confirm availability & delivery time. Thank you!")
        return lines.joinToString("\n")
    }
}
