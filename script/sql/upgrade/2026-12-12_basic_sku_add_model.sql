SET NAMES utf8mb4;

ALTER TABLE `wms_basic_sku`
  ADD COLUMN `item_model` varchar(100) DEFAULT NULL COMMENT '型号' AFTER `item_name`;

UPDATE `wms_basic_sku` b
JOIN `wms_item_bak_20261212` i ON i.id = b.item_id
SET b.item_model = i.item_model;

CREATE OR REPLACE VIEW `wms_item` AS
SELECT
  item_id AS id,
  MAX(item_code) AS item_code,
  MAX(item_name) AS item_name,
  MAX(item_model) AS item_model,
  MAX(item_image) AS item_image,
  MAX(supplier_id) AS supplier_id,
  MAX(item_category) AS item_category,
  MAX(unit) AS unit,
  MAX(item_level) AS item_level,
  MAX(item_brand) AS item_brand,
  CAST(NULL AS SIGNED) AS warehouse_id,
  MAX(selling_price) AS selling_price,
  MAX(delivery_days) AS delivery_days,
  MAX(safety_stock) AS safety_stock,
  MAX(remark) AS remark,
  MAX(create_by) AS create_by,
  MAX(create_time) AS create_time,
  MAX(update_by) AS update_by,
  MAX(update_time) AS update_time
FROM `wms_basic_sku`
WHERE item_id > 0
GROUP BY item_id;
