package com.example.calmpulse

import android.os.Build
import androidx.test.platform.app.InstrumentationRegistry
import com.example.calmpulse.model.AppLanguage
import com.example.calmpulse.model.AppLocale
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test

/**
 * The real language setting of Android 13+ (the same one as in the phone's Settings > Apps > CalmPulse > Language).
 * Every test puts it back to "system default", so the emulator is left as it was.
 */
class AppLocaleInstrumentedTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Before
    fun onlyWhereAndroidKeepsTheSetting() {
        assumeTrue(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
    }

    @After
    fun backToSystemDefault() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) AppLocale.set(context, AppLanguage.SYSTEM)
    }

    @Test
    fun whenNothingWasPicked_theLanguageIsTheSystemDefault() {
        AppLocale.set(context, AppLanguage.SYSTEM)
        assertEquals(AppLanguage.SYSTEM, AppLocale.current(context))
    }

    @Test
    fun everyLanguage_canBeChosen_andIsReadBack() {
        AppLanguage.entries.forEach {
            AppLocale.set(context, it)
            assertEquals(it, AppLocale.current(context))
        }
    }

    @Test
    fun choosingSystemDefault_clearsAPreviousChoice() {
        AppLocale.set(context, AppLanguage.POLISH)
        assertEquals(AppLanguage.POLISH, AppLocale.current(context))
        AppLocale.set(context, AppLanguage.SYSTEM)
        assertEquals(AppLanguage.SYSTEM, AppLocale.current(context))
    }
}
