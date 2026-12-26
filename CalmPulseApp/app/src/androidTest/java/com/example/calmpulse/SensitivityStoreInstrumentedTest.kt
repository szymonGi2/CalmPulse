package com.example.calmpulse

import androidx.test.platform.app.InstrumentationRegistry
import com.example.calmpulse.model.Sensitivity
import com.example.calmpulse.model.SensitivityStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test

class SensitivityStoreInstrumentedTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @After
    fun restoreTheDefault() = runBlocking { SensitivityStore.set(context, Sensitivity.DEFAULT) }

    @Test
    fun theChoiceIsRemembered() = runBlocking {
        Sensitivity.entries.forEach {
            SensitivityStore.set(context, it)
            assertEquals(it, SensitivityStore.sensitivity(context).first())
        }
    }
}
