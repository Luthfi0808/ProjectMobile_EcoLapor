package com.ecolapor.app

import android.os.SystemClock
import androidx.test.espresso.NoMatchingViewException
import androidx.test.espresso.ViewAssertion
import androidx.test.espresso.ViewInteraction

/** Espresso tidak otomatis menunggu query coroutine IO selesai. */
fun ViewInteraction.checkSaatSiap(assertion: ViewAssertion): ViewInteraction {
    val batas = SystemClock.uptimeMillis() + 5000
    while (true) {
        try {
            return check(assertion)
        } catch (error: AssertionError) {
            if (SystemClock.uptimeMillis() >= batas) throw error
        } catch (error: NoMatchingViewException) {
            if (SystemClock.uptimeMillis() >= batas) throw error
        }
        SystemClock.sleep(50)
    }
}
