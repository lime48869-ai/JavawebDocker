-- ============================================================
-- 农产品质量安全溯源平台（agri-trace） 数据库建表脚本
-- 数据库：MySQL 8.0   字符集：utf8mb4
-- 执行方式：mysql -uroot -p < sql/schema.sql
-- ============================================================

CREATE DATABASE IF NOT EXISTS `agri_trace`
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_general_ci;

USE `agri_trace`;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS `consumer_query_log`;
DROP TABLE IF EXISTS `logistics`;
DROP TABLE IF EXISTS `inspection_report`;
DROP TABLE IF EXISTS `trace_record`;
DROP TABLE IF EXISTS `trace_batch`;
DROP TABLE IF EXISTS `product`;
DROP TABLE IF EXISTS `product_category`;
DROP TABLE IF EXISTS `farm_base`;
DROP TABLE IF EXISTS `sys_user`;

SET FOREIGN_KEY_CHECKS = 1;

-- ------------------------------------------------------------
-- 1. 用户表
-- ------------------------------------------------------------
CREATE TABLE `sys_user`
(
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `username`      VARCHAR(50)  NOT NULL COMMENT '登录名',
    `password_hash` VARCHAR(100) NOT NULL COMMENT 'BCrypt 密文',
    `real_name`     VARCHAR(50)  DEFAULT NULL COMMENT '真实姓名',
    `role`          VARCHAR(20)  NOT NULL COMMENT 'FARMER/ENTERPRISE/REGULATOR/CONSUMER/ADMIN',
    `phone`         VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    `org_name`      VARCHAR(100) DEFAULT NULL COMMENT '所属合作社/企业',
    `avatar`        VARCHAR(255) DEFAULT NULL COMMENT '头像地址',
    `status`        TINYINT      NOT NULL DEFAULT 0 COMMENT '0 正常 1 禁用',
    `created_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_username` (`username`),
    KEY `idx_user_role` (`role`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='系统用户';

-- ------------------------------------------------------------
-- 2. 种植基地
-- ------------------------------------------------------------
CREATE TABLE `farm_base`
(
    `id`          BIGINT        NOT NULL AUTO_INCREMENT,
    `base_name`   VARCHAR(100)  NOT NULL COMMENT '基地名称',
    `location`    VARCHAR(255)  NOT NULL COMMENT '所在位置',
    `area`        DECIMAL(10, 2) DEFAULT NULL COMMENT '面积（亩）',
    `manager_id`  BIGINT        NOT NULL COMMENT '负责人 sys_user.id',
    `description` VARCHAR(500)  DEFAULT NULL,
    `created_at`  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_base_manager` (`manager_id`),
    CONSTRAINT `fk_base_manager` FOREIGN KEY (`manager_id`) REFERENCES `sys_user` (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='种植基地';

-- ------------------------------------------------------------
-- 3. 产品品类（自关联树形）
-- ------------------------------------------------------------
CREATE TABLE `product_category`
(
    `id`         BIGINT      NOT NULL AUTO_INCREMENT,
    `name`       VARCHAR(50) NOT NULL COMMENT '品类名称',
    `parent_id`  BIGINT      NOT NULL DEFAULT 0 COMMENT '父级 id，0 为根',
    `sort`       INT         NOT NULL DEFAULT 0 COMMENT '排序号',
    `icon`       VARCHAR(255) DEFAULT NULL COMMENT '图标',
    `created_at` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_category_parent` (`parent_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='产品品类';

-- ------------------------------------------------------------
-- 4. 产品
-- ------------------------------------------------------------
CREATE TABLE `product`
(
    `id`           BIGINT        NOT NULL AUTO_INCREMENT,
    `category_id`  BIGINT        NOT NULL COMMENT '品类 id',
    `product_name` VARCHAR(100)  NOT NULL COMMENT '产品名称',
    `spec`         VARCHAR(50)   DEFAULT NULL COMMENT '规格',
    `unit`         VARCHAR(10)   NOT NULL DEFAULT 'kg' COMMENT '计量单位',
    `producer_id`  BIGINT        NOT NULL COMMENT '生产企业 sys_user.id',
    `base_id`      BIGINT        DEFAULT NULL COMMENT '产地基地 id',
    `description`  VARCHAR(1000) DEFAULT NULL,
    `cover_url`    VARCHAR(255)  DEFAULT NULL COMMENT '封面图',
    `status`       TINYINT       NOT NULL DEFAULT 0 COMMENT '0 上架 1 下架',
    `created_at`   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_product_category` (`category_id`),
    KEY `idx_product_producer` (`producer_id`),
    KEY `idx_product_base` (`base_id`),
    CONSTRAINT `fk_product_category` FOREIGN KEY (`category_id`) REFERENCES `product_category` (`id`),
    CONSTRAINT `fk_product_producer` FOREIGN KEY (`producer_id`) REFERENCES `sys_user` (`id`),
    CONSTRAINT `fk_product_base` FOREIGN KEY (`base_id`) REFERENCES `farm_base` (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='产品';

-- ------------------------------------------------------------
-- 5. 生产批次（核心表）
--    current_stage 环节状态机；status 批次生命周期
-- ------------------------------------------------------------
CREATE TABLE `trace_batch`
(
    `id`           BIGINT         NOT NULL AUTO_INCREMENT,
    `batch_no`     VARCHAR(40)    NOT NULL COMMENT '批次号',
    `trace_code`   VARCHAR(40)    NOT NULL COMMENT '溯源码（对外唯一标识）',
    `product_id`   BIGINT         NOT NULL COMMENT '产品 id',
    `base_id`      BIGINT         DEFAULT NULL COMMENT '基地 id',
    `producer_id`  BIGINT         NOT NULL COMMENT '创建企业 id',
    `produce_date` DATE           NOT NULL COMMENT '生产日期',
    `quantity`     DECIMAL(12, 2) NOT NULL DEFAULT 0 COMMENT '数量',
    `unit`         VARCHAR(10)    NOT NULL DEFAULT 'kg',
    `current_stage` VARCHAR(20)   NOT NULL DEFAULT 'DRAFT'
        COMMENT 'DRAFT/PLANTED/HARVESTED/PROCESSED/INSPECTED/STORED/SHIPPED/SOLD',
    `status`       VARCHAR(20)    NOT NULL DEFAULT 'DRAFT' COMMENT 'DRAFT/ACTIVE/FINISHED/RECALLED',
    `remark`       VARCHAR(500)   DEFAULT NULL,
    `created_at`   DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`   DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_batch_no` (`batch_no`),
    UNIQUE KEY `uk_batch_trace_code` (`trace_code`),
    KEY `idx_batch_product` (`product_id`),
    KEY `idx_batch_producer` (`producer_id`),
    KEY `idx_batch_stage` (`current_stage`),
    KEY `idx_batch_status` (`status`),
    CONSTRAINT `fk_batch_product` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`),
    CONSTRAINT `fk_batch_base` FOREIGN KEY (`base_id`) REFERENCES `farm_base` (`id`),
    CONSTRAINT `fk_batch_producer` FOREIGN KEY (`producer_id`) REFERENCES `sys_user` (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='生产批次';

-- ------------------------------------------------------------
-- 6. 环节流水
-- ------------------------------------------------------------
CREATE TABLE `trace_record`
(
    `id`          BIGINT       NOT NULL AUTO_INCREMENT,
    `batch_id`    BIGINT       NOT NULL COMMENT '批次 id',
    `stage_type`  VARCHAR(20)  NOT NULL COMMENT '环节类型',
    `title`       VARCHAR(100) NOT NULL COMMENT '环节标题',
    `content`     TEXT COMMENT '环节详情',
    `operator_id` BIGINT       NOT NULL COMMENT '操作人',
    `record_time` DATETIME     NOT NULL COMMENT '发生时间',
    `image_urls`  VARCHAR(1000) DEFAULT NULL COMMENT '图片地址，逗号分隔',
    `location`    VARCHAR(255) DEFAULT NULL COMMENT '地点',
    `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_record_batch` (`batch_id`, `record_time`),
    KEY `idx_record_operator` (`operator_id`),
    CONSTRAINT `fk_record_batch` FOREIGN KEY (`batch_id`) REFERENCES `trace_batch` (`id`),
    CONSTRAINT `fk_record_operator` FOREIGN KEY (`operator_id`) REFERENCES `sys_user` (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='环节流水';

-- ------------------------------------------------------------
-- 7. 质检报告
-- ------------------------------------------------------------
CREATE TABLE `inspection_report`
(
    `id`           BIGINT       NOT NULL AUTO_INCREMENT,
    `batch_id`     BIGINT       NOT NULL,
    `inspect_item` VARCHAR(200) NOT NULL COMMENT '检测项目',
    `result`       VARCHAR(10)  NOT NULL COMMENT 'PASS 合格 / FAIL 不合格',
    `inspector_id` BIGINT       NOT NULL COMMENT '监管员 id',
    `inspect_date` DATE         NOT NULL COMMENT '检测日期',
    `report_file`  VARCHAR(255) DEFAULT NULL COMMENT '报告文件地址',
    `remark`       VARCHAR(500) DEFAULT NULL,
    `created_at`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_inspection_batch` (`batch_id`),
    KEY `idx_inspection_inspector` (`inspector_id`),
    CONSTRAINT `fk_inspection_batch` FOREIGN KEY (`batch_id`) REFERENCES `trace_batch` (`id`),
    CONSTRAINT `fk_inspection_inspector` FOREIGN KEY (`inspector_id`) REFERENCES `sys_user` (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='质检报告';

-- ------------------------------------------------------------
-- 8. 物流记录
-- ------------------------------------------------------------
CREATE TABLE `logistics`
(
    `id`            BIGINT       NOT NULL AUTO_INCREMENT,
    `batch_id`      BIGINT       NOT NULL,
    `carrier`       VARCHAR(100) NOT NULL COMMENT '承运商',
    `tracking_no`   VARCHAR(64)  NOT NULL COMMENT '运单号',
    `from_location` VARCHAR(255) NOT NULL COMMENT '起运地',
    `to_location`   VARCHAR(255) NOT NULL COMMENT '目的地',
    `ship_time`     DATETIME     DEFAULT NULL COMMENT '发货时间',
    `receive_time`  DATETIME     DEFAULT NULL COMMENT '签收时间',
    `status`        VARCHAR(20)  NOT NULL DEFAULT 'SHIPPING' COMMENT 'SHIPPING/DELIVERED',
    `created_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_logistics_batch` (`batch_id`),
    CONSTRAINT `fk_logistics_batch` FOREIGN KEY (`batch_id`) REFERENCES `trace_batch` (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='物流记录';

-- ------------------------------------------------------------
-- 9. 消费者查询日志
-- ------------------------------------------------------------
CREATE TABLE `consumer_query_log`
(
    `id`         BIGINT      NOT NULL AUTO_INCREMENT,
    `trace_code` VARCHAR(40) NOT NULL,
    `query_ip`   VARCHAR(64) DEFAULT NULL,
    `query_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_query_code` (`trace_code`),
    KEY `idx_query_time` (`query_time`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='溯源查询日志';
