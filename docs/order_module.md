# 订单与余额模块技术说明

## 架构概览
- MVVM：OrderViewModel、WalletViewModel 负责业务状态与异步任务
- 数据层：Room + Repository 组合，订单与余额均支持 Flow 实时更新
- 关键入口
  - [OrderRepository](file:///d:/AFT-02/app/src/main/java/com/example/invictus_shubham/data/repository/OrderRepository.kt)
  - [WalletRepository](file:///d:/AFT-02/app/src/main/java/com/example/invictus_shubham/data/repository/WalletRepository.kt)
  - [OrderCreateActivity](file:///d:/AFT-02/app/src/main/java/com/example/invictus_shubham/OrderCreateActivity.java)
  - [OrderDetailActivity](file:///d:/AFT-02/app/src/main/java/com/example/invictus_shubham/OrderDetailActivity.java)

## 订单流程
- 商品选择 → 信息确认 → 支付 → 订单生成
- 状态机：PENDING_PAYMENT → PAID → SHIPPING → COMPLETED / CANCELED
- 关键校验：库存、价格一致性、用户合法性、买卖双方一致性检查
- 异常处理：余额不足、库存不足、价格不一致、状态非法迁移

## 余额体系
- 余额账户：WalletEntity 按用户维护
- 流水记录：WalletTransactionEntity 记录每笔变动
- 限额控制：日充值/提现限额
- 对账机制：交易流水净额与余额一致性校验
- 通知机制：余额变动本地通知

## 订单历史与实时更新
- OrderHistoryEntity 记录所有状态变更
- Room Flow + LiveData 实现页面实时刷新

## 备份与恢复
- DataBackupManager 导出/恢复订单与余额数据至本地文件
- 支持可重复导入与跨版本迁移

## 数据一致性校验
- verifyOrderConsistency 校验订单快照与商品数据一致性
- 支付后标记商品售出，避免二次出售
