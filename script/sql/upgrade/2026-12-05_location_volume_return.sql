SET NAMES utf8mb4;

-- 货位可用体积
ALTER TABLE `inventory_location`
  ADD COLUMN `available_volume` decimal(14,4) DEFAULT NULL COMMENT '可用体积(与货位体积同单位)' AFTER `volume`;
UPDATE `inventory_location` SET `available_volume` = `volume` WHERE `available_volume` IS NULL;

-- 库存来源采购单（不良品退货按采购单过滤）
ALTER TABLE `wms_inventory`
  ADD COLUMN `purchase_order_id` bigint DEFAULT NULL COMMENT '来源采购单ID' AFTER `sku_id`;

-- 退货类型：1不良品退货 2其他退货
ALTER TABLE `wms_return_order`
  ADD COLUMN `return_type` int DEFAULT 2 COMMENT '1不良品退货 2其他退货' AFTER `purchase_order_id`;
