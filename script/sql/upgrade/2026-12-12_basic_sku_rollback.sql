-- ============================================================================
-- 2026-12-12 商品基础数据合并回滚脚本
-- 仅在执行 2026-12-12_basic_sku.sql 后需要回滚时使用。
-- 回滚会丢弃合并后写入 wms_basic_sku 的数据（迁移后新增/修改的商品会丢失）。
-- ============================================================================

SET NAMES utf8mb4;

-- 1. 删除兼容视图
DROP VIEW IF EXISTS wms_item_sku;
DROP VIEW IF EXISTS wms_item;

-- 2. 恢复原表
RENAME TABLE wms_item_bak_20261212 TO wms_item,
             wms_item_sku_bak_20261212 TO wms_item_sku;

-- 3. 删除合并表
DROP TABLE IF EXISTS wms_basic_sku;
