# 校园二手书交易应用

## 项目概览
面向高校用户的二手书交易应用，支持商品浏览、下单、支付、订单追踪与余额体系。当前版本以本地 Room 数据层与 MVVM 架构为核心，实现流畅的离线体验与实时更新。

## 核心功能
- 商品浏览与详情查看
- 下单购买、支付、取消、订单追踪
- 订单状态中文化与状态变更通知
- 余额展示、充值与提现
- 我的订单筛选、搜索与详情查看
- 我的发布管理与商品维护

## 架构与模块
- MVVM：ViewModel 驱动页面状态
- 数据层：Room + Repository
- 通知：余额变动与订单状态变更本地通知

## 重要说明
- 管理入口已移除（无有效后台地址，避免无效功能入口误导）
- Android 13+ 需授权通知权限，余额与订单状态通知才会弹出

## 构建与运行
```bash
./gradlew.bat assembleDebug
```

## 测试与质量检查
```bash
./gradlew.bat lint test checkstyleMain
```

## 目录结构
- app/src/main/java/com/example/invictus_shubham：应用核心代码
- app/src/main/res：UI 布局与资源
- app/src/test：单元测试

## 维护建议
- 新增业务状态时同步更新状态文案与测试用例
- 保持数据库迁移脚本与实体定义一致
