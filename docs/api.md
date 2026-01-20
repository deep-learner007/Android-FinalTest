# API 接口文档（订单与余额）

## 订单接口

### 创建订单
- 方法：createOrder
- 输入：bookId, buyerId, sellerId, quantity, expectedPriceCents
- 输出：Order
- 失败码：USER_NOT_FOUND, BOOK_NOT_FOUND, BOOK_SOLD_OUT, PRICE_MISMATCH, INVALID_QUANTITY

### 支付订单
- 方法：payOrder
- 输入：orderId, buyerId, paymentMethod
- 输出：Order
- 失败码：ORDER_NOT_FOUND, ORDER_NOT_PAYABLE, INSUFFICIENT_BALANCE

### 更新订单状态
- 方法：updateStatus
- 输入：orderId, status
- 输出：Order
- 失败码：ORDER_NOT_FOUND, INVALID_STATUS_TRANSITION

### 取消订单
- 方法：cancelOrder
- 输入：orderId, userId
- 输出：Order
- 失败码：ORDER_NOT_CANCELABLE, USER_NOT_ALLOWED

### 订单查询
- 方法：orders / ordersByStatus / searchOrders
- 输入：userId / status / keyword
- 输出：Order 列表（Flow/LiveData）

### 订单历史
- 方法：orderHistory
- 输入：orderId
- 输出：OrderHistory 列表（Flow/LiveData）

## 余额接口

### 充值
- 方法：recharge
- 输入：userId, amountCents, reference
- 输出：Wallet
- 失败码：INVALID_AMOUNT, RECHARGE_LIMIT_EXCEEDED

### 提现
- 方法：withdraw
- 输入：userId, amountCents, reference
- 输出：Wallet
- 失败码：INVALID_AMOUNT, WITHDRAW_LIMIT_EXCEEDED, INSUFFICIENT_BALANCE

### 支付
- 方法：pay
- 输入：userId, orderId, amountCents
- 输出：Wallet
- 失败码：INVALID_AMOUNT, INSUFFICIENT_BALANCE

### 退款
- 方法：refund
- 输入：userId, orderId, amountCents
- 输出：Wallet

### 余额对账
- 方法：reconcileLedger
- 输入：userId
- 输出：Boolean
