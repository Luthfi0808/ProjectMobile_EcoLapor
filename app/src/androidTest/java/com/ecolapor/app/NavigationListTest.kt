package com.ecolapor.app

import android.content.Context
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.Espresso.onData
import androidx.test.espresso.Espresso.pressBack
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.ecolapor.app.laporan.LaporanLingkungan
import com.ecolapor.app.laporan.PenyimpananLaporan
import com.ecolapor.app.utama.EcoLaporActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import org.hamcrest.Matchers.*
import org.junit.*
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavigationListTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var scenario: ActivityScenario<EcoLaporActivity>
    private val prefix = "navigation-test-"

    @Before fun prepare() {
        context.getSharedPreferences("ecolapor_session", Context.MODE_PRIVATE).edit()
            .putBoolean("isLogin", true).putString("username", "ecolapor").commit()
        context.getSharedPreferences("ecolapor_profil", Context.MODE_PRIVATE).edit().clear().commit()
        PenyimpananLaporan(context).use { db ->
            db.semua().filter { it.id.startsWith(prefix) }.forEach { db.hapus(it.id) }
            listOf("Diterima", "Diproses", "Selesai").forEachIndexed { i, status ->
                db.simpan(LaporanLingkungan("$prefix$i", "ecolapor", "Uji Sungai $i", "Air",
                    "Jalan Uji", "Deskripsi uji", "tidak-ada.img", 1000L + i, status))
            }
            db.simpan(LaporanLingkungan("${prefix}lain", "warga_lain", "Uji Sampah", "Sampah",
                "Taman Uji", "Deskripsi", "tidak-ada.img", 5000L))
        }
        scenario = ActivityScenario.launch(EcoLaporActivity::class.java)
    }

    @After fun close() {
        scenario.close()
        PenyimpananLaporan(context).use { db -> db.semua().filter { it.id.startsWith(prefix) }.forEach { db.hapus(it.id) } }
    }

    @Test fun searchCategoryAndDetailSurviveRecreation() {
        onView(withId(R.id.nav_jelajah)).perform(click())
        onView(withId(R.id.inputCari)).perform(replaceText("sungai"), closeSoftKeyboard())
        onView(withId(R.id.spKategori)).perform(click())
        onData(allOf(instanceOf(String::class.java), equalTo("Air"))).perform(click())
        scenario.recreate()
        onView(withId(R.id.inputCari)).checkSaatSiap(matches(withText("sungai")))
        onView(withId(R.id.listViewItems)).checkSaatSiap { view, _ ->
            Assert.assertEquals(3, (view as android.widget.ListView).adapter?.count)
        }
        onData(anything()).inAdapterView(withId(R.id.listViewItems)).atPosition(0).perform(click())
        onView(withId(R.id.tvJudul)).checkSaatSiap(matches(withText("Uji Sungai 2")))
        onView(withId(R.id.tvStatus)).checkSaatSiap(matches(withText("Selesai")))
        pressBack()
        onView(withId(R.id.inputCari)).perform(replaceText("tidak ditemukan"), closeSoftKeyboard())
        onView(withId(R.id.tvKosong)).checkSaatSiap(matches(withText(R.string.no_search_results)))
    }

    @Test fun historyFilterProfileAndSimpleCategoryGuide() {
        onView(withId(R.id.nav_aktivitas)).perform(click())
        onView(withId(R.id.listLaporanItems)).checkSaatSiap { view, _ ->
            Assert.assertEquals(3, (view as android.widget.ListView).adapter?.count)
        }
        onView(withId(R.id.spStatus)).perform(click())
        onData(allOf(instanceOf(String::class.java), equalTo("Diproses"))).perform(click())
        scenario.recreate()
        onView(withId(R.id.listLaporanItems)).checkSaatSiap { view, _ ->
            Assert.assertEquals(1, (view as android.widget.ListView).adapter?.count)
        }
        scenario.onActivity {
            Assert.assertEquals(R.id.nav_aktivitas, it.findViewById<BottomNavigationView>(R.id.bottomNavView).selectedItemId)
            Assert.assertEquals(0, it.supportFragmentManager.backStackEntryCount)
        }
        onView(withId(R.id.nav_profil)).perform(click())
        onView(withId(R.id.tvJumlah)).checkSaatSiap(matches(withText("3 laporan dibuat")))
        onView(withId(R.id.tvSelesai)).checkSaatSiap(matches(withText("1 laporan selesai")))
        onView(withId(R.id.nav_home)).perform(click())
        onView(withId(R.id.btnKategori)).perform(scrollTo(), click())
        onData(anything()).atPosition(9).perform(click())
        onView(withId(R.id.spKategori)).checkSaatSiap(matches(withSpinnerText("Sampah")))
        pressBack()
        onView(withText(R.string.discard_yes)).perform(click())
        onView(withId(R.id.nav_profil)).perform(click())
        onView(withId(R.id.btnPengaturan)).perform(scrollTo(), click())
        onView(isAssignableFrom(android.widget.EditText::class.java)).perform(replaceText(""), closeSoftKeyboard())
        onView(withText(R.string.save)).perform(click())
        onView(isAssignableFrom(android.widget.EditText::class.java))
            .checkSaatSiap(matches(hasErrorText(context.getString(R.string.required_field))))
        onView(isAssignableFrom(android.widget.EditText::class.java)).perform(replaceText("Warga Uji"), closeSoftKeyboard())
        onView(withText(R.string.save)).perform(click())
        scenario.recreate()
        onView(withId(R.id.tvNama)).checkSaatSiap(matches(withText("Warga Uji")))
        onView(withId(R.id.btnInformasi)).perform(scrollTo(), click())
        onView(withText(R.string.storage_description)).checkSaatSiap(matches(isDisplayed()))
        onView(withText(R.string.back)).perform(click())
        onView(withId(R.id.btnLogout)).perform(scrollTo(), click())
        onView(withText(R.string.no)).perform(click())
        onView(withId(R.id.btnLogout)).perform(scrollTo(), click())
        onView(withText(R.string.yes)).perform(click())
        onView(withId(R.id.username)).checkSaatSiap(matches(isDisplayed()))
        Assert.assertFalse(context.getSharedPreferences("ecolapor_session", Context.MODE_PRIVATE).getBoolean("isLogin", true))
        PenyimpananLaporan(context).use { Assert.assertEquals(3, it.milik("ecolapor").size) }
        androidx.test.espresso.Espresso.pressBackUnconditionally()
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            val resumed = androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry.getInstance()
                .getActivitiesInStage(androidx.test.runner.lifecycle.Stage.RESUMED)
            Assert.assertFalse(resumed.any { it is EcoLaporActivity })
        }
    }
}
