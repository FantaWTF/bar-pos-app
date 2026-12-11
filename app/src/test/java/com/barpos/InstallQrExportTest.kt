package com.barpos

import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import com.google.zxing.qrcode.decoder.Decoder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Writes the QR code for the install page (docs/hent/qr.svg) with the same ZXing the app uses.
 * The link always points at the newest GitHub release, so the code stays valid for updates.
 */
class InstallQrExportTest {

    @Test
    fun exportInstallQr() {
        val matrix = QRCodeWriter().encode(
            DOWNLOAD_URL, BarcodeFormat.QR_CODE, 0, 0,
            mapOf(EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M, EncodeHintType.MARGIN to 0)
        )
        val n = matrix.width
        val path = StringBuilder()
        for (y in 0 until n) for (x in 0 until n) if (matrix[x, y]) path.append("M$x ${y}h1v1h-1z")
        val q = 4 // quiet zone in modules
        val svg = """<svg xmlns="http://www.w3.org/2000/svg" viewBox="${-q} ${-q} ${n + 2 * q} ${n + 2 * q}" shape-rendering="crispEdges">""" +
            """<rect x="${-q}" y="${-q}" width="${n + 2 * q}" height="${n + 2 * q}" fill="#fff"/><path fill="#000" d="$path"/></svg>"""
        val dir = File(System.getProperty("screenshotDir") ?: "build/screenshots").parentFile.resolve("hent")
        dir.mkdirs()
        File(dir, "qr.svg").writeText(svg)
        assertTrue(n >= 21)
        // Read the code back, so the page can never show a code for another address.
        assertEquals(DOWNLOAD_URL, Decoder().decode(matrix).text)
    }

    companion object {
        const val DOWNLOAD_URL = "https://github.com/FantaWTF/bar-pos-app/releases/latest/download/Bar-POS.apk"
    }
}
