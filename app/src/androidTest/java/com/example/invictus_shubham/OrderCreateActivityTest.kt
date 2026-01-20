package com.example.invictus_shubham

import android.content.Intent
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OrderCreateActivityTest {
    @Test
    fun launchOrderCreate() {
        val intent = Intent(ApplicationProvider.getApplicationContext(), OrderCreateActivity::class.java)
        intent.putExtra("book_id", "test-book")
        intent.putExtra("seller_id", "seller@test.com")
        ActivityScenario.launch<OrderCreateActivity>(intent).use { }
    }
}
