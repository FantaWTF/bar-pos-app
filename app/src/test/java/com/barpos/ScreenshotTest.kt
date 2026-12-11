package com.barpos

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Shader
import android.os.Looper
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.barpos.data.database.entity.AdminSettings
import com.barpos.ui.common.SnowClock
import com.barpos.data.database.entity.Category
import com.barpos.data.database.entity.Member
import com.barpos.data.database.entity.Product
import com.barpos.data.database.entity.TransactionItem
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Duration

/**
 * Renders the real app at the Galaxy Tab A9+ size (1920 x 1200 px, 1280 x 800 dp) with
 * made-up demo data, and saves the screens to docs/screenshots. Run:
 *   ./gradlew testDebugUnitTest --tests com.barpos.ScreenshotTest
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w1280dp-h800dp-land-hdpi")
class ScreenshotTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    private val app get() = ApplicationProvider.getApplicationContext<BarApplication>()

    @Test
    fun saleFlow() {
        seed(snow = false)
        launch { scenario ->
            shot(scenario, "01-salg-start")
            compose.onNodeWithText("Camilla Holm").performClick()
            tapProduct("Tuborg Classic")
            tapProduct("Tuborg Classic")
            tapProduct("Faxe Kondi")
            tapProduct("Chips")
            compose.waitForIdle()
            shot(scenario, "02-kurv")
            compose.onNodeWithText("Skriv på Camilla").performClick()
            waitForText("Næste")
            frames(700)
            shot(scenario, "03-skrevet-paa")
            compose.onNodeWithText("Fortryd").performClick()
            waitForText("Skriv på Camilla")
            frames(300)
            shot(scenario, "03b-fortrudt")
        }
        // The undo really put the money back.
        val camilla = runBlocking { app.memberRepository.activeMembers.first().first { it.name == "Camilla Holm" } }
        assertEquals(-120.0, camilla.balance, 0.001)
    }

    @Test
    fun saleIsRecorded() {
        seed(snow = false)
        launch { _ ->
            compose.onNodeWithText("Bo Mikkelsen").performClick()
            compose.onNodeWithText("Kaffe").performClick()
            compose.onNodeWithText("Skriv på Bo").performClick()
            waitForText("Næste")
            compose.onNodeWithText("Næste").performClick()
            compose.waitForIdle()
        }
        val bo = runBlocking { app.memberRepository.activeMembers.first().first { it.name == "Bo Mikkelsen" } }
        assertEquals(-10.0, bo.balance, 0.001)
    }

    @Test
    fun payment() {
        seed(snow = false)
        launch { scenario ->
            compose.onNodeWithText("Kasper Nielsen").performClick()
            compose.waitForIdle()
            compose.onNodeWithText("Betal saldo · 265 kr").performClick()
            compose.waitForIdle()
            Thread.sleep(300)
            compose.waitForIdle()
            shot(scenario, "04-betal-saldo")
            compose.onNodeWithText("Tilbage til baren").performClick()
            compose.waitForIdle()
            compose.onNodeWithText("Betal saldo · 265 kr").assertExists()
        }
    }

    @Test
    fun admin() {
        seed(snow = false)
        launch { scenario ->
            compose.onNodeWithText("Admin").performClick()
            compose.waitForIdle()
            compose.onNodeWithTag("key-1").performClick()
            compose.onNodeWithTag("key-2").performClick()
            compose.waitForIdle()
            shot(scenario, "05-admin-pin")
            compose.onNodeWithTag("key-3").performClick()
            compose.onNodeWithTag("key-4").performClick()
            compose.waitForIdle()
            frames(400)
            shot(scenario, "06-admin")
            compose.onNodeWithText("Indstillinger").performClick()
            compose.waitForIdle()
            frames(400)
            shot(scenario, "07-indstillinger")
            // The seed has an 8-digit phone number, so the toggle starts on 8; switch to 5 and type one.
            compose.onNodeWithTag("mp-5").performScrollTo().performClick()
            compose.waitForIdle()
            frames(400)
            shot(scenario, "07b-indstillinger-mobilepay")
        }
    }

    @Test
    fun history() {
        seed(snow = false)
        runBlocking {
            val members = app.memberRepository.activeMembers.first()
            val products = app.productRepository.activeProducts.first()
            fun p(name: String) = products.first { it.name == name }
            fun m(name: String) = members.first { it.name == name }
            fun item(name: String, qty: Int) =
                TransactionItem(productId = p(name).id, productName = name, quantity = qty, unitPrice = p(name).price)
            app.salesRepository.recordPurchase(m("Anna Sørensen").id, listOf(item("Tuborg Classic", 2)))
            app.salesRepository.recordPurchase(m("Mads Thomsen").id, listOf(item("Kaffe", 1), item("Mars", 1)))
            app.salesRepository.recordPurchase(m("Kasper Nielsen").id, listOf(item("Gin & tonic", 2), item("Chips", 1)))
        }
        launch { scenario ->
            compose.onNodeWithText("Historik").performClick()
            waitForText("Kasper Nielsen")
            compose.onAllNodesWithText("Kasper Nielsen")[0].performClick()
            compose.waitForIdle()
            frames(400)
            shot(scenario, "08-historik")
        }
    }

    @Test
    fun decemberSnow() {
        // A pinned snow clock stops the endless frame loop, so Compose can go idle
        // and the normal test APIs work. Each frame below is the snow at a set time.
        SnowClock.pin(9f)
        try {
            seed(snow = true)
            launch { scenario ->
                waitForText("Kasper Nielsen")
                compose.onNodeWithText("Camilla Holm").performClick()
                tapProduct("Tuborg Classic"); tapProduct("Tuborg Classic"); tapProduct("Kaffe")
                compose.waitForIdle()
                shot(scenario, "09-sne")
                // Frames for an animated preview (docs/screenshots/sne-frames/), 15 fps, 4 s
                File(outDir(), "sne-frames").mkdirs()
                for (n in 0 until 60) {
                    SnowClock.pin(9f + n / 15f)
                    compose.waitForIdle()
                    shot(scenario, "sne-frames/f%03d".format(n))
                }
            }
        } finally {
            SnowClock.release()
        }
    }

    @Test
    fun appIcon() {
        val size = 512
        val full = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(full)
        for (id in listOf(R.drawable.ic_launcher_background, R.drawable.ic_launcher_foreground)) {
            app.getDrawable(id)!!.apply { setBounds(0, 0, size, size) }.draw(c)
        }
        // A launcher shows the inner 72 of the 108 dp adaptive icon.
        val inset = size * 18f / 108f
        val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val shader = BitmapShader(full, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
        shader.setLocalMatrix(Matrix().apply {
            val scale = size / (size - 2 * inset)
            setScale(scale, scale, size / 2f, size / 2f)
        })
        paint.shader = shader
        Canvas(out).drawRoundRect(0f, 0f, size.toFloat(), size.toFloat(), size * 0.3f, size * 0.3f, paint)
        File(outDir(), "app-icon.png").outputStream().use { out.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun setupWizard() {
        // A fresh tablet: no data, the guide comes first.
        com.barpos.ui.pos.PosTiming.receiptAutoCloseSeconds = 0
        app.uiPrefs.setSnowEnabled(false)
        launch { scenario ->
            waitForText("Hvad skal baren hedde?")
            compose.onNodeWithTag("setup-bar-name").performTextInput("FKNF Bar")
            compose.onNodeWithTag("setup-club-name").performTextInput("Faldskærmsklubben Nordenfjords")
            compose.waitForIdle()
            shot(scenario, "10-opsaetning-navn")
            compose.onNodeWithText("Næste").performClick()
            waitForText("Vælg et logo")
            compose.waitForIdle()
            shot(scenario, "10b-opsaetning-logo")
            compose.onNodeWithText("Næste").performClick()
            waitForText("MobilePay-nummer")
            "12345".forEach { compose.onNodeWithTag("key-$it").performClick() }
            compose.waitForIdle()
            shot(scenario, "11-opsaetning-mobilepay")
            compose.onNodeWithText("Næste").performClick()
            waitForText("Vælg en admin-PIN")
            // The known default is refused.
            "1234".forEach { compose.onNodeWithTag("key-$it").performClick() }
            compose.onNodeWithTag("key-ok").performClick()
            waitForText("1234 er standardkoden. Vælg en anden.")
            "4711".forEach { compose.onNodeWithTag("key-$it").performClick() }
            compose.onNodeWithTag("key-ok").performClick()
            waitForText("Tast koden igen for at bekræfte")
            "47".forEach { compose.onNodeWithTag("key-$it").performClick() }
            compose.waitForIdle()
            shot(scenario, "12-opsaetning-pin")
            "11".forEach { compose.onNodeWithTag("key-$it").performClick() }
            compose.onNodeWithTag("key-ok").performClick()
            waitForText("PIN-koden er valgt")
            compose.onNodeWithText("Næste").performClick()
            waitForText("Så er baren klar")
            shot(scenario, "13-opsaetning-klar")
            compose.onNodeWithText("Åbn baren").performClick()
            waitForText("Ingen medlemmer")
            shot(scenario, "14-efter-opsaetning")
        }
        val saved = runBlocking { app.settingsRepository.getSettingsSync() }!!
        assertEquals("4711", saved.adminPin)
        assertEquals("12345", saved.mobilepayNumber)
        assertEquals("FKNF Bar", saved.barName)
        assertEquals("Faldskærmsklubben Nordenfjords", app.uiPrefs.clubName.value)
        assertEquals(true, app.uiPrefs.setupDone)
    }

    @Test
    fun customLogo() {
        // The club uploads its own picture: it must show in the bar and under Indstillinger.
        seed(snow = false)
        val picture = File(app.cacheDir, "klubbillede.png")
        val bmp = Bitmap.createBitmap(900, 600, Bitmap.Config.ARGB_8888)
        Canvas(bmp).apply {
            drawColor(android.graphics.Color.rgb(16, 72, 140))
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.rgb(255, 200, 87) }
            drawCircle(450f, 300f, 230f, paint)
            paint.color = android.graphics.Color.rgb(16, 72, 140)
            paint.textSize = 150f
            paint.isFakeBoldText = true
            paint.textAlign = Paint.Align.CENTER
            drawText("KLUB", 450f, 352f, paint)
        }
        picture.outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        val ok = runBlocking { app.logoStore.importImage(android.net.Uri.fromFile(picture)) }
        assertEquals(true, ok)
        assertEquals("custom", app.logoStore.selected.value)
        launch { scenario ->
            waitForText("Kasper Nielsen")
            shot(scenario, "15-eget-logo")
            compose.onNodeWithText("Admin").performClick()
            compose.waitForIdle()
            "1234".forEach { compose.onNodeWithTag("key-$it").performClick() }
            compose.waitForIdle()
            frames(400)
            compose.onNodeWithText("Indstillinger").performClick()
            compose.waitForIdle()
            frames(400)
            shot(scenario, "16-indstillinger-logo")
            // Back to a built-in logo with one tap.
            compose.onNodeWithTag("logo-beer").performClick()
            compose.waitForIdle()
            assertEquals("beer", app.logoStore.selected.value)
        }
    }

    @Test
    fun productLayouts() {
        // Every layout from Indstillinger, with a few things in the cart.
        seed(snow = false)
        launch { scenario ->
            waitForText("Kasper Nielsen")
            compose.onNodeWithText("Camilla Holm").performClick()
            tapProduct("Tuborg Classic"); tapProduct("Tuborg Classic"); tapProduct("Chips")
            com.barpos.ui.common.ProductLayout.entries.forEach { layout ->
                app.uiPrefs.setProductLayout(layout)
                compose.waitForIdle()
                frames(300)
                shot(scenario, "17-visning-${layout.id}")
            }
            app.uiPrefs.setProductLayout(com.barpos.ui.common.ProductLayout.TILES)
        }
    }

    // ------------------------------------------------------------------ helpers

    private fun tapProduct(name: String) {
        // The first match is the product tile; later ones are lines in the cart.
        compose.onAllNodesWithText(name)[0].performClick()
    }

    private fun waitForText(text: String) {
        compose.waitUntil(10_000) { compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }
    }

    private fun seed(snow: Boolean) {
        com.barpos.ui.pos.PosTiming.receiptAutoCloseSeconds = 0
        app.uiPrefs.setSnowEnabled(snow)
        app.uiPrefs.setSetupDone(true)
        app.uiPrefs.setClubName("Faldskærmsklubben Nordenfjords")
        runBlocking { DemoData.seed(app) }
    }

    private fun launch(block: (ActivityScenario<MainActivity>) -> Unit) {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            compose.waitForIdle()
            Thread.sleep(400)
            compose.waitForIdle()
            block(scenario)
        }
    }

    /** Lets the UI run for a while: animations, the snow and database callbacks. */
    private fun frames(millis: Long) {
        val looper = shadowOf(Looper.getMainLooper())
        var left = millis
        while (left > 0) {
            val step = minOf(16L, left)
            looper.idleFor(Duration.ofMillis(step))
            left -= step
            Thread.sleep(2)
        }
    }

    private fun outDir() = File(System.getProperty("screenshotDir") ?: "build/screenshots").apply { mkdirs() }

    private fun shot(scenario: ActivityScenario<MainActivity>, name: String) {
        scenario.onActivity { activity ->
            val view = activity.window.decorView
            val bmp = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            view.draw(Canvas(bmp))
            File(outDir(), "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }
}

/** Made-up members, products and prices, only for the screenshots. */
object DemoData {
    suspend fun seed(app: BarApplication) {
        app.settingsRepository.updateSettings(AdminSettings(barName = "FKNF Bar", mobilepayNumber = "12 34 56 78"))
        val repo = app.productRepository
        val beer = repo.insertCategory(Category(name = "Øl", sortOrder = 0))
        val soda = repo.insertCategory(Category(name = "Sodavand", sortOrder = 1))
        val hot = repo.insertCategory(Category(name = "Kaffe & te", sortOrder = 2))
        val snack = repo.insertCategory(Category(name = "Snacks", sortOrder = 3))
        val drinks = repo.insertCategory(Category(name = "Drinks", sortOrder = 4))
        listOf(
            Product(name = "Tuborg Classic", price = 20.0, categoryId = beer),
            Product(name = "Carlsberg Pilsner", price = 20.0, categoryId = beer),
            Product(name = "Tuborg Grøn", price = 20.0, categoryId = beer),
            Product(name = "Fadøl 0,4 l", price = 30.0, categoryId = beer),
            Product(name = "Coca-Cola", price = 15.0, categoryId = soda),
            Product(name = "Faxe Kondi", price = 15.0, categoryId = soda),
            Product(name = "Danskvand", price = 10.0, categoryId = soda),
            Product(name = "Red Bull", price = 25.0, categoryId = soda),
            Product(name = "Kaffe", price = 10.0, categoryId = hot),
            Product(name = "Te", price = 10.0, categoryId = hot),
            Product(name = "Chips", price = 15.0, categoryId = snack),
            Product(name = "Mars", price = 10.0, categoryId = snack),
            Product(name = "Gin & tonic", price = 45.0, categoryId = drinks),
            Product(name = "Shots", price = 20.0, categoryId = drinks),
        ).forEach { repo.insertProduct(it) }
        listOf(
            "Anna Sørensen" to -45.0, "Bo Mikkelsen" to 0.0, "Camilla Holm" to -120.0,
            "Frederik Lund" to -20.0, "Ida Kristensen" to 0.0, "Kasper Nielsen" to -265.0,
            "Line Bach" to 0.0, "Mads Thomsen" to -60.0, "Mette Friis" to 0.0,
            "Nanna Vestergaard" to -35.0, "Rasmus Dahl" to 0.0, "Sofie Kjær" to -80.0,
            "Thomas Iversen" to -15.0,
        ).forEach { (name, balance) -> app.memberRepository.insert(Member(name = name, balance = balance)) }
    }
}
