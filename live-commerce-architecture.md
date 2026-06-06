# 直播电商全链路平台 — 架构设计文档

> 版本：v1.0  
> 日期：2026-06-06  
> 规模定位：中等规模（日均直播 100-1000 场，同时在线 1-10 万）

---

## 一、系统总览

### 1.1 核心能力

| 能力域 | 说明 |
|--------|------|
| 直播间管理 | 开播/关播、推流/拉流、弹幕、连麦、红包雨、抽奖 |
| 商品中心 | 商品上架、SKU 管理、库存同步、选品池、商品分组 |
| 购物车 & 订单 | 直播间一键购买、购物车、下单、支付、退款 |
| 营销活动 | 优惠券、限时秒杀、拼团、满减、直播间专属价 |
| 履约 & 物流 | 发货、物流追踪、退货退款、售后工单 |
| 数据分析 | 实时大屏、主播 ROI、商品转化率、流量漏斗 |
| 用户体系 | 登录注册、会员等级、积分、粉丝团、关注关系 |
| 主播 & 机构 | 主播入驻、MCN 管理、佣金结算、排班日历 |

### 1.2 业务全景图

```
┌─────────────────────────────────────────────────────────────────┐
│                        客户端层                                  │
│   ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐       │
│   │ 观众 App │  │ 主播端   │  │ 商家后台 │  │ 运营后台 │       │
│   │ / H5/小程序│  │ OBS/SDK │  │ Web      │  │ Web      │       │
│   └─────┬────┘  └────┬─────┘  └────┬─────┘  └────┬─────┘       │
│         └──────────┬──┴─────────────┴─────────────┘              │
│                    ▼                                              │
│            ┌──────────────┐                                      │
│            │   API 网关   │  (Spring Cloud Gateway)              │
│            └──────┬───────┘                                      │
│                   │                                               │
├───────────────────┼───────────────────────────────────────────────┤
│                   ▼         微服务层                               │
│                                                                    │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌────────────┐ │
│  │  直播服务    │ │  用户服务    │ │  商品服务    │ │  订单服务   │ │
│  │ LiveService │ │ UserService │ │ ProductService│ │OrderService│ │
│  └──────┬──────┘ └──────┬──────┘ └──────┬──────┘ └─────┬──────┘ │
│         │               │               │              │          │
│  ┌──────┴──────┐ ┌──────┴──────┐ ┌──────┴──────┐ ┌────┴───────┐ │
│  │  营销服务    │ │  支付服务    │ │  履约服务    │ │  数据服务   │ │
│  │MktgService │ │ PayService  │ │FulfillService│ │ DataSvc    │ │
│  └──────┬──────┘ └──────┬──────┘ └──────┬──────┘ └─────┬──────┘ │
│         │               │               │              │          │
│  ┌──────┴──────┐ ┌──────┴──────┐                              │   │
│  │  消息服务    │ │  结算服务    │                              │   │
│  │ MsgService  │ │SettleService│                              │   │
│  └─────────────┘ └─────────────┘                              │   │
│                                                                  │
├──────────────────────────────────────────────────────────────────┤
│                        基础设施层                                  │
│  ┌────────┐ ┌────────┐ ┌────────┐ ┌─────────┐ ┌──────────┐    │
│  │ MySQL  │ │ Redis  │ │RocketMQ│ │MinIO/OSS│ │Elasticsearch│   │
│  └────────┘ └────────┘ └────────┘ └─────────┘ └──────────┘    │
│  ┌────────┐ ┌────────┐ ┌────────┐                              │   │
│  │Nacos   │ │Sentinel│ │Seata   │                              │   │
│  └────────┘ └────────┘ └────────┘                              │   │
└──────────────────────────────────────────────────────────────────┘
```

---

## 二、微服务拆分

### 2.1 服务清单

| 服务名 | 端口 | 职责 | 核心依赖 |
|--------|------|------|----------|
| `gateway-service` | 8080 | API 路由、限流、鉴权、灰度 | Spring Cloud Gateway |
| `user-service` | 8081 | 注册/登录、会员、积分、粉丝团 | MySQL, Redis |
| `live-service` | 8082 | 直播间 CRUD、开播/关播、弹幕、连麦 | MySQL, Redis, RocketMQ |
| `product-service` | 8083 | 商品 SPU/SKU、库存、选品池 | MySQL, Redis, RocketMQ |
| `order-service` | 8084 | 下单、购物车、订单生命周期 | MySQL, Redis, RocketMQ, Seata |
| `pay-service` | 8085 | 支付对接（微信/支付宝）、退款 | MySQL, RocketMQ |
| `mktg-service` | 8086 | 优惠券、秒杀、拼团、直播间价 | MySQL, Redis, RocketMQ |
| `fulfill-service` | 8087 | 发货、物流、退货退款 | MySQL, RocketMQ |
| `msg-service` | 8088 | IM 弹幕、系统通知、短信推送 | RocketMQ, WebSocket, Redis |
| `settle-service` | 8089 | 主播佣金、MCN 分成、提现 | MySQL, RocketMQ |
| `data-service` | 8090 | 实时大屏、报表、漏斗分析 | MySQL, ClickHouse, Elasticsearch |

### 2.2 服务间通信

```
同步调用：OpenFeign（查询类）
异步消息：RocketMQ（状态变更类）
分布式事务：Seata AT 模式（下单扣库存扣余额等核心链路）
```

---

## 三、核心模块详细设计

### 3.1 直播服务 (live-service)

#### 3.1.1 功能清单

```
- 创建/编辑直播间（标题、封面、分类、标签）
- 开播/关播生命周期管理
- 直播间商品挂载（购物袋）
- 弹幕收发（WebSocket + RocketMQ）
- 连麦/PK
- 红包雨、抽奖
- 直播回放（录播存储）
- 直播间禁言/踢人
```

#### 3.1.2 核心流程 — 开播

```
主播端                live-service              CDN/媒体服务          msg-service
  │                      │                         │                    │
  │  1. 开播请求          │                         │                    │
  │─────────────────────▶│                         │                    │
  │                      │  2. 校验资质/排班         │                    │
  │                      │  3. 生成推流地址          │                    │
  │◀─────────────────────│  (rtmp://cdn.xxx/live/roomId)                │
  │                      │                         │                    │
  │  4. 开始推流          │                         │                    │
  │─────────────────────────────────────────────▶  │                    │
  │                      │                         │                    │
  │                      │  5. 推流回调/流状态检测    │                    │
  │                      │◀────────────────────────│                    │
  │                      │                         │                    │
  │                      │  6. 更新状态=直播中        │                    │
  │                      │  7. 发送开播消息           │                    │
  │                      │────────────────────────────────────────────▶│
  │                      │                         │     8. 推送粉丝    │
  │                      │                         │                    │
```

#### 3.1.3 数据库表设计

```sql
-- 直播间主表
CREATE TABLE t_live_room (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    room_id         VARCHAR(32) NOT NULL UNIQUE COMMENT '直播间ID',
    anchor_id       BIGINT NOT NULL COMMENT '主播用户ID',
    title           VARCHAR(128) NOT NULL COMMENT '直播间标题',
    cover_url       VARCHAR(512) COMMENT '封面图',
    category_id     BIGINT COMMENT '分类ID',
    push_url        VARCHAR(512) COMMENT '推流地址',
    pull_url        VARCHAR(512) COMMENT '拉流地址',
    status          TINYINT NOT NULL DEFAULT 0 COMMENT '0=空闲 1=预热 2=直播中 3=暂停 4=已结束',
    viewer_count    INT NOT NULL DEFAULT 0 COMMENT '累计观看人数',
    peak_viewer     INT NOT NULL DEFAULT 0 COMMENT '峰值在线',
    like_count      BIGINT NOT NULL DEFAULT 0 COMMENT '点赞数',
    start_time      DATETIME COMMENT '开播时间',
    end_time        DATETIME COMMENT '关播时间',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_anchor (anchor_id),
    INDEX idx_status (status),
    INDEX idx_start_time (start_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 直播间商品挂载表
CREATE TABLE t_live_room_product (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    room_id         VARCHAR(32) NOT NULL,
    product_id      BIGINT NOT NULL,
    sku_id          BIGINT NOT NULL,
    sort_order      INT NOT NULL DEFAULT 0 COMMENT '排序序号',
    is_pin          TINYINT NOT NULL DEFAULT 0 COMMENT '是否置顶讲解',
    pin_start_time  DATETIME COMMENT '讲解开始时间',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_room_product (room_id, product_id),
    INDEX idx_room_sort (room_id, sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 弹幕记录表（按月分表）
CREATE TABLE t_live_comment_202606 (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    room_id         VARCHAR(32) NOT NULL,
    user_id         BIGINT NOT NULL,
    content         VARCHAR(500) NOT NULL,
    msg_type        TINYINT NOT NULL DEFAULT 0 COMMENT '0=文字 1=图片 2=系统消息 3=商品讲解',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_room_time (room_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

---

### 3.2 商品服务 (product-service)

#### 3.2.1 功能清单

```
- SPU/SKU 管理（多规格、多图）
- 商品上下架
- 库存管理（预扣/确认/回滚）
- 选品池（主播可从池中选品挂载）
- 商品分类、标签
- 商品搜索（Elasticsearch）
```

#### 3.2.2 库存扣减方案（核心难点）

采用 **Redis 预扣 + MQ 异步落库** 方案：

```
                    扣库存请求
                        │
                        ▼
                ┌───────────────┐
                │  Redis DECR   │  ──▶  库存不足直接返回
                │  sku:stock:{id}│
                └───────┬───────┘
                        │ 剩余 >= 0
                        ▼
                ┌───────────────┐
                │  发送 MQ 消息  │
                │  Topic: stock_deduct
                └───────┬───────┘
                        │
                        ▼
                ┌───────────────┐
                │  消费者异步    │
                │  扣减 MySQL 库存│
                └───────────────┘
```

**关键点：**
- Redis 使用 Lua 脚本保证原子性
- MQ 消费需保证幂等（利用唯一订单号去重）
- 超时未支付则通过延迟消息回滚库存

#### 3.2.3 数据库表设计

```sql
-- 商品 SPU
CREATE TABLE t_product_spu (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    spu_no          VARCHAR(64) NOT NULL UNIQUE COMMENT 'SPU编号',
    merchant_id     BIGINT NOT NULL COMMENT '商家ID',
    title           VARCHAR(256) NOT NULL COMMENT '商品标题',
    subtitle        VARCHAR(512) COMMENT '副标题',
    category_id     BIGINT NOT NULL,
    main_img        VARCHAR(512) NOT NULL COMMENT '主图',
    img_list        JSON COMMENT '图片列表',
    detail_html     MEDIUMTEXT COMMENT '详情HTML',
    status          TINYINT NOT NULL DEFAULT 0 COMMENT '0=草稿 1=上架 2=下架 3=违规',
    min_price       DECIMAL(10,2) COMMENT 'SKU最低价（冗余）',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_merchant (merchant_id),
    INDEX idx_category (category_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 商品 SKU
CREATE TABLE t_product_sku (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    spu_id          BIGINT NOT NULL,
    sku_no          VARCHAR(64) NOT NULL UNIQUE,
    spec_attrs      JSON NOT NULL COMMENT '规格属性 {"颜色":"红","尺码":"XL"}',
    price           DECIMAL(10,2) NOT NULL COMMENT '售价',
    original_price  DECIMAL(10,2) COMMENT '原价',
    cost_price      DECIMAL(10,2) COMMENT '成本价',
    stock           INT NOT NULL DEFAULT 0 COMMENT '可用库存',
    locked_stock    INT NOT NULL DEFAULT 0 COMMENT '锁定库存',
    bar_code        VARCHAR(64) COMMENT '条形码',
    status          TINYINT NOT NULL DEFAULT 1 COMMENT '1=启用 0=禁用',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_spu (spu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 选品池
CREATE TABLE t_selection_pool (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    product_id      BIGINT NOT NULL,
    commission_rate DECIMAL(5,4) NOT NULL COMMENT '佣金比例',
    anchor_id       BIGINT COMMENT '指定主播ID，空=全体可推',
    status          TINYINT NOT NULL DEFAULT 1 COMMENT '1=有效 0=失效',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_product (product_id),
    INDEX idx_anchor (anchor_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

---

### 3.3 订单服务 (order-service)

#### 3.3.1 功能清单

```
- 直播间一键下单（讲解卡直接购买）
- 购物车（加购/合并/去重）
- 订单创建、支付、发货、收货、取消
- 订单超时自动取消（延迟队列）
- 售后申请（退款/退货退款）
```

#### 3.3.2 核心流程 — 直播间下单

```
观众端              gateway          order-svc      product-svc     pay-svc       msg-svc
  │                   │                │               │              │             │
  │ 1.一键下单         │                │               │              │             │
  │──────────────────▶│───────────────▶│               │              │             │
  │                   │                │ 2.预扣库存(Redis)│             │             │
  │                   │                │──────────────▶│              │             │
  │                   │                │◀──────────────│ 3.扣减成功    │             │
  │                   │                │               │              │             │
  │                   │                │ 4.创建订单(状态=待支付)         │             │
  │                   │                │               │              │             │
  │                   │                │ 5.发送延迟消息(30min超时)      │             │
  │                   │                │──────────────────────────────────────────▶│
  │                   │                │               │              │             │
  │◀──────────────────│◀───────────────│ 6.返回订单号+支付参数          │             │
  │                   │                │               │              │             │
  │ 7.支付            │                │               │              │             │
  │──────────────────▶│─────────────────────────────────────────────▶│             │
  │                   │                │               │              │             │
  │                   │                │ 8.支付成功回调  │              │             │
  │                   │                │◀──────────────────────────────│             │
  │                   │                │ 9.确认库存(MySQL)│             │             │
  │                   │                │──────────────▶│              │             │
  │                   │                │               │              │             │
  │                   │                │ 10.更新订单状态=已支付         │             │
  │                   │                │ 11.通知发货     │              │             │
  │                   │                │──────────────────────────────────────────▶│
```

#### 3.3.3 数据库表设计

```sql
-- 订单主表
CREATE TABLE t_order (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no        VARCHAR(64) NOT NULL UNIQUE COMMENT '订单号',
    user_id         BIGINT NOT NULL,
    room_id         VARCHAR(32) COMMENT '来源直播间',
    anchor_id       BIGINT COMMENT '主播ID（用于佣金）',
    total_amount    DECIMAL(10,2) NOT NULL COMMENT '订单总金额',
    discount_amount DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '优惠金额',
    pay_amount      DECIMAL(10,2) NOT NULL COMMENT '实付金额',
    pay_channel     VARCHAR(32) COMMENT '支付渠道 wechat/alipay',
    pay_time        DATETIME COMMENT '支付时间',
    status          TINYINT NOT NULL DEFAULT 0 COMMENT '0=待支付 1=已支付 2=已发货 3=已收货 4=已取消 5=售后中 6=已退款',
    cancel_reason   VARCHAR(256) COMMENT '取消原因',
    remark          VARCHAR(512) COMMENT '买家备注',
    address_snapshot JSON NOT NULL COMMENT '收货地址快照',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user (user_id),
    INDEX idx_room (room_id),
    INDEX idx_status (status),
    INDEX idx_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 订单明细表
CREATE TABLE t_order_item (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no        VARCHAR(64) NOT NULL,
    spu_id          BIGINT NOT NULL,
    sku_id          BIGINT NOT NULL,
    spu_title       VARCHAR(256) NOT NULL COMMENT '商品标题快照',
    spec_attrs      JSON COMMENT '规格快照',
    sku_img         VARCHAR(512) COMMENT 'SKU图片快照',
    price           DECIMAL(10,2) NOT NULL COMMENT '单价快照',
    quantity        INT NOT NULL COMMENT '购买数量',
    pay_amount      DECIMAL(10,2) NOT NULL COMMENT '实付小计',
    INDEX idx_order (order_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

---

### 3.4 用户服务 (user-service)

```sql
-- 用户表
CREATE TABLE t_user (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    nickname        VARCHAR(64) NOT NULL,
    avatar_url      VARCHAR(512),
    phone           VARCHAR(20) COMMENT '加密存储',
    gender          TINYINT DEFAULT 0 COMMENT '0=未知 1=男 2=女',
    birthday        DATE,
    level           INT NOT NULL DEFAULT 1 COMMENT '用户等级',
    score           BIGINT NOT NULL DEFAULT 0 COMMENT '积分',
    fan_badge       VARCHAR(32) COMMENT '粉丝牌名称',
    status          TINYINT NOT NULL DEFAULT 1 COMMENT '1=正常 0=禁用',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 主播表
CREATE TABLE t_anchor (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id         BIGINT NOT NULL UNIQUE,
    anchor_name     VARCHAR(64) NOT NULL,
    mcn_id          BIGINT COMMENT '所属MCN机构',
    real_name       VARCHAR(64) NOT NULL COMMENT '实名',
    id_card         VARCHAR(128) NOT NULL COMMENT '身份证号(加密)',
    settlement_rate DECIMAL(5,4) NOT NULL DEFAULT 0.1000 COMMENT '结算比例',
    bank_account    VARCHAR(128) COMMENT '收款账号(加密)',
    status          TINYINT NOT NULL DEFAULT 0 COMMENT '0=待审核 1=正常 2=冻结',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_mcn (mcn_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 关注关系
CREATE TABLE t_user_follow (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id         BIGINT NOT NULL COMMENT '关注人',
    anchor_id       BIGINT NOT NULL COMMENT '被关注主播',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_follow (user_id, anchor_id),
    INDEX idx_anchor (anchor_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

---

### 3.5 营销服务 (mktg-service)

#### 3.5.1 功能清单

```
- 优惠券（满减/折扣/无门槛）
- 直播间专属优惠券（直播间维度）
- 限时秒杀（直播场景核心玩法）
- 拼团
- 满减/满折活动
- 红包雨
```

#### 3.5.2 秒杀设计要点

```sql
-- 秒杀活动表
CREATE TABLE t_seckill_activity (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    title           VARCHAR(128) NOT NULL,
    room_id         VARCHAR(32) COMMENT '关联直播间',
    product_id      BIGINT NOT NULL,
    sku_id          BIGINT NOT NULL,
    seckill_price   DECIMAL(10,2) NOT NULL COMMENT '秒杀价',
    total_stock     INT NOT NULL COMMENT '总库存',
    available_stock INT NOT NULL COMMENT '剩余库存',
    per_limit       INT NOT NULL DEFAULT 1 COMMENT '每人限购',
    start_time      DATETIME NOT NULL,
    end_time        DATETIME NOT NULL,
    status          TINYINT NOT NULL DEFAULT 0 COMMENT '0=未开始 1=进行中 2=已结束',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_room_time (room_id, start_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

**秒杀扣减 Lua 脚本：**

```lua
-- KEYS[1] = seckill:stock:{activityId}
-- KEYS[2] = seckill:bought:{activityId}:{userId}
-- ARGV[1] = 1 (扣减数量)

local stock = redis.call('GET', KEYS[1])
if not stock or tonumber(stock) < tonumber(ARGV[1]) then
    return -1  -- 库存不足
end

local bought = redis.call('GET', KEYS[2])
if bought and tonumber(bought) >= 1 then
    return -2  -- 已购买
end

redis.call('DECRBY', KEYS[1], ARGV[1])
redis.call('SET', KEYS[2], ARGV[1])
return 1  -- 成功
```

---

### 3.6 消息服务 (msg-service)

#### 3.6.1 弹幕架构

```
观众A(WebSocket) ─┐
观众B(WebSocket) ─┼──▶ Netty 集群 ──▶ RocketMQ ──▶ Netty 广播 ──▶ 所有在线观众
主播端(WebSocket)─┘       (收)                        (发)
```

**技术选型：**
- 接入层：Netty 长连接集群
- 传输协议：WebSocket
- 消息中间件：RocketMQ（Topic: `LIVE_COMMENT`）
- 在线状态：Redis Set（`room:online:{roomId}`）
- 弹幕限流：Sentinel 按用户 + 按房间维度限流

#### 3.6.2 消息类型定义

```java
public enum MsgType {
    DANMU(1, "弹幕"),
    LIKE(2, "点赞"),
    SYSTEM(3, "系统消息"),
    PRODUCT_PIN(4, "商品讲解"),
    RED_PACKET(5, "红包雨"),
    LOTTERY(6, "抽奖"),
    FOLLOW(7, "关注通知"),
    GIFT(8, "礼物"),
    COMBO(9, "连击");
}
```

---

### 3.7 数据服务 (data-service)

#### 3.7.1 实时大屏指标

| 指标 | 数据源 | 刷新频率 |
|------|--------|----------|
| 在线人数 | Redis `room:online:{id}` | 实时 |
| 累计观看 | Redis INCR | 实时 |
| GMV | RocketMQ → 聚合 | 5 秒 |
| 商品点击 TOP10 | RocketMQ → 聚合 | 10 秒 |
| 转化漏斗（曝光→点击→加购→下单→支付） | ClickHouse | 1 分钟 |
| 弹幕词云 | RocketMQ → Flink | 1 分钟 |

#### 3.7.2 数据分层

```
┌──────────────────────────────────────────┐
│          数据展示层 (DataView)            │
│    运营大屏 / 商家数据面板 / 主播数据面板  │
└─────────────────────┬────────────────────┘
                      ▼
┌──────────────────────────────────────────┐
│          数据服务层 (data-service)        │
│    查询 API / 聚合计算 / 权限控制         │
└─────────────────────┬────────────────────┘
                      ▼
┌─────────────┐  ┌──────────────┐  ┌───────────────┐
│  ClickHouse  │  │Elasticsearch │  │    Redis      │
│ (离线+准实时)│  │  (日志检索)   │  │ (实时指标缓存) │
└──────┬──────┘  └──────┬───────┘  └───────┬───────┘
       ▼                ▼                  ▼
┌──────────────────────────────────────────┐
│          数据采集层                       │
│  RocketMQ → Flink → ClickHouse           │
│  RocketMQ → Logstash → ES                │
│  Binlog → Canal → ClickHouse             │
└──────────────────────────────────────────┘
```

---

## 四、技术选型总览

| 层次 | 技术 | 说明 |
|------|------|------|
| **网关** | Spring Cloud Gateway | 路由、鉴权、限流、灰度发布 |
| **服务框架** | Spring Boot 3.x + Spring Cloud 2023.x | 微服务基座 |
| **注册中心** | Nacos | 服务注册与发现、配置中心 |
| **RPC** | OpenFeign + OkHttp | 服务间同步调用 |
| **消息队列** | RocketMQ 5.x | 异步解耦、延迟消息、事务消息 |
| **分布式事务** | Seata AT 模式 | 核心链路事务保障 |
| **缓存** | Redis 7.x (Cluster) | 热点数据、库存预扣、分布式锁、在线状态 |
| **数据库** | MySQL 8.x (主从) | 业务数据持久化 |
| **搜索** | Elasticsearch 8.x | 商品搜索、日志检索 |
| **OLAP** | ClickHouse | 报表分析、漏斗计算 |
| **流处理** | Flink (可选) | 实时数据聚合 |
| **对象存储** | MinIO / 阿里云 OSS | 图片、视频、回放存储 |
| **CDN** | 阿里云 CDN / 腾讯云 CDN | 直播流分发、静态资源加速 |
| **直播** | 阿里云直播 / 腾讯云直播 | 推拉流、转码、录制 |
| **长连接** | Netty 4.x | WebSocket 弹幕、实时信令 |
| **限流熔断** | Sentinel | 接口限流、熔断降级 |
| **监控** | Prometheus + Grafana | 指标采集、告警、大盘 |
| **链路追踪** | SkyWalking / Micrometer Tracing | 分布式链路追踪 |
| **日志** | ELK (Elasticsearch + Logstash + Kibana) | 日志采集与检索 |
| **容器化** | Docker + Kubernetes | 部署编排 |
| **CI/CD** | Jenkins / GitLab CI | 持续集成/持续交付 |

---

## 五、部署架构

### 5.1 Kubernetes 集群规划

```
┌─────────────────── Kubernetes Cluster ───────────────────┐
│                                                           │
│  ┌─ Ingress (Nginx Ingress Controller) ────────────────┐ │
│  │   *.api.example.com → gateway-service               │ │
│  │   ws.example.com → msg-service (Netty)              │ │
│  └─────────────────────────────────────────────────────┘ │
│                                                           │
│  ┌─ 业务服务 Namespace ────────────────────────────────┐ │
│  │  gateway-service     × 2 pods                        │ │
│  │  user-service        × 2 pods                        │ │
│  │  live-service        × 3 pods                        │ │
│  │  product-service     × 2 pods                        │ │
│  │  order-service       × 3 pods                        │ │
│  │  pay-service         × 2 pods                        │ │
│  │  mktg-service        × 2 pods                        │ │
│  │  fulfill-service     × 2 pods                        │ │
│  │  msg-service(Netty)  × 3 pods                        │ │
│  │  settle-service      × 2 pods                        │ │
│  │  data-service        × 2 pods                        │ │
│  └─────────────────────────────────────────────────────┘ │
│                                                           │
│  ┌─ 中间件 Namespace ──────────────────────────────────┐ │
│  │  Nacos    × 3 (集群)                                 │ │
│  │  Redis    × 6 (3主3从 Cluster)                       │ │
│  │  RocketMQ × 3 NameServer + 3 Broker                  │ │
│  │  MySQL    → 使用云 RDS                               │ │
│  └─────────────────────────────────────────────────────┘ │
└───────────────────────────────────────────────────────────┘
```

### 5.2 中间件资源估算

| 组件 | 规格 | 数量 | 说明 |
|------|------|------|------|
| MySQL | 4C16G (主) + 4C8G (从) | 1主2从 | 按服务分库 |
| Redis | 8G 内存/节点 | 6节点 | 3主3从 Cluster |
| RocketMQ | 4C8G | 3 Broker | 按主题分 Broker |
| Nacos | 2C4G | 3节点 | 高可用集群 |
| Elasticsearch | 4C16G | 3节点 | 商品索引 + 日志 |
| ClickHouse | 8C32G | 2节点 | 单副本即可（中等规模） |

---

## 六、核心 API 设计

### 6.1 RESTful API 规范

**基础路径：** `/api/v1/{service}/{resource}`

#### 直播相关 API

```
POST   /api/v1/live/rooms                  创建直播间
PUT    /api/v1/live/rooms/{roomId}          更新直播间信息
POST   /api/v1/live/rooms/{roomId}/start    开播
POST   /api/v1/live/rooms/{roomId}/stop     关播
GET    /api/v1/live/rooms/{roomId}          查看直播间详情
GET    /api/v1/live/rooms                   直播间列表（分页）
POST   /api/v1/live/rooms/{roomId}/products 挂载商品到直播间
DELETE /api/v1/live/rooms/{roomId}/products/{productId} 移除商品
PUT    /api/v1/live/rooms/{roomId}/products/{productId}/pin 讲解商品
GET    /api/v1/live/rooms/{roomId}/viewers  在线观众列表
```

#### 商品相关 API

```
POST   /api/v1/product/spu                  创建SPU
PUT    /api/v1/product/spu/{spuId}          更新SPU
POST   /api/v1/product/spu/{spuId}/on-shelf 上架
POST   /api/v1/product/spu/{spuId}/off-shelf 下架
GET    /api/v1/product/spu/{spuId}          SPU详情（含SKU列表）
GET    /api/v1/product/spu                  SPU列表（分页、搜索）
POST   /api/v1/product/stock/deduct         库存预扣
POST   /api/v1/product/stock/confirm        库存确认
POST   /api/v1/product/stock/rollback       库存回滚
```

#### 订单相关 API

```
POST   /api/v1/orders                       创建订单（直播间/购物车）
GET    /api/v1/orders/{orderNo}             订单详情
GET    /api/v1/orders                       订单列表（分页）
POST   /api/v1/orders/{orderNo}/cancel      取消订单
POST   /api/v1/orders/{orderNo}/confirm     确认收货
POST   /api/v1/orders/{orderNo}/refund      申请退款
```

#### 秒杀相关 API

```
GET    /api/v1/mktg/seckill/activities      秒杀活动列表
GET    /api/v1/mktg/seckill/activities/{id} 秒杀活动详情
POST   /api/v1/mktg/seckill/activities/{id}/buy 秒杀下单
```

#### 数据相关 API

```
GET    /api/v1/data/realtime/room/{roomId}  直播间实时数据
GET    /api/v1/data/realtime/rank/gmv       GMV 排行
GET    /api/v1/data/report/anchor/{id}      主播数据报表
GET    /api/v1/data/funnel                  转化漏斗数据
```

### 6.2 统一响应格式

```json
{
    "code": 200,
    "msg": "success",
    "data": {},
    "traceId": "abc123def456"
}
```

### 6.3 错误码规范

| 错误码 | 含义 |
|--------|------|
| 200 | 成功 |
| 400 | 参数错误 |
| 401 | 未登录 |
| 403 | 无权限 |
| 429 | 请求过于频繁 |
| 10001 | 用户不存在 |
| 10002 | 密码错误 |
| 20001 | 直播间不存在 |
| 20002 | 直播间状态异常 |
| 30001 | 商品不存在 |
| 30002 | 库存不足 |
| 40001 | 订单不存在 |
| 40002 | 订单状态不允许此操作 |
| 50001 | 支付失败 |
| 60001 | 秒杀已结束 |
| 60002 | 已达购买上限 |

---

## 七、安全设计

### 7.1 鉴权方案

```
┌────────┐     ┌─────────┐     ┌──────────────┐     ┌───────────┐
│ Client │────▶│ Gateway │────▶│ Auth Filter  │────▶│微服务     │
│        │     │         │     │ (JWT 校验)   │     │           │
│        │     │         │     │ + 权限判断    │     │           │
└────────┘     └─────────┘     └──────────────┘     └───────────┘

登录流程：
1. 客户端 → /api/v1/user/login（手机号+验证码 / 微信授权）
2. user-service 验证 → 签发 JWT (access_token + refresh_token)
3. 后续请求 Header: Authorization: Bearer <access_token>
4. Gateway AuthFilter 校验 JWT → 解析 userId 注入 Header 传递
```

### 7.2 安全措施

| 维度 | 措施 |
|------|------|
| 传输加密 | 全链路 HTTPS / WSS |
| 数据加密 | 手机号、身份证、银行卡 AES 加密存储 |
| 接口防刷 | Sentinel 限流 + 接口签名验证 |
| 秒杀防刷 | Redis 去重 + 验证码人机校验 |
| SQL 注入 | MyBatis-Plus 参数化查询，禁止拼接 SQL |
| XSS | 前端输入过滤 + 后端 HTMLEscape |
| 敏感操作 | 支付密码 / 短信验证码二次验证 |

---

## 八、项目结构

### 8.1 Maven 多模块结构

```
live-commerce/
├── pom.xml                              # 父POM，管理依赖版本
├── live-common/                         # 公共模块
│   ├── live-common-core/                # 通用工具、异常、常量
│   ├── live-common-redis/               # Redis 配置与工具
│   ├── live-common-mq/                  # RocketMQ 配置与工具
│   ├── live-common-mybatis/             # MyBatis-Plus 配置
│   ├── live-common-security/            # 安全工具（JWT、加密）
│   └── live-common-feign/               # Feign 拦截器、fallback
│
├── live-gateway/                        # API 网关
│   └── src/main/java/
│       └── com.live.gateway/
│           ├── filter/                  # AuthFilter, RateLimitFilter
│           └── route/                   # 路由配置
│
├── live-service-user/                   # 用户服务
│   ├── live-service-user-api/           # Feign Client + DTO
│   └── live-service-user-core/          # 业务实现
│
├── live-service-live/                   # 直播服务
│   ├── live-service-live-api/
│   └── live-service-live-core/
│
├── live-service-product/                # 商品服务
│   ├── live-service-product-api/
│   └── live-service-product-core/
│
├── live-service-order/                  # 订单服务
│   ├── live-service-order-api/
│   └── live-service-order-core/
│
├── live-service-pay/                    # 支付服务
│   ├── live-service-pay-api/
│   └── live-service-pay-core/
│
├── live-service-mktg/                   # 营销服务
│   ├── live-service-mktg-api/
│   └── live-service-mktg-core/
│
├── live-service-fulfill/                # 履约服务
│   ├── live-service-fulfill-api/
│   └── live-service-fulfill-core/
│
├── live-service-msg/                    # 消息服务
│   ├── live-service-msg-api/
│   └── live-service-msg-core/
│
├── live-service-settle/                 # 结算服务
│   ├── live-service-settle-api/
│   └── live-service-settle-core/
│
└── live-service-data/                   # 数据服务
    ├── live-service-data-api/
    └── live-service-data-core/
```

### 8.2 单服务内部结构（以 order-service 为例）

```
live-service-order-core/
└── src/main/java/com/live/order/
    ├── OrderApplication.java            # 启动类
    ├── config/                          # 配置类
    │   ├── MQConfig.java
    │   └── RedisConfig.java
    ├── controller/                      # REST 控制器
    │   ├── OrderController.java
    │   └── CartController.java
    ├── service/                         # 业务接口
    │   ├── OrderService.java
    │   ├── CartService.java
    │   └── impl/
    │       ├── OrderServiceImpl.java
    │       └── CartServiceImpl.java
    ├── mapper/                          # MyBatis Mapper
    │   ├── OrderMapper.java
    │   └── OrderItemMapper.java
    ├── entity/                          # 数据库实体
    │   ├── OrderDO.java
    │   └── OrderItemDO.java
    ├── dto/                             # 数据传输对象
    │   ├── CreateOrderReq.java
    │   ├── OrderDetailResp.java
    │   └── OrderListResp.java
    ├── mq/                              # 消息消费者
    │   ├── OrderTimeoutConsumer.java
    │   ├── PayResultConsumer.java
    │   └── StockResultConsumer.java
    ├── feign/                           # 调用其他服务
    │   ├── ProductFeignClient.java
    │   └── PayFeignClient.java
    └── enums/                           # 枚举
        └── OrderStatus.java
```

---

## 九、关键设计决策

| 决策点 | 选择 | 理由 |
|--------|------|------|
| 库存扣减 | Redis 预扣 + MQ 异步落库 | 撑住秒级万级并发，保证最终一致 |
| 分布式事务 | Seata AT（核心链路） + MQ 最终一致（非核心链路） | 兼顾一致性和性能 |
| 弹幕方案 | Netty + RocketMQ | 解耦收发、支持水平扩容、消息可回溯 |
| 订单号生成 | 雪花算法 + 日期前缀 | 趋势递增、全局唯一、含时间信息 |
| 数据同步 | Canal + Binlog → ClickHouse | 对业务代码无侵入、准实时 |
| 配置管理 | Nacos 配置中心 | 支持热更新、灰度发布、多环境 |
| 分库分表 | 订单表按 user_id 分 16 库 × 16 表 | 中等规模足够，避免过早引入 ShardingSphere |

---

## 十、扩展路线图

### Phase 1 — MVP（8-10 周）
- 用户注册登录
- 直播间创建 / 开播 / 关播
- 商品上架 + 直播间挂载
- 一键下单 + 微信支付
- 基础弹幕

### Phase 2 — 完善（6-8 周）
- 秒杀活动
- 优惠券体系
- 退货退款流程
- 佣金结算
- 实时数据大屏

### Phase 3 — 增长（持续迭代）
- 连麦 PK
- 拼团玩法
- AI 智能客服
- 商品推荐算法
- 多端适配（H5/小程序/App）
- 全链路压测与性能调优

---

*文档结束。如有需要，可进一步细化任何模块的设计。*
