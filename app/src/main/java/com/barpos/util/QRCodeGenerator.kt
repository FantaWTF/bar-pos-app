package com.barpos.util

import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import java.net.URLEncoder
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.roundToLong

object QRCodeGenerator {

    fun generateMobilePayQR(
        phoneNumber: String,
        amount: Double,
        comment: String,
        size: Int = 512
    ): Bitmap? {
        return generateQRBitmap(mobilePayLink(phoneNumber, amount, comment), size)
    }

    /** The message in MobilePay: bar, member and date, e.g. "FKNF Bar - Anna Sørensen - 12.12.2026". */
    fun paymentComment(barName: String, memberName: String, date: LocalDate = LocalDate.now()): String =
        listOf(barName.trim(), memberName.trim(), date.format(DATE))
            .filter { it.isNotEmpty() }
            .joinToString(" - ")

    private val DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy")

    /** The MobilePay link in the QR code: number, amount and a comment. */
    fun mobilePayLink(phoneNumber: String, amount: Double, comment: String): String {
        val encodedComment = URLEncoder.encode(comment, "UTF-8")
        // Whole kroner, so no decimal comma from a Danish tablet can end up in the link.
        val amountFormatted = amount.roundToLong().toString()
        // Digits only: a number saved as "12 34 56 78" must not put spaces in the link.
        val phone = phoneNumber.filter { it.isDigit() }
        return "mobilepay://send?phone=$phone&amount=$amountFormatted&comment=$encodedComment"
    }

    private fun generateQRBitmap(content: String, size: Int): Bitmap? {
        return try {
            val hints = mapOf(
                EncodeHintType.CHARACTER_SET to "UTF-8",
                EncodeHintType.MARGIN to 1
            )
            val bitMatrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, size, size, hints)
            val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)
            for (x in 0 until size) {
                for (y in 0 until size) {
                    bitmap.setPixel(x, y, if (bitMatrix[x, y]) Color.BLACK else Color.WHITE)
                }
            }
            bitmap
        } catch (e: Exception) {
            null
        }
    }
}
