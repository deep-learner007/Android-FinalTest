package com.example.invictus_shubham.util

import com.example.invictus_shubham.domain.model.OrderStatus

object OrderStatusTextUtils {
    /**
     * 订单状态展示文案
     */
    @JvmStatic
    fun text(status: OrderStatus): String {
        return when (status) {
            OrderStatus.PENDING_PAYMENT -> "待支付"
            OrderStatus.PAID -> "已支付"
            OrderStatus.SHIPPING -> "配送中"
            OrderStatus.COMPLETED -> "已完成"
            OrderStatus.CANCELED -> "已取消"
        }
    }

    /**
     * 订单状态说明文案
     */
    @JvmStatic
    fun detail(status: OrderStatus): String {
        return when (status) {
            OrderStatus.PENDING_PAYMENT -> "订单待支付，请尽快完成付款"
            OrderStatus.PAID -> "订单已支付，等待发货"
            OrderStatus.SHIPPING -> "订单配送中，请留意收货"
            OrderStatus.COMPLETED -> "订单已完成，感谢使用"
            OrderStatus.CANCELED -> "订单已取消"
        }
    }
}
