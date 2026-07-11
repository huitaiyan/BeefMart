# 源浩然牛肉销售平台 — 项目全览

## 技术栈
Spring Boot 2.7.15 + MyBatis-Plus + JDK 17 + MySQL + Vue 3 + Element Plus

**编译**：
```bash
$env:JAVA_HOME = "D:\JDK17"; mvn clean compile; mvn spring-boot:run
```

**前端**：`frontend/` — `npm run dev`

**数据库**：`yuanhaoran.sql` 直接导入（15个商品，完整溯源/部位/等级/评价数据）
**默认账号**：admin/admin（管理员）、merchant/123456（商家）

---

## 已实现 AI 功能（共 6 个）

| # | 功能 | 端点 | 说明 |
|---|------|------|------|
| 1 | 智能客服 | `POST /api/smart/chat` | RAG + qwen/deepseek/zhipu + 评价/优惠券注入 |
| 2 | 智能推荐 | `GET /api/smart/recommendations` | 内容推荐 + 协同过滤 + 热门兜底 + 券后价 |
| 3 | 评论摘要 | `GET /api/smart/review-summary/{id}` | LLM生成30字摘要 + 内存缓存 |
| 4 | 语义搜索 | `GET /api/smart/semantic-search?q=` | LLM提取关键词→结构化搜索 |
| 5 | AI商品描述 | `GET /api/smart/product-description/{id}` | 后台一键生成描述文案 |
| 6 | 智能定价 | `POST /api/smart/price` | LLM分析库存/季节→定价建议 |

**核心文件**：
- `ai/ProductContextBuilder.java` — RAG检索（烹饪映射+关键词提取+评价/优惠券注入）
- `ai/LLMServiceImpl.java` — 多模型HTTP调用
- `ai/LLMProvider.java` — qwen / deepseek / zhipu
- `prompts/customer-service-system.txt` — 系统提示词
- `prompts/platform-knowledge.json` — 平台知识库

**LLM 配置**（application.yml）：
```yaml
llm:
  provider: qwen
  api-key: sk-xxx
  model: glm-5.1
```

---

## 权限体系

| 游客 | 需登录 | 管理员/商家 |
|------|--------|-------------|
| /product/** | /cart/** | /admin/** |
| /category/** | /order/** | 创建优惠券 |
| /smart/chat | /address/** | 智能定价 |
| /smart/hot-products | /favorites/** | 促销管理 |
| /smart/recommendations | /history/** | |
| /review/product/** | /notifications/** | |
| /logistics/** | POST /file/** | |
| /coupons/available | /payment（创建支付） | |
| /auth/login\|register | /auth/me\|change-pwd | |
| /payment/alipay/** | | |

**安全修复**：
- JwtAuthenticationFilter：`/admin/` 路径强制要求认证，`contains("/product")` 改为 `startsWith`
- CouponController：创建/改状态加 `@PreAuthorize("hasRole('ADMIN')")`
- FileController：上传加 `@PreAuthorize("isAuthenticated()")`，移除 userId=1 降级
- request.js：公开页面 401 不跳转登录，超时 30s
- 前端 AdminLogin：移除硬编码凭据展示

---

## 管理员功能

| 页面 | 功能 |
|------|------|
| 用户管理 | 搜索、新增、编辑、重置密码、**注销（三层验证）** |
| 已注销用户 | 查阅已注销用户记录 |
| 商品管理 | CRUD + SKU + **AI生成描述按钮** |
| 订单管理 | 分页搜索 + 发货（商家） |
| 优惠券管理 | 新增（@Valid校验）+ 启停 + 删除前检查领取 |
| 数据统计 | 概览（支持时间筛选） |
| 系统配置 | 首页/基本信息 |

**注销用户三层验证**：管理员密码 → 输入用户完整手机号确认 → 图形验证码

**修复的 Bug**：
- AdminCouponController：delete 检查领取数，updateStatus 类型安全，create 加 @Valid
- AdminOrders：硬编码 page=1 → 分页控件
- AdminStats：加 startDate/endDate 参数
- JWT Filter：admin 路径误匹配 `/product` 导致 403 已修复

---

## 配置文件

`application.yml`（UTF-8 编码），原 `application.properties` 已删除。

---

## 常见问题

| 问题 | 原因 | 解决 |
|------|------|------|
| 编译报 `﻿` | 文件含BOM | 用 UTF-8 without BOM 重写 |
| 智能客服超时 | 前端10s不够 | 已改30s |
| 首页推荐不变 | admin设了固定ID | 清空 system_config.home_recommend_ids |
| 智谱API 401 | provider不对 | 阿里云百炼调GLM→provider=qwen |
| 游客被强登 | 全局401拦截器 | 公开页面不再跳转 |
| 管理员403 | /admin/products 误匹配 | JWT filter 加 admin 前置检查 |
