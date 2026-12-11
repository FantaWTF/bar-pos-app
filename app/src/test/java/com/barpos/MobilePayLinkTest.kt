package com.barpos

import com.barpos.util.QRCodeGenerator
import com.google.zxing.DecodeHintType
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.decoder.Decoder
import org.junit.Assert.assertEquals
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File
import java.util.Base64
import java.util.Locale

class MobilePayLinkTest {

    @Test
    fun amountIsWholeKronerOnADanishTablet() {
        val before = Locale.getDefault()
        Locale.setDefault(Locale.forLanguageTag("da-DK"))
        try {
            assertEquals(
                "mobilepay://send?phone=12345&amount=265&comment=FKNF+Bar",
                QRCodeGenerator.mobilePayLink("12 345", 265.0, "FKNF Bar")
            )
        } finally {
            Locale.setDefault(before)
        }
    }

    @Test
    fun commentHasBarMemberAndDate() {
        val c = QRCodeGenerator.paymentComment("FKNF Bar", "Anna Sørensen", java.time.LocalDate.of(2026, 12, 12))
        assertEquals("FKNF Bar - Anna Sørensen - 12.12.2026", c)
        assertEquals(
            "mobilepay://send?phone=12345&amount=45&comment=FKNF+Bar+-+Anna+S%C3%B8rensen+-+12.12.2026",
            QRCodeGenerator.mobilePayLink("12345", 45.0, c)
        )
    }

    /**
     * The pc preview draws its QR codes with its own small encoder (docs/prototype/qr.js).
     * When build/webqr.txt exists (written by Node from qr.js), ZXing must read every code back.
     */
    @Test
    fun previewQrCodesReadBackWithZxing() {
        val file = File("build/webqr.txt")
        assumeTrue(file.exists())
        val cases = file.readText().trim().split(Regex("\\n\\s*\\n"))
        for (case in cases) {
            val lines = case.trim().lines()
            val text = String(Base64.getDecoder().decode(lines[0].removePrefix("T ").trim()), Charsets.UTF_8)
            val rows = lines.drop(1)
            val matrix = BitMatrix(rows.size)
            rows.forEachIndexed { y, row -> row.forEachIndexed { x, c -> if (c == '1') matrix.set(x, y) } }
            val decoded = Decoder().decode(matrix, mapOf(DecodeHintType.CHARACTER_SET to "UTF-8")).text
            assertEquals(text, decoded)
        }
        println("Preview QR codes read back: ${cases.size}")
    }
}
