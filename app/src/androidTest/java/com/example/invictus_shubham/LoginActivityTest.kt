package com.example.invictus_shubham

import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginActivityTest {
    @Test
    fun launchLogin() {
        ActivityScenario.launch(Login::class.java).use { }
    }
}
