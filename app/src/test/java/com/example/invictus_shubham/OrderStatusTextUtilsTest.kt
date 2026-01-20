package com.example.invictus_shubham

import com.example.invictus_shubham.domain.model.OrderStatus
import com.example.invictus_shubham.util.OrderStatusTextUtils
import org.junit.Assert.assertEquals
import org.junit.Test

class OrderStatusTextUtilsTest {
    @Test
    fun text_shouldReturnChineseLabels() {
        assertEquals("待支付", OrderStatusTextUtils.text(OrderStatus.PENDING_PAYMENT))
        assertEquals("已支付", OrderStatusTextUtils.text(OrderStatus.PAID))
        assertEquals("配送中", OrderStatusTextUtils.text(OrderStatus.SHIPPING))
        assertEquals("已完成", OrderStatusTextUtils.text(OrderStatus.COMPLETED))
        assertEquals("已取消", OrderStatusTextUtils.text(OrderStatus.CANCELED))
    }

    @Test
    fun detail_shouldReturnReadableDescriptions() {
        assertEquals("订单待支付，请尽快完成付款", OrderStatusTextUtils.detail(OrderStatus.PENDING_PAYMENT))
        assertEquals("订单已支付，等待发货", OrderStatusTextUtils.detail(OrderStatus.PAID))
        assertEquals("订单配送中，请留意收货", OrderStatusTextUtils.detail(OrderStatus.SHIPPING))
        assertEquals("订单已完成，感谢使用", OrderStatusTextUtils.detail(OrderStatus.COMPLETED))
        assertEquals("订单已取消", OrderStatusTextUtils.detail(OrderStatus.CANCELED))
    }
}
