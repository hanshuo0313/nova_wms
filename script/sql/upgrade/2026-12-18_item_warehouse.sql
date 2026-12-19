SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `wms_item_warehouse` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `sku_id` bigint NOT NULL COMMENT 'SKU ID（wms_basic_sku.id）',
  `item_code` varchar(20) DEFAULT NULL COMMENT '物料编码',
  `warehouse_id` bigint NOT NULL COMMENT '仓库ID（wms_warehouse.id）',
  `warehouse_code` varchar(64) DEFAULT NULL COMMENT '仓库编码',
  `safty_stock` decimal(18,2) DEFAULT '0.00' COMMENT '安全库存水位',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `create_uesr` varchar(64) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_user` varchar(64) DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_item_warehouse_sku_wh` (`sku_id`, `warehouse_id`),
  KEY `idx_item_warehouse_wh` (`warehouse_id`),
  KEY `idx_item_warehouse_code` (`item_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物料仓库权限及安全库存表';

-- 历史安全库存迁移到物料仓库关系：原有商品未限制仓库，默认分配到全部仓库
INSERT INTO `wms_item_warehouse` (`sku_id`,`item_code`,`warehouse_id`,`warehouse_code`,`safty_stock`,`remark`,`create_uesr`,`create_time`)
SELECT s.id, s.item_code, w.id, w.warehouse_code, IFNULL(s.safety_stock, 0), '历史安全库存迁移', 'admin', NOW()
FROM wms_basic_sku s
JOIN wms_warehouse w
WHERE NOT EXISTS (
  SELECT 1 FROM wms_item_warehouse iw WHERE iw.sku_id = s.id AND iw.warehouse_id = w.id
);

-- 安全库存只保留在 wms_item_warehouse.safty_stock
UPDATE wms_basic_sku SET safety_stock = NULL WHERE safety_stock IS NOT NULL;
