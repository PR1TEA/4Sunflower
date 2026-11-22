// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4

import org.junit.Test
import org.junit.runner.RunWith

import org.junit.Assert.assertTrue

/**
 * Instrumented test, which will execute on an Android device.
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
    @Test
    fun useAppContext() {
        // Context of the app under test.
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        // debug 版本有 .debug 後綴，因此只驗證套件前綴
        assertTrue(appContext.packageName.startsWith("dev.pr1tea.foursunflower"))
    }
}