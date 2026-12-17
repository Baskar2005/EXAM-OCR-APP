package com.ghostlabs.exam_ocr

import android.view.View
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class MainActivityFunctionalTest {

    @Test
    fun testMainActivity_XmlLayoutInit() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val mainLayout = activity.findViewById<View>(R.id.main)
                assertNotNull("Main layout (R.id.main) should exist", mainLayout)

                val bottomNav = activity.findViewById<View>(R.id.bottom_navigation)
                assertNotNull("Bottom navigation (R.id.bottom_navigation) should exist", bottomNav)

                val container = activity.findViewById<View>(R.id.fragment_container)
                assertNotNull("Fragment container (R.id.fragment_container) should exist", container)
            }
        }
    }
}
