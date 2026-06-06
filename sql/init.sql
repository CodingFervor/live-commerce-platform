-- ============================================================
-- Live Commerce Platform - Database Initialization Script
-- ============================================================

-- Database: live_user
CREATE DATABASE IF NOT EXISTS live_user DEFAULT CHARACTER SET utf8mb4;
USE live_user;

CREATE TABLE t_user (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    nickname        VARCHAR(64) NOT NULL,
    avatar_url      VARCHAR(512),
    phone           VARCHAR(128) NOT NULL COMMENT 'AES加密存储',
    gender          TINYINT DEFAULT 0 COMMENT '0=未知 1=男 2=女',
    birthday        DATE,
    level           INT NOT NULL DEFAULT 1,
    score           BIGINT NOT NULL DEFAULT 0,
    fan_badge       VARCHAR(32),
    status          TINYINT NOT NULL DEFAULT 1 COMMENT '1=正常 0=禁用',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE t_anchor (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id         BIGINT NOT NULL UNIQUE,
    anchor_name     VARCHAR(64) NOT NULL,
    mcn_id          BIGINT,
    real_name       VARCHAR(64) NOT NULL,
    id_card         VARCHAR(128) NOT NULL COMMENT 'AES加密',
    settlement_rate DECIMAL(5,4) NOT NULL DEFAULT 0.1000,
    bank_account    VARCHAR(128) COMMENT 'AES加密',
    status          TINYINT NOT NULL DEFAULT 0 COMMENT '0=待审核 1=正常 2=冻结',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_mcn (mcn_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE t_user_follow (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id         BIGINT NOT NULL,
    anchor_id       BIGINT NOT NULL,
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_follow (user_id, anchor_id),
    INDEX idx_anchor (anchor_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Database: live_product
CREATE DATABASE IF NOT EXISTS live_product DEFAULT CHARACTER SET utf8mb4;
USE live_product;

CREATE TABLE t_product_spu (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    spu_no          VARCHAR(64) NOT NULL UNIQUE,
    merchant_id     BIGINT NOT NULL,
    title           VARCHAR(256) NOT NULL,
    subtitle        VARCHAR(512),
    category_id     BIGINT NOT NULL,
    main_img        VARCHAR(512) NOT NULL,
    img_list        JSON,
    detail_html     MEDIUMTEXT,
    status          TINYINT NOT NULL DEFAULT 0 COMMENT '0=草稿 1=上架 2=下架 3=违规',
    min_price       DECIMAL(10,2),
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_merchant (merchant_id),
    INDEX idx_category (category_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE t_product_sku (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    spu_id          BIGINT NOT NULL,
    sku_no          VARCHAR(64) NOT NULL UNIQUE,
    spec_attrs      JSON NOT NULL,
    price           DECIMAL(10,2) NOT NULL,
    original_price  DECIMAL(10,2),
    cost_price      DECIMAL(10,2),
    stock           INT NOT NULL DEFAULT 0,
    locked_stock    INT NOT NULL DEFAULT 0,
    bar_code        VARCHAR(64),
    status          TINYINT NOT NULL DEFAULT 1,
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_spu (spu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE t_selection_pool (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    product_id      BIGINT NOT NULL,
    commission_rate DECIMAL(5,4) NOT NULL,
    anchor_id       BIGINT,
    status          TINYINT NOT NULL DEFAULT 1,
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_product (product_id),
    INDEX idx_anchor (anchor_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Database: live_order
CREATE DATABASE IF NOT EXISTS live_order DEFAULT CHARACTER SET utf8mb4;
USE live_order;

CREATE TABLE t_order (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no        VARCHAR(64) NOT NULL UNIQUE,
    user_id         BIGINT NOT NULL,
    room_id         VARCHAR(32),
    anchor_id       BIGINT,
    total_amount    DECIMAL(10,2) NOT NULL,
    discount_amount DECIMAL(10,2) NOT NULL DEFAULT 0,
    pay_amount      DECIMAL(10,2) NOT NULL,
    pay_channel     VARCHAR(32),
    pay_time        DATETIME,
    status          TINYINT NOT NULL DEFAULT 0 COMMENT '0=待支付 1=已支付 2=已发货 3=已收货 4=已取消 5=售后中 6=已退款',
    cancel_reason   VARCHAR(256),
    remark          VARCHAR(512),
    address_snapshot JSON NOT NULL,
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user (user_id),
    INDEX idx_room (room_id),
    INDEX idx_status (status),
    INDEX idx_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE t_order_item (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no        VARCHAR(64) NOT NULL,
    spu_id          BIGINT NOT NULL,
    sku_id          BIGINT NOT NULL,
    spu_title       VARCHAR(256) NOT NULL,
    spec_attrs      JSON,
    sku_img         VARCHAR(512),
    price           DECIMAL(10,2) NOT NULL,
    quantity        INT NOT NULL,
    pay_amount      DECIMAL(10,2) NOT NULL,
    INDEX idx_order (order_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Database: live_live
CREATE DATABASE IF NOT EXISTS live_live DEFAULT CHARACTER SET utf8mb4;
USE live_live;

CREATE TABLE t_live_room (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    room_id         VARCHAR(32) NOT NULL UNIQUE,
    anchor_id       BIGINT NOT NULL,
    title           VARCHAR(128) NOT NULL,
    cover_url       VARCHAR(512),
    category_id     BIGINT,
    push_url        VARCHAR(512),
    pull_url        VARCHAR(512),
    status          TINYINT NOT NULL DEFAULT 0 COMMENT '0=空闲 1=预热 2=直播中 3=暂停 4=已结束',
    viewer_count    INT NOT NULL DEFAULT 0,
    peak_viewer     INT NOT NULL DEFAULT 0,
    like_count      BIGINT NOT NULL DEFAULT 0,
    start_time      DATETIME,
    end_time        DATETIME,
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_anchor (anchor_id),
    INDEX idx_status (status),
    INDEX idx_start_time (start_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE t_live_room_product (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    room_id         VARCHAR(32) NOT NULL,
    product_id      BIGINT NOT NULL,
    sku_id          BIGINT NOT NULL,
    sort_order      INT NOT NULL DEFAULT 0,
    is_pin          TINYINT NOT NULL DEFAULT 0,
    pin_start_time  DATETIME,
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_room_product (room_id, product_id),
    INDEX idx_room_sort (room_id, sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Database: live_pay
CREATE DATABASE IF NOT EXISTS live_pay DEFAULT CHARACTER SET utf8mb4;
USE live_pay;

CREATE TABLE t_pay_order (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    pay_no          VARCHAR(64) NOT NULL UNIQUE,
    order_no        VARCHAR(64) NOT NULL,
    user_id         BIGINT NOT NULL,
    amount          DECIMAL(10,2) NOT NULL,
    pay_channel     VARCHAR(32) NOT NULL COMMENT 'wechat/alipay',
    status          TINYINT NOT NULL DEFAULT 0 COMMENT '0=待支付 1=已支付 2=已关闭 3=退款中 4=已退款',
    third_party_no  VARCHAR(128) COMMENT '第三方支付流水号',
    pay_time        DATETIME,
    callback_data   TEXT COMMENT '回调原始数据',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_order (order_no),
    INDEX idx_user (user_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Database: live_mktg
CREATE DATABASE IF NOT EXISTS live_mktg DEFAULT CHARACTER SET utf8mb4;
USE live_mktg;

CREATE TABLE t_seckill_activity (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    title           VARCHAR(128) NOT NULL,
    room_id         VARCHAR(32),
    product_id      BIGINT NOT NULL,
    sku_id          BIGINT NOT NULL,
    seckill_price   DECIMAL(10,2) NOT NULL,
    total_stock     INT NOT NULL,
    available_stock INT NOT NULL,
    per_limit       INT NOT NULL DEFAULT 1,
    start_time      DATETIME NOT NULL,
    end_time        DATETIME NOT NULL,
    status          TINYINT NOT NULL DEFAULT 0 COMMENT '0=未开始 1=进行中 2=已结束',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_room_time (room_id, start_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE t_coupon (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    coupon_name     VARCHAR(128) NOT NULL,
    coupon_type     TINYINT NOT NULL COMMENT '1=满减 2=折扣 3=无门槛',
    discount_value  DECIMAL(10,2) NOT NULL,
    min_amount      DECIMAL(10,2) NOT NULL DEFAULT 0,
    total_count     INT NOT NULL,
    remain_count    INT NOT NULL,
    per_limit       INT NOT NULL DEFAULT 1,
    room_id         VARCHAR(32),
    start_time      DATETIME NOT NULL,
    end_time        DATETIME NOT NULL,
    status          TINYINT NOT NULL DEFAULT 1,
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE t_user_coupon (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id         BIGINT NOT NULL,
    coupon_id       BIGINT NOT NULL,
    status          TINYINT NOT NULL DEFAULT 0 COMMENT '0=未使用 1=已使用 2=已过期',
    used_order_no   VARCHAR(64),
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Database: live_fulfill
CREATE DATABASE IF NOT EXISTS live_fulfill DEFAULT CHARACTER SET utf8mb4;
USE live_fulfill;

CREATE TABLE t_shipment (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no        VARCHAR(64) NOT NULL UNIQUE,
    logistics_company VARCHAR(64),
    tracking_no     VARCHAR(128),
    status          TINYINT NOT NULL DEFAULT 0 COMMENT '0=待发货 1=已发货 2=已签收',
    shipped_at      DATETIME,
    received_at     DATETIME,
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_order (order_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Database: live_settle
CREATE DATABASE IF NOT EXISTS live_settle DEFAULT CHARACTER SET utf8mb4;
USE live_settle;

CREATE TABLE t_settlement_record (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no        VARCHAR(64) NOT NULL,
    anchor_id       BIGINT NOT NULL,
    order_amount    DECIMAL(10,2) NOT NULL,
    commission_rate DECIMAL(5,4) NOT NULL,
    commission_amount DECIMAL(10,2) NOT NULL,
    status          TINYINT NOT NULL DEFAULT 0 COMMENT '0=待结算 1=已结算 2=已提现',
    settled_at      DATETIME,
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_anchor (anchor_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
