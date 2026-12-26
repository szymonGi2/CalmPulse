package com.example.calmpulse

import androidx.annotation.StringRes
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assume.assumeTrue
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runners.model.Statement
import java.util.Locale

/** A string of the app in the language of the device, the same one the screens show. */
fun str(@StringRes id: Int, vararg args: Any): String =
    InstrumentationRegistry.getInstrumentation().targetContext.getString(id, *args)

/**
 * Some UI tests look for literal English texts ("Back", "Calm Me Down Now"). On a device in another language they
 * would fail with a confusing message, so this rule skips them with a clear one. Translations themselves are
 * checked by LocalizationInstrumentedTest and LocalizationTest, which do not depend on the device language.
 */
class EnglishDeviceRule : TestRule {
    override fun apply(base: Statement, description: Description) = object : Statement() {
        override fun evaluate() {
            assumeTrue(
                "These UI tests expect an English device (language is ${Locale.getDefault().language})",
                Locale.getDefault().language == "en"
            )
            base.evaluate()
        }
    }
}
