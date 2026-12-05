SET NAMES utf8mb4;

-- 1) item spec: 长*宽*高 stored as one field; units change to m / m3
ALTER TABLE `wms_item_sku` ADD COLUMN `spec` varchar(100) DEFAULT NULL COMMENT '规格(长*宽*高, m)' AFTER `sku_code`;
-- convert existing cm values to m
UPDATE `wms_item_sku` SET
  `length` = ROUND(`length` / 100, 4),
  `width`  = ROUND(`width` / 100, 4),
  `height` = ROUND(`height` / 100, 4),
  `volume` = ROUND(`volume` / 1000000, 6);
UPDATE `wms_item_sku` SET `spec` = CONCAT(IFNULL(`length`,0), '*', IFNULL(`width`,0), '*', IFNULL(`height`,0)) WHERE `spec` IS NULL;

-- 2) inventory batch & quality
ALTER TABLE `wms_inventory`
  ADD COLUMN `batch_no` varchar(20) DEFAULT NULL COMMENT '批次号' AFTER `stock_code`,
  ADD COLUMN `quality_status` int DEFAULT 1 COMMENT '1合格 2质检不合格' AFTER `batch_no`,
  ADD COLUMN `defect_reason` varchar(255) DEFAULT NULL COMMENT '不合格原因' AFTER `quality_status`;

-- 3) receipt receiving / QC fields
ALTER TABLE `wms_receipt_order`
  ADD COLUMN `receive_status` int DEFAULT 0 COMMENT '0待收货 1待质检 2待入库 3已入库' AFTER `order_status`,
  ADD COLUMN `qc_status` int DEFAULT 0 COMMENT '0未质检 1质检中 2质检完成' AFTER `receive_status`,
  ADD COLUMN `logistics_no` varchar(64) DEFAULT NULL COMMENT '物流单号' AFTER `qc_status`;
ALTER TABLE `wms_receipt_order_detail`
  ADD COLUMN `received_quantity` decimal(20,2) DEFAULT NULL COMMENT '收货数量' AFTER `operated_quantity`,
  ADD COLUMN `qualified_quantity` decimal(20,2) DEFAULT NULL COMMENT '质检合格数量' AFTER `received_quantity`,
  ADD COLUMN `unqualified_quantity` decimal(20,2) DEFAULT NULL COMMENT '质检不合格数量' AFTER `qualified_quantity`,
  ADD COLUMN `pending_putaway_quantity` decimal(20,2) DEFAULT NULL COMMENT '待上架数量' AFTER `unqualified_quantity`,
  ADD COLUMN `defect_reason` varchar(255) DEFAULT NULL COMMENT '不合格原因' AFTER `pending_putaway_quantity`,
  ADD COLUMN `batch_no` varchar(20) DEFAULT NULL COMMENT '批次号' AFTER `defect_reason`;

-- 4) receiving task
CREATE TABLE IF NOT EXISTS `wms_receiving_task` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `task_no` varchar(64) DEFAULT NULL,
  `purchase_order_id` bigint DEFAULT NULL,
  `purchase_order_no` varchar(64) DEFAULT NULL,
  `receipt_order_id` bigint DEFAULT NULL,
  `logistics_no` varchar(64) DEFAULT NULL,
  `status` int DEFAULT 0 COMMENT '0待收货 1已收货',
  `receive_time` datetime DEFAULT NULL,
  `create_by` varchar(64) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` varchar(64) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_rt_receipt` (`receipt_order_id`),
  KEY `idx_rt_po` (`purchase_order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收货任务';

-- defective area location
INSERT INTO `inventory_location` (`warehouse_id`, `stock_code`, `shelf_no`, `col_no`, `layer_no`, `status`, `create_time`)
SELECT w.`id`, 'DEFECT-01', 'DEFECT', '01', '01', 1, NOW()
FROM `wms_warehouse` w
WHERE NOT EXISTS (
  SELECT 1 FROM `inventory_location` l WHERE l.`warehouse_id` = w.`id` AND l.`stock_code` = 'DEFECT-01'
);
