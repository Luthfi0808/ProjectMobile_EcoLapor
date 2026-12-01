package com.ecolapor.app

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.SystemClock
import android.provider.MediaStore
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.Espresso.onData
import androidx.test.espresso.Espresso.pressBack
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.ecolapor.app.laporan.*
import com.ecolapor.app.utama.EcoLaporActivity
import org.hamcrest.Matchers.*
import org.junit.*
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class LaporanFlowTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private var photo: Uri? = null
    private var savedId: String? = null
    private val title = "Uji alur " + UUID.randomUUID().toString().take(8)

    @Before fun login() {
        context.getSharedPreferences("ecolapor_session", Context.MODE_PRIVATE).edit()
            .putBoolean("isLogin", true).putString("username", "ecolapor").commit()
    }

    @After fun cleanup() {
        photo?.let { context.contentResolver.delete(it, null, null) }
        savedId?.let { id ->
            PenyimpananLaporan(context).use { db ->
                db.cari(id)?.let { PenyimpananLaporan.foto(context, it.foto).delete() }
                db.hapus(id)
            }
        }
    }

    @Test fun formGallerySaveReopenAndDetail() {
        val display = "EcoLapor-Uji-" + System.currentTimeMillis() + ".png"
        photo = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, display)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/EcoLapor")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        })!!
        val bitmap = Bitmap.createBitmap(80, 80, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(android.graphics.Color.GREEN)
        context.contentResolver.openOutputStream(photo!!).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it!!) }
        bitmap.recycle()
        context.contentResolver.update(photo!!, ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }, null, null)

        ActivityScenario.launch<BuatLaporanActivity>(BuatLaporanActivity::class.java).use { form ->
            onView(withId(R.id.btnKirim)).perform(scrollTo(), click())
            onView(withId(R.id.inputJudul)).checkSaatSiap(matches(hasErrorText(context.getString(R.string.required_field))))
            onView(withId(R.id.inputJudul)).perform(scrollTo(), replaceText(title), closeSoftKeyboard())
            onView(withId(R.id.inputLokasi)).perform(scrollTo(), replaceText("Jalan Pengujian"), closeSoftKeyboard())
            onView(withId(R.id.inputDeskripsi)).perform(scrollTo(), replaceText("Sampah menghalangi aliran air."), closeSoftKeyboard())
            onView(withId(R.id.btnKirim)).perform(scrollTo(), click())
            onView(withId(R.id.tvPesan)).checkSaatSiap(matches(withText(R.string.category_required)))
            onView(withId(R.id.spKategori)).perform(scrollTo(), click())
            onData(allOf(instanceOf(String::class.java), equalTo("Sampah"))).perform(click())
            onView(withId(R.id.btnKirim)).perform(scrollTo(), click())
            onView(withId(R.id.tvPesan)).checkSaatSiap(matches(withText(R.string.photo_required)))
            onView(withId(R.id.btnPilihFoto)).perform(scrollTo(), click())
            chooseDocument(display)
            onView(withId(R.id.tvFotoInfo)).checkSaatSiap(matches(withText(R.string.photo_selected)))
            form.recreate()
            onView(withId(R.id.inputJudul)).checkSaatSiap(matches(withText(title)))
            onView(withId(R.id.tvFotoInfo)).checkSaatSiap(matches(withText(R.string.photo_selected)))
            onView(withId(R.id.btnKirim)).perform(scrollTo(), click())
            val deadline = SystemClock.uptimeMillis() + 10000
            while (SystemClock.uptimeMillis() < deadline) {
                savedId = PenyimpananLaporan(context).use { db -> db.semua().firstOrNull { it.judul == title }?.id }
                if (savedId != null) break
                SystemClock.sleep(100)
            }
            Assert.assertNotNull("Laporan harus tersimpan", savedId)
            instrumentation.waitForIdleSync()
            SystemClock.sleep(500)
            onView(withId(R.id.tvJudul)).checkSaatSiap(matches(withText(title)))
            onView(withId(R.id.tvStatus)).checkSaatSiap(matches(withText("Diterima")))
        }
        // Hapus foto asal: detail harus tetap memakai salinan privat aplikasi.
        context.contentResolver.delete(photo!!, null, null)
        photo = null
        PenyimpananLaporan(context).use { db ->
            val laporan = db.cari(savedId!!)!!
            Assert.assertEquals("Sampah", laporan.kategori)
            Assert.assertEquals("Jalan Pengujian", laporan.lokasi)
            Assert.assertTrue(PenyimpananLaporan.foto(context, laporan.foto).length() > 0)
        }
        ActivityScenario.launch<EcoLaporActivity>(EcoLaporActivity::class.java).use {
            onView(withId(R.id.nav_aktivitas)).perform(click())
            onData(anything()).inAdapterView(withId(R.id.listLaporanItems)).atPosition(0).perform(click())
            onView(withId(R.id.tvJudul)).checkSaatSiap(matches(withText(title)))
            onView(withId(R.id.tvDeskripsi)).checkSaatSiap(matches(withText("Sampah menghalangi aliran air.")))
            pressBack()
        }
    }

    private fun chooseDocument(name: String) {
        fun find(node: AccessibilityNodeInfo?): AccessibilityNodeInfo? {
            if (node == null) return null
            if (node.text?.toString()?.startsWith(name.substringBeforeLast(".")) == true || node.contentDescription?.toString()?.startsWith(name) == true) return node
            for (i in 0 until node.childCount) find(node.getChild(i))?.let { return it }
            return null
        }
        val end = SystemClock.uptimeMillis() + 12000
        while (SystemClock.uptimeMillis() < end) {
            var node = find(instrumentation.uiAutomation.rootInActiveWindow)
            if (node != null) {
                val bounds = android.graphics.Rect()
                node.getBoundsInScreen(bounds)
                android.os.ParcelFileDescriptor.AutoCloseInputStream(
                    instrumentation.uiAutomation.executeShellCommand("input tap " + bounds.centerX() + " " + bounds.centerY())
                ).use { it.readBytes() }
                val readyBy = SystemClock.uptimeMillis() + 5000
                while (SystemClock.uptimeMillis() < readyBy) {
                    var ready = false
                    instrumentation.runOnMainSync {
                        ready = androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry.getInstance()
                            .getActivitiesInStage(androidx.test.runner.lifecycle.Stage.RESUMED)
                            .any { it is BuatLaporanActivity && it.window.decorView.hasWindowFocus() }
                    }
                    if (ready) break
                    SystemClock.sleep(100)
                }
                instrumentation.waitForIdleSync()
                return
            }
            SystemClock.sleep(200)
        }
        fun describe(node: AccessibilityNodeInfo?): String {
            if (node == null) return "null root"
            return listOf(node.text, node.contentDescription, node.viewIdResourceName).joinToString(" | ") +
                (0 until node.childCount).joinToString("\n") { describe(node.getChild(it)) }
        }
        throw AssertionError("Pemilih dokumen: " + describe(instrumentation.uiAutomation.rootInActiveWindow))
    }
}
