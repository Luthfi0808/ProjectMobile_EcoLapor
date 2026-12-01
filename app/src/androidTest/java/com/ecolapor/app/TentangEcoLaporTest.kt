package com.ecolapor.app

import android.content.Context
import androidx.recyclerview.widget.RecyclerView
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.Espresso.pressBack
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.ecolapor.app.tentang.TentangEcoLaporActivity
import com.google.android.material.tabs.TabLayout
import org.hamcrest.Matchers.not
import org.junit.Assert.assertEquals
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TentangEcoLaporTest {
    private val session = InstrumentationRegistry.getInstrumentation().targetContext
        .getSharedPreferences("ecolapor_session", Context.MODE_PRIVATE)
    private var sebelumnyaLogin = false

    @Before fun login() {
        sebelumnyaLogin = session.getBoolean("isLogin", false)
        session.edit().putBoolean("isLogin", true).commit()
    }

    @After fun restoreSession() {
        session.edit().putBoolean("isLogin", sebelumnyaLogin).commit()
    }

    @Test fun tabsRestoreAndLastGuideOpensMatchingCategory() {
        ActivityScenario.launch(TentangEcoLaporActivity::class.java).use { scenario ->
            onView(withId(R.id.kontenInformasi)).check(matches(isDisplayed()))
            onView(withText(R.string.about_tab_guide)).perform(click())
            onView(withId(R.id.kontenInformasi)).check(matches(not(isDisplayed())))
            onView(withId(R.id.recyclerPanduan)).check(matches(isDisplayed()))

            scenario.recreate()
            scenario.onActivity { activity ->
                val tabs = activity.findViewById<TabLayout>(R.id.tabTentang)
                assertEquals(2, tabs.tabCount)
                assertEquals(1, tabs.selectedTabPosition)
                val recycler = activity.findViewById<RecyclerView>(R.id.recyclerPanduan)
                assertEquals(10, recycler.adapter!!.itemCount)
                recycler.scrollToPosition(9)
            }
            onView(withText("Sampah di sungai")).check(matches(isDisplayed())).perform(click())
            onView(withId(R.id.spKategori)).check(matches(withSpinnerText("Sampah")))
            pressBack()
            onView(withText(R.string.discard_yes)).perform(click())
            onView(withId(R.id.recyclerPanduan)).check(matches(isDisplayed()))
            onView(withText(R.string.about_tab_info)).perform(click())
            onView(withId(R.id.kontenInformasi)).check(matches(isDisplayed()))
        }
    }
}
