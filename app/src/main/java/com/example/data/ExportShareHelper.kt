package com.example.data

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.util.Base64
import androidx.core.content.FileProvider
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.min
import kotlin.math.roundToInt

object ExportShareHelper {

    /**
     * Resizes any picked image URI to max width 1000px and compresses JPEG <= 300 KB,
     * returning a data URL string suitable for Firestore & Coil Base64 display.
     */
    fun compressImageToDataUrl(context: Context, uri: Uri, maxWidth: Int = 1000, maxBytes: Int = 290_000): String? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            var sampleSize = 1
            while (bounds.outWidth / sampleSize > maxWidth * 2 || bounds.outHeight / sampleSize > maxWidth * 2) {
                sampleSize *= 2
            }
            val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, BitmapFactory.Options().apply { inSampleSize = sampleSize })
            } ?: return null

            val scaled = if (decoded.width > maxWidth) {
                val ratio = maxWidth.toFloat() / decoded.width.toFloat()
                val targetHeight = (decoded.height * ratio).roundToInt().coerceAtLeast(1)
                Bitmap.createScaledBitmap(decoded, maxWidth, targetHeight, true)
            } else {
                decoded
            }

            var quality = 72
            var bytes: ByteArray
            do {
                val baos = ByteArrayOutputStream()
                scaled.compress(Bitmap.CompressFormat.JPEG, quality, baos)
                bytes = baos.toByteArray()
                quality -= 10
            } while (bytes.size > maxBytes && quality >= 25)

            if (scaled !== decoded) decoded.recycle()
            scaled.recycle()

            val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
            "data:image/jpeg;base64,$b64"
        } catch (_: Exception) {
            null
        }
    }

    fun shareOrderBillAsPng(context: Context, order: OrderEntity, shopName: String, shopAddress: String, shopPhone: String) {
        try {
            val width = 900
            val items = JsonHelper.parseOrderItems(order.itemsJson)
            val height = 700 + (items.size * 58)
            val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            canvas.drawColor(Color.WHITE)

            val navyPaint = Paint().apply { color = Color.parseColor("#0F172A"); isAntiAlias = true }
            val orangePaint = Paint().apply { color = Color.parseColor("#FF660E"); isAntiAlias = true }
            val titlePaint = Paint().apply {
                color = Color.WHITE
                textSize = 36f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            val subWhite = Paint().apply {
                color = Color.parseColor("#E2E8F0")
                textSize = 22f
                isAntiAlias = true
            }
            val labelPaint = Paint().apply {
                color = Color.parseColor("#64748B")
                textSize = 22f
                isAntiAlias = true
            }
            val bodyPaint = Paint().apply {
                color = Color.parseColor("#0F172A")
                textSize = 24f
                isAntiAlias = true
            }
            val boldPaint = Paint().apply {
                color = Color.parseColor("#0F172A")
                textSize = 26f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            val linePaint = Paint().apply { color = Color.parseColor("#E2E8F0"); strokeWidth = 2f }

            canvas.drawRect(0f, 0f, width.toFloat(), 170f, navyPaint)
            canvas.drawRect(0f, 164f, width.toFloat(), 174f, orangePaint)
            canvas.drawText(shopName.ifBlank { "iCASE Mobile Accessories & Repair" }, 40f, 65f, titlePaint)
            canvas.drawText(shopAddress.take(65), 40f, 105f, subWhite)
            canvas.drawText("Phone: $shopPhone  |  TAX / ORDER RECEIPT", 40f, 140f, subWhite)

            var y = 225f
            val df = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US)
            canvas.drawText("Order #${order.id}", 40f, y, boldPaint)
            canvas.drawText(df.format(Date(order.createdAt)), 560f, y, labelPaint)
            y += 42f
            canvas.drawText("Customer: ${order.customerName} (${order.customerPhone})", 40f, y, bodyPaint)
            y += 36f
            if (order.phoneModel.isNotBlank()) {
                canvas.drawText("Phone Model: ${order.phoneModel}", 40f, y, bodyPaint)
                y += 36f
            }
            if (order.installationOption.isNotBlank() && order.installationOption != "None") {
                val slot = listOf(order.installDay, order.installTimeSlot).filter { it.isNotBlank() }.joinToString(", ")
                canvas.drawText("Install: ${order.installationOption}${if (slot.isNotBlank()) " ($slot)" else ""}", 40f, y, bodyPaint)
                y += 36f
            }
            if (order.deliveryAddress.isNotBlank()) {
                canvas.drawText("Address: ${order.deliveryAddress.take(64)}", 40f, y, labelPaint)
                y += 36f
            }
            y += 12f
            canvas.drawLine(40f, y, (width - 40).toFloat(), y, linePaint)
            y += 42f

            canvas.drawText("ITEMS", 40f, y, labelPaint)
            canvas.drawText("AMOUNT", (width - 170).toFloat(), y, labelPaint)
            y += 36f
            items.forEach { item ->
                val lineText = "${item.productName.take(42)} x ${item.quantity}"
                canvas.drawText(lineText, 40f, y, bodyPaint)
                canvas.drawText("₹${(item.price * item.quantity).roundToInt()}", (width - 170).toFloat(), y, bodyPaint)
                y += 46f
            }
            y += 10f
            canvas.drawLine(40f, y, (width - 40).toFloat(), y, linePaint)
            y += 44f

            canvas.drawText("Subtotal", 40f, y, labelPaint)
            canvas.drawText("₹${order.subtotal.roundToInt()}", (width - 170).toFloat(), y, bodyPaint)
            y += 36f
            if (order.installCharge > 0.0) {
                canvas.drawText("Installation Fee", 40f, y, labelPaint)
                canvas.drawText("₹${order.installCharge.roundToInt()}", (width - 170).toFloat(), y, bodyPaint)
                y += 36f
            }
            if (order.deliveryFee > 0.0) {
                canvas.drawText("Delivery Fee", 40f, y, labelPaint)
                canvas.drawText("₹${order.deliveryFee.roundToInt()}", (width - 170).toFloat(), y, bodyPaint)
                y += 36f
            }
            if (order.discountAmount > 0.0) {
                canvas.drawText("Coupon (${order.couponCode})", 40f, y, labelPaint)
                canvas.drawText("-₹${order.discountAmount.roundToInt()}", (width - 170).toFloat(), y, bodyPaint)
                y += 36f
            }
            y += 8f
            canvas.drawText("TOTAL (${order.paymentMethod})", 40f, y, boldPaint)
            canvas.drawText("₹${order.totalAmount.roundToInt()}", (width - 170).toFloat(), y, boldPaint)
            y += 50f
            canvas.drawText("Thank you for shopping with iCASE!", 40f, min(y, height - 30f), labelPaint)

            val file = File(context.cacheDir, "icase_bill_${order.id}.png")
            FileOutputStream(file).use { out ->
                bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            bmp.recycle()
            shareFile(context, file, "image/png", "iCASE Bill #${order.id}")
        } catch (_: Exception) {
        }
    }

    fun shareOrderBillAsPdf(context: Context, order: OrderEntity, shopName: String, shopAddress: String, shopPhone: String) {
        try {
            val items = JsonHelper.parseOrderItems(order.itemsJson)
            val pageWidth = 595
            val pageHeight = 842
            val doc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
            val page = doc.startPage(pageInfo)
            val canvas = page.canvas

            val bold = Paint().apply { color = Color.BLACK; textSize = 18f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD); isAntiAlias = true }
            val text = Paint().apply { color = Color.BLACK; textSize = 13f; isAntiAlias = true }
            val muted = Paint().apply { color = Color.DKGRAY; textSize = 11f; isAntiAlias = true }
            val line = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f }

            var y = 55f
            canvas.drawText(shopName.ifBlank { "iCASE Mobile Accessories & Repair" }, 40f, y, bold)
            y += 20f
            canvas.drawText(shopAddress, 40f, y, muted)
            y += 16f
            canvas.drawText("Phone: $shopPhone", 40f, y, muted)
            y += 22f
            canvas.drawLine(40f, y, (pageWidth - 40).toFloat(), y, line)
            y += 26f

            val df = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US)
            canvas.drawText("Order ID: #${order.id}", 40f, y, bold)
            canvas.drawText("Date: ${df.format(Date(order.createdAt))}", 340f, y, muted)
            y += 22f
            canvas.drawText("Customer: ${order.customerName} (${order.customerPhone})", 40f, y, text)
            y += 18f
            if (order.phoneModel.isNotBlank()) {
                canvas.drawText("Phone Model: ${order.phoneModel}", 40f, y, text)
                y += 18f
            }
            if (order.installationOption.isNotBlank() && order.installationOption != "None") {
                val slot = listOf(order.installDay, order.installTimeSlot).filter { it.isNotBlank() }.joinToString(", ")
                canvas.drawText("Installation: ${order.installationOption}${if (slot.isNotBlank()) " ($slot)" else ""}", 40f, y, text)
                y += 18f
            }
            if (order.deliveryAddress.isNotBlank()) {
                canvas.drawText("Address: ${order.deliveryAddress}", 40f, y, text)
                y += 18f
            }
            y += 10f
            canvas.drawLine(40f, y, (pageWidth - 40).toFloat(), y, line)
            y += 22f

            items.forEach { item ->
                canvas.drawText("${item.productName.take(48)} x ${item.quantity}", 40f, y, text)
                canvas.drawText("₹${(item.price * item.quantity).roundToInt()}", 480f, y, text)
                y += 22f
            }
            y += 10f
            canvas.drawLine(40f, y, (pageWidth - 40).toFloat(), y, line)
            y += 24f

            canvas.drawText("Subtotal: ₹${order.subtotal.roundToInt()}", 40f, y, text)
            y += 18f
            if (order.installCharge > 0.0) {
                canvas.drawText("Installation: ₹${order.installCharge.roundToInt()}", 40f, y, text)
                y += 18f
            }
            if (order.deliveryFee > 0.0) {
                canvas.drawText("Delivery: ₹${order.deliveryFee.roundToInt()}", 40f, y, text)
                y += 18f
            }
            if (order.discountAmount > 0.0) {
                canvas.drawText("Coupon (${order.couponCode}): -₹${order.discountAmount.roundToInt()}", 40f, y, text)
                y += 18f
            }
            y += 8f
            canvas.drawText("TOTAL: ₹${order.totalAmount.roundToInt()} (${order.paymentMethod})", 40f, y, bold)

            doc.finishPage(page)
            val file = File(context.cacheDir, "icase_bill_${order.id}.pdf")
            FileOutputStream(file).use { out -> doc.writeTo(out) }
            doc.close()
            shareFile(context, file, "application/pdf", "iCASE Bill #${order.id}")
        } catch (_: Exception) {
        }
    }

    fun shareTextFile(context: Context, fileName: String, mimeType: String, content: String, subject: String) {
        try {
            val file = File(context.cacheDir, fileName)
            file.writeText(content)
            shareFile(context, file, mimeType, subject)
        } catch (_: Exception) {
        }
    }

    private fun shareFile(context: Context, file: File, mimeType: String, subject: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = Intent.createChooser(intent, subject).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }
}
