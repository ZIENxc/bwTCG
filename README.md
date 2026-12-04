# 黑木 · TCG 卡牌店线上商城小程序

> **Blackwood TCG** —— 面向集换式卡牌（TCG）线下门店的一站式小程序：把「卖卡、办赛、签到、攒积分」四件事装进一个微信小程序，并配一套商家管理端。
>
> 个人独立项目：微信小程序端 + Vue 3 管理端 + Spring Boot 后端。

![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-brightgreen?logo=springboot&logoColor=white)
![MyBatis-Plus](https://img.shields.io/badge/MyBatis--Plus-3.5.5-red)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?logo=mysql&logoColor=white)
![Redis](https://img.shields.io/badge/Redis-7-DC382D?logo=redis&logoColor=white)
![WeChat Pay](https://img.shields.io/badge/WeChat%20Pay-APIv3-1AAD19?logo=wechat&logoColor=white)
![Vue](https://img.shields.io/badge/Vue-3.4-42b883?logo=vuedotjs&logoColor=white)
![MiniProgram](https://img.shields.io/badge/WeChat-MiniProgram-07C160?logo=wechat&logoColor=white)

---

## 截图预览

| 用户端 · 微信小程序 | 商家管理端 · Vue 3 |
| :---: | :---: |
| <img src="docs/screenshots/miniprogram-home.png" width="300" alt="小程序首页" /> | <img src="docs/screenshots/admin-dashboard.png" width="620" alt="商家管理端数据概览" /> |
| 首页：功能入口、抽选活动、热门商品 | 数据概览：今日报名 / 待发货 / 活动数 / 销售额 + 7 日趋势 |

> 截图取自演示环境，店铺名「黑木俱乐部」，数据为演示数据。

---

## 项目简介

TCG（集换式卡牌）门店的日常经营有几个特点：**商品规格多**（卡牌有版本、卡套有颜色）、**靠赛事活动带客流**、**靠签到和积分做复购**。传统的收银系统做不了这些，而通用商城小程序又缺少「报名、抽选、签到、积分」这条线。

这个项目就是为这种场景做的：用户在小程序里浏览商品、参加赛事、到店扫码签到拿积分、用积分抵扣或兑换；商家在管理后台发布活动、核销签到、处理订单和退款。

**为什么值得看**：交易类系统最难的从来不是 CRUD，而是「钱、库存、积分」在高并发和异步回调下的**一致性**。这个项目把下面这些问题都做了一遍，并在代码里给出了可验证的实现：

- 多规格下单时，库存和积分怎么保证**不超扣**？
- 取消 / 超时 / 退款三条回补路径，怎么保证**只释放一次**？
- 微信支付回调**重复到达、并发到达**怎么办？
- 退款是异步的，**本地状态机**怎么设计？
- 热门活动报名怎么**限制名额**、防重复？
- 到店签到怎么防**重复核销**？

---

## 功能特性

### 用户端（微信小程序 · 原生开发 · 20 个页面）

| 模块 | 能力 |
| --- | --- |
| 🛍 卡牌商城 | 商品分类、多规格 SKU 选择、购物车、立即购买、快递 / 到店自提、限购、售罄提示 |
| 💰 下单与支付 | 微信支付 JSAPI、支付结果轮询确认、订单列表与详情、取消订单、申请退款 |
| 🎫 赛事活动 | 活动列表 / 详情、免费与付费报名、报名状态查询、取消报名、活动排名 |
| 🎁 抽选活动 | 统一报名 → 商家开奖 → 中奖名单 → 我的奖品与领取 |
| ✅ 到店签到 | 签到码 / 二维码展示、定位签到（500 米内）、签到记录 |
| ⭐ 积分体系 | 积分明细、积分规则、积分抵扣（现金 + 积分 / 纯积分商品）、积分过期 |
| 👤 个人中心 | 微信一键登录、收货地址管理、我的订单、我的奖品、排行榜 |

### 商家管理端（Vue 3 + Element Plus）

| 模块 | 能力 |
| --- | --- |
| 📊 数据概览 | 今日报名、待发货订单、本周活动、今日销售额、近 7 天趋势 |
| 🎫 活动管理 | 活动创建 / 编辑 / 取消、活动奖品配置、报名名单、开奖 |
| ✅ 签到核销 | 动态核销码（Redis 60 秒有效）、扫码核销、手动核销、撤销签到、签到统计 |
| 🏆 战绩录入 | 比赛战绩与名次录入 |
| ⭐ 积分规则 | 各来源积分值与每日上限配置 |
| 🛍 商品管理 | 多规格编辑器、上下架、库存与价格维护 |
| 📦 订单管理 | 发货、自提、退款审批（同意 / 拒绝） |
| ⚙️ 商家设置 | 店铺资料、Logo 上传（后端转存 COS） |

---

## 系统架构

```mermaid
flowchart LR
    subgraph C["客户端"]
        MP["微信小程序<br/>原生 · 20 个页面"]
        AD["商家管理端<br/>Vue 3 + Element Plus"]
    end

    subgraph S["tcg-app · Spring Boot 3.2（单体分模块）"]
        USER["tcg-user<br/>微信登录 / 商家 / 地址 / 上传"]
        ACT["tcg-activity<br/>活动 / 报名 / 签到 / 积分 / 抽奖"]
        MALL["tcg-mall<br/>商品 / 购物车 / 订单 / 支付"]
        CORE["tcg-common<br/>实体 / JWT / 拦截器 / 微信支付 SDK / 领域事件"]
    end

    DB[("MySQL 8<br/>20 张业务表")]
    RD[("Redis<br/>分布式锁 / 动态核销码")]
    WX["微信开放平台<br/>jscode2session"]
    PAY["微信支付 APIv3<br/>JSAPI / 退款 / 回调"]
    COS["腾讯云 COS<br/>图片存储"]

    MP -->|"HTTPS + JWT"| S
    AD -->|"HTTPS + JWT"| S
    S --> DB
    S --> RD
    USER --> WX
    MALL --> PAY
    CORE --> COS
```

**模块说明**

| 模块 | 职责 |
| --- | --- |
| `tcg-common` | 20 个实体、`BaseEntity`、JWT 工具与拦截器、`UserContext`、统一返回 / 异常、Redis、MyBatis-Plus 配置、微信支付客户端、COS、领域事件接口 |
| `tcg-user` | 微信登录（code2Session）、用户资料、商家登录、收货地址、文件上传 |
| `tcg-activity` | 活动、报名、签到核销、战绩、抽选开奖、积分与积分规则、定时任务 |
| `tcg-mall` | 商品与多规格、购物车、下单、库存与积分扣减、订单状态机、退款、微信支付参数 |
| `tcg-app` | 启动类、支付 / 退款回调路由、仪表盘聚合接口、RabbitMQ 适配器（可选） |

拆分的原则是「业务模块只依赖 `tcg-common`」，跨模块的聚合（支付回调要同时路由到订单和报名、仪表盘要同时查活动与订单）统一上移到 `tcg-app`，避免 `mall ↔ activity/user` 双向依赖。

---

## 技术栈

| 层 | 选型 |
| --- | --- |
| 后端 | Java 17、Spring Boot 3.2.0、MyBatis-Plus 3.5.5、Druid 1.2.21 |
| 数据库 | MySQL 8.0（utf8mb4） |
| 缓存 / 并发 | Redis（Spring Data Redis + Lettuce）、手写 `SET NX EX` + Lua 分布式锁 |
| 鉴权 | JWT（jjwt 0.12.3）+ Spring MVC 拦截器 + `ThreadLocal` 上下文 |
| 支付 | 微信支付 APIv3（`wechatpay-java` 0.2.17）、平台证书自动更新、AES-GCM 回调解密 |
| 存储 | 腾讯云 COS（后端签名转存） |
| 消息（可选） | RabbitMQ（领域事件 `afterCommit` 投递，默认关闭） |
| 文档 | SpringDoc + Knife4j |
| 小程序端 | 原生微信小程序（基础库 2.32.3），无框架、无 npm 依赖 |
| 管理端 | Vue 3.4 + TypeScript + Vite 5 + Element Plus 2.6 + Pinia 2 + axios |

---

## 核心设计：钱、库存、积分不出错

### 1. 库存与积分：带条件的原子 UPDATE + 本地事务

**问题**：多用户同时下单，`先查库存再扣减` 必然超卖。

**做法**：把「判断」和「扣减」合并成一条 SQL，用 `affected rows` 判断是否成功；扣减、扣积分、落订单在同一个本地事务里，任何一步失败整体回滚。

```sql
-- 规格库存扣减（返回 0 表示库存不足 → 抛异常回滚）
UPDATE product_spec SET stock = stock - #{quantity}, update_time = NOW()
WHERE id = #{specId} AND deleted = 0 AND stock >= #{quantity};

-- 可用积分扣减（返回 0 表示积分不足）
UPDATE user SET available_points = available_points - #{points}
WHERE id = #{userId} AND status = 1 AND deleted = 0 AND available_points >= #{points};
```

`UPDATE` 在 InnoDB 中是**当前读 + 排他行锁**：并发请求被串行化，后到的请求看到的是已扣减的值，条件不成立返回 0。不需要额外加锁，也不依赖 Redis。

> 外部调用（微信预支付）放在事务**提交之后**，避免「事务还没提交就先去要钱」和长事务占连接。

### 2. 回补只执行一次：状态 CAS 当闸门

**问题**：订单取消、超时关单、退款成功三条路径都可能触发「库存 +1、积分退回」，而回补 SQL 本身不可幂等。

**做法**：回补前先抢一次**订单状态的条件更新**，只有更新成功（`affected rows = 1`）的那次请求才允许回补，且 CAS 与回补在同一事务内。

```java
// 待付款 → 已取消，只有一次能成功
int updated = orderMapper.update(null, new LambdaUpdateWrapper<Order>()
        .eq(Order::getId, orderId)
        .eq(Order::getPayStatus, 0)
        .eq(Order::getOrderStatus, OrderStatus.UNPAID.getCode())
        .set(Order::getOrderStatus, OrderStatus.CANCELED.getCode()));
if (updated != 1) {           // 已被其他请求处理 → 跳过
    throw new BusinessException(ResultCode.ORDER_PAID, "订单已支付或已取消");
}
// 赢家才回补库存、退回积分
```

积分退回还有第二层保险：先查是否已有 `ORDER_REFUND` 流水，再加唯一键兜底。

### 3. 支付与退款：状态机 + 幂等

**问题**：微信支付回调会**重复通知**，也可能**并发到达**；退款是异步的，渠道结果晚于本地操作。

**做法**：

1. 回调接口免 JWT，改为**验签**（平台证书 RSA-SHA256）+ **解密**（APIv3 Key，AES-256-GCM）；
2. 校验 `appid / mchid`、`attach`（订单号绑定）、**金额一致**；
3. 用状态 CAS 推进：`WHERE pay_status = 0 AND order_status = 1`；
4. 重复通知按「已支付且交易号相同」直接短路返回成功；
5. 退款引入「处理中」状态：商家同意时先 CAS `待审核 → 处理中` 占位，再调渠道；渠道同步失败回退待审核可重试，最终由退款回调推进到成功。

```mermaid
sequenceDiagram
    autonumber
    participant MP as 小程序
    participant API as 订单服务
    participant DB as MySQL
    participant WX as 微信支付
    MP->>API: POST /api/order/create
    API->>DB: 事务：条件扣库存 → 扣积分 → 落订单
    DB-->>API: COMMIT
    API->>WX: JSAPI 预支付下单（商户私钥签名）
    WX-->>API: prepay_id
    API-->>MP: appId / timeStamp / nonceStr / package / signType / paySign
    MP->>WX: wx.requestPayment
    WX->>API: 支付结果回调（验签 + 解密）
    API->>DB: 状态 CAS：待付款 → 待发货
    API-->>WX: {"code": "SUCCESS"}
    MP->>API: 轮询 /api/order/payment/query
    API-->>MP: paid = true
```

> 前端只把 `wx.requestPayment` 的 success 当作「已提交」，最终状态一律以后端回调为准。

### 4. 报名并发：Redis 分布式锁 + DB 名额条件更新（双保险）

**问题**：热门活动多人同时报名，名额会超。

**做法**：两层防护，各防不同的失败模式。

```java
// 第一层：按活动加 Redis 锁（SET NX EX，值存 UUID，Lua 校验后释放，事务提交后释放）
Boolean locked = redisTemplate.opsForValue()
        .setIfAbsent("tcg:lock:enrollment:" + activityId, token, 10, TimeUnit.SECONDS);
if (locked == null || !locked) throw new BusinessException("系统繁忙，请稍后重试");
```

```sql
-- 第二层：名额占位，锁失效也不会超卖
UPDATE activity SET current_participants = current_participants + 1
WHERE id = #{activityId}
  AND (max_participants = 0 OR current_participants < max_participants);
```

最后还有唯一键 `uk_activity_user(activity_id, user_id)` 兜底重复报名。锁只是性能优化，条件更新才是正确性保证。

### 5. 签到防重：用生成列模拟「部分唯一索引」

**问题**：同一报名只能有一条**有效**签到记录，但要允许「撤销后重新签到」保留历史。

MySQL 不支持 `CREATE UNIQUE INDEX ... WHERE status = 1`，所以用**生成列 + 唯一索引**来模拟：

```sql
`active_enrollment_id` BIGINT GENERATED ALWAYS AS
    (CASE WHEN `deleted` = 0 AND `status` = 1 THEN `enrollment_id` ELSE NULL END) STORED,
UNIQUE KEY `uk_active_enrollment` (`active_enrollment_id`)
```

原理：唯一索引中多行 NULL 不算重复，所以只有「未删除且签到成功」的记录参与互斥；撤销后生成列变 NULL，可重新签到。插入冲突时捕获 `DuplicateKeyException` 转成业务码「您已完成签到」。

### 6. 积分幂等：业务来源唯一键

```sql
UNIQUE KEY `uk_points_source` (`user_id`, `source_type`, `source_id`)
```

「谁 + 什么来源 + 哪个业务对象」唯一：签到发放（`source_id = 签到记录 id`）、签到撤销、订单抵扣、订单退回、兑换各只能产生一条流水；配合「先查后写 + 同事务回滚」，重复请求不会多记积分。

---

## 数据库设计

**20 张表**：`merchant`、`user`、`user_address`、`activity`、`enrollment`、`check_in`、`match_record`、`points_record`、`points_rule`、`product`、`product_spec`、`product_category`、`cart_item`、`order`、`order_item`、`exchange_product`、`exchange_record`、`lottery_prize`、`activity_prize`、`lottery_record`。

**关键唯一约束（幂等的物理基础）**

| 表 | 唯一键 | 作用 |
| --- | --- | --- |
| `user` | `uk_openid` | 一个微信用户只注册一次 |
| `order` | `uk_order_no` | 支付回调按订单号精确定位 |
| `enrollment` | `uk_activity_user(activity_id, user_id)` | 防重复报名 |
| `check_in` | `uk_active_enrollment`（生成列） | 防重复有效签到，允许撤销后重签 |
| `points_record` | `uk_points_source(user_id, source_type, source_id)` | 防重复发 / 退积分 |
| `lottery_record` | `uk_activity_user(activity_id, user_id, type)` | 防重复报名抽奖 / 重复中奖记录 |
| `activity_prize` | `uk_activity_prize(activity_id, prize_id)` | 活动奖品配置唯一 |
| `exchange_record` | `uk_user_request_no(user_id, request_no)` | 客户端请求号幂等 |

**金额单位**：业务统一用「分」计算，微信支付接口直接使用分值，避免浮点误差；仅展示层转成元。

**状态字段**（`TINYINT` + 枚举）

| 字段 | 取值 |
| --- | --- |
| `order_status` | 0 已取消 / 1 待付款 / 2 待发货 / 3 待收货 / 4 已完成 |
| `pay_status` | 0 未支付 / 1 已支付 / 2 已退款 |
| `refund_status` | 0 无退款 / 1 待审核 / 2 退款成功 / 3 退款拒绝 / 4 处理中 |
| `enrollment_status` | 0 已取消 / 1 已报名 / 2 已签到 |
| `activity.status` | 0 已取消 / 1 报名中 / 2 进行中 / 3 已结束 |

---

## 接口一览

统一返回 `{ code, message, data, timestamp }`，业务码分段：1xxx 用户、2xxx 活动、3xxx 商城、4xxx 支付、5xxx 积分、6xxx 文件。

| 模块 | 前缀 | 示例 |
| --- | --- | --- |
| 微信登录 | `/api/wx` | `POST /api/wx/login`（code 换 token） |
| 用户 | `/api/user` | `GET /api/user/info`、`PUT /api/user/info` |
| 地址 | `/api/address` | 增删改查、设为默认 |
| 商品 | `/api/product` | `GET /api/product/list`、`GET /api/product/detail/{id}` |
| 购物车 | `/api/cart` | 列表、加购、改数量、选中、删除 |
| 订单 | `/api/order` | `POST /api/order/create`、`/list`、`/cancel`、`/refund`、`/payment/query/{id}` |
| 活动 | `/api/activity` | 列表、详情、排名 |
| 报名 | `/api/enrollment` | 报名、取消、退款、状态查询 |
| 签到 | `/api/checkin` | 签到信息（含二维码）、定位签到 |
| 抽奖 | `/api/lottery` | 资格查询、报名、中奖名单、我的奖品 |
| 积分 | `/api/points` | 积分明细、规则、兑换记录 |
| 支付回调 | `/api/wx-pay` | `/notify`、`/refund/notify`（免鉴权，靠验签） |
| 商家端 | `/api/merchant/**` | 登录、活动、签到核销、商品、订单、退款审批、仪表盘、上传 |

> 商家 token 与用户 token 通过 `userType` claim 区分，拦截器按 `/api/merchant/**` 前缀做双向隔离。

---

## 目录结构

```
bwTCG/
├── backend/                      # Spring Boot 多模块工程
│   ├── tcg-common/               # 公共实体、JWT、拦截器、微信支付、Redis、领域事件
│   ├── tcg-user/                 # 登录、用户、商家、地址、上传
│   ├── tcg-activity/             # 活动、报名、签到、积分、抽奖、定时任务
│   ├── tcg-mall/                 # 商品、购物车、订单、支付、退款
│   ├── tcg-app/                  # 启动模块、支付回调、仪表盘、消息适配
│   └── pom.xml
├── frontend/
│   ├── miniprogram/              # 原生微信小程序（app.json / pages / components / utils）
│   └── admin/                    # Vue 3 + Vite 管理端
├── sql/
│   ├── init.sql                  # 完整建库脚本（含演示数据）
│   └── migrations/               # 存量库升级脚本
└── docs/
    └── screenshots/
```

---

## 本地运行

**环境要求**：JDK 17、Maven 3.8+、MySQL 8.0、Redis 6+、Node 18+、微信开发者工具。

**1. 初始化数据库**

```bash
mysql -u root -p < sql/init.sql
```

**2. 启动后端**

```bash
cd backend
mvn clean package -DskipTests
java -jar tcg-app/target/tcg-app-1.0.0-SNAPSHOT.jar
```

启动前按需配置环境变量（不配也能起：数据库走 localhost 默认值，微信登录 / 支付 / 上传相关功能不可用）：

| 变量 | 说明 |
| --- | --- |
| `TCG_DB_URL` / `TCG_DB_USERNAME` / `TCG_DB_PASSWORD` | MySQL 连接 |
| `TCG_REDIS_PASSWORD` | Redis 密码（地址默认 `localhost:6379`） |
| `TCG_JWT_SECRET` | JWT 签名密钥（必填） |
| `TCG_WECHAT_APP_ID` / `TCG_WECHAT_APP_SECRET` | 小程序 AppID / Secret（微信登录） |
| `TCG_WECHAT_PAY_ENABLED` | 是否启用微信支付（默认 `false`，订单走「待支付」） |
| `TCG_WECHAT_PAY_MCH_ID` / `TCG_WECHAT_PAY_APP_ID` | 商户号 / 支付 AppID |
| `TCG_WECHAT_PAY_MERCHANT_SERIAL_NUMBER` | 商户证书序列号 |
| `TCG_WECHAT_PAY_PRIVATE_KEY` | 商户 API 私钥 |
| `TCG_WECHAT_PAY_API_V3_KEY` | APIv3 密钥 |
| `TCG_WECHAT_PAY_NOTIFY_URL` / `TCG_WECHAT_PAY_REFUND_NOTIFY_URL` | 支付 / 退款回调地址（需公网可达） |
| `TCG_COS_SECRET_ID` / `TCG_COS_SECRET_KEY` / `TCG_COS_BUCKET` / `TCG_COS_REGION` | 腾讯云 COS |
| `TCG_MESSAGING_ENABLED` | 是否启用 RabbitMQ 领域事件（默认关闭） |

接口文档：`http://localhost:8080/doc.html`（Knife4j）。

**3. 启动管理端**

```bash
cd frontend/admin
npm install
npm run dev        # http://localhost:5173，/api 代理到 localhost:8080
```

初始商家账号见 `sql/init.sql` 的种子数据。

**4. 打开小程序**

微信开发者工具导入 `frontend/miniprogram`，在 `config.js` 中确认 API 地址（默认 `develop: http://localhost:8080`，需勾选「不校验合法域名」）；如需完整支付流程，需替换为自己的 AppID 并配置支付商户。

---

## 测试

后端包含 **12 个单元测试类**（JUnit 5 + Mockito），覆盖关键的一致性逻辑：

- 拦截器角色隔离（用户 / 商家 token 双向 403）
- 签到核销发积分、撤销冲正
- 抽奖开奖中奖数受奖品库存限制
- 兑换幂等（重复 `requestNo` 返回原记录）
- 积分过期扣减算法（FIFO）
- 多规格商品库存汇总
- 支付 / 退款回调路由
- 领域事件 `afterCommit` 时序

```bash
cd backend && mvn test
```

---

## Roadmap

项目仍有几个明确的改进点，记录下来也作为后续迭代方向：

- [ ] **支付 / 退款流水表 + 对账**：目前只有订单状态字段，缺少可对账的单据
- [ ] **下单幂等键**：`order` 增加 `(user_id, request_no)` 唯一键，防双击 / 重试重复下单
- [ ] **退款失败补偿**：扫「处理中」超时记录主动查询渠道，补发失败告警
- [ ] **定时任务分布式调度**：接入 ShedLock，避免多实例重复执行
- [ ] **小程序分包**：活动 / 订单模块拆出主包，控制包体积
- [ ] **可观测性**：统一 traceId、接口耗时日志、关键业务指标告警
- [ ] **管理端权限**：RBAC 角色与按钮级权限

---

## 说明

- 本项目为个人独立开发的学习 / 实践项目，代码可自由参考。
- 微信支付、COS 等第三方能力需要自行申请并配置环境变量，仓库内不含任何真实密钥。
- 演示数据中的店铺、商品、用户均为虚构。
