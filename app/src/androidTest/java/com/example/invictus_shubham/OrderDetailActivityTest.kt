package com.example.invictus_shubham

import android.content.Intent
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OrderDetailActivityTest {
    @Test
    fun launchOrderDetail() {
        val intent = Intent(ApplicationProvider.getApplicationContext(), OrderDetailActivity::class.java)
        intent.putExtra("order_id", "test-order")
        ActivityScenario.launch<OrderDetailActivity>(intent).use { }
    }
}
