package com.example.invictus_shubham

import com.example.invictus_shubham.util.PriceUtils
import org.junit.Assert.assertEquals
import org.junit.Test

class PriceUtilsTest {
    @Test
    fun parsePriceCentsHandlesCurrency() {
        assertEquals(1500, PriceUtils.parsePriceCents("¥15"))
        assertEquals(1550, PriceUtils.parsePriceCents("15.5"))
        assertEquals(0, PriceUtils.parsePriceCents(""))
    }

    @Test
    fun formatAmountOutputsCurrency() {
        assertEquals("¥15.00", PriceUtils.formatAmount(1500))
        assertEquals("¥0.00", PriceUtils.formatAmount(0))
    }
}
