# 校园二手书交易平台 Android 升级改造说明

## 总览
- 架构升级：引入 MVVM，分离 data/domain/ui，接入 Hilt 依赖注入
- 数据层升级：Room 数据库替代 SharedPreferences，新增旧数据迁移
- 网络层升级：Retrofit + Coroutine 基础能力准备
- 功能增强：智能推荐、扫码添加、订单状态追踪、后台管理 Web 对接
- 质量与安全：密码哈希、加密会话、HTTPS 强制、异常处理与基础测试
- 性能优化：列表分页加载、图片缓存、主线程轻量化、StrictMode 监控

## 架构与模块化
- MVVM：ViewModel 统一承载业务逻辑，Activity 专注 UI
- 目录结构
  - data：Room、Repository、网络 DTO
  - domain：业务模型
  - ui：ViewModel
  - di：Hilt 注入
- 组件划分（逻辑模块）
  - 用户：AuthRepository / AuthViewModel
  - 商品：BookRepository / BookViewModel
  - 订单：OrderRepository / OrderViewModel
  - 消息：ChatRepository / ChatViewModel

## 关键改动记录
- 依赖注入：新增 App + HiltModule
- 本地存储：新增 Room 数据库与实体
- 旧数据迁移：LegacyDataMigrator 从旧 SharedPreferences 导入用户与书籍
- 网络层：ApiService + DTO，支持后续后台对接
- 推荐系统：默认按最新上架/匹配分支学期推荐
- 订单追踪：OrderTrackingActivity + OrderAdapter
- 扫码添加：ScanBookActivity + CameraX + MLKit 条码识别
- 图片加载：统一使用 Glide 缓存与裁剪
- 性能监控：Application 启用 StrictMode
- 安全加固：加密会话、密码哈希、禁用明文传输、WebView 限制

## 功能增强说明
- 智能推荐：Dashboard 自动展示最新/匹配推荐
- 即时通讯：Room 持久化会话与消息记录
- 扫码添加：卖家发布页扫码填充书籍信息
- 订单追踪：个人中心入口查看订单状态
- 后台管理：WebView 访问后台管理入口

## 兼容性与迁移
- 首次升级自动迁移旧 SharedPreferences 数据至 Room
- 已登录用户会话自动恢复

## 测试与质量
- 单元测试：CryptoUtilsTest
- UI 测试：LoginActivityTest
- 代码质量：Checkstyle + Android Lint

## CI/CD
- GitHub Actions 自动构建、Lint、测试、Checkstyle

## 安全与合规
- 密码采用 PBKDF2 哈希存储
- 会话信息加密存储
- 禁止 HTTP 明文传输
- WebView 关闭 JS 与 DOM Storage

## 分阶段实施建议
- 阶段一：架构与数据层升级（已完成）
- 阶段二：功能增强与 UI 优化（已完成核心功能）
- 阶段三：完善监控、质量与安全策略（已完成基础能力）

## 可配置项
- 后台管理地址：AdminPortalActivity 中 ADMIN_URL
- 网络服务地址：AppModule 中 baseUrl
