SET NAMES utf8mb4;

ALTER TABLE `inventory_location`
  ADD COLUMN `area_type` int DEFAULT 1 COMMENT '1良品区 2不良品区' AFTER `stock_code`;

UPDATE `inventory_location` SET `area_type` = 2 WHERE `stock_code` LIKE 'DEFECT%';

-- 已有库存若为质检不合格，其所在货位标记为不良品区
UPDATE `inventory_location` l
JOIN `wms_inventory` i ON i.`warehouse_id` = l.`warehouse_id` AND i.`stock_code` = l.`stock_code`
SET l.`area_type` = 2
WHERE i.`quality_status` = 2;
