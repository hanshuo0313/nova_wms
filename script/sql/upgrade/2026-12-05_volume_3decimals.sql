SET NAMES utf8mb4;

ALTER TABLE `wms_item_sku`
  MODIFY COLUMN `volume` decimal(20,3) DEFAULT NULL COMMENT '体积(m³)';

ALTER TABLE `inventory_location`
  MODIFY COLUMN `volume` decimal(14,3) DEFAULT NULL COMMENT '最大体积(m³)',
  MODIFY COLUMN `available_volume` decimal(14,3) DEFAULT NULL COMMENT '可用体积(m³)';

UPDATE `wms_item_sku` SET `volume` = ROUND(`volume`, 3) WHERE `volume` IS NOT NULL;
UPDATE `inventory_location`
SET `volume` = ROUND(`volume`, 3),
    `available_volume` = ROUND(`available_volume`, 3)
WHERE `volume` IS NOT NULL OR `available_volume` IS NOT NULL;
