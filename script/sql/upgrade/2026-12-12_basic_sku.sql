-- ============================================================================
-- 2026-12-12 商品基础数据合并：wms_item + wms_item_sku -> wms_basic_sku
--
-- 目标：
--   1. 一行 wms_basic_sku = 一个 SKU，商品级字段与 SKU 级字段同表存放，消除重复；
--   2. 保留原 sku.id 作为新表主键，保留原 item.id 作为 item_id，兼容库存/单据外键；
--   3. 原 wms_item / wms_item_sku 重命名为备份表，并创建同名兼容视图，旧 SQL 只读查询不受影响；
--   4. 不保留 warehouse_id / gross_weight / cost_price / sku_name（sku_name 由 item_name 代替）。
--
-- 执行方式（一次性脚本，请先确认 wms_item 仍是基表）：
--   mysql -uroot -proot nova-wms < 2026-12-12_basic_sku.sql
--
-- 回滚：执行同目录 2026-12-12_basic_sku_rollback.sql
-- ============================================================================

SET NAMES utf8mb4;

-- ----------------------------------------------------------------------------
-- 0. 重复执行保护：如果 wms_item 已经是兼容视图，说明迁移已经执行过，
--    直接报错退出，避免误删已合并的数据。需要重跑请先执行回滚脚本。
-- ----------------------------------------------------------------------------
DROP PROCEDURE IF EXISTS wms_basic_sku_guard;
DELIMITER $$
CREATE PROCEDURE wms_basic_sku_guard()
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.TABLES
               WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'wms_item' AND TABLE_TYPE = 'VIEW') THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'wms_item is already a compatibility view; migration has been applied. Run rollback script first.';
    END IF;
    IF NOT EXISTS (SELECT 1 FROM information_schema.TABLES
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'wms_item' AND TABLE_TYPE = 'BASE TABLE') THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'wms_item base table not found; nothing to migrate.';
    END IF;
END$$
DELIMITER ;
CALL wms_basic_sku_guard();
DROP PROCEDURE wms_basic_sku_guard;

-- ----------------------------------------------------------------------------
-- 1. 新建合并表（若存在残留则重建；不会触碰原 wms_item / wms_item_sku）
-- ----------------------------------------------------------------------------
DROP TABLE IF EXISTS wms_basic_sku;

CREATE TABLE wms_basic_sku (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键，沿用原 sku.id',
    item_id       BIGINT       NOT NULL DEFAULT 0      COMMENT '商品ID，兼容原 item.id',
    -- 商品级字段
    item_code     VARCHAR(20)           DEFAULT NULL   COMMENT '商品编号',
    item_name     VARCHAR(255) NOT NULL                COMMENT '商品名称',
    item_category VARCHAR(20)           DEFAULT NULL   COMMENT '商品分类',
    item_brand    BIGINT                DEFAULT NULL   COMMENT '品牌',
    item_level    VARCHAR(50)           DEFAULT NULL   COMMENT '商品级别',
    supplier_id   BIGINT                DEFAULT NULL   COMMENT '供应商ID',
    unit          VARCHAR(20)           DEFAULT NULL   COMMENT '单位类别',
    item_image    VARCHAR(500)          DEFAULT NULL   COMMENT '商品图片(ossId,逗号分隔)',
    selling_price DECIMAL(12,2)         DEFAULT '0.00' COMMENT '售价(元)',
    delivery_days INT                   DEFAULT '0'    COMMENT '交货期(天)',
    safety_stock  DECIMAL(18,2)         DEFAULT '0.00' COMMENT '安全库存水位',
    remark        VARCHAR(255)          DEFAULT NULL   COMMENT '备注',
    -- SKU 级字段
    sku_code      VARCHAR(64)           DEFAULT NULL   COMMENT 'SKU编码',
    barcode       VARCHAR(64)           DEFAULT NULL   COMMENT '条码',
    spec          VARCHAR(100)          DEFAULT NULL   COMMENT '规格(长*宽*高, cm)',
    `length`      DECIMAL(10,1)         DEFAULT NULL   COMMENT '长，单位cm',
    `width`       DECIMAL(10,1)         DEFAULT NULL   COMMENT '宽，单位cm',
    `height`      DECIMAL(10,1)         DEFAULT NULL   COMMENT '高，单位cm',
    volume        DECIMAL(20,3)         DEFAULT NULL   COMMENT '体积(m³)',
    net_weight    DECIMAL(10,3)         DEFAULT NULL   COMMENT '净重，单位kg',
    -- 审计字段
    create_by     VARCHAR(64)           DEFAULT NULL   COMMENT '创建人',
    create_time   DATETIME(3)           DEFAULT NULL   COMMENT '创建时间',
    update_by     VARCHAR(64)           DEFAULT NULL   COMMENT '修改人',
    update_time   DATETIME(3)           DEFAULT NULL   COMMENT '修改时间',
    PRIMARY KEY (id) USING BTREE,
    KEY idx_basic_sku_item_id (item_id) USING BTREE,
    KEY idx_basic_sku_item_code (item_code) USING BTREE,
    KEY idx_basic_sku_sku_code (sku_code) USING BTREE,
    KEY idx_basic_sku_barcode (barcode) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='商品SKU一体化表';

-- ----------------------------------------------------------------------------
-- 2. 迁移有规格的商品：每个 sku 一行，商品字段复制
-- ----------------------------------------------------------------------------
INSERT INTO wms_basic_sku (
    id, item_id,
    item_code, item_name, item_category, item_brand, item_level, supplier_id, unit,
    item_image, selling_price, delivery_days, safety_stock, remark,
    sku_code, barcode, spec, `length`, `width`, `height`, volume, net_weight,
    create_by, create_time, update_by, update_time
)
SELECT
    s.id,
    i.id,
    i.item_code, i.item_name, i.item_category, i.item_brand, i.item_level, i.supplier_id, i.unit,
    i.item_image,
    COALESCE(i.selling_price, s.selling_price, 0.00),
    i.delivery_days,
    i.safety_stock,
    i.remark,
    s.sku_code, s.barcode, s.spec, s.`length`, s.`width`, s.`height`, s.volume, s.net_weight,
    COALESCE(s.create_by, i.create_by), COALESCE(s.create_time, i.create_time),
    COALESCE(s.update_by, i.update_by), COALESCE(s.update_time, i.update_time)
FROM wms_item i
INNER JOIN wms_item_sku s ON s.item_id = i.id
ORDER BY s.id;

-- ----------------------------------------------------------------------------
-- 3. 迁移没有规格的商品：也生成一行，SKU 字段为空
--    （item_id 仍使用原 item.id，id 由自增生成）
-- ----------------------------------------------------------------------------
INSERT INTO wms_basic_sku (
    item_id,
    item_code, item_name, item_category, item_brand, item_level, supplier_id, unit,
    item_image, selling_price, delivery_days, safety_stock, remark,
    create_by, create_time, update_by, update_time
)
SELECT
    i.id,
    i.item_code, i.item_name, i.item_category, i.item_brand, i.item_level, i.supplier_id, i.unit,
    i.item_image, i.selling_price, i.delivery_days, i.safety_stock, i.remark,
    i.create_by, i.create_time, i.update_by, i.update_time
FROM wms_item i
WHERE NOT EXISTS (
    SELECT 1 FROM wms_item_sku s WHERE s.item_id = i.id
)
ORDER BY i.id;

-- ----------------------------------------------------------------------------
-- 3.1 让自增主键从“已有最大 id 与最大 item_id 的较大者 + 1”开始。
--     新代码新增商品时用第一行自增主键作为 item_id；只有自增值大于所有旧
--     item_id，才不会与原 item.id 冲突。
-- ----------------------------------------------------------------------------
SET @basic_sku_next_id = GREATEST(
    (SELECT COALESCE(MAX(id), 0) FROM wms_basic_sku),
    (SELECT COALESCE(MAX(item_id), 0) FROM wms_basic_sku)
) + 1;
SET @basic_sku_alter_sql = CONCAT('ALTER TABLE wms_basic_sku AUTO_INCREMENT = ', @basic_sku_next_id);
PREPARE basic_sku_stmt FROM @basic_sku_alter_sql;
EXECUTE basic_sku_stmt;
DEALLOCATE PREPARE basic_sku_stmt;

-- ----------------------------------------------------------------------------
-- 4. 备份原表
-- ----------------------------------------------------------------------------
RENAME TABLE wms_item TO wms_item_bak_20261212,
             wms_item_sku TO wms_item_sku_bak_20261212;

-- ----------------------------------------------------------------------------
-- 5. 兼容视图：wms_item（按 item_id 聚合，id = item_id）
--    保留 warehouse_id / item_model 列（恒为 NULL），仅为了让旧 SQL/实体列不报错；
--    这两个字段已不再持久化，新代码不再读写。
-- ----------------------------------------------------------------------------
CREATE OR REPLACE VIEW wms_item AS
SELECT
    item_id                          AS id,
    MAX(item_code)                   AS item_code,
    MAX(item_name)                   AS item_name,
    MAX(item_image)                  AS item_image,
    MAX(supplier_id)                 AS supplier_id,
    MAX(item_category)               AS item_category,
    MAX(unit)                        AS unit,
    MAX(item_level)                  AS item_level,
    MAX(item_brand)                  AS item_brand,
    CAST(NULL AS SIGNED)             AS warehouse_id,
    CAST(NULL AS CHAR(100))          AS item_model,
    MAX(selling_price)               AS selling_price,
    MAX(delivery_days)               AS delivery_days,
    MAX(safety_stock)                AS safety_stock,
    MAX(remark)                      AS remark,
    MAX(create_by)                   AS create_by,
    MAX(create_time)                 AS create_time,
    MAX(update_by)                   AS update_by,
    MAX(update_time)                 AS update_time
FROM wms_basic_sku
WHERE item_id > 0
GROUP BY item_id;

-- ----------------------------------------------------------------------------
-- 6. 兼容视图：wms_item_sku
--    sku_name = item_name；gross_weight / cost_price / selling_price 已合并取消，
--    视图中以 NULL 暴露，保证旧实体列与报表 SQL 仍可执行。
-- ----------------------------------------------------------------------------
CREATE OR REPLACE VIEW wms_item_sku AS
SELECT
    id,
    item_id,
    item_name                           AS sku_name,
    barcode,
    sku_code,
    spec,
    `length`,
    `width`,
    `height`,
    volume,
    CAST(NULL AS DECIMAL(10,3))         AS gross_weight,
    net_weight,
    CAST(NULL AS DECIMAL(10,2))         AS cost_price,
    CAST(NULL AS DECIMAL(10,2))         AS selling_price,
    create_by,
    create_time,
    update_by,
    update_time
FROM wms_basic_sku;

-- ----------------------------------------------------------------------------
-- 7. 迁移后校验（可手工执行）
-- ----------------------------------------------------------------------------
-- SELECT COUNT(*) AS basic_sku_rows, COUNT(DISTINCT item_id) AS item_rows FROM wms_basic_sku;
-- SELECT COUNT(*) AS old_item_rows FROM wms_item_bak_20261212;
-- SELECT COUNT(*) AS old_sku_rows FROM wms_item_sku_bak_20261212;
-- SELECT COUNT(*) AS item_view_rows FROM wms_item;
-- SELECT COUNT(*) AS sku_view_rows FROM wms_item_sku;
-- SELECT i.id AS item_id, COUNT(s.id) AS sku_rows
--   FROM wms_item i LEFT JOIN wms_item_sku s ON s.item_id = i.id
--  GROUP BY i.id ORDER BY i.id;
